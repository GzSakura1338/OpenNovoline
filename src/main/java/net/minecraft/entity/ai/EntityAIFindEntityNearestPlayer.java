package net.minecraft.entity.ai;

import com.google.common.base.Predicate;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.scoreboard.Team;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class EntityAIFindEntityNearestPlayer extends EntityAIBase {
   private static final Logger LOGGER = LogManager.getLogger();
   private final Predicate<Entity> predicate;
   private final EntityAINearestAttackableTarget.Sorter sorter;
   private final EntityLiving entityLiving;
   private EntityLivingBase entityTarget;

   @Override
   public void resetTask() {
      this.entityLiving.setAttackTarget(null);
      super.startExecuting();
   }

   public double maxTargetRange() {
      IAttributeInstance iAttributeInstance = this.entityLiving.getEntityAttribute(SharedMonsterAttributes.followRange);
      return iAttributeInstance == null ? 16.0 : iAttributeInstance.getAttributeValue();
   }

   @Override
   public void startExecuting() {
      this.entityLiving.setAttackTarget(this.entityTarget);
      super.startExecuting();
   }

   public EntityAIFindEntityNearestPlayer(EntityLiving entityLiving) {
      this.entityLiving = entityLiving;
      if (entityLiving instanceof EntityCreature) {
         LOGGER.warn("Use NearestAttackableTargetGoal.class for PathfinerMob mobs!");
      }

      this.predicate = entity -> {
         if (!(entity instanceof EntityPlayer)) {
            return false;
         } else if (((EntityPlayer)entity).capabilities.isDisableDamage()) {
            return false;
         } else {
            double d = this.maxTargetRange();
            if (entity.isSneaking()) {
               d *= 0.8F;
            }

            if (entity.isInvisible()) {
               float armorVisibility = ((EntityPlayer)entity).getArmorVisibility();
               if (armorVisibility < 0.1F) {
                  armorVisibility = 0.1F;
               }

               d *= 0.7F * armorVisibility;
            }

            return !(entity.getDistanceToEntity(this.entityLiving) > d)
               && EntityAITarget.isSuitableTarget(this.entityLiving, (EntityLivingBase)entity, false, true);
         }
      };
      this.sorter = new EntityAINearestAttackableTarget.Sorter(entityLiving);
   }

   @Override
   public boolean shouldExecute() {
      double d = this.maxTargetRange();
      List list = this.entityLiving
         .worldObj
         .getEntitiesWithinAABB(EntityPlayer.class, this.entityLiving.getEntityBoundingBox().expand(d, 4.0, d), this.predicate);
      list.sort(this.sorter);
      if (list.isEmpty()) {
         return false;
      } else {
         this.entityTarget = (EntityLivingBase)list.get(0);
         return true;
      }
   }

   @Override
   public boolean continueExecuting() {
      EntityLivingBase attackTarget = this.entityLiving.getAttackTarget();
      if (attackTarget == null) {
         return false;
      } else if (!attackTarget.isEntityAlive()) {
         return false;
      } else if (attackTarget instanceof EntityPlayer && ((EntityPlayer)attackTarget).capabilities.isDisableDamage()) {
         return false;
      } else {
         Team team = this.entityLiving.getTeam();
         Team team2 = attackTarget.getTeam();
         if (team != null && team2 == team) {
            return false;
         } else {
            double d = this.maxTargetRange();
            return !(this.entityLiving.getDistanceSqToEntity(attackTarget) > d * d)
               && (!(attackTarget instanceof EntityPlayerMP) || !((EntityPlayerMP)attackTarget).theItemInWorldManager.isCreative());
         }
      }
   }
}
