package net.minecraft.util;

import com.google.common.base.Objects;

public class Vec3i implements Comparable<Vec3i> {
   public static final Vec3i NULL_VECTOR = new Vec3i(0, 0, 0);
   private final int z2;
   private final int y2;
   private final int x2;

   public double distanceSqToCenter(double d, double d2, double d3) {
      double d4 = this.getX() + 0.5 - d;
      double d5 = this.getY() + 0.5 - d2;
      double d6 = this.getZ() + 0.5 - d3;
      return d4 * d4 + d5 * d5 + d6 * d6;
   }

   public Vec3i(double d, double d2, double d3) {
      this(MathHelper.floor_double(d), MathHelper.floor_double(d2), MathHelper.floor_double(d3));
   }

   public int compareTo(Vec3i vec3i) {
      return this.getY() == vec3i.getY() ? (this.getZ() == vec3i.getZ() ? this.getX() - vec3i.getX() : this.getZ() - vec3i.getZ()) : this.getY() - vec3i.getY();
   }

   public double distanceSq(double d, double d2, double d3) {
      double d4 = this.getX() - d;
      double d5 = this.getY() - d2;
      double d6 = this.getZ() - d3;
      return d4 * d4 + d5 * d5 + d6 * d6;
   }

   public Vec3i(int x2, int y2, int z2) {
      this.x2 = x2;
      this.y2 = y2;
      this.z2 = z2;
   }

   public double distanceSq(Vec3i vec3i) {
      return this.distanceSq(vec3i.getX(), vec3i.getY(), vec3i.getZ());
   }

   public int getZ() {
      return this.z2;
   }

   public String toString() {
      return Objects.toStringHelper(this).add("x", this.getX()).add("y", this.getY()).add("z", this.getZ()).toString();
   }

   public boolean equals(Object object) {
      if (this == object) {
         return true;
      } else if (!(object instanceof Vec3i)) {
         return false;
      } else {
         Vec3i vec3i = (Vec3i)object;
         return this.getX() == vec3i.getX() && this.getY() == vec3i.getY() && this.getZ() == vec3i.getZ();
      }
   }

   public Vec3i crossProduct(Vec3i vec3i) {
      return new Vec3i(
         this.getY() * vec3i.getZ() - this.getZ() * vec3i.getY(),
         this.getZ() * vec3i.getX() - this.getX() * vec3i.getZ(),
         this.getX() * vec3i.getY() - this.getY() * vec3i.getX()
      );
   }

   public int getY() {
      return this.y2;
   }

   public int hashCode() {
      return (this.getY() + this.getZ() * 31) * 31 + this.getX();
   }

   public int getX() {
      return this.x2;
   }
}
