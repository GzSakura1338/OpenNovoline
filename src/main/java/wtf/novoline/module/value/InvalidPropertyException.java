package wtf.novoline.module.value;

import org.checkerframework.checker.nullness.qual.NonNull;

public final class InvalidPropertyException extends PropertyException {
   public InvalidPropertyException(@NonNull Property<?> property) {
      super(property);
   }

   public InvalidPropertyException(String arg0, Throwable arg1, @NonNull Property<?> property) {
      super(arg0, arg1, property);
   }

   public InvalidPropertyException(Throwable arg0, @NonNull Property<?> property) {
      super(arg0, property);
   }

   public InvalidPropertyException(String arg0, @NonNull Property<?> property) {
      super(arg0, property);
   }
}
