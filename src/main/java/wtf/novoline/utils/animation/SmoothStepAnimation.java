package wtf.novoline.utils.animation;

public class SmoothStepAnimation extends Animation {
   @Override
   public double ease(double d) {
      double d2 = d / this.duration;
      return -2.0 * Math.pow(d2, 3.0) + 3.0 * Math.pow(d2, 2.0);
   }

   public static int createNumber() {
      return 0;
   }

   public SmoothStepAnimation(int duration, double endPoint, AnimationDirection direction) {
      super(duration, endPoint, direction);
   }

   public SmoothStepAnimation(int duration, double endPoint) {
      super(duration, endPoint);
   }
}
