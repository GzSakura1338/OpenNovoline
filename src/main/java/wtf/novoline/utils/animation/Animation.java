package wtf.novoline.utils.animation;

import wtf.novoline.utils.Timer;

public abstract class Animation {
   public int duration;
   public Timer timer = new Timer();
   public double endPoint;
   public AnimationDirection direction;

   public void setAnimationDirection(AnimationDirection animationDirection) {
      if (this.direction != animationDirection) {
         this.direction = animationDirection;
         this.timer.setStart(System.currentTimeMillis() - (this.duration - Math.min(this.duration, this.timer.elapsed())));
      }
   }

   public AnimationDirection getDirection() {
      return this.direction;
   }

   public void reverse() {
      this.setAnimationDirection(this.direction.opposite());
   }

   public boolean reversesFromEnd() {
      return false;
   }

   public double getRemainingFraction() {
      return 1.0 - (double)this.timer.elapsed() / this.duration * this.endPoint;
   }

   public double getValue() {
      if (this.direction == AnimationDirection.FORWARDS) {
         return this.isDone() ? this.endPoint : this.ease(this.timer.elapsed()) * this.endPoint;
      } else if (this.isDone()) {
         return 0.0;
      } else if (this.reversesFromEnd()) {
         double d = Math.min(this.duration, Math.max(0L, this.duration - this.timer.elapsed()));
         return this.ease(d) * this.endPoint;
      } else {
         return (1.0 - this.ease(this.timer.elapsed())) * this.endPoint;
      }
   }

   public void reset() {
      this.timer.reset();
   }

   public double getEndPoint() {
      return this.endPoint;
   }

   public void setEndPoint(double d) {
      this.endPoint = d;
   }

   public void setDuration(int n) {
      this.duration = n;
   }

   public Animation(int duration, double endPoint) {
      this.duration = duration;
      this.endPoint = endPoint;
      this.direction = AnimationDirection.FORWARDS;
   }

   public boolean isDone(AnimationDirection animationDirection) {
      return this.isDone() && this.direction.equals(animationDirection);
   }

   public Animation(int duration, double endPoint, AnimationDirection direction) {
      this.duration = duration;
      this.endPoint = endPoint;
      this.direction = direction;
   }

   public boolean isDone() {
      return this.timer.hasElapsed(this.duration);
   }

   public abstract double ease(double d);
}
