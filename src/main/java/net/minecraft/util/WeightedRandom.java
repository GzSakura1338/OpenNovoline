package net.minecraft.util;

import java.util.Collection;
import java.util.Random;

public class WeightedRandom {
   public static <T extends WeightedRandom.Item> T getRandomItem(Random random, Collection<T> collection, int n) {
      if (n <= 0) {
         throw new IllegalArgumentException();
      } else {
         int n2 = random.nextInt(n);
         return getRandomItem(collection, n2);
      }
   }

   public static <T extends WeightedRandom.Item> T getRandomItem(Random random, Collection<T> collection) {
      return getRandomItem(random, collection, getTotalWeight(collection));
   }

   public static int getTotalWeight(Collection<? extends WeightedRandom.Item> collection) {
      int n = 0;

      for (WeightedRandom.Item item : collection) {
         n += item.itemWeight;
      }

      return n;
   }

   public static <T extends WeightedRandom.Item> T getRandomItem(Collection<T> collection, int n) {
      for (WeightedRandom.Item item : collection) {
         n -= item.itemWeight;
         if (n < 0) {
            return (T)item;
         }
      }

      return null;
   }

   public static class Item {
      public int itemWeight;

      public Item(int itemWeight) {
         this.itemWeight = itemWeight;
      }
   }
}
