package net.minecraft.util;

import com.google.common.collect.UnmodifiableIterator;
import java.lang.reflect.Array;
import java.util.Arrays;
import java.util.Iterator;
import java.util.NoSuchElementException;
import cc.novoline.synthetic.CartesianAccess;

public class CartesianProductIterator<T> extends UnmodifiableIterator<T[]> {
   private final T[] valueArray;
   private final Iterator<? extends T>[] iteratorArray;
   private int intValue = -2;
   private final Iterable<? extends T>[] iterableArray;

   public CartesianProductIterator(Class clazz, Iterable[] iterableArray, CartesianAccess cartesianAccess) {
      this(clazz, iterableArray);
   }

   public T[] next() {
      if (!this.hasNext()) {
         throw new NoSuchElementException();
      } else {
         while (this.intValue < this.iteratorArray.length) {
            this.valueArray[this.intValue] = (T)this.iteratorArray[this.intValue].next();
            this.intValue++;
         }

         return (T[])((Object[])this.valueArray.clone());
      }
   }

   private CartesianProductIterator(Class<T> clazz, Iterable<? extends T>[] iterableArray) {
      this.iterableArray = iterableArray;
      this.iteratorArray = (Iterator<? extends T>[])((Object[])Array.newInstance(Iterator.class, this.iterableArray.length));

      for (int i = 0; i < this.iterableArray.length; i++) {
         this.iteratorArray[i] = iterableArray[i].iterator();
      }

      this.valueArray = (T[])((Object[])Array.newInstance(clazz, this.iteratorArray.length));
   }

   private void run() {
      this.intValue = -1;
      Arrays.fill(this.iteratorArray, null);
      Arrays.fill(this.valueArray, null);
   }

   public boolean hasNext() {
      if (this.intValue == -2) {
         this.intValue = 0;

         for (Iterator iterator : this.iteratorArray) {
            if (!iterator.hasNext()) {
               this.run();
               break;
            }
         }

         return true;
      } else {
         if (this.intValue >= this.iteratorArray.length) {
            for (this.intValue = this.iteratorArray.length - 1; this.intValue >= 0; this.intValue--) {
               Iterator iterator2 = this.iteratorArray[this.intValue];
               if (iterator2.hasNext()) {
                  break;
               }

               if (this.intValue == 0) {
                  this.run();
                  break;
               }

               iterator2 = this.iterableArray[this.intValue].iterator();
               this.iteratorArray[this.intValue] = iterator2;
               if (!iterator2.hasNext()) {
                  this.run();
                  break;
               }
            }
         }

         return this.intValue >= 0;
      }
   }
}
