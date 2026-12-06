package net.minecraft.entity.ai;

import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityOwnable;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.pathfinding.PathEntity;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.scoreboard.Team;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import org.apache.commons.lang3.StringUtils;

public abstract class EntityAITarget extends EntityAIBase {
   private int targetUnseenTicks;
   public boolean shouldCheckSight;
   private int targetSearchDelay;
   public final EntityCreature taskOwner;
   private int targetSearchStatus;
   private boolean nearbyOnly;

   public static boolean isSuitableTarget(EntityLiving entityLiving, EntityLivingBase entityLivingBase, boolean flag, boolean flag2) {
      if (entityLivingBase == null) {
         return false;
      } else if (entityLivingBase == entityLiving) {
         return false;
      } else if (!entityLivingBase.isEntityAlive()) {
         return false;
      } else if (!entityLiving.canAttackClass(entityLivingBase.getClass())) {
         return false;
      } else {
         Team team = entityLiving.getTeam();
         Team team2 = entityLivingBase.getTeam();
         if (team != null && team2 == team) {
            return false;
         } else {
            if (entityLiving instanceof IEntityOwnable && StringUtils.isNotEmpty(((IEntityOwnable)entityLiving).getOwnerId())) {
               if (entityLivingBase instanceof IEntityOwnable && ((IEntityOwnable)entityLiving).getOwnerId().equals(((IEntityOwnable)entityLivingBase).getOwnerId())) {
                  return false;
               }

               if (entityLivingBase == ((IEntityOwnable)entityLiving).getOwner()) {
                  return false;
               }
            } else if (entityLivingBase instanceof EntityPlayer && !flag && ((EntityPlayer)entityLivingBase).capabilities.isDisableDamage()) {
               return false;
            }

            return !flag2 || entityLiving.getEntitySenses().canSee(entityLivingBase);
         }
      }
   }

   public double getTargetDistance() {
      IAttributeInstance iAttributeInstance = this.taskOwner.getEntityAttribute(SharedMonsterAttributes.followRange);
      return iAttributeInstance == null ? 16.0 : iAttributeInstance.getAttributeValue();
   }

   @Override
   public void resetTask() {
      this.taskOwner.setAttackTarget(null);
   }

   public EntityAITarget(EntityCreature taskOwner, boolean shouldCheckSight) {
      this(taskOwner, shouldCheckSight, false);
   }

   public boolean isSuitableTarget(EntityLivingBase entityLivingBase, boolean flag) {
      if (!isSuitableTarget(this.taskOwner, entityLivingBase, flag, this.shouldCheckSight)) {
         return false;
      } else if (!this.taskOwner.isWithinHomeDistanceFromPosition(new BlockPos(entityLivingBase))) {
         return false;
      } else if (this.nearbyOnly) {
         if (--this.targetSearchDelay <= 0) {
            this.targetSearchStatus = 0;
         }

         if (this.targetSearchStatus == 0) {
            this.targetSearchStatus = this.canEasilyReach(entityLivingBase) ? 1 : 2;
         }

         return this.targetSearchStatus != 2;
      } else {
         return true;
      }
   }

   private boolean canEasilyReach(EntityLivingBase entityLivingBase) {
      this.targetSearchDelay = 10 + this.taskOwner.getRNG().nextInt(5);
      PathEntity pathEntity = this.taskOwner.getNavigator().getPathToEntityLiving(entityLivingBase);
      if (pathEntity == null) {
         return false;
      } else {
         PathPoint finalPathPoint = pathEntity.getFinalPathPoint();
         if (finalPathPoint == null) {
            return false;
         } else {
            int n = finalPathPoint.xCoord - MathHelper.floor_double(entityLivingBase.posX);
            int n2 = finalPathPoint.zCoord - MathHelper.floor_double(entityLivingBase.posZ);
            return n * n + n2 * n2 <= 2.25;
         }
      }
   }

   @Override
   public boolean continueExecuting() {
      EntityLivingBase attackTarget = this.taskOwner.getAttackTarget();
      if (attackTarget == null) {
         return false;
      } else if (!attackTarget.isEntityAlive()) {
         return false;
      } else {
         Team team = this.taskOwner.getTeam();
         Team team2 = attackTarget.getTeam();
         if (team != null && team2 == team) {
            return false;
         } else {
            double targetDistance = this.getTargetDistance();
            if (this.taskOwner.getDistanceSqToEntity(attackTarget) > targetDistance * targetDistance) {
               return false;
            } else {
               if (this.shouldCheckSight) {
                  if (this.taskOwner.getEntitySenses().canSee(attackTarget)) {
                     this.targetUnseenTicks = 0;
                  } else if (++this.targetUnseenTicks > 60) {
                     return false;
                  }
               }

               return !(attackTarget instanceof EntityPlayer) || !((EntityPlayer)attackTarget).capabilities.isDisableDamage();
            }
         }
      }
   }

   @Override
   public void startExecuting() {
      this.targetSearchStatus = 0;
      this.targetSearchDelay = 0;
      this.targetUnseenTicks = 0;
   }

   public EntityAITarget(EntityCreature taskOwner, boolean shouldCheckSight, boolean nearbyOnly) {
      this.taskOwner = taskOwner;
      this.shouldCheckSight = shouldCheckSight;
      this.nearbyOnly = nearbyOnly;
   }
}
