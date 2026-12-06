package cc.novoline.misc;

public class Helper87 {
   private int intValue;
   private int intValue2;
   private int intValue3;
   private int intValue4;
   private byte[] byteValueArray;
   private int intValue5 = 18;
   private int intValue6;
   private int intValue7;
   private byte[][][] byteValueArray2;

   public byte calculateNumber(int n, int n2, int n3) {
      try {
         this.byteValueArray = this.byteValueArray2[n - this.intValue4][n2 - this.intValue7];
         this.intValue6 = n3 - this.intValue;
         return this.byteValueArray[this.intValue6];
      } catch (ArrayIndexOutOfBoundsException arrayIndexOutOfBoundsException) {
         arrayIndexOutOfBoundsException.printStackTrace();
         return -1;
      }
   }

   public void run() {
      for (int i = 0; i < this.intValue5; i++) {
         byte[][] bArrayArray = this.byteValueArray2[i];

         for (int j = 0; j < this.intValue3; j++) {
            byte[] bArray = bArrayArray[j];

            for (int k = 0; k < this.intValue2; k++) {
               bArray[k] = -1;
            }
         }
      }
   }

   public void handleNumber(int n, int n2, int n3) {
      this.intValue4 = n;
      this.intValue7 = n2;
      this.intValue = n3;
      this.run();
   }

   public void setNumber(byte b) {
      try {
         this.byteValueArray[this.intValue6] = b;
      } catch (Exception exception) {
         exception.printStackTrace();
      }
   }

   public Helper87(int n, int n2, int n3) {
      this.intValue3 = 128;
      this.intValue2 = 18;
      this.intValue4 = 0;
      this.intValue7 = 0;
      this.intValue = 0;
      this.byteValueArray2 = (byte[][][])null;
      this.byteValueArray = null;
      this.intValue6 = 0;
      this.intValue5 = n;
      this.intValue3 = n2;
      this.intValue2 = n3;
      this.byteValueArray2 = new byte[n][n2][n3];
      this.run();
   }
}
