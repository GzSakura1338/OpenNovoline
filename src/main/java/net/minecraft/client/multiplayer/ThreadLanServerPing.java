package net.minecraft.client.multiplayer;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.concurrent.atomic.AtomicInteger;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ThreadLanServerPing extends Thread {
   private static final Logger logger = LogManager.getLogger();
   private static final AtomicInteger threadNumber = new AtomicInteger(0);
   private boolean isStopping = true;
   private final String address;
   private final String motd;
   private final DatagramSocket socket;

   public static String getAdFromPingResponse(String string) {
      int n = string.indexOf("[/MOTD]");
      if (n < 0) {
         return null;
      } else {
         int n2 = string.indexOf("[/MOTD]", n + "[/MOTD]".length());
         if (n2 >= 0) {
            return null;
         } else {
            int n3 = string.indexOf("[AD]", n + "[/MOTD]".length());
            if (n3 < 0) {
               return null;
            } else {
               int n4 = string.indexOf("[/AD]", n3 + "[AD]".length());
               return n4 < n3 ? null : string.substring(n3 + "[AD]".length(), n4);
            }
         }
      }
   }

   public static String getPingResponse(String string, String string2) {
      return "[MOTD]" + string + "[/MOTD][AD]" + string2 + "[/AD]";
   }

   public void run() {
      String string = getPingResponse(this.motd, this.address);
      byte[] bytes = string.getBytes();

      while (!this.isInterrupted() && this.isStopping) {
         try {
            InetAddress inetAddress = InetAddress.getByName("224.0.2.60");
            DatagramPacket datagramPacket = new DatagramPacket(bytes, bytes.length, inetAddress, 4445);
            this.socket.send(datagramPacket);
         } catch (IOException ioException) {
            logger.warn("LanServerPinger: " + ioException.getMessage());
            break;
         }

         try {
            sleep(1500L);
         } catch (InterruptedException interruptedException) {
         }
      }
   }

   public void interrupt() {
      super.interrupt();
      this.isStopping = false;
   }

   public ThreadLanServerPing(String motd, String address) throws IOException {
      super("LanServerPinger #" + threadNumber.incrementAndGet());
      this.motd = motd;
      this.address = address;
      this.setDaemon(true);
      this.socket = new DatagramSocket();
   }

   public static String getMotdFromPingResponse(String string) {
      int n = string.indexOf("[MOTD]");
      if (n < 0) {
         return "missing no";
      } else {
         int n2 = string.indexOf("[/MOTD]", n + "[MOTD]".length());
         return n2 < n ? "missing no" : string.substring(n + "[MOTD]".length(), n2);
      }
   }
}
