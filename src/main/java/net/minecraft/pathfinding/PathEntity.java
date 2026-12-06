package net.minecraft.pathfinding;

import wtf.novoline.utils.Vec3d;
import net.minecraft.entity.Entity;

public class PathEntity {
   private final PathPoint[] points;
   private int currentPathIndex;
   private int pathLength;

   public int getCurrentPathIndex() {
      return this.currentPathIndex;
   }

   public PathEntity(PathPoint[] pathPointArray) {
      this.points = pathPointArray;
      this.pathLength = pathPointArray.length;
   }

   public void incrementPathIndex() {
      this.currentPathIndex++;
   }

   public PathPoint getFinalPathPoint() {
      return this.pathLength > 0 ? this.points[this.pathLength - 1] : null;
   }

   public boolean isSamePath(PathEntity pathEntity) {
      if (pathEntity == null) {
         return false;
      } else if (pathEntity.points.length != this.points.length) {
         return false;
      } else {
         for (int i = 0; i < this.points.length; i++) {
            if (this.points[i].xCoord != pathEntity.points[i].xCoord
               || this.points[i].yCoord != pathEntity.points[i].yCoord
               || this.points[i].zCoord != pathEntity.points[i].zCoord) {
               return false;
            }
         }

         return true;
      }
   }

   public PathPoint getPathPointFromIndex(int n) {
      return this.points[n];
   }

   public Vec3d getPosition(Entity entity) {
      return this.getVectorFromIndex(entity, this.currentPathIndex);
   }

   public boolean isFinished() {
      return this.currentPathIndex >= this.pathLength;
   }

   public void setCurrentPathIndex(int n) {
      this.currentPathIndex = n;
   }

   public int getCurrentPathLength() {
      return this.pathLength;
   }

   public Vec3d getVectorFromIndex(Entity entity, int n) {
      double d = this.points[n].xCoord + (int)(entity.width + 1.0F) * 0.5;
      double d2 = this.points[n].yCoord;
      double d3 = this.points[n].zCoord + (int)(entity.width + 1.0F) * 0.5;
      return new Vec3d(d, d2, d3);
   }

   public boolean isDestinationSame(Vec3d vec3d) {
      PathPoint finalPathPoint = this.getFinalPathPoint();
      return finalPathPoint != null && finalPathPoint.xCoord == (int)vec3d.doubleValue && finalPathPoint.zCoord == (int)vec3d.doubleValue2;
   }

   public void setCurrentPathLength(int n) {
      this.pathLength = n;
   }
}
