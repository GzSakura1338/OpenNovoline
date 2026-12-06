package net.minecraft.world.pathfinder;

import net.minecraft.entity.Entity;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.util.IntHashMap;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;

public abstract class NodeProcessor {
   public int entitySizeZ;
   public IBlockAccess blockaccess;
   public int entitySizeY;
   public IntHashMap<PathPoint> pointMap = new IntHashMap<>();
   public int entitySizeX;

   public PathPoint openPoint(int n, int n2, int n3) {
      int n4 = PathPoint.makeHash(n, n2, n3);
      PathPoint pathPoint = this.pointMap.lookup(n4);
      if (pathPoint == null) {
         pathPoint = new PathPoint(n, n2, n3);
         this.pointMap.addKey(n4, pathPoint);
      }

      return pathPoint;
   }

   public void initProcessor(IBlockAccess iBlockAccess, Entity entity) {
      this.blockaccess = iBlockAccess;
      this.pointMap.clearMap();
      this.entitySizeX = MathHelper.floor_float(entity.width + 1.0F);
      this.entitySizeY = MathHelper.floor_float(entity.height + 1.0F);
      this.entitySizeZ = MathHelper.floor_float(entity.width + 1.0F);
   }

   public abstract PathPoint getPathPointTo(Entity entity);

   public abstract PathPoint getPathPointToCoords(Entity entity, double d, double d2, double d3);

   public abstract int findPathOptions(PathPoint[] pathPointArray, Entity entity, PathPoint pathPoint, PathPoint pathPoint2, float f);

   public void postProcess() {
   }
}
