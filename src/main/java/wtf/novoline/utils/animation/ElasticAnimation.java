package wtf.novoline.utils.animation;

public class ElasticAnimation extends Animation {
   public float exponent;
   public float period;
   public boolean sqrtProgress;

   public ElasticAnimation(int duration, double endPoint, float period, float exponent, boolean sqrtProgress) {
      super(duration, endPoint);
      this.period = period;
      this.exponent = exponent;
      this.sqrtProgress = sqrtProgress;
   }

   @Override
   public double ease(double d) {
      double d2 = Math.pow(d / this.duration, this.exponent);
      int n = 79;
      double d3 = this.period * 0.1F;
      return Math.pow(2.0, -10.0 * (this.sqrtProgress ? Math.sqrt(d2) : d2)) * Math.sin((d2 - d3 / 4.0) * ((Math.PI * 2) / d3)) + 1.0;
   }

   public ElasticAnimation(int duration, double endPoint, float period, float exponent, boolean sqrtProgress, AnimationDirection direction) {
      super(duration, endPoint, direction);
      this.period = period;
      this.exponent = exponent;
      this.sqrtProgress = sqrtProgress;
   }
}
