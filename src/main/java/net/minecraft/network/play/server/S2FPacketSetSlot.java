package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.item.ItemStack;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;

public class S2FPacketSetSlot implements Packet<INetHandlerPlayClient> {
   private int windowId;
   private int slot;
   private ItemStack item;

   public void processPacket(INetHandlerPlayClient iNetHandlerPlayClient) {
      iNetHandlerPlayClient.handleSetSlot(this);
   }

   public int getSlot() {
      return this.slot;
   }

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.writeByte(this.windowId);
      packetBuffer.writeShort(this.slot);
      packetBuffer.computePacketBuffer(this.item);
   }

   public S2FPacketSetSlot() {
   }

   public int getWindowId() {
      return this.windowId;
   }

   public S2FPacketSetSlot(int windowId, int slot, ItemStack itemStack) {
      this.windowId = windowId;
      this.slot = slot;
      this.item = itemStack == null ? null : itemStack.copy();
   }

   public ItemStack getItemStack() {
      return this.item;
   }

   public void setSlot(int n) {
      this.slot = n;
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.windowId = packetBuffer.readByte();
      this.slot = packetBuffer.readShort();
      this.item = packetBuffer.readItemStackFromBuffer();
   }
}
