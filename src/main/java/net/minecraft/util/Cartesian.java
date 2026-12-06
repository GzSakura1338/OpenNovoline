package net.minecraft.util;

import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.List;

public class Cartesian {
   public static <T> Iterable<T[]> cartesianProduct(Class<T> clazz, Iterable<? extends Iterable<? extends T>> iterable) {
      return new CartesianProduct(clazz, toArray(Iterable.class, iterable), null);
   }

   public static <T> Iterable<List<T>> cartesianProduct(Iterable<? extends Iterable<? extends T>> iterable) {
      return arraysAsLists(cartesianProduct(Object.class, iterable));
   }

   private static <T> Iterable<List<T>> arraysAsLists(Iterable<Object[]> iterable) {
      return Iterables.transform(iterable, new CartesianGetList<>(null));
   }

   private static <T> T[] toArray(Class<? super T> clazz, Iterable<? extends T> iterable) {
      ArrayList arrayList = Lists.newArrayList();

      for (Object object : iterable) {
         arrayList.add(object);
      }

      return (T[])arrayList.toArray((Object[])Array.newInstance(clazz, arrayList.size()));
   }
}
