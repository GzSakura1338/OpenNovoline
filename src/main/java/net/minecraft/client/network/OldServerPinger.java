package net.minecraft.client.network;

import cc.novoline.misc.Helper70;
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import com.mojang.authlib.GameProfile;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.socket.nio.NioSocketChannel;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.multiplayer.ServerAddress;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.network.EnumConnectionState;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.ServerStatusResponse;
import net.minecraft.network.handshake.client.C00Handshake;
import net.minecraft.network.status.INetHandlerStatusClient;
import net.minecraft.network.status.client.C00PacketServerQuery;
import net.minecraft.network.status.client.C01PacketPing;
import net.minecraft.network.status.server.S00PacketServerInfo;
import net.minecraft.network.status.server.S01PacketPong;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.Sys;

public class OldServerPinger {
   private static final Logger logger = LogManager.getLogger();
   private static final Splitter PING_RESPONSE_SPLITTER = Splitter.on('\u0000').limit(6);
   private final List<NetworkManager> pingDestinations = Collections.synchronizedList(Lists.newArrayList());

   public void ping(final ServerData serverData) throws UnknownHostException {
      ServerAddress serverAddress = ServerAddress.fromString(serverData.serverIP);
      final NetworkManager networkManager = NetworkManager.createNetworkManagerAndConnect(InetAddress.getByName(serverAddress.getIP()), serverAddress.getPort(), false);
      this.pingDestinations.add(networkManager);
      serverData.serverMOTD = "Pinging...";
      serverData.pingToServer = -1L;
      serverData.playerList = null;
      networkManager.setNetHandler(
         new INetHandlerStatusClient() {
            private long pingSentAt;
            private boolean receivedStatus;
            private boolean pingSent = false;

            @Override
            public void handlePong(S01PacketPong s01PacketPong) {
               long l = this.pingSentAt;
               long l2 = Sys.getTime() * 1000L / Sys.getTimerResolution();
               serverData.pingToServer = l2 - l;
               ServerData.list.add(new Helper70(serverData.serverIP, serverData.pingToServer));
               networkManager.closeChannel(new ChatComponentText("Finished"));
            }

            @Override
            public void handleServerInfo(S00PacketServerInfo s00PacketServerInfo) {
               if (this.receivedStatus) {
                  networkManager.closeChannel(new ChatComponentText("Received unrequested status"));
               } else {
                  this.receivedStatus = true;
                  ServerStatusResponse response = s00PacketServerInfo.getResponse();
                  if (response.getServerDescription() != null) {
                     serverData.serverMOTD = response.getServerDescription().getFormattedText();
                  } else {
                     serverData.serverMOTD = "";
                  }

                  if (response.getProtocolVersionInfo() != null) {
                     serverData.gameVersion = response.getProtocolVersionInfo().getName();
                     serverData.version = response.getProtocolVersionInfo().getProtocol();
                  } else {
                     serverData.gameVersion = "Old";
                     serverData.version = 0;
                  }

                  if (response.getPlayerCountData() == null) {
                     serverData.populationInfo = EnumChatFormatting.DARK_GRAY + "???";
                  } else {
                     serverData.populationInfo = EnumChatFormatting.GRAY
                        + ""
                        + response.getPlayerCountData().getOnlinePlayerCount()
                        + ""
                        + EnumChatFormatting.DARK_GRAY
                        + "/"
                        + EnumChatFormatting.GRAY
                        + response.getPlayerCountData().getMaxPlayers();
                     if (ArrayUtils.isNotEmpty(response.getPlayerCountData().getPlayers())) {
                        StringBuilder stringBuilder = new StringBuilder();

                        for (GameProfile gameProfile : response.getPlayerCountData().getPlayers()) {
                           if (stringBuilder.length() > 0) {
                              stringBuilder.append("\n");
                           }

                           stringBuilder.append(gameProfile.getName());
                        }

                        if (response.getPlayerCountData().getPlayers().length < response.getPlayerCountData().getOnlinePlayerCount()) {
                           if (stringBuilder.length() > 0) {
                              stringBuilder.append("\n");
                           }

                           stringBuilder.append("... and ")
                              .append(response.getPlayerCountData().getOnlinePlayerCount() - response.getPlayerCountData().getPlayers().length)
                              .append(" more ...");
                        }

                        serverData.playerList = stringBuilder.toString();
                     }
                  }

                  if (response.getFavicon() != null) {
                     String favicon = response.getFavicon();
                     if (favicon.startsWith("data:image/png;base64,")) {
                        serverData.setBase64EncodedIconData(favicon.substring("data:image/png;base64,".length()));
                     } else {
                        OldServerPinger.createLogger().error("Invalid server icon (unknown format)");
                     }
                  } else {
                     serverData.setBase64EncodedIconData(null);
                  }

                  this.pingSentAt = Sys.getTime() * 1000L / Sys.getTimerResolution();
                  networkManager.sendPacket(new C01PacketPing(this.pingSentAt));
                  this.pingSent = true;
               }
            }

            @Override
            public void onDisconnect(IChatComponent iChatComponent) {
               if (!this.pingSent) {
                  OldServerPinger.createLogger().error("Can't ping " + serverData.serverIP + ": " + iChatComponent.getUnformattedText());
                  serverData.serverMOTD = EnumChatFormatting.DARK_RED + "Can't connect to server.";
                  serverData.populationInfo = "";
                  OldServerPinger.handleOldServerPinger(OldServerPinger.this, serverData);
               }
            }

            {
               this.receivedStatus = false;
               this.pingSentAt = 0L;
            }
         }
      );

      try {
         networkManager.sendPacket(new C00Handshake(47, serverAddress.getIP(), serverAddress.getPort(), EnumConnectionState.STATUS));
         networkManager.sendPacket(new C00PacketServerQuery());
      } catch (Throwable throwable) {
         logger.error(throwable);
      }
   }

   private void tryCompatibilityPing(ServerData serverData) {
      ServerAddress serverAddress = ServerAddress.fromString(serverData.serverIP);
      new Bootstrap()
         .group(NetworkManager.CLIENT_NIO_EVENTLOOP.getValue())
         .handler(new OldServerPingerChannelInitializer(this, serverAddress, serverData))
         .channel(NioSocketChannel.class)
         .connect(serverAddress.getIP(), serverAddress.getPort());
   }

   public static void handleOldServerPinger(OldServerPinger oldServerPinger, ServerData serverData) {
      oldServerPinger.tryCompatibilityPing(serverData);
   }

   public static Splitter getPING_RESPONSE_SPLITTER() {
      return PING_RESPONSE_SPLITTER;
   }

   public void pingPendingNetworks() {
      synchronized (this.pingDestinations) {
         Iterator iterator = this.pingDestinations.iterator();

         while (iterator.hasNext()) {
            NetworkManager networkManager = (NetworkManager)iterator.next();
            if (networkManager.isChannelOpen()) {
               networkManager.processReceivedPackets();
            } else {
               iterator.remove();
               networkManager.checkDisconnected();
            }
         }
      }
   }

   public void clearPendingNetworks() {
      synchronized (this.pingDestinations) {
         Iterator iterator = this.pingDestinations.iterator();

         while (iterator.hasNext()) {
            NetworkManager networkManager = (NetworkManager)iterator.next();
            if (networkManager.isChannelOpen()) {
               iterator.remove();
               networkManager.closeChannel(new ChatComponentText("Cancelled"));
            }
         }
      }
   }

   public static Logger createLogger() {
      return logger;
   }
}
