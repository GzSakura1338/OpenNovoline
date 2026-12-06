package net.minecraft.server.network;

import com.google.common.base.Charsets;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.exceptions.AuthenticationUnavailableException;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelFutureListener;
import java.math.BigInteger;
import java.security.PrivateKey;
import java.util.Arrays;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import javax.crypto.SecretKey;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.login.INetHandlerLoginServer;
import net.minecraft.network.login.client.C00PacketLoginStart;
import net.minecraft.network.login.client.C01PacketEncryptionResponse;
import net.minecraft.network.login.server.S00PacketDisconnect;
import net.minecraft.network.login.server.S01PacketEncryptionRequest;
import net.minecraft.network.login.server.S02PacketLoginSuccess;
import net.minecraft.network.login.server.S03PacketEnableCompression;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.CryptManager;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.ITickable;
import org.apache.commons.lang3.Validate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class NetHandlerLoginServer implements INetHandlerLoginServer, ITickable {
   private static final Logger logger = LogManager.getLogger();
   private static final AtomicInteger AUTHENTICATOR_THREAD_ID = new AtomicInteger(0);
   private static final Random RANDOM = new Random();
   private final String serverId;
   private EntityPlayerMP player;
   private final byte[] verifyToken = new byte[4];
   private int connectionTimer;
   private final MinecraftServer server;
   private SecretKey secretKey;
   private GameProfile loginGameProfile;
   private NetHandlerLoginServer.LoginState currentLoginState = NetHandlerLoginServer.LoginState.HELLO;
   public final NetworkManager networkManager;

   public GameProfile getOfflineProfile(GameProfile gameProfile) {
      UUID uuid = UUID.nameUUIDFromBytes(("OfflinePlayer:" + gameProfile.getName()).getBytes(Charsets.UTF_8));
      return new GameProfile(uuid, gameProfile.getName());
   }

   @Override
   public void update() {
      if (this.currentLoginState == NetHandlerLoginServer.LoginState.READY_TO_ACCEPT) {
         this.tryAcceptPlayer();
      } else if (this.currentLoginState == NetHandlerLoginServer.LoginState.DELAY_ACCEPT) {
         EntityPlayerMP entityPlayerMP = this.server.getConfigurationManager().getPlayerByUUID(this.loginGameProfile.getId());
         if (entityPlayerMP == null) {
            this.currentLoginState = NetHandlerLoginServer.LoginState.READY_TO_ACCEPT;
            this.server.getConfigurationManager().initializeConnectionToPlayer(this.networkManager, this.player);
            this.player = null;
         }
      }

      if (this.connectionTimer++ == 600) {
         this.closeConnection("Took too long to log in");
      }
   }

   public NetHandlerLoginServer(MinecraftServer server, NetworkManager networkManager) {
      this.serverId = "";
      this.server = server;
      this.networkManager = networkManager;
      RANDOM.nextBytes(this.verifyToken);
   }

   public static Logger createLogger() {
      return logger;
   }

   public static NetHandlerLoginServer.LoginState createLoginState(NetHandlerLoginServer netHandlerLoginServer, NetHandlerLoginServer.LoginState loginState) {
      return netHandlerLoginServer.currentLoginState = loginState;
   }

   public static GameProfile loginGameProfileOf(NetHandlerLoginServer netHandlerLoginServer) {
      return netHandlerLoginServer.loginGameProfile;
   }

   public void tryAcceptPlayer() {
      if (!this.loginGameProfile.isComplete()) {
         this.loginGameProfile = this.getOfflineProfile(this.loginGameProfile);
      }

      String string = this.server.getConfigurationManager().allowUserToConnect(this.networkManager.getRemoteAddress(), this.loginGameProfile);
      if (string != null) {
         this.closeConnection(string);
      } else {
         this.currentLoginState = NetHandlerLoginServer.LoginState.ACCEPTED;
         if (this.server.getNetworkCompressionTreshold() >= 0 && !this.networkManager.isLocalChannel()) {
            this.networkManager
               .sendPacket(
                  new S03PacketEnableCompression(this.server.getNetworkCompressionTreshold()),
                  new ChannelFutureListener() {
                     public void operationComplete(ChannelFuture channelFuture) throws Exception {
                        NetHandlerLoginServer.this.networkManager
                           .setCompressionTreshold(NetHandlerLoginServer.serverOf(NetHandlerLoginServer.this).getNetworkCompressionTreshold());
                     }
                  }
               );
         }

         this.networkManager.sendPacket(new S02PacketLoginSuccess(this.loginGameProfile));
         EntityPlayerMP entityPlayerMP = this.server.getConfigurationManager().getPlayerByUUID(this.loginGameProfile.getId());
         if (entityPlayerMP != null) {
            this.currentLoginState = NetHandlerLoginServer.LoginState.DELAY_ACCEPT;
            this.player = this.server.getConfigurationManager().createPlayerForUser(this.loginGameProfile);
         } else {
            this.server
               .getConfigurationManager()
               .initializeConnectionToPlayer(this.networkManager, this.server.getConfigurationManager().createPlayerForUser(this.loginGameProfile));
         }
      }
   }

   @Override
   public void onDisconnect(IChatComponent iChatComponent) {
      logger.info(this.getConnectionInfo() + " lost connection: " + iChatComponent.getUnformattedText());
   }

   public static MinecraftServer serverOf(NetHandlerLoginServer netHandlerLoginServer) {
      return netHandlerLoginServer.server;
   }

   @Override
   public void processLoginStart(C00PacketLoginStart c00PacketLoginStart) {
      Validate.validState(this.currentLoginState == NetHandlerLoginServer.LoginState.HELLO, "Unexpected hello packet");
      this.loginGameProfile = c00PacketLoginStart.getProfile();
      if (this.server.isServerInOnlineMode() && !this.networkManager.isLocalChannel()) {
         this.currentLoginState = NetHandlerLoginServer.LoginState.KEY;
         this.networkManager.sendPacket(new S01PacketEncryptionRequest("", this.server.getKeyPair().getPublic(), this.verifyToken));
      } else {
         this.currentLoginState = NetHandlerLoginServer.LoginState.READY_TO_ACCEPT;
      }
   }

   public String getConnectionInfo() {
      return this.loginGameProfile != null
         ? this.loginGameProfile.toString() + " (" + this.networkManager.getRemoteAddress().toString() + ")"
         : String.valueOf(this.networkManager.getRemoteAddress());
   }

   public void closeConnection(String string) {
      try {
         logger.info("Disconnecting " + this.getConnectionInfo() + ": " + string);
         ChatComponentText chatComponentText = new ChatComponentText(string);
         this.networkManager.sendPacket(new S00PacketDisconnect(chatComponentText));
         this.networkManager.closeChannel(chatComponentText);
      } catch (Exception exception) {
         logger.error("Error whilst disconnecting player", exception);
      }
   }

   public static GameProfile createGameProfile(NetHandlerLoginServer netHandlerLoginServer, GameProfile gameProfile) {
      return netHandlerLoginServer.loginGameProfile = gameProfile;
   }

   @Override
   public void processEncryptionResponse(C01PacketEncryptionResponse c01PacketEncryptionResponse) {
      Validate.validState(this.currentLoginState == NetHandlerLoginServer.LoginState.KEY, "Unexpected key packet");
      PrivateKey privateKey = this.server.getKeyPair().getPrivate();
      if (!Arrays.equals(this.verifyToken, c01PacketEncryptionResponse.getVerifyToken(privateKey))) {
         throw new IllegalStateException("Invalid nonce!");
      } else {
         this.secretKey = c01PacketEncryptionResponse.getSecretKey(privateKey);
         this.currentLoginState = NetHandlerLoginServer.LoginState.AUTHENTICATING;
         this.networkManager.enableEncryption(this.secretKey);
         (new Thread("User Authenticator #" + AUTHENTICATOR_THREAD_ID.incrementAndGet()) {
               public void run() {
                  GameProfile gameProfile = NetHandlerLoginServer.loginGameProfileOf(NetHandlerLoginServer.this);

                  try {
                     String string = new BigInteger(
                           CryptManager.getServerIdHash(
                              "",
                              NetHandlerLoginServer.serverOf(NetHandlerLoginServer.this).getKeyPair().getPublic(),
                              NetHandlerLoginServer.secretKeyOf(NetHandlerLoginServer.this)
                           )
                        )
                        .toString(16);
                     NetHandlerLoginServer.createGameProfile(
                        NetHandlerLoginServer.this,
                        NetHandlerLoginServer.serverOf(NetHandlerLoginServer.this)
                           .getMinecraftSessionService()
                           .hasJoinedServer(new GameProfile(null, gameProfile.getName()), string)
                     );
                     if (NetHandlerLoginServer.loginGameProfileOf(NetHandlerLoginServer.this) != null) {
                        NetHandlerLoginServer.createLogger()
                           .info(
                              "UUID of player "
                                 + NetHandlerLoginServer.loginGameProfileOf(NetHandlerLoginServer.this).getName()
                                 + " is "
                                 + NetHandlerLoginServer.loginGameProfileOf(NetHandlerLoginServer.this).getId()
                           );
                        NetHandlerLoginServer.createLoginState(NetHandlerLoginServer.this, NetHandlerLoginServer.LoginState.READY_TO_ACCEPT);
                     } else if (NetHandlerLoginServer.serverOf(NetHandlerLoginServer.this).isSinglePlayer()) {
                        NetHandlerLoginServer.createLogger().warn("Failed to verify username but will let them in anyway!");
                        NetHandlerLoginServer.createGameProfile(NetHandlerLoginServer.this, NetHandlerLoginServer.this.getOfflineProfile(gameProfile));
                        NetHandlerLoginServer.createLoginState(NetHandlerLoginServer.this, NetHandlerLoginServer.LoginState.READY_TO_ACCEPT);
                     } else {
                        NetHandlerLoginServer.this.closeConnection("Failed to verify username!");
                        NetHandlerLoginServer.createLogger()
                           .error(
                              "Username '"
                                 + NetHandlerLoginServer.loginGameProfileOf(NetHandlerLoginServer.this).getName()
                                 + "' tried to join with an invalid session"
                           );
                     }
                  } catch (AuthenticationUnavailableException authenticationUnavailableException) {
                     if (NetHandlerLoginServer.serverOf(NetHandlerLoginServer.this).isSinglePlayer()) {
                        NetHandlerLoginServer.createLogger().warn("Authentication servers are down but will let them in anyway!");
                        NetHandlerLoginServer.createGameProfile(NetHandlerLoginServer.this, NetHandlerLoginServer.this.getOfflineProfile(gameProfile));
                        NetHandlerLoginServer.createLoginState(NetHandlerLoginServer.this, NetHandlerLoginServer.LoginState.READY_TO_ACCEPT);
                     } else {
                        NetHandlerLoginServer.this.closeConnection("Authentication servers are down. Please try again later, sorry!");
                        NetHandlerLoginServer.createLogger().error("Couldn't verify username because servers are unavailable");
                     }
                  }
               }
            })
            .start();
      }
   }

   public static SecretKey secretKeyOf(NetHandlerLoginServer netHandlerLoginServer) {
      return netHandlerLoginServer.secretKey;
   }

   public static enum LoginState {
      HELLO,
      KEY,
      AUTHENTICATING,
      READY_TO_ACCEPT,
      DELAY_ACCEPT,
      ACCEPTED;
   }
}
