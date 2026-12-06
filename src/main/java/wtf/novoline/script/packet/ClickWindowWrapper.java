package wtf.novoline.script.packet;

import net.minecraft.item.ItemStack;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C0EPacketClickWindow;
import wtf.novoline.event.ScriptApi;

public class ClickWindowWrapper implements ScriptPacket {
   private C0EPacketClickWindow c0EPacketClickWindow;

   @ScriptApi
   public void setWindowId(int n) {
      this.c0EPacketClickWindow.setWindowId(n);
   }

   @ScriptApi
   public void setClickedItem(ItemStack itemStack) {
      this.c0EPacketClickWindow.setClickedItem(itemStack);
   }

   @ScriptApi
   public ItemStack getClickedItem() {
      return this.c0EPacketClickWindow.getClickedItem();
   }

   @ScriptApi
   public int getSlotId() {
      return this.c0EPacketClickWindow.getSlotId();
   }

   @ScriptApi
   public void setMode(int n) {
      this.c0EPacketClickWindow.setMode(n);
   }

   @ScriptApi
   public void setSlotId(int n) {
      this.c0EPacketClickWindow.setSlotId(n);
   }

   @ScriptApi
   public void setActionNumber(short s) {
      this.c0EPacketClickWindow.setActionNumber(s);
   }

   @ScriptApi
   public int getMode() {
      return this.c0EPacketClickWindow.getMode();
   }

   @ScriptApi
   public void setUsedButton(int n) {
      this.c0EPacketClickWindow.setUsedButton(n);
   }

   @ScriptApi
   public short getActionNumber() {
      return this.c0EPacketClickWindow.getActionNumber();
   }

   @ScriptApi
   public int getUsedButton() {
      return this.c0EPacketClickWindow.getUsedButton();
   }

   @ScriptApi
   @Override
   public Packet getPacket() {
      return this.c0EPacketClickWindow;
   }

   @ScriptApi
   @Override
   public String getName() {
      return "0x0E";
   }

   @ScriptApi
   public int getWindowId() {
      return this.c0EPacketClickWindow.getWindowId();
   }

   public ClickWindowWrapper(C0EPacketClickWindow c0EPacketClickWindow) {
      this.c0EPacketClickWindow = c0EPacketClickWindow;
   }
}
