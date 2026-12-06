package wtf.novoline.module.value;

import org.checkerframework.checker.nullness.qual.Nullable;

public interface ImmutableProperty<TypeT> extends Property<TypeT> {
   @Override
   default void setValue(@Nullable TypeT object) {
      throw new UnsupportedOperationException("Tried to change immutable property");
   }
}
