package net.minecraft.entity;

import java.util.UUID;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAIMoveTowardsRestriction;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.pathfinding.PathNavigateGround;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public abstract class EntityCreature extends EntityLiving {
   public static final UUID FLEEING_SPEED_MODIFIER_UUID = UUID.fromString("E199AD21-BA8A-4C53-8D13-6182D5C69D3A");
   public static final AttributeModifier FLEEING_SPEED_MODIFIER = new AttributeModifier(FLEEING_SPEED_MODIFIER_UUID, "Fleeing speed bonus", 2.0, 2)
      .setSaved(false);
   private boolean isMovementAITaskSet;
   private EntityAIBase aiBase;
   private BlockPos homePosition = BlockPos.ORIGIN;
   private float maximumHomeDistance = -1.0F;

   public boolean hasPath() {
      return !this.navigator.noPath();
   }

   public boolean hasHome() {
      return this.maximumHomeDistance != -1.0F;
   }

   public void setHomePosAndDistance(BlockPos blockPos, int n) {
      this.homePosition = blockPos;
      this.maximumHomeDistance = n;
   }

   public EntityCreature(World world) {
      super(world);
      this.aiBase = new EntityAIMoveTowardsRestriction(this, 1.0);
   }

   public float getMaximumHomeDistance() {
      return this.maximumHomeDistance;
   }

   public void detachHome() {
      this.maximumHomeDistance = -1.0F;
   }

   public BlockPos getHomePosition() {
      return this.homePosition;
   }

   public boolean isWithinHomeDistanceFromPosition(BlockPos blockPos) {
      return this.maximumHomeDistance == -1.0F || this.homePosition.distanceSq(blockPos) < this.maximumHomeDistance * this.maximumHomeDistance;
   }

   public float getBlockPathWeight(BlockPos blockPos) {
      return 0.0F;
   }

   public boolean isWithinHomeDistanceCurrentPosition() {
      return this.isWithinHomeDistanceFromPosition(new BlockPos(this));
   }

   @Override
   public void updateLeashedState() {
      super.updateLeashedState();
      if (this.getLeashed() && this.getLeashedToEntity() != null && this.getLeashedToEntity().worldObj == this.worldObj) {
         Entity leashedToEntity = this.getLeashedToEntity();
         this.setHomePosAndDistance(new BlockPos((int)leashedToEntity.posX, (int)leashedToEntity.posY, (int)leashedToEntity.posZ), 5);
         float f = this.getDistanceToEntity(leashedToEntity);
         if (this instanceof EntityTameable && ((EntityTameable)this).isSitting()) {
            if (f > 10.0F) {
               this.clearLeashed(true, true);
            }

            return;
         }

         if (!this.isMovementAITaskSet) {
            this.tasks.addTask(2, this.aiBase);
            if (this.getNavigator() instanceof PathNavigateGround) {
               ((PathNavigateGround)this.getNavigator()).setAvoidsWater(false);
            }

            this.isMovementAITaskSet = true;
         }

         this.updateLeashedDistance(f);
         if (f > 4.0F) {
            this.getNavigator().tryMoveToEntityLiving(leashedToEntity, 1.0);
         }

         if (f > 6.0F) {
            double d = (leashedToEntity.posX - this.posX) / f;
            double d2 = (leashedToEntity.posY - this.posY) / f;
            double d3 = (leashedToEntity.posZ - this.posZ) / f;
            this.motionX = this.motionX + d * Math.abs(d) * 0.4;
            this.motionY = this.motionY + d2 * Math.abs(d2) * 0.4;
            this.motionZ = this.motionZ + d3 * Math.abs(d3) * 0.4;
         }

         if (f > 10.0F) {
            this.clearLeashed(true, true);
         }
      } else if (!this.getLeashed() && this.isMovementAITaskSet) {
         this.isMovementAITaskSet = false;
         this.tasks.removeTask(this.aiBase);
         if (this.getNavigator() instanceof PathNavigateGround) {
            ((PathNavigateGround)this.getNavigator()).setAvoidsWater(true);
         }

         this.detachHome();
      }
   }

   public void updateLeashedDistance(float f) {
   }

   @Override
   public boolean getCanSpawnHere() {
      return super.getCanSpawnHere() && this.getBlockPathWeight(new BlockPos(this.posX, this.getEntityBoundingBox().minY, this.posZ)) >= 0.0F;
   }
}
