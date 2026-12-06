package cc.novoline.misc;

public class Helper11 {
   private int intValue;
   private int[][][] intValueArray;
   private int[] intValueArray2;
   private int intValue2 = 18;
   private int intValue3 = 128;
   private int intValue4;
   private int intValue5;
   private int intValue6;
   private int intValue7 = 18;

   public void setNumber(int n) {
      try {
         this.intValueArray2[this.intValue5] = n;
      } catch (Exception exception) {
         exception.printStackTrace();
      }
   }

   public Helper11(int n, int n2, int n3) {
      this.intValue = 0;
      this.intValue6 = 0;
      this.intValue4 = 0;
      this.intValueArray = (int[][][])null;
      this.intValueArray2 = null;
      this.intValue5 = 0;
      this.intValue2 = n;
      this.intValue3 = n2;
      this.intValue7 = n3;
      this.intValueArray = new int[n][n2][n3];
      this.run();
   }

   public void run() {
      for (int i = 0; i < this.intValue2; i++) {
         int[][] nArrayArray = this.intValueArray[i];

         for (int j = 0; j < this.intValue3; j++) {
            int[] nArray = nArrayArray[j];

            for (int k = 0; k < this.intValue7; k++) {
               nArray[k] = -1;
            }
         }
      }
   }

   public void handleNumber(int n, int n2, int n3) {
      this.intValue = n;
      this.intValue6 = n2;
      this.intValue4 = n3;
      this.run();
   }

   public int calculateNumber(int n, int n2, int n3) {
      try {
         this.intValueArray2 = this.intValueArray[n - this.intValue][n2 - this.intValue6];
         this.intValue5 = n3 - this.intValue4;
         return this.intValueArray2[this.intValue5];
      } catch (ArrayIndexOutOfBoundsException arrayIndexOutOfBoundsException) {
         arrayIndexOutOfBoundsException.printStackTrace();
         return -1;
      }
   }
}
