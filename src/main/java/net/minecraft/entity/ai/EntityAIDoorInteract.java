package net.minecraft.entity.ai;

import net.minecraft.block.Block;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLiving;
import net.minecraft.pathfinding.PathEntity;
import net.minecraft.pathfinding.PathNavigateGround;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.util.BlockPos;

public abstract class EntityAIDoorInteract extends EntityAIBase {
   public boolean hasStoppedDoorInteraction;
   public BlockPos doorPosition = BlockPos.ORIGIN;
   public BlockDoor doorBlock;
   public EntityLiving theEntity;
   public float entityPositionX;
   public float entityPositionZ;

   @Override
   public boolean continueExecuting() {
      return !this.hasStoppedDoorInteraction;
   }

   private BlockDoor getBlockDoor(BlockPos blockPos) {
      Block block = this.theEntity.worldObj.getBlockState(blockPos).getBlock();
      return block instanceof BlockDoor && block.getMaterial() == Material.wood ? (BlockDoor)block : null;
   }

   public EntityAIDoorInteract(EntityLiving entityLiving) {
      this.theEntity = entityLiving;
      if (!(entityLiving.getNavigator() instanceof PathNavigateGround)) {
         throw new IllegalArgumentException("Unsupported mob type for DoorInteractGoal");
      }
   }

   @Override
   public void startExecuting() {
      this.hasStoppedDoorInteraction = false;
      this.entityPositionX = (float)(this.doorPosition.getX() + 0.5F - this.theEntity.posX);
      this.entityPositionZ = (float)(this.doorPosition.getZ() + 0.5F - this.theEntity.posZ);
   }

   @Override
   public boolean shouldExecute() {
      if (!this.theEntity.isCollidedHorizontally) {
         return false;
      } else {
         PathNavigateGround pathNavigateGround = (PathNavigateGround)this.theEntity.getNavigator();
         PathEntity path = pathNavigateGround.getPath();
         if (path != null && !path.isFinished() && pathNavigateGround.getEnterDoors()) {
            for (int i = 0; i < Math.min(path.getCurrentPathIndex() + 2, path.getCurrentPathLength()); i++) {
               PathPoint pathPoint = path.getPathPointFromIndex(i);
               this.doorPosition = new BlockPos(pathPoint.xCoord, pathPoint.yCoord + 1, pathPoint.zCoord);
               if (this.theEntity.getDistanceSq(this.doorPosition.getX(), this.theEntity.posY, this.doorPosition.getZ()) <= 2.25) {
                  this.doorBlock = this.getBlockDoor(this.doorPosition);
                  if (this.doorBlock != null) {
                     return true;
                  }
               }
            }

            this.doorPosition = new BlockPos(this.theEntity).up();
            this.doorBlock = this.getBlockDoor(this.doorPosition);
            return this.doorBlock != null;
         } else {
            return false;
         }
      }
   }

   @Override
   public void updateTask() {
      float f = (float)(this.doorPosition.getX() + 0.5F - this.theEntity.posX);
      float f2 = (float)(this.doorPosition.getZ() + 0.5F - this.theEntity.posZ);
      float f3 = this.entityPositionX * f + this.entityPositionZ * f2;
      if (f3 < 0.0F) {
         this.hasStoppedDoorInteraction = true;
      }
   }
}
