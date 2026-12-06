package wtf.novoline.module.value;

import org.checkerframework.checker.nullness.qual.NonNull;
import wtf.novoline.module.value.NumberValue;

public final class OutOfRangeException extends NumberPropertyException {
   public OutOfRangeException(Throwable arg0, @NonNull NumberValue<?, ?> numberValue) {
      super(arg0, numberValue);
   }

   public OutOfRangeException(String arg0, Throwable arg1, @NonNull NumberValue<?, ?> numberValue) {
      super(arg0, arg1, numberValue);
   }

   public OutOfRangeException(String arg0, @NonNull NumberValue<?, ?> numberValue) {
      super(arg0, numberValue);
   }

   public OutOfRangeException(@NonNull NumberValue<?, ?> numberValue) {
      super(numberValue);
   }
}
