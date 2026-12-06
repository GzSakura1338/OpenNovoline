package net.minecraft.entity.ai;

import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EntitySelectors;

public class EntityAINearestAttackableTarget<T extends EntityLivingBase> extends EntityAITarget {
   public Predicate<? super T> targetEntitySelector;
   public final EntityAINearestAttackableTarget.Sorter theNearestAttackableTargetSorter;
   private final int targetChance;
   public final Class<T> targetClass;
   public EntityLivingBase targetEntity;

   public EntityAINearestAttackableTarget(EntityCreature taskOwner, Class<T> targetClass, boolean shouldCheckSight) {
      this(taskOwner, targetClass, shouldCheckSight, false);
   }

   @Override
   public void startExecuting() {
      this.taskOwner.setAttackTarget(this.targetEntity);
      super.startExecuting();
   }

   public EntityAINearestAttackableTarget(EntityCreature taskOwner, Class<T> targetClass, boolean shouldCheckSight, boolean nearbyOnly) {
      this(taskOwner, targetClass, 10, shouldCheckSight, nearbyOnly, (Predicate<? super T>)null);
   }

   @Override
   public boolean shouldExecute() {
      if (this.targetChance > 0 && this.taskOwner.getRNG().nextInt(this.targetChance) != 0) {
         return false;
      } else {
         double targetDistance = this.getTargetDistance();
         List list = this.taskOwner
            .worldObj
            .getEntitiesWithinAABB(
               this.targetClass,
               this.taskOwner.getEntityBoundingBox().expand(targetDistance, 4.0, targetDistance),
               Predicates.and(this.targetEntitySelector, EntitySelectors.NOT_SPECTATING)
            );
         Collections.sort(list, this.theNearestAttackableTargetSorter);
         if (list.isEmpty()) {
            return false;
         } else {
            this.targetEntity = (EntityLivingBase)list.get(0);
            return true;
         }
      }
   }

   public EntityAINearestAttackableTarget(EntityCreature taskOwner, Class<T> targetClass, int targetChance, boolean shouldCheckSight, boolean nearbyOnly, final Predicate<? super T> predicate) {
      super(taskOwner, shouldCheckSight, nearbyOnly);
      this.targetClass = targetClass;
      this.targetChance = targetChance;
      this.theNearestAttackableTargetSorter = new EntityAINearestAttackableTarget.Sorter(taskOwner);
      this.setMutexBits(1);
      this.targetEntitySelector = new Predicate<T>() {
         public boolean apply(T t) {
            if (predicate != null && !predicate.apply(t)) {
               return false;
            } else {
               if (t instanceof EntityPlayer) {
                  double targetDistance = EntityAINearestAttackableTarget.this.getTargetDistance();
                  if (t.isSneaking()) {
                     targetDistance *= 0.8F;
                  }

                  if (t.isInvisible()) {
                     float armorVisibility = ((EntityPlayer)t).getArmorVisibility();
                     if (armorVisibility < 0.1F) {
                        armorVisibility = 0.1F;
                     }

                     targetDistance *= 0.7F * armorVisibility;
                  }

                  if (t.getDistanceToEntity(EntityAINearestAttackableTarget.this.taskOwner) > targetDistance) {
                     return false;
                  }
               }

               return EntityAINearestAttackableTarget.this.isSuitableTarget(t, false);
            }
         }
      };
   }

   public static class Sorter implements Comparator<Entity> {
      private final Entity theEntity;

      public int compare(Entity entity, Entity entity2) {
         double d = this.theEntity.getDistanceSqToEntity(entity);
         double d2 = this.theEntity.getDistanceSqToEntity(entity2);
         return d < d2 ? -1 : (d > d2 ? 1 : 0);
      }

      public Sorter(Entity theEntity) {
         this.theEntity = theEntity;
      }
   }
}
