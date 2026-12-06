package net.minecraft.client.network;

import org.lwjgl.Sys;

public class LanServerDetector$LanServer {
   private final String lanServerIpPort;
   private long timeLastSeen;
   private final String lanServerMotd;

   public String getServerIpPort() {
      return this.lanServerIpPort;
   }

   public String getServerMotd() {
      return this.lanServerMotd;
   }

   public LanServerDetector$LanServer(String lanServerMotd, String lanServerIpPort) {
      this.lanServerMotd = lanServerMotd;
      this.lanServerIpPort = lanServerIpPort;
      this.timeLastSeen = Sys.getTime() * 1000L / Sys.getTimerResolution();
   }

   public void updateLastSeen() {
      this.timeLastSeen = Sys.getTime() * 1000L / Sys.getTimerResolution();
   }
}
