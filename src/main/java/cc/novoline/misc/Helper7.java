package cc.novoline.misc;

import net.minecraft.realms.Tezzelator;

public class Helper7 {
   private final GuiSlotSub guiSlotSub;

   public int getAmountScrolled() {
      return this.guiSlotSub.getAmountScrolled();
   }

   public void handleNumber(int n, int n2, int n3, int n4, Tezzelator tezzelator, int n5, int n6) {
   }

   public int getNumber() {
      return this.guiSlotSub.getNumber2();
   }

   public int getNumber6() {
      return this.guiSlotSub.getNumber();
   }

   public boolean checkNumber(int n) {
      return false;
   }

   public void handleNumber(int n, int n2, int n3, int n4, int n5, int n6) {
      this.handleNumber(n, n2, n3, n4, Tezzelator.tezzelator, n5, n6);
   }

   public void scrollBy(int n) {
      this.guiSlotSub.scrollBy(n);
   }

   public int getNumber2() {
      return 0;
   }

   public int getNumber3() {
      return this.guiSlotSub.getNumber3();
   }

   public Helper7(int n, int n2, int n3, int n4, int n5) {
      this.guiSlotSub = new GuiSlotSub(this, n, n2, n3, n4, n5);
   }

   public void run() {
      this.guiSlotSub.handleMouseInput();
   }

   public void run2() {
   }

   public void handleNumber(int n, int n2, int n3, int n4) {
   }

   public void drawScreen(int n, int n2, float f) {
      this.guiSlotSub.drawScreen(n, n2, f);
   }

   public int getNumber4() {
      return this.guiSlotSub.getNumber2() / 2 + 124;
   }

   public int getNumber7() {
      return 0;
   }

   public void handleNumber(int n, boolean flag, int n2, int n3) {
   }
}
