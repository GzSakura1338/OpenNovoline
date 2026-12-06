package net.minecraft.util;

public class MouseFilter {
   private float accumulatedDelta;
   private float lastAmount;
   private float smoothedDelta;

   public void reset() {
      this.accumulatedDelta = 0.0F;
      this.smoothedDelta = 0.0F;
      this.lastAmount = 0.0F;
   }

   public float smooth(float f, float f2) {
      this.accumulatedDelta += f;
      f = (this.accumulatedDelta - this.smoothedDelta) * f2;
      this.lastAmount = this.lastAmount + (f - this.lastAmount) * 0.5F;
      if (f > 0.0F && f > this.lastAmount || f < 0.0F && f < this.lastAmount) {
         f = this.lastAmount;
      }

      this.smoothedDelta += f;
      return f;
   }
}
