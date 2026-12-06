package net.minecraft.entity.ai;

import java.util.List;
import net.minecraft.entity.passive.EntityAnimal;

public class EntityAIFollowParent extends EntityAIBase {
   public double moveSpeed;
   public EntityAnimal childAnimal;
   private int delayCounter;
   public EntityAnimal parentAnimal;

   @Override
   public void resetTask() {
      this.parentAnimal = null;
   }

   @Override
   public void updateTask() {
      if (--this.delayCounter <= 0) {
         this.delayCounter = 10;
         this.childAnimal.getNavigator().tryMoveToEntityLiving(this.parentAnimal, this.moveSpeed);
      }
   }

   @Override
   public boolean shouldExecute() {
      if (this.childAnimal.getGrowingAge() >= 0) {
         return false;
      } else {
         List list = this.childAnimal
            .worldObj
            .getEntitiesWithinAABB(this.childAnimal.getClass(), this.childAnimal.getEntityBoundingBox().expand(8.0, 4.0, 8.0));
         EntityAnimal entityAnimal = null;
         double d = Double.MAX_VALUE;

         for (EntityAnimal entityAnimal2 : (Iterable<EntityAnimal>) (list)) {
            if (entityAnimal2.getGrowingAge() >= 0) {
               double d2 = this.childAnimal.getDistanceSqToEntity(entityAnimal2);
               if (d2 <= d) {
                  d = d2;
                  entityAnimal = entityAnimal2;
               }
            }
         }

         if (entityAnimal == null) {
            return false;
         } else if (d < 9.0) {
            return false;
         } else {
            this.parentAnimal = entityAnimal;
            return true;
         }
      }
   }

   public EntityAIFollowParent(EntityAnimal childAnimal, double moveSpeed) {
      this.childAnimal = childAnimal;
      this.moveSpeed = moveSpeed;
   }

   @Override
   public boolean continueExecuting() {
      if (this.childAnimal.getGrowingAge() >= 0) {
         return false;
      } else if (!this.parentAnimal.isEntityAlive()) {
         return false;
      } else {
         double d = this.childAnimal.getDistanceSqToEntity(this.parentAnimal);
         return d >= 9.0 && d <= 256.0;
      }
   }

   @Override
   public void startExecuting() {
      this.delayCounter = 0;
   }
}
