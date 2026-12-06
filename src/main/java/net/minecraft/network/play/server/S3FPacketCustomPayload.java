package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;

public class S3FPacketCustomPayload implements Packet<INetHandlerPlayClient> {
   private String channel;
   private PacketBuffer data;

   public void processPacket(INetHandlerPlayClient iNetHandlerPlayClient) {
      iNetHandlerPlayClient.handleCustomPayload(this);
   }

   public PacketBuffer getBufferData() {
      return this.data;
   }

   public String getChannelName() {
      return this.channel;
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.channel = packetBuffer.readStringFromBuffer(20);
      int n = packetBuffer.readableBytes();
      if (n >= 0 && n <= 1048576) {
         this.data = new PacketBuffer(packetBuffer.readBytes(n));
      } else {
         throw new IOException("Payload may not be larger than 1048576 bytes");
      }
   }

   public S3FPacketCustomPayload(String channel, PacketBuffer packetBuffer) {
      this.channel = channel;
      this.data = packetBuffer;
      if (packetBuffer.writerIndex() > 1048576) {
         throw new IllegalArgumentException("Payload may not be larger than 1048576 bytes");
      }
   }

   public S3FPacketCustomPayload() {
   }

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.writeString(this.channel);
      packetBuffer.writeBytes(this.data);
   }
}
