package wtf.novoline.event;

public class KeyPressEvent extends CancellableEvent {
   private int keyCode;

   public KeyPressEvent(int keyCode) {
      this.keyCode = keyCode;
   }

   public int getKeyCode() {
      return this.keyCode;
   }
}
