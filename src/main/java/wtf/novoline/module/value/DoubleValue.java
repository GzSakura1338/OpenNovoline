package wtf.novoline.module.value;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class DoubleValue extends NumberValue<DoubleValue, Double> {
   public boolean exceedsValue(@Nullable Double doubleValue) {
      if (doubleValue == null) {
         return false;
      } else {
         return this.value == null ? true : this.value < doubleValue;
      }
   }

   @NotNull
   public static DoubleValue createDoubleValue(@Nullable Double doubleValue) {
      return new DoubleValue(doubleValue);
   }

   public void increment(@Nullable Double doubleValue) {
      this.value = this.value + doubleValue;
   }

   public DoubleValue(@Nullable Double typeT) {
      super(typeT);
   }

   public DoubleValue() {
      super(0.0);
   }

   @NotNull
   public static DoubleValue createDoubleValue() {
      return new DoubleValue();
   }

   public boolean isBelowValue(@Nullable Double doubleValue) {
      if (doubleValue == null) {
         return this.value != null;
      } else {
         return this.value == null ? true : this.value > doubleValue;
      }
   }

   public boolean isInRange(@NotNull Double doubleValue) {
      return (this.min == null || doubleValue >= this.min) && (this.max == null || doubleValue <= this.max);
   }

   public DoubleValue self() {
      return this;
   }

   public void decrement(@Nullable Double doubleValue) {
      this.value = this.value - doubleValue;
   }
}
