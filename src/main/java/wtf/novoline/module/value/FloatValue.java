package wtf.novoline.module.value;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class FloatValue extends NumberValue<FloatValue, Float> {
   public void increment(@Nullable Float floatValue) {
      this.value = this.value + floatValue;
   }

   public boolean isInRange(@NotNull Float floatValue) {
      return (this.min == null || floatValue >= this.min) && (this.max == null || floatValue <= this.max);
   }

   public boolean exceedsValue(@Nullable Float floatValue) {
      if (floatValue == null) {
         return false;
      } else {
         return this.value == null ? true : this.value < floatValue;
      }
   }

   public FloatValue(@Nullable Float typeT) {
      super(typeT);
   }

   public boolean isBelowValue(@Nullable Float floatValue) {
      if (floatValue == null) {
         return this.value != null;
      } else {
         return this.value == null ? true : this.value > floatValue;
      }
   }

   @NotNull
   public static FloatValue createFloatValue(@Nullable Float floatValue) {
      return new FloatValue(floatValue);
   }

   public void decrement(@Nullable Float floatValue) {
      this.value = this.value - floatValue;
   }

   @NotNull
   public static FloatValue createFloatValue() {
      return new FloatValue();
   }

   public FloatValue self() {
      return this;
   }

   public FloatValue() {
      this(0.0F);
   }
}
