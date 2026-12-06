package wtf.novoline.event;


public class MoveFlyingEvent extends CancellableEvent {
   private float strafe;
   private float yaw;
   private float forward;

   public float getStrafe() {
      return this.strafe;
   }

   public void setYaw(float f) {
      this.yaw = f;
   }

   public MoveFlyingEvent(float strafe, float forward, float yaw) {
      this.strafe = strafe;
      this.forward = forward;
      this.yaw = yaw;
   }

   public void setStrafe(float f) {
      this.strafe = f;
   }

   public float getForward() {
      return this.forward;
   }

   public void setForward(float f) {
      this.forward = f;
   }

   public float getYaw() {
      return this.yaw;
   }
}
