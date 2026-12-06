package net.minecraft.client.network;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.exceptions.AuthenticationException;
import com.mojang.authlib.exceptions.AuthenticationUnavailableException;
import com.mojang.authlib.exceptions.InvalidCredentialsException;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import java.math.BigInteger;
import java.security.PublicKey;
import javax.crypto.SecretKey;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiDisconnected;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.network.EnumConnectionState;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.login.INetHandlerLoginClient;
import net.minecraft.network.login.client.C01PacketEncryptionResponse;
import net.minecraft.network.login.server.S00PacketDisconnect;
import net.minecraft.network.login.server.S01PacketEncryptionRequest;
import net.minecraft.network.login.server.S02PacketLoginSuccess;
import net.minecraft.network.login.server.S03PacketEnableCompression;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.CryptManager;
import net.minecraft.util.IChatComponent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class NetHandlerLoginClient implements INetHandlerLoginClient {
   private static final Logger logger = LogManager.getLogger();
   private GameProfile gameProfile;
   private final GuiScreen previousGuiScreen;
   private final NetworkManager networkManager;
   private final Minecraft mc;

   @Override
   public void handleLoginSuccess(S02PacketLoginSuccess s02PacketLoginSuccess) {
      this.gameProfile = s02PacketLoginSuccess.getProfile();
      this.networkManager.setConnectionState(EnumConnectionState.PLAY);
      this.networkManager.setNetHandler(new NetHandlerPlayClient(this.mc, this.previousGuiScreen, this.networkManager, this.gameProfile));
   }

   @Override
   public void handleEnableCompression(S03PacketEnableCompression s03PacketEnableCompression) {
      if (!this.networkManager.isLocalChannel()) {
         this.networkManager.setCompressionTreshold(s03PacketEnableCompression.getCompressionTreshold());
      }
   }

   @Override
   public void handleEncryptionRequest(S01PacketEncryptionRequest s01PacketEncryptionRequest) {
      SecretKey secretKey = CryptManager.createNewSharedKey();
      String serverId = s01PacketEncryptionRequest.getServerId();
      PublicKey publicKey = s01PacketEncryptionRequest.getPublicKey();
      String string = new BigInteger(CryptManager.getServerIdHash(serverId, publicKey, secretKey)).toString(16);
      if (this.mc.getCurrentServerData() != null && this.mc.getCurrentServerData().isOnLAN()) {
         try {
            this.getSessionService().joinServer(this.mc.getSession().getProfile(), this.mc.getSession().getToken(), string);
         } catch (AuthenticationException authenticationException) {
            logger.warn("Couldn't connect to auth servers but will continue to join LAN");
         }
      } else {
         try {
            this.getSessionService().joinServer(this.mc.getSession().getProfile(), this.mc.getSession().getToken(), string);
         } catch (AuthenticationUnavailableException authenticationUnavailableException) {
            this.networkManager
               .closeChannel(
                  new ChatComponentTranslation("disconnect.loginFailedInfo", new ChatComponentTranslation("disconnect.loginFailedInfo.serversUnavailable"))
               );
            return;
         } catch (InvalidCredentialsException invalidCredentialsException) {
            this.networkManager
               .closeChannel(
                  new ChatComponentTranslation("disconnect.loginFailedInfo", new ChatComponentTranslation("disconnect.loginFailedInfo.invalidSession"))
               );
            return;
         } catch (AuthenticationException authenticationException2) {
            this.networkManager.closeChannel(new ChatComponentTranslation("disconnect.loginFailedInfo", authenticationException2.getMessage()));
            return;
         }
      }

      this.networkManager.sendPacket(new C01PacketEncryptionResponse(secretKey, publicKey, s01PacketEncryptionRequest.getVerifyToken()), future -> this.networkManager.enableEncryption(secretKey));
   }

   private MinecraftSessionService getSessionService() {
      return this.mc.getSessionService();
   }

   public NetHandlerLoginClient(NetworkManager networkManager, Minecraft mc, GuiScreen previousGuiScreen) {
      this.networkManager = networkManager;
      this.mc = mc;
      this.previousGuiScreen = previousGuiScreen;
   }

   @Override
   public void onDisconnect(IChatComponent iChatComponent) {
      this.mc.displayGuiScreen(new GuiDisconnected(this.previousGuiScreen, "connect.failed", iChatComponent));
   }

   @Override
   public void handleDisconnect(S00PacketDisconnect s00PacketDisconnect) {
      this.networkManager.closeChannel(s00PacketDisconnect.getReason());
   }
}
