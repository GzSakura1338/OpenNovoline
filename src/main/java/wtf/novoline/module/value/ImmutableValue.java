package wtf.novoline.module.value;

import org.checkerframework.checker.nullness.qual.Nullable;

public abstract class ImmutableValue<T> extends Value<T> implements ImmutableProperty<T> {
   @Override
   public final void setValue(@Nullable T object) {
      super.setValue(object);
   }
}
