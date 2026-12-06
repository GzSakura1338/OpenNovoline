package net.minecraft.entity.ai;

import net.minecraft.entity.EntityCreature;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public abstract class EntityAIMoveToBlock extends EntityAIBase {
   private final EntityCreature theEntity;
   private int searchLength;
   private boolean isAboveDestination;
   private int timeoutCounter;
   private int maxStayTicks;
   public BlockPos destinationBlock = BlockPos.ORIGIN;
   private final double movementSpeed;
   public int runDelay;

   @Override
   public void updateTask() {
      if (this.theEntity.getDistanceSqToCenter(this.destinationBlock.up()) > 1.0) {
         this.isAboveDestination = false;
         this.timeoutCounter++;
         if (this.timeoutCounter % 40 == 0) {
            this.theEntity
               .getNavigator()
               .tryMoveToXYZ(this.destinationBlock.getX() + 0.5, this.destinationBlock.getY() + 1, this.destinationBlock.getZ() + 0.5, this.movementSpeed);
         }
      } else {
         this.isAboveDestination = true;
         this.timeoutCounter--;
      }
   }

   private boolean searchForDestination() {
      int n = this.searchLength;
      BlockPos blockPos = new BlockPos(this.theEntity);

      for (int i = 0; i <= 1; i = i > 0 ? -i : 1 - i) {
         for (int j = 0; j < n; j++) {
            for (int k = 0; k <= j; k = k > 0 ? -k : 1 - k) {
               for (int l = k < j && k > -j ? j : 0; l <= j; l = l > 0 ? -l : 1 - l) {
                  BlockPos blockPos2 = blockPos.add(k, i - 1, l);
                  if (this.theEntity.isWithinHomeDistanceFromPosition(blockPos2) && this.shouldMoveTo(this.theEntity.worldObj, blockPos2)) {
                     this.destinationBlock = blockPos2;
                     return true;
                  }
               }
            }
         }
      }

      return false;
   }

   @Override
   public void resetTask() {
   }

   public abstract boolean shouldMoveTo(World world, BlockPos blockPos);

   @Override
   public boolean continueExecuting() {
      return this.timeoutCounter >= -this.maxStayTicks && this.timeoutCounter <= 1200 && this.shouldMoveTo(this.theEntity.worldObj, this.destinationBlock);
   }

   @Override
   public void startExecuting() {
      this.theEntity
         .getNavigator()
         .tryMoveToXYZ(this.destinationBlock.getX() + 0.5, this.destinationBlock.getY() + 1, this.destinationBlock.getZ() + 0.5, this.movementSpeed);
      this.timeoutCounter = 0;
      this.maxStayTicks = this.theEntity.getRNG().nextInt(this.theEntity.getRNG().nextInt(1200) + 1200) + 1200;
   }

   public EntityAIMoveToBlock(EntityCreature theEntity, double movementSpeed, int searchLength) {
      this.theEntity = theEntity;
      this.movementSpeed = movementSpeed;
      this.searchLength = searchLength;
      this.setMutexBits(5);
   }

   public boolean getIsAboveDestination() {
      return this.isAboveDestination;
   }

   @Override
   public boolean shouldExecute() {
      if (this.runDelay > 0) {
         this.runDelay--;
         return false;
      } else {
         this.runDelay = 200 + this.theEntity.getRNG().nextInt(200);
         return this.searchForDestination();
      }
   }
}
