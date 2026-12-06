package net.optifine;

import wtf.novoline.utils.Vec3d;
import net.minecraft.src.Config;

public class CustomColorFader {
   private Vec3d color = null;
   private long timeUpdate = System.currentTimeMillis();

   public Vec3d getColor(double d, double d2, double d3) {
      if (this.color == null) {
         this.color = new Vec3d(d, d2, d3);
         return this.color;
      } else {
         long l = System.currentTimeMillis();
         long l2 = l - this.timeUpdate;
         if (l2 == 0L) {
            return this.color;
         } else {
            this.timeUpdate = l;
            if (Math.abs(d - this.color.doubleValue) < 0.004
               && Math.abs(d2 - this.color.doubleValue3) < 0.004
               && Math.abs(d3 - this.color.doubleValue2) < 0.004) {
               return this.color;
            } else {
               double d4 = l2 * 0.001;
               d4 = Config.limit(d4, 0.0, 1.0);
               double d5 = d - this.color.doubleValue;
               double d6 = d2 - this.color.doubleValue3;
               double d7 = d3 - this.color.doubleValue2;
               double d8 = this.color.doubleValue + d5 * d4;
               double d9 = this.color.doubleValue3 + d6 * d4;
               double d10 = this.color.doubleValue2 + d7 * d4;
               this.color = new Vec3d(d8, d9, d10);
               return this.color;
            }
         }
      }
   }
}
