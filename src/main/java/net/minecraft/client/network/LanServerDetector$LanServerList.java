package net.minecraft.client.network;

import com.google.common.collect.Lists;
import java.net.InetAddress;
import java.util.Collections;
import java.util.List;
import net.minecraft.client.multiplayer.ThreadLanServerPing;

public class LanServerDetector$LanServerList {
   private final List<LanServerDetector$LanServer> listOfLanServers = Lists.<LanServerDetector$LanServer>newArrayList();
   public boolean wasUpdated;

   public synchronized void addServer(String string, InetAddress inetAddress) {
      String string2 = ThreadLanServerPing.getMotdFromPingResponse(string);
      String string3 = ThreadLanServerPing.getAdFromPingResponse(string);
      if (string3 != null) {
         string3 = inetAddress.getHostAddress() + ":" + string3;
         boolean flag = false;

         for (LanServerDetector$LanServer lanServerDetector$LanServer : this.listOfLanServers) {
            if (lanServerDetector$LanServer.getServerIpPort().equals(string3)) {
               lanServerDetector$LanServer.updateLastSeen();
               flag = true;
               break;
            }
         }

         if (!flag) {
            this.listOfLanServers.add(new LanServerDetector$LanServer(string2, string3));
            this.wasUpdated = true;
         }
      }
   }

   public synchronized void setWasNotUpdated() {
      this.wasUpdated = false;
   }

   public synchronized List<LanServerDetector$LanServer> getLanServers() {
      return Collections.unmodifiableList(this.listOfLanServers);
   }

   public synchronized boolean getWasUpdated() {
      return this.wasUpdated;
   }
}
