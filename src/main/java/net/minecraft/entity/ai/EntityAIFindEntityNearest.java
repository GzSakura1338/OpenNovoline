package net.minecraft.entity.ai;

import com.google.common.base.Predicate;
import java.util.List;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayerMP;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class EntityAIFindEntityNearest extends EntityAIBase {
   private static final Logger LOGGER = LogManager.getLogger();
   private EntityLivingBase target;
   private final Class<? extends EntityLivingBase> targetClass;
   private final EntityAINearestAttackableTarget.Sorter targetSorter;
   private final Predicate<EntityLivingBase> targetPredicate;
   private final EntityLiving mob;

   @Override
   public void resetTask() {
      this.mob.setAttackTarget(null);
      super.startExecuting();
   }

   @Override
   public void startExecuting() {
      this.mob.setAttackTarget(this.target);
      super.startExecuting();
   }

   public double getFollowRange() {
      IAttributeInstance iAttributeInstance = this.mob.getEntityAttribute(SharedMonsterAttributes.followRange);
      return iAttributeInstance == null ? 16.0 : iAttributeInstance.getAttributeValue();
   }

   @Override
   public boolean shouldExecute() {
      double followRange = this.getFollowRange();
      List list = this.mob.worldObj.getEntitiesWithinAABB(this.targetClass, this.mob.getEntityBoundingBox().expand(followRange, 4.0, followRange), this.targetPredicate);
      list.sort(this.targetSorter);
      if (list.isEmpty()) {
         return false;
      } else {
         this.target = (EntityLivingBase)list.get(0);
         return true;
      }
   }

   public EntityAIFindEntityNearest(EntityLiving entityLiving, Class<? extends EntityLivingBase> targetClass) {
      this.mob = entityLiving;
      this.targetClass = targetClass;
      if (entityLiving instanceof EntityCreature) {
         LOGGER.warn("Use NearestAttackableTargetGoal.class for PathfinerMob mobs!");
      }

      this.targetPredicate = entityLivingBase -> {
         double followRange = this.getFollowRange();
         if (entityLivingBase.isSneaking()) {
            followRange *= 0.8F;
         }

         return !entityLivingBase.isInvisible() && !(entityLivingBase.getDistanceToEntity(this.mob) > followRange) && EntityAITarget.isSuitableTarget(this.mob, entityLivingBase, false, true);
      };
      this.targetSorter = new EntityAINearestAttackableTarget.Sorter(entityLiving);
   }

   @Override
   public boolean continueExecuting() {
      EntityLivingBase attackTarget = this.mob.getAttackTarget();
      if (attackTarget == null) {
         return false;
      } else if (!attackTarget.isEntityAlive()) {
         return false;
      } else {
         double followRange = this.getFollowRange();
         return !(this.mob.getDistanceSqToEntity(attackTarget) > followRange * followRange)
            && (!(attackTarget instanceof EntityPlayerMP) || !((EntityPlayerMP)attackTarget).theItemInWorldManager.isCreative());
      }
   }
}
