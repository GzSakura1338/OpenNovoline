package net.minecraft.util;

import java.lang.reflect.Array;
import java.util.Collections;
import java.util.Iterator;
import cc.novoline.synthetic.CartesianAccess;

public class CartesianProduct<T> implements Iterable<T[]> {
   private final Class<T> classValue;
   private final Iterable<? extends T>[] iterableArray;

   public CartesianProduct(Class classValue, Iterable[] iterableArray, CartesianAccess cartesianAccess) {
      this(classValue, iterableArray);
   }

   public Iterator<T[]> iterator() {
      return (Iterator<T[]>)(Iterator)(this.iterableArray.length <= 0
         ? Collections.singletonList((Object[])Array.newInstance(this.classValue, 0)).iterator()
         : new CartesianProductIterator(this.classValue, this.iterableArray, null));
   }

   private CartesianProduct(Class<T> classValue, Iterable<? extends T>[] iterableArray) {
      this.classValue = classValue;
      this.iterableArray = iterableArray;
   }
}
