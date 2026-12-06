package net.minecraft.entity.ai;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.pathfinding.PathEntity;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class EntityAIAttackOnCollide extends EntityAIBase {
   private double targetZ;
   private double targetY;
   public double speedTowardsTarget;
   public PathEntity entityPathEntity;
   public EntityCreature attacker;
   public World worldObj;
   public int attackTick;
   public boolean longMemory;
   private int delayCounter;
   private double targetX;
   public Class<? extends Entity> classTarget;

   public EntityAIAttackOnCollide(EntityCreature entityCreature, Class<? extends Entity> classTarget, double speedTowardsTarget, boolean longMemory) {
      this(entityCreature, speedTowardsTarget, longMemory);
      this.classTarget = classTarget;
   }

   public EntityAIAttackOnCollide(EntityCreature entityCreature, double speedTowardsTarget, boolean longMemory) {
      this.attacker = entityCreature;
      this.worldObj = entityCreature.worldObj;
      this.speedTowardsTarget = speedTowardsTarget;
      this.longMemory = longMemory;
      this.setMutexBits(3);
   }

   @Override
   public void startExecuting() {
      this.attacker.getNavigator().setPath(this.entityPathEntity, this.speedTowardsTarget);
      this.delayCounter = 0;
   }

   @Override
   public void updateTask() {
      EntityLivingBase attackTarget = this.attacker.getAttackTarget();
      this.attacker.getLookHelper().setLookPositionWithEntity(attackTarget, 30.0F, 30.0F);
      double d = this.attacker.getDistanceSq(attackTarget.posX, attackTarget.getEntityBoundingBox().minY, attackTarget.posZ);
      double d2 = this.getAttackReachSq(attackTarget);
      this.delayCounter--;
      if ((this.longMemory || this.attacker.getEntitySenses().canSee(attackTarget))
         && this.delayCounter <= 0
         && (
            this.targetX == 0.0 && this.targetY == 0.0 && this.targetZ == 0.0
               || attackTarget.getDistanceSq(this.targetX, this.targetY, this.targetZ) >= 1.0
               || this.attacker.getRNG().nextFloat() < 0.05F
         )) {
         this.targetX = attackTarget.posX;
         this.targetY = attackTarget.getEntityBoundingBox().minY;
         this.targetZ = attackTarget.posZ;
         this.delayCounter = 4 + this.attacker.getRNG().nextInt(7);
         if (d > 1024.0) {
            this.delayCounter += 10;
         } else if (d > 256.0) {
            this.delayCounter += 5;
         }

         if (!this.attacker.getNavigator().tryMoveToEntityLiving(attackTarget, this.speedTowardsTarget)) {
            this.delayCounter += 15;
         }
      }

      this.attackTick = Math.max(this.attackTick - 1, 0);
      if (d <= d2 && this.attackTick <= 0) {
         this.attackTick = 20;
         if (this.attacker.getHeldItem() != null) {
            this.attacker.swingItem();
         }

         this.attacker.attackEntityAsMob(attackTarget);
      }
   }

   @Override
   public boolean shouldExecute() {
      EntityLivingBase attackTarget = this.attacker.getAttackTarget();
      if (attackTarget == null) {
         return false;
      } else if (!attackTarget.isEntityAlive()) {
         return false;
      } else if (this.classTarget != null && !this.classTarget.isAssignableFrom(attackTarget.getClass())) {
         return false;
      } else {
         this.entityPathEntity = this.attacker.getNavigator().getPathToEntityLiving(attackTarget);
         return this.entityPathEntity != null;
      }
   }

   @Override
   public void resetTask() {
      this.attacker.getNavigator().clearPathEntity();
   }

   public double getAttackReachSq(EntityLivingBase entityLivingBase) {
      return this.attacker.width * 2.0F * this.attacker.width * 2.0F + entityLivingBase.width;
   }

   @Override
   public boolean continueExecuting() {
      EntityLivingBase attackTarget = this.attacker.getAttackTarget();
      return attackTarget != null
         && attackTarget.isEntityAlive()
         && (!this.longMemory ? !this.attacker.getNavigator().noPath() : this.attacker.isWithinHomeDistanceFromPosition(new BlockPos(attackTarget)));
   }
}
