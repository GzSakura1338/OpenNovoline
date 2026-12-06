package wtf.novoline.module.value;

import org.jetbrains.annotations.Nullable;

public interface Property<TypeT> {
   @Nullable
   TypeT getValue();

   void setValue(@Nullable TypeT object);
}
