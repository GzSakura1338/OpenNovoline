package wtf.novoline.utils.lazy;

import java.util.Objects;
import java.util.function.Supplier;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class DoubleCheckedLazy<T> implements Lazy<T> {
   @Nullable
   public volatile Supplier<T> valueSupplier;
   @NotNull
   public final Object mutex = new Object[0];
   public volatile T value;

   public DoubleCheckedLazy(@NotNull Supplier<T> valueSupplier) {
      this.valueSupplier = valueSupplier;
   }

   public void setValue(T t) {
      this.value = (T)t;
   }

   public int hashCode() {
      return Objects.hash(new Object[]{this.mutex, this.valueSupplier, this.value});
   }

   public void setValueSupplier(@Nullable Supplier<T> supplier) {
      this.valueSupplier = supplier;
   }

   public String toString() {
      return "DoubleCheckedLazy{mutex=" + this.mutex + ", valueSupplier=" + this.valueSupplier + ", value=" + this.value + '}';
   }

   @Override
   public boolean isInitialized() {
      if (this.valueSupplier == null) {
         return true;
      } else {
         synchronized (this.mutex) {
            return this.valueSupplier == null;
         }
      }
   }

   @Nullable
   public Supplier<T> getValueSupplier() {
      return this.valueSupplier;
   }

   public T getValue() {
      return this.value;
   }

   @NotNull
   public Object getMutex() {
      return this.mutex;
   }

   public boolean equals(Object object) {
      if (this == object) {
         return true;
      } else if (!(object instanceof DoubleCheckedLazy)) {
         return false;
      } else {
         DoubleCheckedLazy doubleCheckedLazy = (DoubleCheckedLazy)object;
         return this.mutex.equals(doubleCheckedLazy.mutex) && Objects.equals(this.valueSupplier, doubleCheckedLazy.valueSupplier) && Objects.equals(this.value, doubleCheckedLazy.value);
      }
   }

   @Override
   public T get() {
      if (this.valueSupplier != null) {
         synchronized (this.mutex) {
            if (this.valueSupplier != null) {
               this.value = (T)this.valueSupplier.get();
               this.valueSupplier = null;
            }
         }
      }

      return this.value;
   }
}
