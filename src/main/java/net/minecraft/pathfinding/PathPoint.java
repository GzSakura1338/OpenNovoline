package net.minecraft.pathfinding;

public class PathPoint {
   public float distanceToNext;
   public final int zCoord;
   public boolean visited;
   private final int hash;
   public float distanceToTarget;
   public final int xCoord;
   public int index = -1;
   public final int yCoord;
   public PathPoint previous;
   public float totalPathDistance;

   public String toString() {
      return this.xCoord + ", " + this.yCoord + ", " + this.zCoord;
   }

   public static int makeHash(int n, int n2, int n3) {
      return n2 & 0xFF | (n & 32767) << 8 | (n3 & 32767) << 24 | (n < 0 ? Integer.MIN_VALUE : 0) | (n3 < 0 ? 32768 : 0);
   }

   public boolean equals(Object object) {
      if (!(object instanceof PathPoint)) {
         return false;
      } else {
         PathPoint pathPoint = (PathPoint)object;
         return this.hash == pathPoint.hash && this.xCoord == pathPoint.xCoord && this.yCoord == pathPoint.yCoord && this.zCoord == pathPoint.zCoord;
      }
   }

   public float distanceTo(PathPoint pathPoint) {
      float f = pathPoint.xCoord - this.xCoord;
      float f2 = pathPoint.yCoord - this.yCoord;
      float f3 = pathPoint.zCoord - this.zCoord;
      return (float)Math.sqrt(f * f + f2 * f2 + f3 * f3);
   }

   public PathPoint(int n, int n2, int n3) {
      this.xCoord = n;
      this.yCoord = n2;
      this.zCoord = n3;
      this.hash = makeHash(n, n2, n3);
   }

   public float distanceToSquared(PathPoint pathPoint) {
      float f = pathPoint.xCoord - this.xCoord;
      float f2 = pathPoint.yCoord - this.yCoord;
      float f3 = pathPoint.zCoord - this.zCoord;
      return f * f + f2 * f2 + f3 * f3;
   }

   public int hashCode() {
      return this.hash;
   }

   public boolean isAssigned() {
      return this.index >= 0;
   }
}
