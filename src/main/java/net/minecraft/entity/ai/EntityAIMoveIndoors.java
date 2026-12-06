package net.minecraft.entity.ai;

import wtf.novoline.utils.Vec3d;
import net.minecraft.entity.EntityCreature;
import net.minecraft.util.BlockPos;
import net.minecraft.village.Village;
import net.minecraft.village.VillageDoorInfo;

public class EntityAIMoveIndoors extends EntityAIBase {
   private VillageDoorInfo doorInfo;
   private int insidePosX = -1;
   private EntityCreature entityObj;
   private int insidePosZ = -1;

   @Override
   public boolean shouldExecute() {
      BlockPos blockPos = new BlockPos(this.entityObj);
      if ((!this.entityObj.worldObj.isDaytime() || this.entityObj.worldObj.isRaining() && !this.entityObj.worldObj.getBiomeGenForCoords(blockPos).canRain())
         && !this.entityObj.worldObj.provider.getHasNoSky()) {
         if (this.entityObj.getRNG().nextInt(50) != 0) {
            return false;
         } else if (this.insidePosX != -1 && this.entityObj.getDistanceSq(this.insidePosX, this.entityObj.posY, this.insidePosZ) < 4.0) {
            return false;
         } else {
            Village village = this.entityObj.worldObj.getVillageCollection().getNearestVillage(blockPos, 14);
            if (village == null) {
               return false;
            } else {
               this.doorInfo = village.getDoorInfo(blockPos);
               return this.doorInfo != null;
            }
         }
      } else {
         return false;
      }
   }

   @Override
   public boolean continueExecuting() {
      return !this.entityObj.getNavigator().noPath();
   }

   public EntityAIMoveIndoors(EntityCreature entityObj) {
      this.entityObj = entityObj;
      this.setMutexBits(1);
   }

   @Override
   public void resetTask() {
      this.insidePosX = this.doorInfo.getInsideBlockPos().getX();
      this.insidePosZ = this.doorInfo.getInsideBlockPos().getZ();
      this.doorInfo = null;
   }

   @Override
   public void startExecuting() {
      this.insidePosX = -1;
      BlockPos insideBlockPos = this.doorInfo.getInsideBlockPos();
      int n = insideBlockPos.getX();
      int n2 = insideBlockPos.getY();
      int n3 = insideBlockPos.getZ();
      if (this.entityObj.getDistanceSq(insideBlockPos) > 256.0) {
         Vec3d vec3d = RandomPositionGenerator.findRandomTargetBlockTowards(this.entityObj, 14, 3, new Vec3d(n + 0.5, n2, n3 + 0.5));
         if (vec3d != null) {
            this.entityObj.getNavigator().tryMoveToXYZ(vec3d.doubleValue, vec3d.doubleValue3, vec3d.doubleValue2, 1.0);
         }
      } else {
         this.entityObj.getNavigator().tryMoveToXYZ(n + 0.5, n2, n3 + 0.5, 1.0);
      }
   }
}
