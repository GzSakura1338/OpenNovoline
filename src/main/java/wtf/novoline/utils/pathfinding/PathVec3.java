package wtf.novoline.utils.pathfinding;

import wtf.novoline.utils.Vec3d;

public class PathVec3 {
   private double doubleValue;
   private double doubleValue2;
   private double doubleValue3;

   public double getAmount() {
      return this.doubleValue2;
   }

   public void setAmount3(double d) {
      this.doubleValue3 = d;
   }

   public PathVec3 computePathVec3(PathVec3 pathVec3) {
      return this.computePathVec3(pathVec3.getAmount2(), pathVec3.getAmount(), pathVec3.getAmount3());
   }

   public double getAmount2() {
      return this.doubleValue;
   }

   public String toString() {
      return "[" + this.doubleValue + ";" + this.doubleValue2 + ";" + this.doubleValue3 + "]";
   }

   public PathVec3(double doubleValue, double doubleValue2, double doubleValue3) {
      this.doubleValue = doubleValue;
      this.doubleValue2 = doubleValue2;
      this.doubleValue3 = doubleValue3;
   }

   public double calculateAmount(PathVec3 pathVec3) {
      return Math.pow(pathVec3.doubleValue - this.doubleValue, 2.0)
         + Math.pow(pathVec3.doubleValue2 - this.doubleValue2, 2.0)
         + Math.pow(pathVec3.doubleValue3 - this.doubleValue3, 2.0);
   }

   public void setAmount(double d) {
      this.doubleValue = d;
   }

   public double getAmount3() {
      return this.doubleValue3;
   }

   public Vec3d getVec3d() {
      return new Vec3d(this.doubleValue, this.doubleValue2, this.doubleValue3);
   }

   public PathVec3 computePathVec3(double d, double d2, double d3) {
      return new PathVec3(this.doubleValue + d, this.doubleValue2 + d2, this.doubleValue3 + d3);
   }

   public void setAmount2(double d) {
      this.doubleValue2 = d;
   }

   public PathVec3 getPathVec3() {
      return new PathVec3(Math.floor(this.doubleValue), Math.floor(this.doubleValue2), Math.floor(this.doubleValue3));
   }
}
