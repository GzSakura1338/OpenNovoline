package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.block.Block;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.util.BlockPos;

public class S24PacketBlockAction implements Packet<INetHandlerPlayClient> {
   private int pitch;
   private Block block;
   private int instrument;
   private BlockPos blockPosition;

   public int getData2() {
      return this.pitch;
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.blockPosition = packetBuffer.readBlockPos();
      this.instrument = packetBuffer.readUnsignedByte();
      this.pitch = packetBuffer.readUnsignedByte();
      this.block = Block.getBlockById(packetBuffer.readVarIntFromBuffer() & 4095);
   }

   public S24PacketBlockAction(BlockPos blockPosition, Block block, int instrument, int pitch) {
      this.blockPosition = blockPosition;
      this.instrument = instrument;
      this.pitch = pitch;
      this.block = block;
   }

   public BlockPos getBlockPosition() {
      return this.blockPosition;
   }

   public int getData1() {
      return this.instrument;
   }

   public Block getBlockType() {
      return this.block;
   }

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.computePacketBuffer(this.blockPosition);
      packetBuffer.writeByte(this.instrument);
      packetBuffer.writeByte(this.pitch);
      packetBuffer.computePacketBuffer(Block.getIdFromBlock(this.block) & 4095);
   }

   public void processPacket(INetHandlerPlayClient iNetHandlerPlayClient) {
      iNetHandlerPlayClient.handleBlockAction(this);
   }

   public S24PacketBlockAction() {
   }
}
