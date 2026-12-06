package net.minecraft.network.play.client;

import java.io.IOException;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayServer;

public class C17PacketCustomPayload implements Packet<INetHandlerPlayServer> {
   private String channel;
   private PacketBuffer data;

   public C17PacketCustomPayload() {
   }

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.writeString(this.channel);
      packetBuffer.writeBytes(this.data);
   }

   public C17PacketCustomPayload(String channel, PacketBuffer packetBuffer) {
      this.channel = channel;
      this.data = packetBuffer;
      if (packetBuffer.writerIndex() > 32767) {
         throw new IllegalArgumentException("Payload may not be larger than 32767 bytes");
      }
   }

   public String getChannelName() {
      return this.channel;
   }

   public PacketBuffer getBufferData() {
      return this.data;
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.channel = packetBuffer.readStringFromBuffer(20);
      int n = packetBuffer.readableBytes();
      if (n >= 0 && n <= 32767) {
         this.data = new PacketBuffer(packetBuffer.readBytes(n));
      } else {
         throw new IOException("Payload may not be larger than 32767 bytes");
      }
   }

   public void processPacket(INetHandlerPlayServer iNetHandlerPlayServer) {
      iNetHandlerPlayServer.processVanilla250Packet(this);
   }
}
