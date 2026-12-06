package net.minecraft.pathfinding;

import wtf.novoline.utils.Vec3d;
import net.minecraft.entity.EntityLiving;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;
import net.minecraft.world.pathfinder.SwimNodeProcessor;

public class PathNavigateSwimmer extends PathNavigate {
   public PathNavigateSwimmer(EntityLiving entityLiving, World worldObj) {
      super(entityLiving, worldObj);
   }

   @Override
   public Vec3d getEntityPosition() {
      return new Vec3d(this.theEntity.posX, this.theEntity.posY + this.theEntity.height * 0.5, this.theEntity.posZ);
   }

   @Override
   public boolean canNavigate() {
      return this.isInLiquid();
   }

   @Override
   public void removeSunnyPath() {
      super.removeSunnyPath();
   }

   @Override
   public boolean isDirectPathBetweenPoints(Vec3d vec3d, Vec3d vec3d2, int n, int n2, int n3) {
      MovingObjectPosition movingObjectPosition = this.worldObj
         .rayTraceBlocks(vec3d, new Vec3d(vec3d2.doubleValue, vec3d2.doubleValue3 + this.theEntity.height * 0.5, vec3d2.doubleValue2), false, true, false);
      return movingObjectPosition == null || movingObjectPosition.typeOfHit == MovingObjectPosition.MovingObjectType.MISS;
   }

   @Override
   public PathFinder getPathFinder() {
      return new PathFinder(new SwimNodeProcessor());
   }

   @Override
   public void pathFollow() {
      Vec3d entityPosition = this.getEntityPosition();
      float f = this.theEntity.width * this.theEntity.width;
      int n = 6;
      if (entityPosition.calculateAmount2(this.currentPath.getVectorFromIndex(this.theEntity, this.currentPath.getCurrentPathIndex())) < f) {
         this.currentPath.incrementPathIndex();
      }

      for (int i = Math.min(this.currentPath.getCurrentPathIndex() + n, this.currentPath.getCurrentPathLength() - 1);
         i > this.currentPath.getCurrentPathIndex();
         i--
      ) {
         Vec3d vec3d = this.currentPath.getVectorFromIndex(this.theEntity, i);
         if (vec3d.calculateAmount2(entityPosition) <= 36.0 && this.isDirectPathBetweenPoints(entityPosition, vec3d, 0, 0, 0)) {
            this.currentPath.setCurrentPathIndex(i);
            break;
         }
      }

      this.checkForStuck(entityPosition);
   }
}
