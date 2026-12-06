package net.minecraft.entity.ai;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityTameable;

public class EntityAIOwnerHurtByTarget extends EntityAITarget {
   private int timestamp;
   public EntityTameable theDefendingTameable;
   public EntityLivingBase theOwnerAttacker;

   @Override
   public boolean shouldExecute() {
      if (!this.theDefendingTameable.isTamed()) {
         return false;
      } else {
         EntityLivingBase owner = this.theDefendingTameable.getOwner();
         if (owner == null) {
            return false;
         } else {
            this.theOwnerAttacker = owner.getAITarget();
            int revengeTimer = owner.getRevengeTimer();
            return revengeTimer != this.timestamp
               && this.isSuitableTarget(this.theOwnerAttacker, false)
               && this.theDefendingTameable.shouldAttackEntity(this.theOwnerAttacker, owner);
         }
      }
   }

   public EntityAIOwnerHurtByTarget(EntityTameable taskOwner) {
      super(taskOwner, false);
      this.theDefendingTameable = taskOwner;
      this.setMutexBits(1);
   }

   @Override
   public void startExecuting() {
      this.taskOwner.setAttackTarget(this.theOwnerAttacker);
      EntityLivingBase owner = this.theDefendingTameable.getOwner();
      if (owner != null) {
         this.timestamp = owner.getRevengeTimer();
      }

      super.startExecuting();
   }
}
