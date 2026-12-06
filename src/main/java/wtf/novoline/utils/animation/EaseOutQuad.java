package wtf.novoline.utils.animation;

public class EaseOutQuad extends Animation {
   public EaseOutQuad(int duration, double endPoint, AnimationDirection direction) {
      super(duration, endPoint, direction);
   }

   @Override
   public double ease(double d) {
      double d2 = d / this.duration;
      return 1.0 - (d2 - 1.0) * (d2 - 1.0);
   }

   public EaseOutQuad(int duration, double endPoint) {
      super(duration, endPoint);
   }
}
