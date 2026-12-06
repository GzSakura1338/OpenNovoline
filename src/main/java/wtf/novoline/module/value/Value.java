package wtf.novoline.module.value;

import org.jetbrains.annotations.Nullable;

public abstract class Value<TypeT> implements Property<TypeT> {
   public TypeT value;

   public Value(@Nullable TypeT object) {
      this.setValue((TypeT)object);
   }

   public String toString() {
      return this.value != null ? this.value.toString() : "null";
   }

   @Override
   public TypeT getValue() {
      return this.value;
   }

   @Override
   public void setValue(@Nullable TypeT object) {
      this.value = (TypeT)object;
   }

   public Value() {
      this(null);
   }
}
