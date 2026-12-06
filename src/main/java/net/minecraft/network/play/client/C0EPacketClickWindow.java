package net.minecraft.network.play.client;

import java.io.IOException;
import net.minecraft.item.ItemStack;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayServer;

public class C0EPacketClickWindow implements Packet<INetHandlerPlayServer> {
   private int windowId;
   private short actionNumber;
   private int mode;
   private ItemStack clickedItem;
   private int usedButton;
   private boolean flag;
   private int slotId;

   public boolean isEnabled3() {
      return this.windowId == 0 && (this.isEnabled4() || this.isEnabled2() || this.isEnabled5() || this.isEnabled6());
   }

   public void setMode(int n) {
      this.mode = n;
   }

   public int getMode() {
      return this.mode;
   }

   public boolean isEnabled5() {
      return this.mode == 2;
   }

   public int getUsedButton() {
      return this.usedButton;
   }

   public void setWindowId(int n) {
      this.windowId = n;
   }

   public void setClickedItem(ItemStack itemStack) {
      this.clickedItem = itemStack;
   }

   public boolean isEnabled() {
      return this.flag;
   }

   public void setUsedButton(int n) {
      this.usedButton = n;
   }

   public short getActionNumber() {
      return this.actionNumber;
   }

   public boolean isEnabled6() {
      return this.usedButton == 0 && this.mode == 1;
   }

   public C0EPacketClickWindow() {
   }

   public ItemStack getClickedItem() {
      return this.clickedItem;
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.windowId = packetBuffer.readByte();
      this.slotId = packetBuffer.readShort();
      this.usedButton = packetBuffer.readByte();
      this.actionNumber = packetBuffer.readShort();
      this.mode = packetBuffer.readByte();
      this.clickedItem = packetBuffer.readItemStackFromBuffer();
   }

   public int getWindowId() {
      return this.windowId;
   }

   public C0EPacketClickWindow(int windowId, int slotId, int usedButton, int mode, ItemStack itemStack, short actionNumber) {
      this.windowId = windowId;
      this.slotId = slotId;
      this.usedButton = usedButton;
      this.clickedItem = itemStack != null ? itemStack.copy() : null;
      this.actionNumber = actionNumber;
      this.mode = mode;
      this.flag = false;
   }

   public boolean isEnabled4() {
      return (this.usedButton == 1 || this.usedButton == 0) && this.mode == 4;
   }

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.writeByte(this.windowId);
      packetBuffer.writeShort(this.slotId);
      packetBuffer.writeByte(this.usedButton);
      packetBuffer.writeShort(this.actionNumber);
      packetBuffer.writeByte(this.mode);
      packetBuffer.computePacketBuffer(this.clickedItem);
   }

   public int getSlotId() {
      return this.slotId;
   }

   public void processPacket(INetHandlerPlayServer iNetHandlerPlayServer) {
      iNetHandlerPlayServer.processClickWindow(this);
   }

   public void setSlotId(int n) {
      this.slotId = n;
   }

   public boolean isEnabled2() {
      return this.usedButton == 2 && this.mode == 3;
   }

   public void setActionNumber(short s) {
      this.actionNumber = s;
   }
}
