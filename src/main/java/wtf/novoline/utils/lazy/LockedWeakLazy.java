package wtf.novoline.utils.lazy;

import java.lang.ref.WeakReference;
import java.util.Objects;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.function.Supplier;
import net.optifine.util.Workers;
import org.jetbrains.annotations.NotNull;

public class LockedWeakLazy<T> implements Lazy<T> {
   @NotNull
   public final Supplier<T> valueSupplier;
   @NotNull
   public volatile WeakReference<T> value = Workers.createWeakReference();
   @NotNull
   public final Lock writeLock;
   @NotNull
   public final Lock readLock;

   public String toString() {
      return "LockedWeakLazy{readLock=" + this.readLock + ", writeLock=" + this.writeLock + ", valueSupplier=" + this.valueSupplier + ", value=" + this.value + '}';
   }

   public int hashCode() {
      return Objects.hash(new Object[]{this.readLock, this.writeLock, this.valueSupplier, this.value});
   }

   @NotNull
   public Supplier<T> getValueSupplier() {
      return this.valueSupplier;
   }

   public void setValue(@NotNull WeakReference<T> weakReference) {
      this.value = weakReference;
   }

   public LockedWeakLazy(@NotNull Supplier<T> valueSupplier) {
      this.valueSupplier = valueSupplier;
      ReentrantReadWriteLock reentrantReadWriteLock = new ReentrantReadWriteLock();
      this.readLock = reentrantReadWriteLock.readLock();
      this.writeLock = reentrantReadWriteLock.writeLock();
   }

   @Override
   public boolean isInitialized() {
      this.readLock.lock();

      boolean flag;
      try {
         flag = this.value.get() != null;
      } finally {
         this.readLock.unlock();
      }

      return flag;
   }

   @NotNull
   public WeakReference<T> getValue() {
      return this.value;
   }

   @NotNull
   public Lock getReadLock() {
      return this.readLock;
   }

   @NotNull
   public Lock getWriteLock() {
      return this.writeLock;
   }

   @Override
   public T get() {
      this.readLock.lock();

      Object object;
      try {
         Object object2 = this.value.get();
         if (object2 == null) {
            this.writeLock.lock();

            try {
               this.value = new WeakReference(object2 = this.valueSupplier.get());
            } finally {
               this.writeLock.unlock();
            }
         }

         object = object2;
      } finally {
         this.readLock.unlock();
      }

      return (T)object;
   }

   public boolean equals(Object object) {
      if (this == object) {
         return true;
      } else if (!(object instanceof LockedWeakLazy)) {
         return false;
      } else {
         LockedWeakLazy lockedWeakLazy = (LockedWeakLazy)object;
         return this.readLock.equals(lockedWeakLazy.readLock)
            && this.writeLock.equals(lockedWeakLazy.writeLock)
            && this.valueSupplier.equals(lockedWeakLazy.valueSupplier)
            && this.value.equals(lockedWeakLazy.value);
      }
   }
}
