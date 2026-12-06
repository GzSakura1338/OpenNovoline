package wtf.novoline.utils;

import com.google.common.collect.Lists;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.network.OldServerPinger2$INetHandlerStatusClientImpl;
import net.minecraft.network.EnumConnectionState;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.handshake.client.C00Handshake;
import net.minecraft.network.status.client.C00PacketServerQuery;
import net.minecraft.util.ChatComponentText;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import wtf.novoline.util.Helper1;

public class ServerPinger {
   private static final Logger LOGGER = LogManager.getLogger();
   private final List<NetworkManager> list = Collections.synchronizedList(Lists.newArrayList());

   public static Logger createLogger() {
      return LOGGER;
   }

   public void processPending() {
      synchronized (this.list) {
         Iterator iterator = this.list.iterator();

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

   public void ping(String string, Helper1 helper1) throws UnknownHostException {
      if (string != null && !string.startsWith("0.0.0.0") && !string.isEmpty()) {
         ParsedServerAddress parsedServerAddress = ParsedServerAddress.parse(string);
         NetworkManager networkManager = NetworkManager.createNetworkManagerAndConnect(InetAddress.getByName(parsedServerAddress.getHost()), parsedServerAddress.getPort(), false);
         this.list.add(networkManager);
         networkManager.setNetHandler(new OldServerPinger2$INetHandlerStatusClientImpl(this, helper1, networkManager, string));

         try {
            networkManager.sendPacket(new C00Handshake(ProtocolInfo.PROTOCOL_VERSION, parsedServerAddress.getHost(), parsedServerAddress.getPort(), EnumConnectionState.STATUS));
            networkManager.sendPacket(new C00PacketServerQuery());
         } catch (Throwable throwable) {
            LOGGER.error(throwable);
         }
      }
   }

   public void cancelAll() {
      synchronized (this.list) {
         Iterator iterator = this.list.iterator();

         while (iterator.hasNext()) {
            NetworkManager networkManager = (NetworkManager)iterator.next();
            if (networkManager.isChannelOpen()) {
               iterator.remove();
               networkManager.closeChannel(new ChatComponentText("Cancelled"));
            }
         }
      }
   }
}
