package net.minecraft.world.gen.layer;

import com.google.common.collect.Lists;
import java.util.List;

public class IntCache {
   private static int intCacheSize = 256;
   private static List<int[]> freeSmallArrays = Lists.<int[]>newArrayList();
   private static List<int[]> inUseSmallArrays = Lists.<int[]>newArrayList();
   private static List<int[]> freeLargeArrays = Lists.<int[]>newArrayList();
   private static List<int[]> inUseLargeArrays = Lists.<int[]>newArrayList();

   public static synchronized String getCacheSizes() {
      return "cache: "
         + freeLargeArrays.size()
         + ", tcache: "
         + freeSmallArrays.size()
         + ", allocated: "
         + inUseLargeArrays.size()
         + ", tallocated: "
         + inUseSmallArrays.size();
   }

   public static synchronized void resetIntCache() {
      if (!freeLargeArrays.isEmpty()) {
         freeLargeArrays.remove(freeLargeArrays.size() - 1);
      }

      if (!freeSmallArrays.isEmpty()) {
         freeSmallArrays.remove(freeSmallArrays.size() - 1);
      }

      freeLargeArrays.addAll(inUseLargeArrays);
      freeSmallArrays.addAll(inUseSmallArrays);
      inUseLargeArrays.clear();
      inUseSmallArrays.clear();
   }

   public static synchronized int[] getIntCache(int n) {
      if (n <= 256) {
         if (freeSmallArrays.isEmpty()) {
            int[] nArray = new int[256];
            inUseSmallArrays.add(nArray);
            return nArray;
         } else {
            int[] nArray2 = (int[])freeSmallArrays.remove(freeSmallArrays.size() - 1);
            inUseSmallArrays.add(nArray2);
            return nArray2;
         }
      } else if (n > intCacheSize) {
         intCacheSize = n;
         freeLargeArrays.clear();
         inUseLargeArrays.clear();
         int[] nArray3 = new int[intCacheSize];
         inUseLargeArrays.add(nArray3);
         return nArray3;
      } else if (freeLargeArrays.isEmpty()) {
         int[] nArray4 = new int[intCacheSize];
         inUseLargeArrays.add(nArray4);
         return nArray4;
      } else {
         int[] nArray5 = (int[])freeLargeArrays.remove(freeLargeArrays.size() - 1);
         inUseLargeArrays.add(nArray5);
         return nArray5;
      }
   }
}
