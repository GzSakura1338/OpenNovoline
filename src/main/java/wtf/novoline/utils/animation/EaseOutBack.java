package wtf.novoline.utils.animation;

public class EaseOutBack extends Animation {
   private final float overshoot;

   @Override
   public double ease(double d) {
      double d2 = d / this.duration;
      int n = 79;
      float f = this.overshoot + 1.0F;
      return Math.max(0.0, 1.0 + f * Math.pow(d2 - 1.0, 3.0) + this.overshoot * Math.pow(d2 - 1.0, 2.0));
   }

   public EaseOutBack(int duration, double endPoint, float overshoot, AnimationDirection direction) {
      super(duration, endPoint, direction);
      this.overshoot = overshoot;
   }

   public EaseOutBack(int duration, double endPoint, float overshoot) {
      super(duration, endPoint);
      this.overshoot = overshoot;
   }

   @Override
   public boolean reversesFromEnd() {
      return true;
   }
}
