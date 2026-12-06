package wtf.novoline.event;

public abstract class TypedEvent implements Event, Typed {
   private final byte type;

   @Override
   public byte getType() {
      return this.type;
   }

   public TypedEvent(byte type) {
      this.type = type;
   }
}
