package net.minecraft.entity.ai;

import wtf.novoline.utils.Vec3d;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;

public class EntityAIMoveTowardsTarget extends EntityAIBase {
   private EntityLivingBase targetEntity;
   private double movePosX;
   private float maxTargetDistance;
   private double movePosZ;
   private double speed;
   private double movePosY;
   private EntityCreature theEntity;

   @Override
   public boolean continueExecuting() {
      return !this.theEntity.getNavigator().noPath()
         && this.targetEntity.isEntityAlive()
         && this.targetEntity.getDistanceSqToEntity(this.theEntity) < this.maxTargetDistance * this.maxTargetDistance;
   }

   public EntityAIMoveTowardsTarget(EntityCreature theEntity, double speed, float maxTargetDistance) {
      this.theEntity = theEntity;
      this.speed = speed;
      this.maxTargetDistance = maxTargetDistance;
      this.setMutexBits(1);
   }

   @Override
   public void resetTask() {
      this.targetEntity = null;
   }

   @Override
   public void startExecuting() {
      this.theEntity.getNavigator().tryMoveToXYZ(this.movePosX, this.movePosY, this.movePosZ, this.speed);
   }

   @Override
   public boolean shouldExecute() {
      this.targetEntity = this.theEntity.getAttackTarget();
      if (this.targetEntity == null) {
         return false;
      } else if (this.targetEntity.getDistanceSqToEntity(this.theEntity) > this.maxTargetDistance * this.maxTargetDistance) {
         return false;
      } else {
         Vec3d vec3d = RandomPositionGenerator.findRandomTargetBlockTowards(
            this.theEntity, 16, 7, new Vec3d(this.targetEntity.posX, this.targetEntity.posY, this.targetEntity.posZ)
         );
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
}
