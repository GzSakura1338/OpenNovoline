package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.util.BlockPos;

public class S25PacketBlockBreakAnim implements Packet<INetHandlerPlayClient> {
   private BlockPos position;
   private int progress;
   private int breakerId;

   public S25PacketBlockBreakAnim() {
   }

   public BlockPos getPosition() {
      return this.position;
   }

   public void processPacket(INetHandlerPlayClient iNetHandlerPlayClient) {
      iNetHandlerPlayClient.handleBlockBreakAnim(this);
   }

   public int getProgress() {
      return this.progress;
   }

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.computePacketBuffer(this.breakerId);
      packetBuffer.computePacketBuffer(this.position);
      packetBuffer.writeByte(this.progress);
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.breakerId = packetBuffer.readVarIntFromBuffer();
      this.position = packetBuffer.readBlockPos();
      this.progress = packetBuffer.readUnsignedByte();
   }

   public S25PacketBlockBreakAnim(int breakerId, BlockPos position, int progress) {
      this.breakerId = breakerId;
      this.position = position;
      this.progress = progress;
   }

   public int getBreakerId() {
      return this.breakerId;
   }
}
