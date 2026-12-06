package net.minecraft.entity.ai;

import wtf.novoline.utils.Vec3d;
import net.minecraft.entity.EntityCreature;

public class EntityAIPanic extends EntityAIBase {
   private double randPosX;
   private double randPosZ;
   private EntityCreature theEntityCreature;
   private double randPosY;
   public double speed;

   @Override
   public void startExecuting() {
      this.theEntityCreature.getNavigator().tryMoveToXYZ(this.randPosX, this.randPosY, this.randPosZ, this.speed);
   }

   public EntityAIPanic(EntityCreature theEntityCreature, double speed) {
      this.theEntityCreature = theEntityCreature;
      this.speed = speed;
      this.setMutexBits(1);
   }

   @Override
   public boolean shouldExecute() {
      if (this.theEntityCreature.getAITarget() == null && !this.theEntityCreature.isBurning()) {
         return false;
      } else {
         Vec3d vec3d = RandomPositionGenerator.findRandomTarget(this.theEntityCreature, 5, 4);
         if (vec3d == null) {
            return false;
         } else {
            this.randPosX = vec3d.doubleValue;
            this.randPosY = vec3d.doubleValue3;
            this.randPosZ = vec3d.doubleValue2;
            return true;
         }
      }
   }

   @Override
   public boolean continueExecuting() {
      return !this.theEntityCreature.getNavigator().noPath();
   }
}
