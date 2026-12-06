package net.minecraft.entity.ai;

import wtf.novoline.utils.Vec3d;
import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.entity.EntityCreature;
import net.minecraft.pathfinding.PathEntity;
import net.minecraft.pathfinding.PathNavigateGround;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.village.Village;
import net.minecraft.village.VillageDoorInfo;

public class EntityAIMoveThroughVillage extends EntityAIBase {
   private VillageDoorInfo doorInfo;
   private PathEntity entityPathNavigate;
   private EntityCreature theEntity;
   private List<VillageDoorInfo> doorList = Lists.<VillageDoorInfo>newArrayList();
   private boolean isNocturnal;
   private double movementSpeed;

   @Override
   public void resetTask() {
      if (this.theEntity.getNavigator().noPath() || this.theEntity.getDistanceSq(this.doorInfo.getDoorBlockPos()) < 16.0) {
         this.doorList.add(this.doorInfo);
      }
   }

   @Override
   public boolean shouldExecute() {
      this.resizeDoorList();
      if (this.isNocturnal && this.theEntity.worldObj.isDaytime()) {
         return false;
      } else {
         Village village = this.theEntity.worldObj.getVillageCollection().getNearestVillage(new BlockPos(this.theEntity), 0);
         if (village == null) {
            return false;
         } else {
            this.doorInfo = this.findNearestDoor(village);
            if (this.doorInfo == null) {
               return false;
            } else {
               PathNavigateGround pathNavigateGround = (PathNavigateGround)this.theEntity.getNavigator();
               boolean enterDoors = pathNavigateGround.getEnterDoors();
               pathNavigateGround.setBreakDoors(false);
               this.entityPathNavigate = pathNavigateGround.getPathToPos(this.doorInfo.getDoorBlockPos());
               pathNavigateGround.setBreakDoors(enterDoors);
               if (this.entityPathNavigate != null) {
                  return true;
               } else {
                  Vec3d vec3d = RandomPositionGenerator.findRandomTargetBlockTowards(
                     this.theEntity,
                     10,
                     7,
                     new Vec3d(this.doorInfo.getDoorBlockPos().getX(), this.doorInfo.getDoorBlockPos().getY(), this.doorInfo.getDoorBlockPos().getZ())
                  );
                  if (vec3d == null) {
                     return false;
                  } else {
                     pathNavigateGround.setBreakDoors(false);
                     this.entityPathNavigate = this.theEntity.getNavigator().getPathToXYZ(vec3d.doubleValue, vec3d.doubleValue3, vec3d.doubleValue2);
                     pathNavigateGround.setBreakDoors(enterDoors);
                     return this.entityPathNavigate != null;
                  }
               }
            }
         }
      }
   }

   private void resizeDoorList() {
      if (this.doorList.size() > 15) {
         this.doorList.remove(0);
      }
   }

   private VillageDoorInfo findNearestDoor(Village village) {
      VillageDoorInfo villageDoorInfo = null;
      int n = Integer.MAX_VALUE;

      for (VillageDoorInfo villageDoorInfo2 : village.getVillageDoorInfoList()) {
         int n2 = villageDoorInfo2.getDistanceSquared(
            MathHelper.floor_double(this.theEntity.posX), MathHelper.floor_double(this.theEntity.posY), MathHelper.floor_double(this.theEntity.posZ)
         );
         if (n2 < n && !this.doesDoorListContain(villageDoorInfo2)) {
            villageDoorInfo = villageDoorInfo2;
            n = n2;
         }
      }

      return villageDoorInfo;
   }

   @Override
   public void startExecuting() {
      this.theEntity.getNavigator().setPath(this.entityPathNavigate, this.movementSpeed);
   }

   public EntityAIMoveThroughVillage(EntityCreature entityCreature, double movementSpeed, boolean isNocturnal) {
      this.theEntity = entityCreature;
      this.movementSpeed = movementSpeed;
      this.isNocturnal = isNocturnal;
      this.setMutexBits(1);
      if (!(entityCreature.getNavigator() instanceof PathNavigateGround)) {
         throw new IllegalArgumentException("Unsupported mob for MoveThroughVillageGoal");
      }
   }

   private boolean doesDoorListContain(VillageDoorInfo villageDoorInfo) {
      for (VillageDoorInfo villageDoorInfo2 : this.doorList) {
         if (villageDoorInfo.getDoorBlockPos().equals(villageDoorInfo2.getDoorBlockPos())) {
            return true;
         }
      }

      return false;
   }

   @Override
   public boolean continueExecuting() {
      if (this.theEntity.getNavigator().noPath()) {
         return false;
      } else {
         float f = this.theEntity.width + 4.0F;
         return this.theEntity.getDistanceSq(this.doorInfo.getDoorBlockPos()) > f * f;
      }
   }
}
