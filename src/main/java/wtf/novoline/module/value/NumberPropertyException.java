package wtf.novoline.module.value;

import org.checkerframework.checker.nullness.qual.NonNull;
import wtf.novoline.module.value.NumberValue;

public class NumberPropertyException extends PropertyException {
   public NumberPropertyException(String arg0, @NonNull NumberValue<?, ?> numberValue) {
      super(arg0, numberValue);
   }

   public NumberPropertyException(Throwable arg0, @NonNull NumberValue<?, ?> numberValue) {
      super(arg0, numberValue);
   }

   public NumberPropertyException(@NonNull NumberValue<?, ?> numberValue) {
      super(numberValue);
   }

   public NumberPropertyException(String arg0, Throwable arg1, @NonNull NumberValue<?, ?> numberValue) {
      super(arg0, arg1, numberValue);
   }
}
