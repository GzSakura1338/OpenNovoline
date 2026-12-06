package net.minecraft.entity.ai;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityTameable;

public class EntityAISit extends EntityAIBase {
   private boolean isSitting;
   private EntityTameable theEntity;

   @Override
   public void resetTask() {
      this.theEntity.setSitting(false);
   }

   public void setSitting(boolean flag) {
      this.isSitting = flag;
   }

   @Override
   public boolean shouldExecute() {
      if (!this.theEntity.isTamed()) {
         return false;
      } else if (this.theEntity.isInWater()) {
         return false;
      } else if (!this.theEntity.onGround) {
         return false;
      } else {
         EntityLivingBase owner = this.theEntity.getOwner();
         return owner == null || (!(this.theEntity.getDistanceSqToEntity(owner) < 144.0) || owner.getAITarget() == null) && this.isSitting;
      }
   }

   public EntityAISit(EntityTameable theEntity) {
      this.theEntity = theEntity;
      this.setMutexBits(5);
   }

   @Override
   public void startExecuting() {
      this.theEntity.getNavigator().clearPathEntity();
      this.theEntity.setSitting(true);
   }
}
