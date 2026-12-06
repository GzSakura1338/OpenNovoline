package wtf.novoline.module.value;

import org.checkerframework.checker.nullness.qual.NonNull;

public class PropertyException extends RuntimeException {
   private final @NonNull Property<?> property;

   public PropertyException(String arg0, @NonNull Property<?> property) {
      super(arg0);
      this.property = property;
   }

   public PropertyException(String arg0, Throwable arg1, @NonNull Property<?> property) {
      super(arg0, arg1);
      this.property = property;
   }

   public @NonNull Property<?> getProperty() {
      return this.property;
   }

   public PropertyException(Throwable arg0, @NonNull Property<?> property) {
      super(arg0);
      this.property = property;
   }

   public PropertyException(@NonNull Property<?> property) {
      this.property = property;
   }
}
