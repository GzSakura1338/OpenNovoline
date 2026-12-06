package net.minecraft.util;

import wtf.novoline.utils.Vec3d;
import net.minecraft.entity.Entity;

public class MovingObjectPosition {
   public EnumFacing sideHit;
   public Entity entityHit;
   public MovingObjectPosition.MovingObjectType typeOfHit;
   private BlockPos blockPos;
   public Vec3d hitVec;

   public BlockPos getBlockPos() {
      return this.blockPos;
   }

   public MovingObjectPosition(Entity entityHit) {
      this(entityHit, new Vec3d(entityHit.posX, entityHit.posY, entityHit.posZ));
   }

   public MovingObjectPosition(Vec3d vec3d, EnumFacing sideHit, BlockPos blockPos) {
      this(MovingObjectPosition.MovingObjectType.BLOCK, vec3d, sideHit, blockPos);
   }

   public String toString() {
      return "HitResult{type="
         + this.typeOfHit
         + ", blockpos="
         + this.blockPos
         + ", f="
         + this.sideHit
         + ", pos="
         + this.hitVec
         + ", entity="
         + this.entityHit
         + '}';
   }

   public MovingObjectPosition(MovingObjectPosition.MovingObjectType typeOfHit, Vec3d vec3d, EnumFacing sideHit, BlockPos blockPos) {
      this.typeOfHit = typeOfHit;
      this.blockPos = blockPos;
      this.sideHit = sideHit;
      this.hitVec = new Vec3d(vec3d.doubleValue, vec3d.doubleValue3, vec3d.doubleValue2);
   }

   public MovingObjectPosition(Entity entityHit, Vec3d hitVec) {
      this.typeOfHit = MovingObjectPosition.MovingObjectType.ENTITY;
      this.entityHit = entityHit;
      this.hitVec = hitVec;
   }

   public MovingObjectPosition(Vec3d vec3d, EnumFacing sideHit) {
      this(MovingObjectPosition.MovingObjectType.BLOCK, vec3d, sideHit, BlockPos.ORIGIN);
   }

   public static enum MovingObjectType {
      MISS,
      BLOCK,
      ENTITY;
   }
}
