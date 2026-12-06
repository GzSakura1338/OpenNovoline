package net.minecraft.client.network;

import net.minecraft.client.multiplayer.LanServerDetectorState;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.InetAddress;
import java.net.MulticastSocket;
import java.net.SocketTimeoutException;

public class LanServerDetector$ThreadLanServerFind extends Thread {
   private final MulticastSocket socket;
   private final LanServerDetector$LanServerList localServerList;
   private final InetAddress broadcastAddress;

   public void run() {
      byte[] bArray = new byte[1024];

      while (!this.isInterrupted()) {
         DatagramPacket datagramPacket = new DatagramPacket(bArray, bArray.length);

         try {
            this.socket.receive(datagramPacket);
         } catch (SocketTimeoutException socketTimeoutException) {
            continue;
         } catch (IOException ioException) {
            LanServerDetectorState.createLogger().error("Couldn't ping server", ioException);
            break;
         }

         String string = new String(datagramPacket.getData(), datagramPacket.getOffset(), datagramPacket.getLength());
         LanServerDetectorState.createLogger().debug(datagramPacket.getAddress() + ": " + string);
         this.localServerList.addServer(string, datagramPacket.getAddress());
      }

      try {
         this.socket.leaveGroup(this.broadcastAddress);
      } catch (IOException ioException2) {
      }

      this.socket.close();
   }

   public LanServerDetector$ThreadLanServerFind(LanServerDetector$LanServerList localServerList) throws IOException {
      super("LanServerDetector #" + LanServerDetectorState.getTHREAD_COUNTER().incrementAndGet());
      this.localServerList = localServerList;
      this.setDaemon(true);
      this.socket = new MulticastSocket(4445);
      this.broadcastAddress = InetAddress.getByName("224.0.2.60");
      this.socket.setSoTimeout(5000);
      this.socket.joinGroup(this.broadcastAddress);
   }
}
