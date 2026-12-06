package wtf.novoline.event;

public class SneakInputEvent implements Event {
   private boolean sneaking;

   public SneakInputEvent(boolean sneaking) {
      this.sneaking = sneaking;
   }

   public boolean isSneaking() {
      return this.sneaking;
   }

   public void setSneaking(boolean flag) {
      this.sneaking = flag;
   }
}
