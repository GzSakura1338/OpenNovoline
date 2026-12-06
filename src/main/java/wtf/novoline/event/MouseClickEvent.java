package wtf.novoline.event;

public class MouseClickEvent implements Event {
   private int button;

   public MouseClickEvent(int button) {
      this.button = button;
   }

   public int getButton() {
      return this.button;
   }
}
