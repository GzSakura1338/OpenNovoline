package cc.novoline.misc;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiSlot;

public class GuiSlotSub extends GuiSlot {
   private final Helper7 helper7;

   @Override
   public void elementClicked(int n, boolean flag, int n2, int n3) {
      this.helper7.handleNumber(n, flag, n2, n3);
   }

   public int getNumber2() {
      return super.width;
   }

   @Override
   public int getContentHeight() {
      return this.helper7.getNumber7();
   }

   public int getNumber3() {
      return super.mouseX;
   }

   public int getNumber() {
      return super.mouseY;
   }

   @Override
   public boolean isSelected(int n) {
      return this.helper7.checkNumber(n);
   }

   @Override
   public void drawBackground() {
      this.helper7.run2();
   }

   @Override
   public void drawSlot(int n, int n2, int n3, int n4, int n5, int n6) {
      this.helper7.handleNumber(n, n2, n3, n4, n5, n6);
   }

   public GuiSlotSub(Helper7 helper72, int n, int height, int top, int bottom, int slotHeight) {
      super(Minecraft.getMinecraft(), n, height, top, bottom, slotHeight);
      this.helper7 = helper72;
   }

   @Override
   public int getScrollBarX() {
      return this.helper7.getNumber4();
   }

   @Override
   public int getSize() {
      return this.helper7.getNumber2();
   }

   @Override
   public void handleMouseInput() {
      super.handleMouseInput();
   }
}
