package wtf.novoline.module.value;

import cc.novoline.synthetic.BooleanValueAccess;
import org.jetbrains.annotations.Nullable;

public final class ImmutableBooleanValue extends BooleanValue {
   public ImmutableBooleanValue(Boolean booleanValue, BooleanValueAccess booleanValueAccess) {
      this(booleanValue);
   }

   private ImmutableBooleanValue(@Nullable Boolean booleanValue) {
      super(booleanValue);
   }

   public void setValue(@Nullable Boolean booleanValue) {
      throw new UnsupportedOperationException("Tried to change immutable property");
   }
}
