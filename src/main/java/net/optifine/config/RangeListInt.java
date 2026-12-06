package net.optifine.config;

import net.minecraft.src.Config;

public class RangeListInt {
   private RangeInt[] ranges = new RangeInt[0];

   public void addRange(RangeInt rangeInt) {
      this.ranges = (RangeInt[])Config.addObjectToArray(this.ranges, rangeInt);
   }

   public boolean isInRange(int n) {
      for (int i = 0; i < this.ranges.length; i++) {
         RangeInt rangeInt = this.ranges[i];
         if (rangeInt.isInRange(n)) {
            return true;
         }
      }

      return false;
   }

   public RangeInt getRange(int n) {
      return this.ranges[n];
   }

   public int getCountRanges() {
      return this.ranges.length;
   }

   public String toString() {
      StringBuffer stringBuffer = new StringBuffer();
      stringBuffer.append("[");

      for (int i = 0; i < this.ranges.length; i++) {
         RangeInt rangeInt = this.ranges[i];
         if (i > 0) {
            stringBuffer.append(", ");
         }

         stringBuffer.append(rangeInt.toString());
      }

      stringBuffer.append("]");
      return stringBuffer.toString();
   }
}
