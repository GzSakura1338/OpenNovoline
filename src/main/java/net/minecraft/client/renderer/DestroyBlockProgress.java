package net.minecraft.client.renderer;

import net.minecraft.util.BlockPos;

public class DestroyBlockProgress {
   private int createdAtCloudUpdateTick;
   private int partialBlockProgress;
   private final int miningPlayerEntId;
   private final BlockPos position;

   public DestroyBlockProgress(int miningPlayerEntId, BlockPos position) {
      this.miningPlayerEntId = miningPlayerEntId;
      this.position = position;
   }

   public int getCreationCloudUpdateTick() {
      return this.createdAtCloudUpdateTick;
   }

   public BlockPos getPosition() {
      return this.position;
   }

   public int getPartialBlockDamage() {
      return this.partialBlockProgress;
   }

   public void setPartialBlockDamage(int n) {
      if (n > 10) {
         n = 10;
      }

      this.partialBlockProgress = n;
   }

   public void setCloudUpdateTick(int n) {
      this.createdAtCloudUpdateTick = n;
   }
}
