package net.minecraft.entity.ai;

import wtf.novoline.utils.Vec3d;
import java.util.Random;
import net.minecraft.entity.EntityCreature;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class EntityAIFleeSun extends EntityAIBase {
   private double shelterY;
   private double shelterX;
   private double movementSpeed;
   private World theWorld;
   private double shelterZ;
   private EntityCreature theCreature;

   @Override
   public boolean shouldExecute() {
      if (!this.theWorld.isDaytime()) {
         return false;
      } else if (!this.theCreature.isBurning()) {
         return false;
      } else if (!this.theWorld.canSeeSky(new BlockPos(this.theCreature.posX, this.theCreature.getEntityBoundingBox().minY, this.theCreature.posZ))) {
         return false;
      } else {
         Vec3d vec3d = this.findPossibleShelter();
         if (vec3d == null) {
            return false;
         } else {
            this.shelterX = vec3d.doubleValue;
            this.shelterY = vec3d.doubleValue3;
            this.shelterZ = vec3d.doubleValue2;
            return true;
         }
      }
   }

   private Vec3d findPossibleShelter() {
      Random rng = this.theCreature.getRNG();
      BlockPos blockPos = new BlockPos(this.theCreature.posX, this.theCreature.getEntityBoundingBox().minY, this.theCreature.posZ);

      for (int i = 0; i < 10; i++) {
         BlockPos blockPos2 = blockPos.add(rng.nextInt(20) - 10, rng.nextInt(6) - 3, rng.nextInt(20) - 10);
         if (!this.theWorld.canSeeSky(blockPos2) && this.theCreature.getBlockPathWeight(blockPos2) < 0.0F) {
            return new Vec3d(blockPos2.getX(), blockPos2.getY(), blockPos2.getZ());
         }
      }

      return null;
   }

   public EntityAIFleeSun(EntityCreature entityCreature, double movementSpeed) {
      this.theCreature = entityCreature;
      this.movementSpeed = movementSpeed;
      this.theWorld = entityCreature.worldObj;
      this.setMutexBits(1);
   }

   @Override
   public boolean continueExecuting() {
      return !this.theCreature.getNavigator().noPath();
   }

   @Override
   public void startExecuting() {
      this.theCreature.getNavigator().tryMoveToXYZ(this.shelterX, this.shelterY, this.shelterZ, this.movementSpeed);
   }
}
