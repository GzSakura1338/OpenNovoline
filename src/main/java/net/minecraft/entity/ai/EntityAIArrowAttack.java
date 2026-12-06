package net.minecraft.entity.ai;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.util.MathHelper;

public class EntityAIArrowAttack extends EntityAIBase {
   private int seeTime;
   private double entityMoveSpeed;
   private final EntityLiving entityHost;
   private final IRangedAttackMob rangedAttackEntityHost;
   private float maxAttackDistance;
   private int minAttackTime;
   private EntityLivingBase attackTarget;
   private float attackRadius;
   private int rangedAttackTime = -1;
   private int maxRangedAttackTime;

   public EntityAIArrowAttack(IRangedAttackMob iRangedAttackMob, double d, int n, float f) {
      this(iRangedAttackMob, d, n, n, f);
   }

   @Override
   public boolean shouldExecute() {
      EntityLivingBase attackTarget = this.entityHost.getAttackTarget();
      if (attackTarget == null) {
         return false;
      } else {
         this.attackTarget = attackTarget;
         return true;
      }
   }

   @Override
   public void resetTask() {
      this.attackTarget = null;
      this.seeTime = 0;
      this.rangedAttackTime = -1;
   }

   @Override
   public boolean continueExecuting() {
      return this.shouldExecute() || !this.entityHost.getNavigator().noPath();
   }

   @Override
   public void updateTask() {
      double d = this.entityHost.getDistanceSq(this.attackTarget.posX, this.attackTarget.getEntityBoundingBox().minY, this.attackTarget.posZ);
      boolean flag = this.entityHost.getEntitySenses().canSee(this.attackTarget);
      if (flag) {
         this.seeTime++;
      } else {
         this.seeTime = 0;
      }

      if (d <= this.maxAttackDistance && this.seeTime >= 20) {
         this.entityHost.getNavigator().clearPathEntity();
      } else {
         this.entityHost.getNavigator().tryMoveToEntityLiving(this.attackTarget, this.entityMoveSpeed);
      }

      this.entityHost.getLookHelper().setLookPositionWithEntity(this.attackTarget, 30.0F, 30.0F);
      if (--this.rangedAttackTime == 0) {
         if (d > this.maxAttackDistance || !flag) {
            return;
         }

         float f = (float)Math.sqrt(d) / this.attackRadius;
         float f2 = MathHelper.clamp_float(f, 0.1F, 1.0F);
         this.rangedAttackEntityHost.attackEntityWithRangedAttack(this.attackTarget, f2);
         this.rangedAttackTime = MathHelper.floor_float(f * (this.maxRangedAttackTime - this.minAttackTime) + this.minAttackTime);
      } else if (this.rangedAttackTime < 0) {
         float f3 = (float)Math.sqrt(d) / this.attackRadius;
         this.rangedAttackTime = MathHelper.floor_float(f3 * (this.maxRangedAttackTime - this.minAttackTime) + this.minAttackTime);
      }
   }

   public EntityAIArrowAttack(IRangedAttackMob iRangedAttackMob, double d, int n, int n2, float f) {
      if (!(iRangedAttackMob instanceof EntityLivingBase)) {
         throw new IllegalArgumentException("ArrowAttackGoal requires Mob implements RangedAttackMob");
      } else {
         this.rangedAttackEntityHost = iRangedAttackMob;
         this.entityHost = (EntityLiving)iRangedAttackMob;
         this.entityMoveSpeed = d;
         this.minAttackTime = n;
         this.maxRangedAttackTime = n2;
         this.attackRadius = f;
         this.maxAttackDistance = f * f;
         this.setMutexBits(3);
      }
   }
}
