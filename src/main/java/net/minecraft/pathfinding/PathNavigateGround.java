package net.minecraft.pathfinding;

import wtf.novoline.utils.Vec3d;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.pathfinder.WalkNodeProcessor;

public class PathNavigateGround extends PathNavigate {
   public WalkNodeProcessor nodeProcessor;
   private boolean shouldAvoidSun;

   public boolean getEnterDoors() {
      return this.nodeProcessor.getEnterDoors();
   }

   @Override
   public boolean canNavigate() {
      return this.theEntity.onGround
         || this.getCanSwim() && this.isInLiquid()
         || this.theEntity.isRiding() && this.theEntity instanceof EntityZombie && this.theEntity.ridingEntity instanceof EntityChicken;
   }

   public void setBreakDoors(boolean flag) {
      this.nodeProcessor.setBreakDoors(flag);
   }

   public boolean getAvoidsWater() {
      return this.nodeProcessor.getAvoidsWater();
   }

   private boolean isSafeToStandAt(int n, int n2, int n3, int n4, int n5, int n6, Vec3d vec3d, double d, double d2) {
      int n7 = n - n4 / 2;
      int n8 = n3 - n6 / 2;
      if (!this.isPositionClear(n7, n2, n8, n4, n5, n6, vec3d, d, d2)) {
         return false;
      } else {
         for (int i = n7; i < n7 + n4; i++) {
            for (int j = n8; j < n8 + n6; j++) {
               double d3 = i + 0.5 - vec3d.doubleValue;
               double d4 = j + 0.5 - vec3d.doubleValue2;
               if (d3 * d + d4 * d2 >= 0.0) {
                  Block block = this.worldObj.getBlockState(new BlockPos(i, n2 - 1, j)).getBlock();
                  Material material = block.getMaterial();
                  if (material == Material.air) {
                     return false;
                  }

                  if (material == Material.water && !this.theEntity.isInWater()) {
                     return false;
                  }

                  if (material == Material.lava) {
                     return false;
                  }
               }
            }
         }

         return true;
      }
   }

   @Override
   public PathFinder getPathFinder() {
      this.nodeProcessor = new WalkNodeProcessor();
      this.nodeProcessor.setEnterDoors(true);
      return new PathFinder(this.nodeProcessor);
   }

   @Override
   public void removeSunnyPath() {
      super.removeSunnyPath();
      if (this.shouldAvoidSun) {
         if (this.worldObj
            .canSeeSky(
               new BlockPos(
                  MathHelper.floor_double(this.theEntity.posX),
                  (int)(this.theEntity.getEntityBoundingBox().minY + 0.5),
                  MathHelper.floor_double(this.theEntity.posZ)
               )
            )) {
            return;
         }

         for (int i = 0; i < this.currentPath.getCurrentPathLength(); i++) {
            PathPoint pathPoint = this.currentPath.getPathPointFromIndex(i);
            if (this.worldObj.canSeeSky(new BlockPos(pathPoint.xCoord, pathPoint.yCoord, pathPoint.zCoord))) {
               this.currentPath.setCurrentPathLength(i - 1);
               return;
            }
         }
      }
   }

   public void setAvoidSun(boolean flag) {
      this.shouldAvoidSun = flag;
   }

   private boolean isPositionClear(int n, int n2, int n3, int n4, int n5, int n6, Vec3d vec3d, double d, double d2) {
      for (BlockPos blockPos : BlockPos.getAllInBox(new BlockPos(n, n2, n3), new BlockPos(n + n4 - 1, n2 + n5 - 1, n3 + n6 - 1))) {
         double d3 = blockPos.getX() + 0.5 - vec3d.doubleValue;
         double d4 = blockPos.getZ() + 0.5 - vec3d.doubleValue2;
         if (d3 * d + d4 * d2 >= 0.0) {
            Block block = this.worldObj.getBlockState(blockPos).getBlock();
            if (!block.isPassable(this.worldObj, blockPos)) {
               return false;
            }
         }
      }

      return true;
   }

   @Override
   public boolean isDirectPathBetweenPoints(Vec3d vec3d, Vec3d vec3d2, int n, int n2, int n3) {
      int n4 = MathHelper.floor_double(vec3d.doubleValue);
      int n5 = MathHelper.floor_double(vec3d.doubleValue2);
      double d = vec3d2.doubleValue - vec3d.doubleValue;
      double d2 = vec3d2.doubleValue2 - vec3d.doubleValue2;
      double d3 = d * d + d2 * d2;
      if (d3 < 1.0E-8) {
         return false;
      } else {
         double d4 = 1.0 / Math.sqrt(d3);
         d *= d4;
         d2 *= d4;
         n += 2;
         n3 += 2;
         if (!this.isSafeToStandAt(n4, (int)vec3d.doubleValue3, n5, n, n2, n3, vec3d, d, d2)) {
            return false;
         } else {
            n -= 2;
            n3 -= 2;
            double d5 = 1.0 / Math.abs(d);
            double d6 = 1.0 / Math.abs(d2);
            double d7 = n4 * 1 - vec3d.doubleValue;
            double d8 = n5 * 1 - vec3d.doubleValue2;
            if (d >= 0.0) {
               d7++;
            }

            if (d2 >= 0.0) {
               d8++;
            }

            d7 /= d;
            d8 /= d2;
            int n6 = d < 0.0 ? -1 : 1;
            int n7 = d2 < 0.0 ? -1 : 1;
            int n8 = MathHelper.floor_double(vec3d2.doubleValue);
            int n9 = MathHelper.floor_double(vec3d2.doubleValue2);
            int n10 = n8 - n4;
            int n11 = n9 - n5;

            while (n10 * n6 > 0 || n11 * n7 > 0) {
               if (d7 < d8) {
                  d7 += d5;
                  n4 += n6;
                  n10 = n8 - n4;
               } else {
                  d8 += d6;
                  n5 += n7;
                  n11 = n9 - n5;
               }

               if (!this.isSafeToStandAt(n4, (int)vec3d.doubleValue3, n5, n, n2, n3, vec3d, d, d2)) {
                  return false;
               }
            }

            return true;
         }
      }
   }

   @Override
   public Vec3d getEntityPosition() {
      return new Vec3d(this.theEntity.posX, this.getPathablePosY(), this.theEntity.posZ);
   }

   public PathNavigateGround(EntityLiving entityLiving, World worldObj) {
      super(entityLiving, worldObj);
   }

   public void setCanSwim(boolean flag) {
      this.nodeProcessor.setCanSwim(flag);
   }

   private int getPathablePosY() {
      if (this.theEntity.isInWater() && this.getCanSwim()) {
         int n = (int)this.theEntity.getEntityBoundingBox().minY;
         Block block = this.worldObj
            .getBlockState(new BlockPos(MathHelper.floor_double(this.theEntity.posX), n, MathHelper.floor_double(this.theEntity.posZ)))
            .getBlock();
         int n2 = 0;

         while (block == Blocks.flowing_water || block == Blocks.water) {
            block = this.worldObj
               .getBlockState(new BlockPos(MathHelper.floor_double(this.theEntity.posX), ++n, MathHelper.floor_double(this.theEntity.posZ)))
               .getBlock();
            if (++n2 > 16) {
               return (int)this.theEntity.getEntityBoundingBox().minY;
            }
         }

         return n;
      } else {
         return (int)(this.theEntity.getEntityBoundingBox().minY + 0.5);
      }
   }

   public void setAvoidsWater(boolean flag) {
      this.nodeProcessor.setAvoidsWater(flag);
   }

   public void setEnterDoors(boolean flag) {
      this.nodeProcessor.setEnterDoors(flag);
   }

   public boolean getCanSwim() {
      return this.nodeProcessor.getCanSwim();
   }
}
