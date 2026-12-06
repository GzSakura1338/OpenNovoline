package cc.novoline.misc;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiSlot;
import org.lwjgl.input.Mouse;
import net.minecraft.realms.Tezzelator;

public class GuiSlotSub2 extends GuiSlot {
   private final GuiSlotSub2Holder guiSlotSub2Holder;

   @Override
   public boolean isSelected(int n) {
      return this.guiSlotSub2Holder.checkNumber(n);
   }

   @Override
   public int getScrollBarX() {
      return this.guiSlotSub2Holder.getNumber7();
   }

   @Override
   public void drawSelectionBox(int n, int n2, int n3, int n4) {
      int size = this.getSize();

      for (int i = 0; i < size; i++) {
         int n6 = n2 + i * this.slotHeight + this.headerPadding;
         int n7 = this.slotHeight - 4;
         if (n6 > this.bottom || n6 + n7 < this.top) {
            this.setSelected(i, n, n6);
         }

         if (this.showSelectionBox && this.isSelected(i)) {
            this.handleNumber(this.width, n6, n7, Tezzelator.tezzelator);
         }

         this.drawSlot(i, n, n6, n7, n3, n4);
      }
   }

   public void handleNumber(int n, int n2, int n3, Tezzelator tezzelator) {
      this.guiSlotSub2Holder.handleNumber(n, n2, n3, tezzelator);
   }

   @Override
   public int getSize() {
      return this.guiSlotSub2Holder.getNumber();
   }

   @Override
   public void drawSlot(int n, int n2, int n3, int n4, int n5, int n6) {
      this.guiSlotSub2Holder.handleNumber(n, n2, n3, n4, n5, n6);
   }

   public GuiSlotSub2(GuiSlotSub2Holder guiSlotSub2Holder, int n, int height, int top, int bottom, int slotHeight) {
      super(Minecraft.getMinecraft(), n, height, top, bottom, slotHeight);
      this.guiSlotSub2Holder = guiSlotSub2Holder;
   }

   public int getNumber3() {
      return super.width;
   }

   public int getNumber2() {
      return super.mouseY;
   }

   public int getNumber() {
      return super.mouseX;
   }

   @Override
   public void drawBackground() {
      this.guiSlotSub2Holder.run2();
   }

   @Override
   public void handleMouseInput() {
      super.handleMouseInput();
      if (this.scrollMultiplier > 0.0F && Mouse.getEventButtonState()) {
         this.guiSlotSub2Holder.handleNumber(this.top, this.bottom, this.headerPadding, this.amountScrolled, this.slotHeight);
      }
   }

   @Override
   public void elementClicked(int n, boolean flag, int n2, int n3) {
      this.guiSlotSub2Holder.handleNumber(n, flag, n2, n3);
   }

   @Override
   public int getContentHeight() {
      return this.guiSlotSub2Holder.getNumber6();
   }
}
