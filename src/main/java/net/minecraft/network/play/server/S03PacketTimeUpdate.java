package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;

public class S03PacketTimeUpdate implements Packet<INetHandlerPlayClient> {
   private long totalWorldTime;
   private long worldTime;

   public long getWorldTime() {
      return this.worldTime;
   }

   public S03PacketTimeUpdate(long totalWorldTime, long worldTime, boolean flag) {
      this.totalWorldTime = totalWorldTime;
      this.worldTime = worldTime;
      if (!flag) {
         this.worldTime = -this.worldTime;
         if (this.worldTime == 0L) {
            this.worldTime = -1L;
         }
      }
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.totalWorldTime = packetBuffer.readLong();
      this.worldTime = packetBuffer.readLong();
   }

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.writeLong(this.totalWorldTime);
      packetBuffer.writeLong(this.worldTime);
   }

   public long getTotalWorldTime() {
      return this.totalWorldTime;
   }

   public S03PacketTimeUpdate() {
   }

   public void processPacket(INetHandlerPlayClient iNetHandlerPlayClient) {
      iNetHandlerPlayClient.handleTimeUpdate(this);
   }

   public void setWorldTime(long l) {
      this.worldTime = l;
   }

   public void setTotalWorldTime(long l) {
      this.totalWorldTime = l;
   }
}
