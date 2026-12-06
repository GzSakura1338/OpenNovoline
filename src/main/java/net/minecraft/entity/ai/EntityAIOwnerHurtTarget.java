package net.minecraft.entity.ai;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityTameable;

public class EntityAIOwnerHurtTarget extends EntityAITarget {
   private int timestamp;
   public EntityTameable theEntityTameable;
   public EntityLivingBase theTarget;

   @Override
   public void startExecuting() {
      this.taskOwner.setAttackTarget(this.theTarget);
      EntityLivingBase owner = this.theEntityTameable.getOwner();
      if (owner != null) {
         this.timestamp = owner.getLastAttackerTime();
      }

      super.startExecuting();
   }

   @Override
   public boolean shouldExecute() {
      if (!this.theEntityTameable.isTamed()) {
         return false;
      } else {
         EntityLivingBase owner = this.theEntityTameable.getOwner();
         if (owner == null) {
            return false;
         } else {
            this.theTarget = owner.getLastAttacker();
            int lastAttackerTime = owner.getLastAttackerTime();
            return lastAttackerTime != this.timestamp && this.isSuitableTarget(this.theTarget, false) && this.theEntityTameable.shouldAttackEntity(this.theTarget, owner);
         }
      }
   }

   public EntityAIOwnerHurtTarget(EntityTameable taskOwner) {
      super(taskOwner, false);
      this.theEntityTameable = taskOwner;
      this.setMutexBits(1);
   }
}
