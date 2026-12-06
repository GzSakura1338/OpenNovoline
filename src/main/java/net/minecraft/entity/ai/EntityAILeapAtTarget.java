package net.minecraft.entity.ai;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;

public class EntityAILeapAtTarget extends EntityAIBase {
   public EntityLivingBase leapTarget;
   public float leapMotionY;
   public EntityLiving leaper;

   public EntityAILeapAtTarget(EntityLiving leaper, float leapMotionY) {
      this.leaper = leaper;
      this.leapMotionY = leapMotionY;
      this.setMutexBits(5);
   }

   @Override
   public boolean shouldExecute() {
      this.leapTarget = this.leaper.getAttackTarget();
      if (this.leapTarget == null) {
         return false;
      } else {
         double d = this.leaper.getDistanceSqToEntity(this.leapTarget);
         return d >= 4.0 && d <= 16.0 && this.leaper.onGround && this.leaper.getRNG().nextInt(5) == 0;
      }
   }

   @Override
   public void startExecuting() {
      double d = this.leapTarget.posX - this.leaper.posX;
      double d2 = this.leapTarget.posZ - this.leaper.posZ;
      float f = (float)Math.sqrt(d * d + d2 * d2);
      this.leaper.motionX = this.leaper.motionX + (d / f * 0.5 * 0.8F + this.leaper.motionX * 0.2F);
      this.leaper.motionZ = this.leaper.motionZ + (d2 / f * 0.5 * 0.8F + this.leaper.motionZ * 0.2F);
      this.leaper.motionY = this.leapMotionY;
   }

   @Override
   public boolean continueExecuting() {
      return !this.leaper.onGround;
   }
}
