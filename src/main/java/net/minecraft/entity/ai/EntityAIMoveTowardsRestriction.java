package net.minecraft.entity.ai;

import wtf.novoline.utils.Vec3d;
import net.minecraft.entity.EntityCreature;
import net.minecraft.util.BlockPos;

public class EntityAIMoveTowardsRestriction extends EntityAIBase {
   private double movePosX;
   private EntityCreature theEntity;
   private double movePosZ;
   private double movePosY;
   private double movementSpeed;

   @Override
   public boolean shouldExecute() {
      if (this.theEntity.isWithinHomeDistanceCurrentPosition()) {
         return false;
      } else {
         BlockPos homePosition = this.theEntity.getHomePosition();
         Vec3d vec3d = RandomPositionGenerator.findRandomTargetBlockTowards(this.theEntity, 16, 7, new Vec3d(homePosition.getX(), homePosition.getY(), homePosition.getZ()));
         if (vec3d == null) {
            return false;
         } else {
            this.movePosX = vec3d.doubleValue;
            this.movePosY = vec3d.doubleValue3;
            this.movePosZ = vec3d.doubleValue2;
            return true;
         }
      }
   }

   public EntityAIMoveTowardsRestriction(EntityCreature theEntity, double movementSpeed) {
      this.theEntity = theEntity;
      this.movementSpeed = movementSpeed;
      this.setMutexBits(1);
   }

   @Override
   public void startExecuting() {
      this.theEntity.getNavigator().tryMoveToXYZ(this.movePosX, this.movePosY, this.movePosZ, this.movementSpeed);
   }

   @Override
   public boolean continueExecuting() {
      return !this.theEntity.getNavigator().noPath();
   }
}
