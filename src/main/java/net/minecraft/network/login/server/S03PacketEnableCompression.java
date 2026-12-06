package net.minecraft.network.login.server;

import java.io.IOException;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.login.INetHandlerLoginClient;

public class S03PacketEnableCompression implements Packet<INetHandlerLoginClient> {
   private int compressionTreshold;

   public int getCompressionTreshold() {
      return this.compressionTreshold;
   }

   public S03PacketEnableCompression(int compressionTreshold) {
      this.compressionTreshold = compressionTreshold;
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.compressionTreshold = packetBuffer.readVarIntFromBuffer();
   }

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.computePacketBuffer(this.compressionTreshold);
   }

   public void processPacket(INetHandlerLoginClient iNetHandlerLoginClient) {
      iNetHandlerLoginClient.handleEnableCompression(this);
   }

   public S03PacketEnableCompression() {
   }
}
