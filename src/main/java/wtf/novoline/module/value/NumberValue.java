package wtf.novoline.module.value;

import java.util.Objects;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public abstract class NumberValue<Self extends NumberValue<Self, TypeT>, TypeT extends Number> extends Value<TypeT> {
   public TypeT max;
   public TypeT min;

   public boolean isBelowOrEqualsValue(TypeT typeT) {
      if (this.isBelowValue((TypeT)typeT)) {
         return true;
      } else {
         return typeT == null && this.value == null ? false : Objects.equals(typeT, this.value);
      }
   }

   public boolean exceedsOrEqualsValue(TypeT typeT) {
      if (this.exceedsValue((TypeT)typeT)) {
         return true;
      } else {
         return typeT == null ? false : Objects.equals(typeT, this.value);
      }
   }

   public abstract boolean exceedsValue(TypeT typeT);

   public Self minimum(@Nullable TypeT object) {
      if (this.value != null && this.exceedsValue((TypeT)object)) {
         throw new IllegalArgumentException("minimum is greater than current value: " + this.value + ", min: " + object);
      } else {
         this.min = (TypeT)object;
         return this.self();
      }
   }

   public abstract void increment(TypeT typeT);

   public abstract boolean isInRange(@NotNull TypeT object);

   public abstract void decrement(TypeT typeT);

   public void setValue(@Nullable TypeT object) {
      if (object != null && !this.isInRange((TypeT)object)) {
         if (object.doubleValue() > this.getMax().doubleValue()) {
            super.setValue(this.getMax());
         } else {
            if (!(object.doubleValue() < this.getMin().doubleValue())) {
               throw new OutOfRangeException("Unable to set " + object + " (min:" + this.min + ", max:" + this.max + ")", this);
            }

            super.setValue(this.getMin());
         }
      } else {
         super.setValue((TypeT)object);
      }
   }

   public abstract boolean isBelowValue(TypeT typeT);

   public Self maximum(@Nullable TypeT object) {
      if (this.value != null && this.isBelowValue((TypeT)object)) {
         throw new IllegalArgumentException("current value is greater than maximum: " + this.value + ", max: " + object);
      } else {
         this.max = (TypeT)object;
         return this.self();
      }
   }

   public NumberValue(TypeT typeT) {
      super((TypeT)typeT);
   }

   public static int createNumber() {
      return 44;
   }

   public NumberValue() {
   }

   public abstract Self self();

   public TypeT getMin() {
      return this.min;
   }

   public TypeT getMax() {
      return this.max;
   }
}
