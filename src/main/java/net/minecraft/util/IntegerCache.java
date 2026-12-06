package net.minecraft.util;

public class IntegerCache {
   private static final Integer[] CACHE = createIntegerArray(4096);

   public static Integer getInteger(int n) {
      return n >= 0 && n < 4096 ? CACHE[n] : new Integer(n);
   }

   private static Integer[] createIntegerArray(int n) {
      Integer[] integerArray = new Integer[n];

      for (int i = 0; i < n; i++) {
         integerArray[i] = new Integer(i);
      }

      return integerArray;
   }
}
