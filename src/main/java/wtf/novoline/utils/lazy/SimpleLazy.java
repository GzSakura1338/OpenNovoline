package wtf.novoline.utils.lazy;

import java.util.Objects;
import java.util.function.Supplier;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class SimpleLazy<T> implements Lazy<T> {
   public T value;
   public Supplier<T> valueSupplier;

   public T getValue() {
      return this.value;
   }

   public SimpleLazy(@NotNull Supplier<T> valueSupplier) {
      this.valueSupplier = valueSupplier;
   }

   public int hashCode() {
      return Objects.hash(new Object[]{this.valueSupplier, this.value});
   }

   @Override
   public boolean isInitialized() {
      return this.valueSupplier == null;
   }

   public String toString() {
      return "SimpleLazy{valueSupplier=" + this.valueSupplier + ", value=" + this.value + '}';
   }

   @Override
   public T get() {
      if (this.valueSupplier != null) {
         this.value = (T)this.valueSupplier.get();
         this.valueSupplier = null;
      }

      return this.value;
   }

   public void setValueSupplier(@Nullable Supplier<T> supplier) {
      this.valueSupplier = supplier;
   }

   public void setValue(T t) {
      this.value = (T)t;
   }

   public boolean equals(Object object) {
      if (this == object) {
         return true;
      } else if (!(object instanceof SimpleLazy)) {
         return false;
      } else {
         SimpleLazy simpleLazy = (SimpleLazy)object;
         return Objects.equals(this.valueSupplier, simpleLazy.valueSupplier) && Objects.equals(this.value, simpleLazy.value);
      }
   }

   @Nullable
   public Supplier<T> getValueSupplier() {
      return this.valueSupplier;
   }
}
