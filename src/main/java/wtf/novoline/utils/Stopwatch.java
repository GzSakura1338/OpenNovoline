package wtf.novoline.utils;

public class Stopwatch {
   private long startTime = System.currentTimeMillis();

   public long getElapsed() {
      return System.currentTimeMillis() - this.startTime;
   }

   public void reset() {
      this.startTime = System.currentTimeMillis();
   }

   public double progress(long l, double d) {
      double d2 = System.currentTimeMillis() - this.startTime;
      return d2 <= l ? d / 100.0 * (d2 / (l / 100L)) : d;
   }

   public long getStartTime() {
      return this.startTime;
   }
}
