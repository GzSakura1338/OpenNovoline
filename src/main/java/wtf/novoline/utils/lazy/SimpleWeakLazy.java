package wtf.novoline.utils.lazy;

import java.lang.ref.WeakReference;
import java.util.Objects;
import java.util.function.Supplier;
import net.optifine.util.Workers;
import org.jetbrains.annotations.NotNull;

public class SimpleWeakLazy<T> implements Lazy<T> {
   @NotNull
   public final Supplier<T> valueSupplier;
   @NotNull
   public WeakReference<T> value = Workers.createWeakReference();

   public void setValue(@NotNull WeakReference<T> weakReference) {
      this.value = weakReference;
   }

   @Override
   public boolean isInitialized() {
      return this.value.get() != null;
   }

   public String toString() {
      return "SimpleWeakLazy{valueSupplier=" + this.valueSupplier + ", value=" + this.value + '}';
   }

   public int hashCode() {
      return Objects.hash(new Object[]{this.valueSupplier, this.value});
   }

   @NotNull
   public Supplier<T> getValueSupplier() {
      return this.valueSupplier;
   }

   public SimpleWeakLazy(@NotNull Supplier<T> valueSupplier) {
      this.valueSupplier = valueSupplier;
   }

   public boolean equals(Object object) {
      if (this == object) {
         return true;
      } else if (!(object instanceof SimpleWeakLazy)) {
         return false;
      } else {
         SimpleWeakLazy simpleWeakLazy = (SimpleWeakLazy)object;
         return this.valueSupplier.equals(simpleWeakLazy.valueSupplier) && this.value.equals(simpleWeakLazy.value);
      }
   }

   @NotNull
   public WeakReference<T> getValue() {
      return this.value;
   }

   @Override
   public T get() {
      if (this.value.get() == null) {
         Object object = this.valueSupplier.get();
         this.value = new WeakReference(object);
         return (T)object;
      } else {
         return (T)this.value.get();
      }
   }
}
