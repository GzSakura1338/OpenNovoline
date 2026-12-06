package wtf.novoline.event;


public class JumpEvent extends CancellableEvent {
   private boolean sprinting;
   private double motionY;

   public void setMotionY(double d) {
      this.motionY = d;
   }

   public boolean isSprinting() {
      return this.sprinting;
   }

   public double getMotionY() {
      return this.motionY;
   }

   public JumpEvent(double motionY, boolean sprinting) {
      this.motionY = motionY;
      this.sprinting = sprinting;
   }

   public void setSprinting(boolean flag) {
      this.sprinting = flag;
   }
}
