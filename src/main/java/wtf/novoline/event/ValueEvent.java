package wtf.novoline.event;

import wtf.novoline.module.value.Value;

public class ValueEvent implements Event {
   private final Value value;
   private final String name;

   public Value getValue() {
      return this.value;
   }

   public ValueEvent(Value value, String name) {
      this.value = value;
      this.name = name;
   }

   public String getName() {
      return this.name;
   }
}
