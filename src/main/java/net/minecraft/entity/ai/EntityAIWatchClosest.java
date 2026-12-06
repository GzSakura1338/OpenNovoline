package net.minecraft.entity.ai;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;

public class EntityAIWatchClosest extends EntityAIBase {
   private float chance;
   public EntityLiving theWatcher;
   public Class<? extends Entity> watchedClass;
   public float maxDistanceForPlayer;
   public Entity closestEntity;
   private int lookTime;

   @Override
   public void resetTask() {
      this.closestEntity = null;
   }

   @Override
   public void updateTask() {
      this.theWatcher
         .getLookHelper()
         .setLookPosition(
            this.closestEntity.posX,
            this.closestEntity.posY + this.closestEntity.getEyeHeight(),
            this.closestEntity.posZ,
            10.0F,
            this.theWatcher.getVerticalFaceSpeed()
         );
      this.lookTime--;
   }

   @Override
   public boolean continueExecuting() {
      return this.closestEntity.isEntityAlive()
         && !(this.theWatcher.getDistanceSqToEntity(this.closestEntity) > this.maxDistanceForPlayer * this.maxDistanceForPlayer)
         && this.lookTime > 0;
   }

   public EntityAIWatchClosest(EntityLiving theWatcher, Class<? extends Entity> watchedClass, float maxDistanceForPlayer) {
      this.theWatcher = theWatcher;
      this.watchedClass = watchedClass;
      this.maxDistanceForPlayer = maxDistanceForPlayer;
      this.chance = 0.02F;
      this.setMutexBits(2);
   }

   public EntityAIWatchClosest(EntityLiving theWatcher, Class<? extends Entity> watchedClass, float maxDistanceForPlayer, float chance) {
      this.theWatcher = theWatcher;
      this.watchedClass = watchedClass;
      this.maxDistanceForPlayer = maxDistanceForPlayer;
      this.chance = chance;
      this.setMutexBits(2);
   }

   @Override
   public boolean shouldExecute() {
      if (this.theWatcher.getRNG().nextFloat() >= this.chance) {
         return false;
      } else {
         if (this.theWatcher.getAttackTarget() != null) {
            this.closestEntity = this.theWatcher.getAttackTarget();
         }

         if (this.watchedClass == EntityPlayer.class) {
            this.closestEntity = this.theWatcher.worldObj.getClosestPlayerToEntity(this.theWatcher, this.maxDistanceForPlayer);
         } else {
            this.closestEntity = this.theWatcher
               .worldObj
               .findNearestEntityWithinAABB(
                  this.watchedClass, this.theWatcher.getEntityBoundingBox().expand(this.maxDistanceForPlayer, 3.0, this.maxDistanceForPlayer), this.theWatcher
               );
         }

         return this.closestEntity != null;
      }
   }

   @Override
   public void startExecuting() {
      this.lookTime = 40 + this.theWatcher.getRNG().nextInt(40);
   }
}
