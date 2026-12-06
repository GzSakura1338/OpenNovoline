package wtf.novoline.module.value;

import wtf.novoline.utils.lazy.Lazy;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class BooleanValue extends Value<Boolean> {
   private static final Lazy<BooleanValue> HAS_STATE2 = Lazy.doubleChecked(() -> new ImmutableBooleanValue(true, null));
   private static final Lazy<BooleanValue> HAS_STATE = Lazy.doubleChecked(() -> new ImmutableBooleanValue(false, null));

   public void run() {
      this.value = this.value == null || !this.value;
   }

   public void run3() {
      this.setValue(true);
   }

   public BooleanValue() {
      this(false);
   }

   public void run2() {
      this.setValue(false);
   }

   public BooleanValue(@Nullable Boolean booleanValue) {
      super(booleanValue != null ? booleanValue : false);
   }

   @NotNull
   public static BooleanValue createBooleanValue() {
      return new BooleanValue();
   }

   @NotNull
   public static BooleanValue createBooleanValue(@Nullable Boolean booleanValue) {
      return new BooleanValue(booleanValue);
   }
}
