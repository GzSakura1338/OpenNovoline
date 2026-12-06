package wtf.novoline.utils;

import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3i;

public class Vec3d {
   public double doubleValue;
   public double doubleValue2;
   public double doubleValue3;

   public Vec3d(Vec3i vec3i) {
      this(vec3i.getX(), vec3i.getY(), vec3i.getZ());
   }

   public Vec3d(BlockPos blockPos) {
      double d = blockPos.getX();
      double d2 = blockPos.getY();
      double d3 = blockPos.getZ();
      if (d == -0.0) {
         d = 0.0;
      }

      if (d2 == -0.0) {
         d2 = 0.0;
      }

      if (d3 == -0.0) {
         d3 = 0.0;
      }

      this.doubleValue = d;
      this.doubleValue3 = d2;
      this.doubleValue2 = d3;
   }

   public Vec3d getVec3d() {
      double d = (float)Math.sqrt(this.doubleValue * this.doubleValue + this.doubleValue3 * this.doubleValue3 + this.doubleValue2 * this.doubleValue2);
      return d < 1.0E-4 ? new Vec3d(0.0, 0.0, 0.0) : new Vec3d(this.doubleValue / d, this.doubleValue3 / d, this.doubleValue2 / d);
   }

   public double getAmount() {
      return this.doubleValue2;
   }

   public double getAmount4() {
      return (float)Math.sqrt(this.doubleValue * this.doubleValue + this.doubleValue3 * this.doubleValue3 + this.doubleValue2 * this.doubleValue2);
   }

   public Vec3d computeVec3d4(Vec3d vec3d) {
      return new Vec3d(vec3d.doubleValue - this.doubleValue, vec3d.doubleValue3 - this.doubleValue3, vec3d.doubleValue2 - this.doubleValue2);
   }

   public Vec3d computeVec3d(float f) {
      float f2 = MathHelper.cos(f);
      float f3 = MathHelper.sin(f);
      double d = this.doubleValue;
      double d2 = this.doubleValue3 * f2 + this.doubleValue2 * f3;
      double d3 = this.doubleValue2 * f2 - this.doubleValue3 * f3;
      return new Vec3d(d, d2, d3);
   }

   public Vec3d(double d, double d2, double d3) {
      if (d == -0.0) {
         d = 0.0;
      }

      if (d2 == -0.0) {
         d2 = 0.0;
      }

      if (d3 == -0.0) {
         d3 = 0.0;
      }

      this.doubleValue = d;
      this.doubleValue3 = d2;
      this.doubleValue2 = d3;
   }

   public String toString() {
      return "(" + this.doubleValue + ", " + this.doubleValue3 + ", " + this.doubleValue2 + ")";
   }

   public Vec3d computeVec3d(Vec3d vec3d, double d) {
      double d2 = vec3d.doubleValue - this.doubleValue;
      double d3 = vec3d.doubleValue3 - this.doubleValue3;
      double d4 = vec3d.doubleValue2 - this.doubleValue2;
      if (d3 * d3 < 1.0E-7F) {
         return null;
      } else {
         double d5 = (d - this.doubleValue3) / d3;
         return d5 >= 0.0 && d5 <= 1.0
            ? new Vec3d(this.doubleValue + d2 * d5, this.doubleValue3 + d3 * d5, this.doubleValue2 + d4 * d5)
            : null;
      }
   }

   public Vec3d computeVec3d2(double d, double d2, double d3) {
      return new Vec3d(this.doubleValue + d, this.doubleValue3 + d2, this.doubleValue2 + d3);
   }

   public Vec3d computeVec3d2(float f) {
      float f2 = MathHelper.cos(f);
      float f3 = MathHelper.sin(f);
      double d = this.doubleValue * f2 + this.doubleValue2 * f3;
      double d2 = this.doubleValue3;
      double d3 = this.doubleValue2 * f2 - this.doubleValue * f3;
      return new Vec3d(d, d2, d3);
   }

   public double calculateAmount(Vec3d vec3d) {
      double d = vec3d.doubleValue - this.doubleValue;
      double d2 = vec3d.doubleValue3 - this.doubleValue3;
      double d3 = vec3d.doubleValue2 - this.doubleValue2;
      return (float)Math.sqrt(d * d + d2 * d2 + d3 * d3);
   }

   public double getAmount2() {
      return this.doubleValue3;
   }

   public Vec3d computeVec3d(Vec3d vec3d) {
      return this.computeVec3d2(vec3d.doubleValue, vec3d.doubleValue3, vec3d.doubleValue2);
   }

   public Vec3d computeVec3d(double d, double d2, double d3) {
      return this.computeVec3d2(-d, -d2, -d3);
   }

   public double calculateAmount2(Vec3d vec3d) {
      double d = vec3d.doubleValue - this.doubleValue;
      double d2 = vec3d.doubleValue3 - this.doubleValue3;
      double d3 = vec3d.doubleValue2 - this.doubleValue2;
      return d * d + d2 * d2 + d3 * d3;
   }

   public Vec3d computeVec3d3(Vec3d vec3d, double d) {
      double d2 = vec3d.doubleValue - this.doubleValue;
      double d3 = vec3d.doubleValue3 - this.doubleValue3;
      double d4 = vec3d.doubleValue2 - this.doubleValue2;
      if (d2 * d2 < 1.0E-7F) {
         return null;
      } else {
         double d5 = (d - this.doubleValue) / d2;
         return d5 >= 0.0 && d5 <= 1.0
            ? new Vec3d(this.doubleValue + d2 * d5, this.doubleValue3 + d3 * d5, this.doubleValue2 + d4 * d5)
            : null;
      }
   }

   public double getAmount3() {
      return this.doubleValue;
   }

   public Vec3d computeVec3d3(Vec3d vec3d) {
      return this.computeVec3d(vec3d.doubleValue, vec3d.doubleValue3, vec3d.doubleValue2);
   }

   public double calculateAmount3(Vec3d vec3d) {
      return this.doubleValue * vec3d.doubleValue + this.doubleValue3 * vec3d.doubleValue3 + this.doubleValue2 * vec3d.doubleValue2;
   }

   public Vec3d computeVec3d2(Vec3d vec3d) {
      return new Vec3d(
         this.doubleValue3 * vec3d.doubleValue2 - this.doubleValue2 * vec3d.doubleValue3,
         this.doubleValue2 * vec3d.doubleValue - this.doubleValue * vec3d.doubleValue2,
         this.doubleValue * vec3d.doubleValue3 - this.doubleValue3 * vec3d.doubleValue
      );
   }

   public Vec3d computeVec3d2(Vec3d vec3d, double d) {
      double d2 = vec3d.doubleValue - this.doubleValue;
      double d3 = vec3d.doubleValue3 - this.doubleValue3;
      double d4 = vec3d.doubleValue2 - this.doubleValue2;
      if (d4 * d4 < 1.0E-7F) {
         return null;
      } else {
         double d5 = (d - this.doubleValue2) / d4;
         return d5 >= 0.0 && d5 <= 1.0
            ? new Vec3d(this.doubleValue + d2 * d5, this.doubleValue3 + d3 * d5, this.doubleValue2 + d4 * d5)
            : null;
      }
   }
}
