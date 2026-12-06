package cc.novoline.misc;

import net.minecraft.realms.Tezzelator;

public class GuiSlotSub3Holder {
   private final GuiSlotSub3 guiSlotSub3;

   public void run() {
   }

   public void run2() {
      this.guiSlotSub3.handleMouseInput();
   }

   public void handleNumber(int n, int n2, int n3, int n4) {
   }

   public int getNumber3() {
      return this.guiSlotSub3.getNumber();
   }

   public int getNumber5() {
      return this.guiSlotSub3.getNumber2();
   }

   public int getNumber() {
      return 0;
   }

   public void handleNumber(int n, int n2, int n3, int n4, Tezzelator tezzelator, int n5, int n6) {
   }

   public boolean checkNumber(int n) {
      return false;
   }

   public void handleNumber(int n, boolean flag, int n2, int n3) {
   }

   public void drawScreen(int n, int n2, float f) {
      this.guiSlotSub3.drawScreen(n, n2, f);
   }

   public void scrollBy(int n) {
      this.guiSlotSub3.scrollBy(n);
   }

   public int getAmountScrolled() {
      return this.guiSlotSub3.getAmountScrolled();
   }

   public GuiSlotSub3Holder(int n, int n2, int n3, int n4, int n5) {
      this.guiSlotSub3 = new GuiSlotSub3(this, n, n2, n3, n4, n5);
   }

   public int getNumber6() {
      return this.guiSlotSub3.getNumber3() / 2 + 124;
   }

   public int getNumber7() {
      return this.guiSlotSub3.getNumber3();
   }

   public int getNumber4() {
      return 0;
   }

   public void handleNumber(int n, int n2, int n3, int n4, int n5, int n6) {
      this.handleNumber(n, n2, n3, n4, Tezzelator.tezzelator, n5, n6);
   }
}
