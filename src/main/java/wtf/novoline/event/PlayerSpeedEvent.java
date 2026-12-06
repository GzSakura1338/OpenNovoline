package wtf.novoline.event;

public class PlayerSpeedEvent implements Event {
   private float speed;

   public float getSpeed() {
      return this.speed;
   }

   public PlayerSpeedEvent(float speed) {
      this.speed = speed;
   }

   public void setSpeed(float f) {
      this.speed = f;
   }
}
