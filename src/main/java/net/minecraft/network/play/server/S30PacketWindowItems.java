package net.minecraft.network.play.server;

import java.io.IOException;
import java.util.List;
import net.minecraft.item.ItemStack;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;

public class S30PacketWindowItems implements Packet<INetHandlerPlayClient> {
   private int windowId;
   private ItemStack[] itemStacks;

   public ItemStack[] getItemStacks() {
      return this.itemStacks;
   }

   public void processPacket(INetHandlerPlayClient iNetHandlerPlayClient) {
      iNetHandlerPlayClient.handleWindowItems(this);
   }

   public S30PacketWindowItems() {
   }

   public int getWindowId() {
      return this.windowId;
   }

   public void setWindowId(int n) {
      this.windowId = n;
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.windowId = packetBuffer.readUnsignedByte();
      short s = packetBuffer.readShort();
      this.itemStacks = new ItemStack[s];

      for (int i = 0; i < s; i++) {
         this.itemStacks[i] = packetBuffer.readItemStackFromBuffer();
      }
   }

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.writeByte(this.windowId);
      packetBuffer.writeShort(this.itemStacks.length);

      for (ItemStack itemStack : this.itemStacks) {
         packetBuffer.computePacketBuffer(itemStack);
      }
   }

   public S30PacketWindowItems(int windowId, List<ItemStack> list) {
      this.windowId = windowId;
      this.itemStacks = new ItemStack[list.size()];

      for (int i = 0; i < this.itemStacks.length; i++) {
         ItemStack itemStack = (ItemStack)list.get(i);
         this.itemStacks[i] = itemStack == null ? null : itemStack.copy();
      }
   }

   public void setItemStacks(ItemStack[] itemStackArray) {
      this.itemStacks = itemStackArray;
   }
}
