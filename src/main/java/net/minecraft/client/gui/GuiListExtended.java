package net.minecraft.client.gui;

import net.minecraft.client.Minecraft;

public abstract class GuiListExtended extends GuiSlot {
   @Override
   public void setSelected(int n, int n2, int n3) {
      this.getListEntry(n).setSelected(n, n2, n3);
   }

   @Override
   public void drawBackground() {
   }

   @Override
   public boolean isSelected(int n) {
      return false;
   }

   public boolean mouseClicked(int n, int n2, int n3) {
      if (this.isMouseYWithinSlotBounds(n2)) {
         int n4 = this.getSlotIndexFromScreenCoords(n, n2);
         if (n4 >= 0) {
            int n5 = this.left + this.width / 2 - this.getListWidth() / 2 + 2;
            int n6 = this.top + 4 - this.getAmountScrolled() + n4 * this.slotHeight + this.headerPadding;
            int n7 = n - n5;
            int n8 = n2 - n6;
            if (this.getListEntry(n4).mousePressed(n4, n, n2, n3, n7, n8)) {
               this.setEnabled(false);
               return true;
            }
         }
      }

      return false;
   }

   @Override
   public void elementClicked(int n, boolean flag, int n2, int n3) {
   }

   public boolean mouseReleased(int n, int n2, int n3) {
      for (int i = 0; i < this.getSize(); i++) {
         int n4 = this.left + this.width / 2 - this.getListWidth() / 2 + 2;
         int n5 = this.top + 4 - this.getAmountScrolled() + i * this.slotHeight + this.headerPadding;
         int n6 = n - n4;
         int n7 = n2 - n5;
         this.getListEntry(i).mouseReleased(i, n, n2, n3, n6, n7);
      }

      this.setEnabled(true);
      return false;
   }

   @Override
   public void drawSlot(int n, int n2, int n3, int n4, int n5, int n6) {
      this.getListEntry(n).drawEntry(n, n2, n3, this.getListWidth(), n4, n5, n6, this.getSlotIndexFromScreenCoords(n5, n6) == n);
   }

   public abstract GuiListExtended.IGuiListEntry getListEntry(int n);

   public GuiListExtended(Minecraft mc2, int n, int height, int top, int bottom, int slotHeight) {
      super(mc2, n, height, top, bottom, slotHeight);
   }

   public interface IGuiListEntry {
      void drawEntry(int n, int n2, int n3, int n4, int n5, int n6, int n7, boolean flag);

      void setSelected(int n, int n2, int n3);

      boolean mousePressed(int n, int n2, int n3, int n4, int n5, int n6);

      void mouseReleased(int n, int n2, int n3, int n4, int n5, int n6);
   }
}
