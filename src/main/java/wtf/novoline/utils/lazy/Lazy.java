package wtf.novoline.utils.lazy;

import java.util.function.Supplier;
import org.jetbrains.annotations.NotNull;
import wtf.novoline.utils.lazy.DoubleCheckedLazy;
import wtf.novoline.utils.lazy.LockedWeakLazy;
import wtf.novoline.utils.lazy.SimpleLazy;
import wtf.novoline.utils.lazy.SimpleWeakLazy;

public interface Lazy<T> extends Supplier<T> {
   static <T> Lazy<T> simpleWeak(@NotNull Supplier<T> supplier) {
      return new SimpleWeakLazy<>(supplier);
   }

   boolean isInitialized();

   T get();

   static <T> Lazy<T> simple(@NotNull Supplier<T> supplier) {
      return new SimpleLazy<>(supplier);
   }

   static <T> Lazy<T> doubleChecked(@NotNull Supplier<T> supplier) {
      return new DoubleCheckedLazy<>(supplier);
   }

   static <T> Lazy<T> lockedWeak(@NotNull Supplier<T> supplier) {
      return new LockedWeakLazy<>(supplier);
   }
}
