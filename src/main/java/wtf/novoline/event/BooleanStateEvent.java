package wtf.novoline.event;

public class BooleanStateEvent implements Event {
   private final boolean state;

   public BooleanStateEvent(boolean state) {
      this.state = state;
   }

   public boolean getState() {
      return this.state;
   }
}
