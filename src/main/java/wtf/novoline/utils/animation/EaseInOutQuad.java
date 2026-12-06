package wtf.novoline.utils.animation;

public class EaseInOutQuad extends Animation {
   public EaseInOutQuad(int duration, double endPoint, AnimationDirection direction) {
      super(duration, endPoint, direction);
   }

   public EaseInOutQuad(int duration, double endPoint) {
      super(duration, endPoint);
   }

   @Override
   public double ease(double d) {
      double d2 = d / this.duration;
      int n = 79;
      return d2 < 0.5 ? 2.0 * Math.pow(d2, 2.0) : 1.0 - Math.pow(-2.0 * d2 + 2.0, 2.0) / 2.0;
   }
}
