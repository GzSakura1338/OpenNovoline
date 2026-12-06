package net.minecraft.entity.ai;

import net.minecraft.entity.EntityCreature;
import net.minecraft.pathfinding.PathNavigateGround;
import net.minecraft.util.BlockPos;
import net.minecraft.village.Village;
import net.minecraft.village.VillageDoorInfo;

public class EntityAIRestrictOpenDoor extends EntityAIBase {
   private VillageDoorInfo frontDoor;
   private EntityCreature entityObj;

   @Override
   public void resetTask() {
      ((PathNavigateGround)this.entityObj.getNavigator()).setBreakDoors(true);
      ((PathNavigateGround)this.entityObj.getNavigator()).setEnterDoors(true);
      this.frontDoor = null;
   }

   @Override
   public boolean shouldExecute() {
      if (this.entityObj.worldObj.isDaytime()) {
         return false;
      } else {
         BlockPos blockPos = new BlockPos(this.entityObj);
         Village village = this.entityObj.worldObj.getVillageCollection().getNearestVillage(blockPos, 16);
         if (village == null) {
            return false;
         } else {
            this.frontDoor = village.getNearestDoor(blockPos);
            return this.frontDoor != null && this.frontDoor.getDistanceToInsideBlockSq(blockPos) < 2.25;
         }
      }
   }

   @Override
   public boolean continueExecuting() {
      return !this.entityObj.worldObj.isDaytime()
         && !this.frontDoor.getIsDetachedFromVillageFlag()
         && this.frontDoor.isInsideSide(new BlockPos(this.entityObj));
   }

   public EntityAIRestrictOpenDoor(EntityCreature entityCreature) {
      this.entityObj = entityCreature;
      if (!(entityCreature.getNavigator() instanceof PathNavigateGround)) {
         throw new IllegalArgumentException("Unsupported mob type for RestrictOpenDoorGoal");
      }
   }

   @Override
   public void startExecuting() {
      ((PathNavigateGround)this.entityObj.getNavigator()).setBreakDoors(false);
      ((PathNavigateGround)this.entityObj.getNavigator()).setEnterDoors(false);
   }

   @Override
   public void updateTask() {
      this.frontDoor.incrementDoorOpeningRestrictionCounter();
   }
}
