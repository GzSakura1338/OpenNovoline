package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.util.BlockPos;

public class S35PacketUpdateTileEntity implements Packet<INetHandlerPlayClient> {
   private BlockPos blockPos;
   private NBTTagCompound nbt;
   private int metadata;

   public int getTileEntityType() {
      return this.metadata;
   }

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.computePacketBuffer(this.blockPos);
      packetBuffer.writeByte((byte)this.metadata);
      packetBuffer.computePacketBuffer(this.nbt);
   }

   public void processPacket(INetHandlerPlayClient iNetHandlerPlayClient) {
      iNetHandlerPlayClient.handleUpdateTileEntity(this);
   }

   public BlockPos getPos() {
      return this.blockPos;
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.blockPos = packetBuffer.readBlockPos();
      this.metadata = packetBuffer.readUnsignedByte();
      this.nbt = packetBuffer.readNBTTagCompoundFromBuffer();
   }

   public S35PacketUpdateTileEntity() {
   }

   public S35PacketUpdateTileEntity(BlockPos blockPos, int metadata, NBTTagCompound nbt) {
      this.blockPos = blockPos;
      this.metadata = metadata;
      this.nbt = nbt;
   }

   public NBTTagCompound getNbtCompound() {
      return this.nbt;
   }
}
