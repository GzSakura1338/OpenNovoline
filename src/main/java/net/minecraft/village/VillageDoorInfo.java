package net.minecraft.village;

import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;

public class VillageDoorInfo {
   private int doorOpeningRestrictionCounter;
   private final BlockPos doorBlockPos;
   private final BlockPos insideBlock;
   private int lastActivityTimestamp;
   private final EnumFacing insideDirection;
   private boolean isDetachedFromVillageFlag;

   public void setIsDetachedFromVillageFlag(boolean flag) {
      this.isDetachedFromVillageFlag = flag;
   }

   public int getDistanceSquared(int n, int n2, int n3) {
      return (int)this.doorBlockPos.distanceSq(n, n2, n3);
   }

   public BlockPos getInsideBlockPos() {
      return this.insideBlock;
   }

   public void incrementDoorOpeningRestrictionCounter() {
      this.doorOpeningRestrictionCounter++;
   }

   public boolean getIsDetachedFromVillageFlag() {
      return this.isDetachedFromVillageFlag;
   }

   public void setLastActivityTimestamp(int n) {
      this.lastActivityTimestamp = n;
   }

   public int getInsideOffsetX() {
      return this.insideDirection.getFrontOffsetX() * 2;
   }

   public int getDistanceToDoorBlockSq(BlockPos blockPos) {
      return (int)blockPos.distanceSq(this.getDoorBlockPos());
   }

   public VillageDoorInfo(BlockPos blockPos, int n, int n2, int lastActivityTimestamp) {
      this(blockPos, getFaceDirection(n, n2), lastActivityTimestamp);
   }

   public int getDistanceToInsideBlockSq(BlockPos blockPos) {
      return (int)this.insideBlock.distanceSq(blockPos);
   }

   public int getInsidePosY() {
      return this.lastActivityTimestamp;
   }

   public int getInsideOffsetZ() {
      return this.insideDirection.getFrontOffsetZ() * 2;
   }

   public int getDoorOpeningRestrictionCounter() {
      return this.doorOpeningRestrictionCounter;
   }

   private static EnumFacing getFaceDirection(int n, int n2) {
      return n < 0 ? EnumFacing.WEST : (n > 0 ? EnumFacing.EAST : (n2 < 0 ? EnumFacing.NORTH : EnumFacing.SOUTH));
   }

   public void resetDoorOpeningRestrictionCounter() {
      this.doorOpeningRestrictionCounter = 0;
   }

   public BlockPos getDoorBlockPos() {
      return this.doorBlockPos;
   }

   public VillageDoorInfo(BlockPos blockPos, EnumFacing enumFacing, int lastActivityTimestamp) {
      this.doorBlockPos = blockPos;
      this.insideDirection = enumFacing;
      this.insideBlock = blockPos.offset(enumFacing, 2);
      this.lastActivityTimestamp = lastActivityTimestamp;
   }

   public boolean isInsideSide(BlockPos blockPos) {
      int n = blockPos.getX() - this.doorBlockPos.getX();
      int n2 = blockPos.getZ() - this.doorBlockPos.getY();
      return n * this.insideDirection.getFrontOffsetX() + n2 * this.insideDirection.getFrontOffsetZ() >= 0;
   }
}
