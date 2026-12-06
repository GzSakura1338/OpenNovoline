package net.minecraft.network.play.client;

import java.io.IOException;
import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayServer;
import net.minecraft.util.BlockPos;

public class C08PacketPlayerBlockPlacement implements Packet<INetHandlerPlayServer> {
   private static final BlockPos INVENTORY_CLICKED_POS = new BlockPos(-1, -1, -1);
   private ItemStack stack;
   private float facingY;
   private float facingZ;
   private float facingX;
   private BlockPos position;
   private int placedBlockDirection;

   public C08PacketPlayerBlockPlacement(ItemStack itemStack) {
      this(INVENTORY_CLICKED_POS, 255, itemStack, 0.0F, 0.0F, 0.0F);
   }

   public int getPlacedBlockDirection() {
      return this.placedBlockDirection;
   }

   public float getPlacedBlockOffsetZ() {
      return this.facingZ;
   }

   public float getPlacedBlockOffsetX() {
      return this.facingX;
   }

   public C08PacketPlayerBlockPlacement(BlockPos blockPos, ItemStack itemStack, float facingX, float facingY, float facingZ) {
      this.position = blockPos;
      this.placedBlockDirection = Block.createEnumFacing(blockPos).getIndex();
      this.stack = itemStack != null ? itemStack.copy() : null;
      this.facingX = facingX;
      this.facingY = facingY;
      this.facingZ = facingZ;
   }

   public C08PacketPlayerBlockPlacement(BlockPos position, int placedBlockDirection, ItemStack itemStack, float facingX, float facingY, float facingZ) {
      this.position = position;
      this.placedBlockDirection = placedBlockDirection;
      this.stack = itemStack != null ? itemStack.copy() : null;
      this.facingX = facingX;
      this.facingY = facingY;
      this.facingZ = facingZ;
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.position = packetBuffer.readBlockPos();
      this.placedBlockDirection = packetBuffer.readUnsignedByte();
      this.stack = packetBuffer.readItemStackFromBuffer();
      this.facingX = packetBuffer.readUnsignedByte() / 16.0F;
      this.facingY = packetBuffer.readUnsignedByte() / 16.0F;
      this.facingZ = packetBuffer.readUnsignedByte() / 16.0F;
   }

   public void processPacket(INetHandlerPlayServer iNetHandlerPlayServer) {
      iNetHandlerPlayServer.processPlayerBlockPlacement(this);
   }

   public void setFacingX(float f) {
      this.facingX = f;
   }

   public BlockPos getPosition() {
      return this.position;
   }

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.computePacketBuffer(this.position);
      packetBuffer.writeByte(this.placedBlockDirection);
      packetBuffer.computePacketBuffer(this.stack);
      packetBuffer.writeByte((int)(this.facingX * 16.0F));
      packetBuffer.writeByte((int)(this.facingY * 16.0F));
      packetBuffer.writeByte((int)(this.facingZ * 16.0F));
   }

   public void setPosition(BlockPos blockPos) {
      this.position = blockPos;
   }

   public C08PacketPlayerBlockPlacement() {
   }

   public float getPlacedBlockOffsetY() {
      return this.facingY;
   }

   public ItemStack getStack() {
      return this.stack;
   }

   public void setFacingY(float f) {
      this.facingY = f;
   }

   public void setPlacedBlockDirection(int n) {
      this.placedBlockDirection = n;
   }

   public void setAmountArray(float[] fArray) {
      this.facingX = fArray[0];
      this.facingY = fArray[1];
      this.facingZ = fArray[2];
   }

   public void setStack(ItemStack itemStack) {
      this.stack = itemStack;
   }

   public void setFacingZ(float f) {
      this.facingZ = f;
   }
}
