package net.minecraft.entity.ai;

import wtf.novoline.utils.Vec3d;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.player.EntityPlayer;

public class EntityAIRunAroundLikeCrazy extends EntityAIBase {
   private double speed;
   private double targetX;
   private double targetZ;
   private EntityHorse horseHost;
   private double targetY;

   public EntityAIRunAroundLikeCrazy(EntityHorse horseHost, double speed) {
      this.horseHost = horseHost;
      this.speed = speed;
      this.setMutexBits(1);
   }

   @Override
   public void updateTask() {
      if (this.horseHost.getRNG().nextInt(50) == 0) {
         if (this.horseHost.riddenByEntity instanceof EntityPlayer) {
            int temper = this.horseHost.getTemper();
            int maxTemper = this.horseHost.getMaxTemper();
            if (maxTemper > 0 && this.horseHost.getRNG().nextInt(maxTemper) < temper) {
               this.horseHost.setTamedBy((EntityPlayer)this.horseHost.riddenByEntity);
               this.horseHost.worldObj.setEntityState(this.horseHost, (byte)7);
               return;
            }

            this.horseHost.increaseTemper(5);
         }

         this.horseHost.riddenByEntity.mountEntity((Entity)null);
         this.horseHost.riddenByEntity = null;
         this.horseHost.makeHorseRearWithSound();
         this.horseHost.worldObj.setEntityState(this.horseHost, (byte)6);
      }
   }

   @Override
   public boolean shouldExecute() {
      if (!this.horseHost.isTame() && this.horseHost.riddenByEntity != null) {
         Vec3d vec3d = RandomPositionGenerator.findRandomTarget(this.horseHost, 5, 4);
         if (vec3d == null) {
            return false;
         } else {
            this.targetX = vec3d.doubleValue;
            this.targetY = vec3d.doubleValue3;
            this.targetZ = vec3d.doubleValue2;
            return true;
         }
      } else {
         return false;
      }
   }

   @Override
   public boolean continueExecuting() {
      return !this.horseHost.getNavigator().noPath() && this.horseHost.riddenByEntity != null;
   }

   @Override
   public void startExecuting() {
      this.horseHost.getNavigator().tryMoveToXYZ(this.targetX, this.targetY, this.targetZ, this.speed);
   }
}
