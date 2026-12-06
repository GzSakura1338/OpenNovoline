package net.minecraft.entity.ai;

import wtf.novoline.utils.Vec3d;
import net.minecraft.entity.EntityCreature;

public class EntityAIWander extends EntityAIBase {
   private double speed;
   private double xPosition;
   private double zPosition;
   private boolean mustUpdate;
   private double yPosition;
   private int executionChance;
   private EntityCreature entity;

   @Override
   public void startExecuting() {
      this.entity.getNavigator().tryMoveToXYZ(this.xPosition, this.yPosition, this.zPosition, this.speed);
   }

   public void makeUpdate() {
      this.mustUpdate = true;
   }

   public void setExecutionChance(int n) {
      this.executionChance = n;
   }

   @Override
   public boolean continueExecuting() {
      return !this.entity.getNavigator().noPath();
   }

   @Override
   public boolean shouldExecute() {
      if (!this.mustUpdate) {
         if (this.entity.getAge() >= 100) {
            return false;
         }

         if (this.entity.getRNG().nextInt(this.executionChance) != 0) {
            return false;
         }
      }

      Vec3d vec3d = RandomPositionGenerator.findRandomTarget(this.entity, 10, 7);
      if (vec3d == null) {
         return false;
      } else {
         this.xPosition = vec3d.doubleValue;
         this.yPosition = vec3d.doubleValue3;
         this.zPosition = vec3d.doubleValue2;
         this.mustUpdate = false;
         return true;
      }
   }

   public EntityAIWander(EntityCreature entity, double speed, int executionChance) {
      this.entity = entity;
      this.speed = speed;
      this.executionChance = executionChance;
      this.setMutexBits(1);
   }

   public EntityAIWander(EntityCreature entity, double speed) {
      this(entity, speed, 120);
   }
}
