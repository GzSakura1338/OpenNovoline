package wtf.novoline.util;

import java.lang.reflect.Array;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class RingBuffer<T> {
   private final Class<? extends T> classValue;
   private final T[] objectArray;
   private final ReadWriteLock readWriteLock = new ReentrantReadWriteLock();
   private int size;
   private int writeIndex;

   public T[] toArray() {
      Object[] objectArray = (Object[])Array.newInstance(this.classValue, this.size);
      this.readWriteLock.readLock().lock();

      for (int i = 0; i < this.size; i++) {
         int n = (this.writeIndex - this.size + i) % this.getCapacity();
         if (n < 0) {
            n += this.getCapacity();
         }

         objectArray[i] = this.objectArray[n];
      }

      this.readWriteLock.readLock().unlock();
      return (T[])objectArray;
   }

   public int getCapacity() {
      this.readWriteLock.readLock().lock();
      int n = this.objectArray.length;
      this.readWriteLock.readLock().unlock();
      return n;
   }

   public RingBuffer(Class<? extends T> clazz, int n) {
      this.classValue = clazz;
      this.objectArray = (T[])((Object[])Array.newInstance(clazz, n));
   }

   public T add(T t) {
      this.readWriteLock.writeLock().lock();
      this.objectArray[this.writeIndex] = (T)t;
      this.writeIndex = (this.writeIndex + 1) % this.getCapacity();
      if (this.size < this.getCapacity()) {
         this.size++;
      }

      this.readWriteLock.writeLock().unlock();
      return (T)t;
   }
}
