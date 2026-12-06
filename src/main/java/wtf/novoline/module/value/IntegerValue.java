package wtf.novoline.module.value;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class IntegerValue extends NumberValue<IntegerValue, Integer> {
   public IntegerValue(@Nullable Integer typeT) {
      super(typeT);
   }

   public void decrement(@Nullable Integer integer) {
      if (this.value == null) {
         this.value = integer;
      } else if (integer != null) {
         this.setValue(this.value - integer);
      }
   }

   @NotNull
   public static IntegerValue createIntegerValue(@Nullable Integer integer) {
      return new IntegerValue(integer);
   }

   public IntegerValue() {
      this(0);
   }

   public boolean isInRange(@NotNull Integer integer) {
      return (this.min == null || integer >= this.min) && (this.max == null || integer <= this.max);
   }

   public void increment(@Nullable Integer integer) {
      if (this.value == null) {
         this.value = integer;
      } else if (integer != null) {
         this.setValue(this.value + integer);
      }
   }

   public boolean exceedsValue(@Nullable Integer integer) {
      if (integer == null) {
         return false;
      } else {
         return this.value == null ? true : this.value < integer;
      }
   }

   @NotNull
   public static IntegerValue createIntegerValue() {
      return new IntegerValue();
   }

   public IntegerValue self() {
      return this;
   }

   public boolean isBelowValue(@Nullable Integer integer) {
      if (integer == null) {
         return this.value != null;
      } else {
         return this.value == null ? true : this.value > integer;
      }
   }
}
