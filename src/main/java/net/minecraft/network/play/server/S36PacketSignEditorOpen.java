package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.util.BlockPos;

public class S36PacketSignEditorOpen implements Packet<INetHandlerPlayClient> {
   private BlockPos signPosition;

   public S36PacketSignEditorOpen(BlockPos signPosition) {
      this.signPosition = signPosition;
   }

   public BlockPos getSignPosition() {
      return this.signPosition;
   }

   public S36PacketSignEditorOpen() {
   }

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.computePacketBuffer(this.signPosition);
   }

   public void processPacket(INetHandlerPlayClient iNetHandlerPlayClient) {
      iNetHandlerPlayClient.handleSignEditorOpen(this);
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.signPosition = packetBuffer.readBlockPos();
   }
}
