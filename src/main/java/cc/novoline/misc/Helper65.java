package cc.novoline.misc;

public class Helper65 {
   private int intValue;
   private int intValue2;
   private int[] intValueArray = null;

   public void run() {
      this.intValue = 0;
      this.intValue2 = 0;
   }

   public void setNumber2(int n) {
      this.intValue = n;
   }

   public int getNumber() {
      return this.intValue2;
   }

   public void setNumber(int n) {
      this.intValueArray[this.intValue] = n;
      this.intValue++;
      if (this.intValue2 < this.intValue) {
         this.intValue2 = this.intValue;
      }
   }

   public int calculateNumber(int n) {
      return this.intValueArray[n];
   }

   public Helper65(int n) {
      this.intValue = 0;
      this.intValue2 = 0;
      this.intValueArray = new int[n];
   }

   public void setNumberArray(int[] nArray) {
      int n = nArray.length;

      for (int i = 0; i < n; i++) {
         this.intValueArray[this.intValue] = nArray[i];
         this.intValue++;
      }

      if (this.intValue2 < this.intValue) {
         this.intValue2 = this.intValue;
      }
   }

   public int getNumber2() {
      return this.intValue;
   }

   public int[] getNumberArray() {
      return this.intValueArray;
   }

   public void handleNumber(int n, int n2) {
      this.intValueArray[n] = n2;
      if (this.intValue2 < n) {
         this.intValue2 = n;
      }
   }
}
