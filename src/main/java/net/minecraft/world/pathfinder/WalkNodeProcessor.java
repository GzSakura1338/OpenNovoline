package net.minecraft.world.pathfinder;

import net.minecraft.block.Block;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.BlockFence;
import net.minecraft.block.BlockFenceGate;
import net.minecraft.block.BlockRailBase;
import net.minecraft.block.BlockWall;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;

public class WalkNodeProcessor extends NodeProcessor {
   private boolean canBreakDoors;
   private boolean avoidsWater;
   private boolean canEnterDoors;
   private boolean shouldAvoidWater;
   private boolean canSwim;

   @Override
   public int findPathOptions(PathPoint[] pathPointArray, Entity entity, PathPoint pathPoint, PathPoint pathPoint2, float f) {
      int n = 0;
      int n2 = 0;
      if (this.getVerticalOffset(entity, pathPoint.xCoord, pathPoint.yCoord + 1, pathPoint.zCoord) == 1) {
         n2 = 1;
      }

      PathPoint pathPoint3 = this.getSafePoint(entity, pathPoint.xCoord, pathPoint.yCoord, pathPoint.zCoord + 1, n2);
      PathPoint pathPoint4 = this.getSafePoint(entity, pathPoint.xCoord - 1, pathPoint.yCoord, pathPoint.zCoord, n2);
      PathPoint pathPoint5 = this.getSafePoint(entity, pathPoint.xCoord + 1, pathPoint.yCoord, pathPoint.zCoord, n2);
      PathPoint pathPoint6 = this.getSafePoint(entity, pathPoint.xCoord, pathPoint.yCoord, pathPoint.zCoord - 1, n2);
      if (pathPoint3 != null && !pathPoint3.visited && pathPoint3.distanceTo(pathPoint2) < f) {
         pathPointArray[n++] = pathPoint3;
      }

      if (pathPoint4 != null && !pathPoint4.visited && pathPoint4.distanceTo(pathPoint2) < f) {
         pathPointArray[n++] = pathPoint4;
      }

      if (pathPoint5 != null && !pathPoint5.visited && pathPoint5.distanceTo(pathPoint2) < f) {
         pathPointArray[n++] = pathPoint5;
      }

      if (pathPoint6 != null && !pathPoint6.visited && pathPoint6.distanceTo(pathPoint2) < f) {
         pathPointArray[n++] = pathPoint6;
      }

      return n;
   }

   public static int getPathableStatus(
      IBlockAccess iBlockAccess, Entity entity, int n, int n2, int n3, int n4, int n5, int n6, boolean flag, boolean flag2, boolean flag3
   ) {
      boolean flag4 = false;
      BlockPos blockPos = new BlockPos(entity);
      BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

      for (int i = n; i < n + n4; i++) {
         for (int j = n2; j < n2 + n5; j++) {
            for (int k = n3; k < n3 + n6; k++) {
               mutableBlockPos.set(i, j, k);
               Block block = iBlockAccess.getBlockState(mutableBlockPos).getBlock();
               if (block.getMaterial() != Material.air) {
                  if (block == Blocks.trapdoor || block == Blocks.iron_trapdoor) {
                     flag4 = true;
                  } else if (block != Blocks.flowing_water && block != Blocks.water) {
                     if (!flag3 && block instanceof BlockDoor && block.getMaterial() == Material.wood) {
                        return 0;
                     }
                  } else {
                     if (flag) {
                        return -1;
                     }

                     flag4 = true;
                  }

                  if (entity.worldObj.getBlockState(mutableBlockPos).getBlock() instanceof BlockRailBase) {
                     if (!(entity.worldObj.getBlockState(blockPos).getBlock() instanceof BlockRailBase)
                        && !(entity.worldObj.getBlockState(blockPos.down()).getBlock() instanceof BlockRailBase)) {
                        return -3;
                     }
                  } else if (!block.isPassable(iBlockAccess, mutableBlockPos) && (!flag2 || !(block instanceof BlockDoor) || block.getMaterial() != Material.wood)) {
                     if (block instanceof BlockFence || block instanceof BlockFenceGate || block instanceof BlockWall) {
                        return -3;
                     }

                     if (block == Blocks.trapdoor || block == Blocks.iron_trapdoor) {
                        return -4;
                     }

                     Material material = block.getMaterial();
                     if (material != Material.lava) {
                        return 0;
                     }

                     if (!entity.isInLava()) {
                        return -2;
                     }
                  }
               }
            }
         }
      }

      return flag4 ? 2 : 1;
   }

   @Override
   public PathPoint getPathPointTo(Entity entity) {
      int n;
      if (this.canSwim && entity.isInWater()) {
         n = (int)entity.getEntityBoundingBox().minY;
         BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos(MathHelper.floor_double(entity.posX), n, MathHelper.floor_double(entity.posZ));

         for (Block block = this.blockaccess.getBlockState(mutableBlockPos).getBlock();
            block == Blocks.flowing_water || block == Blocks.water;
            block = this.blockaccess.getBlockState(mutableBlockPos).getBlock()
         ) {
            mutableBlockPos.set(MathHelper.floor_double(entity.posX), ++n, MathHelper.floor_double(entity.posZ));
         }

         this.avoidsWater = false;
      } else {
         n = MathHelper.floor_double(entity.getEntityBoundingBox().minY + 0.5);
      }

      return this.openPoint(MathHelper.floor_double(entity.getEntityBoundingBox().minX), n, MathHelper.floor_double(entity.getEntityBoundingBox().minZ));
   }

   public boolean getEnterDoors() {
      return this.canEnterDoors;
   }

   @Override
   public void initProcessor(IBlockAccess iBlockAccess, Entity entity) {
      super.initProcessor(iBlockAccess, entity);
      this.shouldAvoidWater = this.avoidsWater;
   }

   public void setEnterDoors(boolean flag) {
      this.canEnterDoors = flag;
   }

   public void setAvoidsWater(boolean flag) {
      this.avoidsWater = flag;
   }

   public void setCanSwim(boolean flag) {
      this.canSwim = flag;
   }

   public boolean getCanSwim() {
      return this.canSwim;
   }

   public boolean getAvoidsWater() {
      return this.avoidsWater;
   }

   private int getVerticalOffset(Entity entity, int n, int n2, int n3) {
      return getPathableStatus(
         this.blockaccess,
         entity,
         n,
         n2,
         n3,
         this.entitySizeX,
         this.entitySizeY,
         this.entitySizeZ,
         this.avoidsWater,
         this.canBreakDoors,
         this.canEnterDoors
      );
   }

   public void setBreakDoors(boolean flag) {
      this.canBreakDoors = flag;
   }

   @Override
   public PathPoint getPathPointToCoords(Entity entity, double d, double d2, double d3) {
      return this.openPoint(MathHelper.floor_double(d - entity.width / 2.0F), MathHelper.floor_double(d2), MathHelper.floor_double(d3 - entity.width / 2.0F));
   }

   private PathPoint getSafePoint(Entity entity, int n, int n2, int n3, int n4) {
      PathPoint pathPoint = null;
      int n5 = this.getVerticalOffset(entity, n, n2, n3);
      if (n5 == 2) {
         return this.openPoint(n, n2, n3);
      } else {
         if (n5 == 1) {
            pathPoint = this.openPoint(n, n2, n3);
         }

         if (pathPoint == null && n4 > 0 && n5 != -3 && n5 != -4 && this.getVerticalOffset(entity, n, n2 + n4, n3) == 1) {
            pathPoint = this.openPoint(n, n2 + n4, n3);
            n2 += n4;
         }

         if (pathPoint != null) {
            int n6 = 0;

            int n7;
            for (n7 = 0; n2 > 0; pathPoint = this.openPoint(n, n2, n3)) {
               n7 = this.getVerticalOffset(entity, n, n2 - 1, n3);
               if (this.avoidsWater && n7 == -1) {
                  return null;
               }

               if (n7 != 1) {
                  break;
               }

               if (n6++ >= entity.getMaxFallHeight()) {
                  return null;
               }

               if (--n2 <= 0) {
                  return null;
               }
            }

            if (n7 == -2) {
               return null;
            }
         }

         return pathPoint;
      }
   }

   @Override
   public void postProcess() {
      super.postProcess();
      this.avoidsWater = this.shouldAvoidWater;
   }
}
