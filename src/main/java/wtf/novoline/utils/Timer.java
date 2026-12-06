package wtf.novoline.utils;

import net.minecraft.util.MathHelper;

public final class Timer {
   private long wallStart;
   private long start = 0L;

   public void reset() {
      this.wallStart = System.currentTimeMillis();
      this.start = this.now();
   }

   public boolean hasPassed(double d) {
      return MathHelper.clamp_double(this.now() - this.start, 0.0, d) >= d;
   }

   public long now() {
      return System.nanoTime() / 1000000L;
   }

   public void setStart(long l) {
      this.start = l;
   }

   public long getElapsed() {
      return this.now() - this.getStart();
   }

   public boolean hasElapsedAndReset(long l) {
      if (this.elapsed() >= l) {
         this.reset();
         return true;
      } else {
         return false;
      }
   }

   public Timer() {
      this.wallStart = -1L;
   }

   public boolean hasPassed(float f) {
      return MathHelper.clamp_float((float)(this.now() - this.start), 0.0F, f) >= f;
   }

   public long elapsed() {
      return System.nanoTime() / 1000000L - this.start;
   }

   public boolean hasWallTimeElapsed(long l) {
      return System.currentTimeMillis() - this.wallStart >= l;
   }

   public boolean hasElapsed(long l) {
      return MathHelper.clamp_float((float)(this.now() - this.start), 0.0F, (float)l) >= (float)l;
   }

   public long getStart() {
      return this.start;
   }
}
