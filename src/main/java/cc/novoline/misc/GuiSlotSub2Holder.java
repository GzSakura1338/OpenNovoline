package cc.novoline.misc;

import net.minecraft.realms.Tezzelator;

public class GuiSlotSub2Holder {
   private final GuiSlotSub2 guiSlotSub2;

   public void drawScreen(int n, int n2, float f) {
      this.guiSlotSub2.drawScreen(n, n2, f);
   }

   public void setSlotXBoundsFromLeft(int n) {
      this.guiSlotSub2.setSlotXBoundsFromLeft(n);
   }

   public void handleNumber(int n, int n2, int n3, int n4, Tezzelator tezzelator, int n5, int n6) {
   }

   public boolean checkNumber(int n) {
      return false;
   }

   public int getAmountScrolled() {
      return this.guiSlotSub2.getAmountScrolled();
   }

   public int getNumber() {
      return 0;
   }

   public void handleNumber(int n, int n2, int n3, float f, int n4) {
   }

   public GuiSlotSub2Holder(int n, int n2, int n3, int n4, int n5) {
      this.guiSlotSub2 = new GuiSlotSub2(this, n, n2, n3, n4, n5);
   }

   public void handleNumber(int n, int n2, int n3, int n4, int n5, int n6) {
      this.handleNumber(n, n2, n3, n4, Tezzelator.tezzelator, n5, n6);
   }

   public int getNumber7() {
      return this.guiSlotSub2.getNumber3() / 2 + 124;
   }

   public void run() {
      this.guiSlotSub2.handleMouseInput();
   }

   public int getNumber6() {
      return 0;
   }

   public void handleNumber(int n, int n2, int n3, Tezzelator tezzelator) {
   }

   public void handleNumber(int n, int n2, int n3, int n4, int n5) {
   }

   public int getNumber4() {
      return this.guiSlotSub2.getNumber3();
   }

   public void scrollBy(int n) {
      this.guiSlotSub2.scrollBy(n);
   }

   public int getNumber2() {
      return this.guiSlotSub2.getNumber2();
   }

   public void handleNumber(int n, boolean flag, int n2, int n3) {
   }

   public void handleNumber(int n, int n2, int n3, int n4) {
   }

   public void run2() {
   }

   public int getNumber5() {
      return this.guiSlotSub2.getNumber();
   }
}
