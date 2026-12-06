package net.minecraft.pathfinding;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class PathNavigateClimber extends PathNavigateGround {
   private BlockPos targetPosition;

   @Override
   public PathEntity getPathToEntityLiving(Entity entity) {
      this.targetPosition = new BlockPos(entity);
      return super.getPathToEntityLiving(entity);
   }

   public PathNavigateClimber(EntityLiving entityLiving, World worldObj) {
      super(entityLiving, worldObj);
   }

   @Override
   public PathEntity getPathToPos(BlockPos blockPos) {
      this.targetPosition = blockPos;
      return super.getPathToPos(blockPos);
   }

   @Override
   public boolean tryMoveToEntityLiving(Entity entity, double d) {
      PathEntity pathEntity = this.getPathToEntityLiving(entity);
      if (pathEntity != null) {
         return this.setPath(pathEntity, d);
      } else {
         this.targetPosition = new BlockPos(entity);
         this.speed = d;
         return true;
      }
   }

   @Override
   public void onUpdateNavigation() {
      if (!this.noPath()) {
         super.onUpdateNavigation();
      } else if (this.targetPosition != null) {
         double d = this.theEntity.width * this.theEntity.width;
         if (!(this.theEntity.getDistanceSqToCenter(this.targetPosition) >= d)
            || !(this.theEntity.posY <= this.targetPosition.getY())
               && !(
                  this.theEntity
                        .getDistanceSqToCenter(
                           new BlockPos(this.targetPosition.getX(), MathHelper.floor_double(this.theEntity.posY), this.targetPosition.getZ())
                        )
                     >= d
               )) {
            this.targetPosition = null;
         } else {
            this.theEntity.getMoveHelper().setMoveTo(this.targetPosition.getX(), this.targetPosition.getY(), this.targetPosition.getZ(), this.speed);
         }
      }
   }
}
