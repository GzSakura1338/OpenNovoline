package net.optifine.config;

public class RangeInt {
   private int max;
   private int min;

   public RangeInt(int n, int n2) {
      this.min = Math.min(n, n2);
      this.max = Math.max(n, n2);
   }

   public String toString() {
      return "min: " + this.min + ", max: " + this.max;
   }

   public int getMax() {
      return this.max;
   }

   public int getMin() {
      return this.min;
   }

   public boolean isInRange(int n) {
      return n < this.min ? false : n <= this.max;
   }
}
