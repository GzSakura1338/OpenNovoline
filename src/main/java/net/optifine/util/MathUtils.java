package net.optifine.util;

public class MathUtils {
   public static int getSum(int[] nArray) {
      if (nArray.length <= 0) {
         return 0;
      } else {
         int n = 0;

         for (int i = 0; i < nArray.length; i++) {
            int n2 = nArray[i];
            n += n2;
         }

         return n / nArray.length;
      }
   }
}
