package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.util.BlockPos;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.chunk.Chunk;

public class S22PacketMultiBlockChange implements Packet<INetHandlerPlayClient> {
   private ChunkCoordIntPair chunkPosition;
   private S22PacketMultiBlockChange.BlockUpdateData[] changedBlocks;

   public static ChunkCoordIntPair chunkPositionOf(S22PacketMultiBlockChange s22PacketMultiBlockChange) {
      return s22PacketMultiBlockChange.chunkPosition;
   }

   public S22PacketMultiBlockChange() {
   }

   public void processPacket(INetHandlerPlayClient iNetHandlerPlayClient) {
      iNetHandlerPlayClient.handleMultiBlockChange(this);
   }

   public S22PacketMultiBlockChange.BlockUpdateData[] getChangedBlocks() {
      return this.changedBlocks;
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.chunkPosition = new ChunkCoordIntPair(packetBuffer.readInt(), packetBuffer.readInt());
      this.changedBlocks = new S22PacketMultiBlockChange.BlockUpdateData[packetBuffer.readVarIntFromBuffer()];

      for (int i = 0; i < this.changedBlocks.length; i++) {
         this.changedBlocks[i] = new S22PacketMultiBlockChange.BlockUpdateData(
            packetBuffer.readShort(), (IBlockState)Block.BLOCK_STATE_IDS.getByValue(packetBuffer.readVarIntFromBuffer())
         );
      }
   }

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.writeInt(this.chunkPosition.chunkXPos);
      packetBuffer.writeInt(this.chunkPosition.chunkZPos);
      packetBuffer.computePacketBuffer(this.changedBlocks.length);

      for (S22PacketMultiBlockChange.BlockUpdateData blockUpdateData : this.changedBlocks) {
         packetBuffer.writeShort(blockUpdateData.getCompressedPos());
         packetBuffer.computePacketBuffer(Block.BLOCK_STATE_IDS.get(blockUpdateData.getBlockState()));
      }
   }

   public S22PacketMultiBlockChange(int n, short[] sArray, Chunk chunk) {
      this.chunkPosition = new ChunkCoordIntPair(chunk.xPosition, chunk.zPosition);
      this.changedBlocks = new S22PacketMultiBlockChange.BlockUpdateData[n];

      for (int i = 0; i < this.changedBlocks.length; i++) {
         this.changedBlocks[i] = new S22PacketMultiBlockChange.BlockUpdateData(sArray[i], chunk);
      }
   }

   public class BlockUpdateData {
      private final IBlockState blockState;
      private final short chunkPosCrammed;

      public BlockPos getPos() {
         return new BlockPos(
            S22PacketMultiBlockChange.chunkPositionOf(S22PacketMultiBlockChange.this)
               .getBlock(this.chunkPosCrammed >> 12 & 15, this.chunkPosCrammed & 255, this.chunkPosCrammed >> 8 & 15)
         );
      }

      public short getCompressedPos() {
         return this.chunkPosCrammed;
      }

      public BlockUpdateData(short chunkPosCrammed, Chunk chunk) {
         this.chunkPosCrammed = chunkPosCrammed;
         this.blockState = chunk.getBlockState(this.getPos());
      }

      public BlockUpdateData(short chunkPosCrammed, IBlockState blockState) {
         this.chunkPosCrammed = chunkPosCrammed;
         this.blockState = blockState;
      }

      public IBlockState getBlockState() {
         return this.blockState;
      }
   }
}
