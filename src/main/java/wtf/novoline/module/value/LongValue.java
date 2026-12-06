package wtf.novoline.module.value;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class LongValue extends NumberValue<LongValue, Long> {
   @NotNull
   public static LongValue createLongValue() {
      return new LongValue();
   }

   @NotNull
   public static LongValue createLongValue(@Nullable Long longValue) {
      return new LongValue(longValue);
   }

   public boolean exceedsValue(@Nullable Long longValue) {
      if (longValue == null) {
         return false;
      } else {
         return this.value == null ? true : this.value < longValue;
      }
   }

   public boolean isInRange(@NotNull Long longValue) {
      return (this.min == null || longValue >= this.min) && (this.max == null || longValue <= this.max);
   }

   public void increment(@Nullable Long longValue) {
      this.value = this.value + longValue;
   }

   public LongValue(@Nullable Long typeT) {
      super(typeT);
   }

   public boolean isBelowValue(@Nullable Long longValue) {
      if (longValue == null) {
         return this.value != null;
      } else {
         return this.value == null ? true : this.value > longValue;
      }
   }

   public void decrement(@Nullable Long longValue) {
      this.value = this.value - longValue;
   }

   public LongValue self() {
      return this;
   }

   public LongValue() {
      this(0L);
   }
}
