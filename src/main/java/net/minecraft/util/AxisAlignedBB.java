package net.minecraft.util;

import wtf.novoline.utils.Vec3d;

public class AxisAlignedBB {
   public final double minY;
   public final double minX;
   public final double maxY;
   public final double maxX;
   public final double minZ;
   public final double maxZ;

   public AxisAlignedBB contract(double d, double d2, double d3) {
      double d4 = this.minX + d;
      double d5 = this.minY + d2;
      double d6 = this.minZ + d3;
      double d7 = this.maxX - d;
      double d8 = this.maxY - d2;
      double d9 = this.maxZ - d3;
      return new AxisAlignedBB(d4, d5, d6, d7, d8, d9);
   }

   private boolean checkVec3d3(Vec3d vec3d) {
      return vec3d == null
         || !(vec3d.doubleValue >= this.minX)
         || !(vec3d.doubleValue <= this.maxX)
         || !(vec3d.doubleValue2 >= this.minZ)
         || !(vec3d.doubleValue2 <= this.maxZ);
   }

   public boolean hasNaN() {
      return Double.isNaN(this.minX)
         || Double.isNaN(this.minY)
         || Double.isNaN(this.minZ)
         || Double.isNaN(this.maxX)
         || Double.isNaN(this.maxY)
         || Double.isNaN(this.maxZ);
   }

   public AxisAlignedBB offset(double d, double d2, double d3) {
      return new AxisAlignedBB(this.minX + d, this.minY + d2, this.minZ + d3, this.maxX + d, this.maxY + d2, this.maxZ + d3);
   }

   public AxisAlignedBB union(AxisAlignedBB axisAlignedBB) {
      double d = Math.min(this.minX, axisAlignedBB.minX);
      double d2 = Math.min(this.minY, axisAlignedBB.minY);
      double d3 = Math.min(this.minZ, axisAlignedBB.minZ);
      double d4 = Math.max(this.maxX, axisAlignedBB.maxX);
      double d5 = Math.max(this.maxY, axisAlignedBB.maxY);
      double d6 = Math.max(this.maxZ, axisAlignedBB.maxZ);
      return new AxisAlignedBB(d, d2, d3, d4, d5, d6);
   }

   public AxisAlignedBB(double d, double d2, double d3, double d4, double d5, double d6) {
      this.minX = Math.min(d, d4);
      this.minY = Math.min(d2, d5);
      this.minZ = Math.min(d3, d6);
      this.maxX = Math.max(d, d4);
      this.maxY = Math.max(d2, d5);
      this.maxZ = Math.max(d3, d6);
   }

   public boolean intersectsWith(AxisAlignedBB axisAlignedBB) {
      return axisAlignedBB.maxX > this.minX && axisAlignedBB.minX < this.maxX && axisAlignedBB.maxY > this.minY && axisAlignedBB.minY < this.maxY && axisAlignedBB.maxZ > this.minZ && axisAlignedBB.minZ < this.maxZ;
   }

   public double getAverageEdgeLength() {
      double d = this.maxX - this.minX;
      double d2 = this.maxY - this.minY;
      double d3 = this.maxZ - this.minZ;
      return (d + d2 + d3) / 3.0;
   }

   private boolean checkVec3d(Vec3d vec3d) {
      return vec3d == null
         || !(vec3d.doubleValue >= this.minX)
         || !(vec3d.doubleValue <= this.maxX)
         || !(vec3d.doubleValue3 >= this.minY)
         || !(vec3d.doubleValue3 <= this.maxY);
   }

   public AxisAlignedBB addCoord(double d, double d2, double d3) {
      double d4 = this.minX;
      double d5 = this.minY;
      double d6 = this.minZ;
      double d7 = this.maxX;
      double d8 = this.maxY;
      double d9 = this.maxZ;
      if (d < 0.0) {
         d4 += d;
      } else if (d > 0.0) {
         d7 += d;
      }

      if (d2 < 0.0) {
         d5 += d2;
      } else if (d2 > 0.0) {
         d8 += d2;
      }

      if (d3 < 0.0) {
         d6 += d3;
      } else if (d3 > 0.0) {
         d9 += d3;
      }

      return new AxisAlignedBB(d4, d5, d6, d7, d8, d9);
   }

   public double calculateXOffset(AxisAlignedBB axisAlignedBB, double d) {
      if (axisAlignedBB.maxY > this.minY && axisAlignedBB.minY < this.maxY && axisAlignedBB.maxZ > this.minZ && axisAlignedBB.minZ < this.maxZ) {
         if (d > 0.0 && axisAlignedBB.maxX <= this.minX) {
            double d2 = this.minX - axisAlignedBB.maxX;
            if (d2 < d) {
               d = d2;
            }
         } else if (d < 0.0 && axisAlignedBB.minX >= this.maxX) {
            double d3 = this.maxX - axisAlignedBB.minX;
            if (d3 > d) {
               d = d3;
            }
         }
      }

      return d;
   }

   private boolean checkVec3d2(Vec3d vec3d) {
      return vec3d == null
         || !(vec3d.doubleValue3 >= this.minY)
         || !(vec3d.doubleValue3 <= this.maxY)
         || !(vec3d.doubleValue2 >= this.minZ)
         || !(vec3d.doubleValue2 <= this.maxZ);
   }

   public MovingObjectPosition calculateIntercept(Vec3d vec3d, Vec3d vec3d2) {
      Vec3d vec3d3 = vec3d.computeVec3d3(vec3d2, this.minX);
      Vec3d vec3d4 = vec3d.computeVec3d3(vec3d2, this.maxX);
      Vec3d vec3d5 = vec3d.computeVec3d(vec3d2, this.minY);
      Vec3d vec3d6 = vec3d.computeVec3d(vec3d2, this.maxY);
      Vec3d vec3d7 = vec3d.computeVec3d2(vec3d2, this.minZ);
      Vec3d vec3d8 = vec3d.computeVec3d2(vec3d2, this.maxZ);
      if (this.checkVec3d2(vec3d3)) {
         vec3d3 = null;
      }

      if (this.checkVec3d2(vec3d4)) {
         vec3d4 = null;
      }

      if (this.checkVec3d3(vec3d5)) {
         vec3d5 = null;
      }

      if (this.checkVec3d3(vec3d6)) {
         vec3d6 = null;
      }

      if (this.checkVec3d(vec3d7)) {
         vec3d7 = null;
      }

      if (this.checkVec3d(vec3d8)) {
         vec3d8 = null;
      }

      Vec3d vec3d9 = null;
      if (vec3d3 != null) {
         vec3d9 = vec3d3;
      }

      if (vec3d4 != null && (vec3d9 == null || vec3d.calculateAmount2(vec3d4) < vec3d.calculateAmount2(vec3d9))) {
         vec3d9 = vec3d4;
      }

      if (vec3d5 != null && (vec3d9 == null || vec3d.calculateAmount2(vec3d5) < vec3d.calculateAmount2(vec3d9))) {
         vec3d9 = vec3d5;
      }

      if (vec3d6 != null && (vec3d9 == null || vec3d.calculateAmount2(vec3d6) < vec3d.calculateAmount2(vec3d9))) {
         vec3d9 = vec3d6;
      }

      if (vec3d7 != null && (vec3d9 == null || vec3d.calculateAmount2(vec3d7) < vec3d.calculateAmount2(vec3d9))) {
         vec3d9 = vec3d7;
      }

      if (vec3d8 != null && (vec3d9 == null || vec3d.calculateAmount2(vec3d8) < vec3d.calculateAmount2(vec3d9))) {
         vec3d9 = vec3d8;
      }

      if (vec3d9 == null) {
         return null;
      } else {
         EnumFacing enumFacing;
         if (vec3d9 == vec3d3) {
            enumFacing = EnumFacing.WEST;
         } else if (vec3d9 == vec3d4) {
            enumFacing = EnumFacing.EAST;
         } else if (vec3d9 == vec3d5) {
            enumFacing = EnumFacing.DOWN;
         } else if (vec3d9 == vec3d6) {
            enumFacing = EnumFacing.UP;
         } else if (vec3d9 == vec3d7) {
            enumFacing = EnumFacing.NORTH;
         } else {
            enumFacing = EnumFacing.SOUTH;
         }

         return new MovingObjectPosition(vec3d9, enumFacing);
      }
   }

   public boolean isVecInside(Vec3d vec3d) {
      return vec3d.doubleValue > this.minX
         && vec3d.doubleValue < this.maxX
         && vec3d.doubleValue3 > this.minY
         && vec3d.doubleValue3 < this.maxY
         && vec3d.doubleValue2 > this.minZ
         && vec3d.doubleValue2 < this.maxZ;
   }

   public AxisAlignedBB expand(double d, double d2, double d3) {
      double d4 = this.minX - d;
      double d5 = this.minY - d2;
      double d6 = this.minZ - d3;
      double d7 = this.maxX + d;
      double d8 = this.maxY + d2;
      double d9 = this.maxZ + d3;
      return new AxisAlignedBB(d4, d5, d6, d7, d8, d9);
   }

   public static AxisAlignedBB fromBounds(double d, double d2, double d3, double d4, double d5, double d6) {
      double d7 = Math.min(d, d4);
      double d8 = Math.min(d2, d5);
      double d9 = Math.min(d3, d6);
      double d10 = Math.max(d, d4);
      double d11 = Math.max(d2, d5);
      double d12 = Math.max(d3, d6);
      return new AxisAlignedBB(d7, d8, d9, d10, d11, d12);
   }

   public String toString() {
      return "box[" + this.minX + ", " + this.minY + ", " + this.minZ + " -> " + this.maxX + ", " + this.maxY + ", " + this.maxZ + "]";
   }

   public AxisAlignedBB(BlockPos blockPos, BlockPos blockPos2) {
      this.minX = blockPos.getX();
      this.minY = blockPos.getY();
      this.minZ = blockPos.getZ();
      this.maxX = blockPos2.getX();
      this.maxY = blockPos2.getY();
      this.maxZ = blockPos2.getZ();
   }

   public double calculateYOffset(AxisAlignedBB axisAlignedBB, double d) {
      if (axisAlignedBB.maxX > this.minX && axisAlignedBB.minX < this.maxX && axisAlignedBB.maxZ > this.minZ && axisAlignedBB.minZ < this.maxZ) {
         if (d > 0.0 && axisAlignedBB.maxY <= this.minY) {
            double d2 = this.minY - axisAlignedBB.maxY;
            if (d2 < d) {
               d = d2;
            }
         } else if (d < 0.0 && axisAlignedBB.minY >= this.maxY) {
            double d3 = this.maxY - axisAlignedBB.minY;
            if (d3 > d) {
               d = d3;
            }
         }
      }

      return d;
   }

   public double calculateZOffset(AxisAlignedBB axisAlignedBB, double d) {
      if (axisAlignedBB.maxX > this.minX && axisAlignedBB.minX < this.maxX && axisAlignedBB.maxY > this.minY && axisAlignedBB.minY < this.maxY) {
         if (d > 0.0 && axisAlignedBB.maxZ <= this.minZ) {
            double d2 = this.minZ - axisAlignedBB.maxZ;
            if (d2 < d) {
               d = d2;
            }
         } else if (d < 0.0 && axisAlignedBB.minZ >= this.maxZ) {
            double d3 = this.maxZ - axisAlignedBB.minZ;
            if (d3 > d) {
               d = d3;
            }
         }
      }

      return d;
   }
}
