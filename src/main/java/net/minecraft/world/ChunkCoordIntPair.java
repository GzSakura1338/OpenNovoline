package net.minecraft.world;

import net.minecraft.util.BlockPos;

public class ChunkCoordIntPair {
   public final int chunkZPos;
   public final int chunkXPos;
   private int cachedHashCode = 0;

   public boolean equals(Object object) {
      if (this == object) {
         return true;
      } else if (!(object instanceof ChunkCoordIntPair)) {
         return false;
      } else {
         ChunkCoordIntPair chunkCoordIntPair = (ChunkCoordIntPair)object;
         return this.chunkXPos == chunkCoordIntPair.chunkXPos && this.chunkZPos == chunkCoordIntPair.chunkZPos;
      }
   }

   public int getXEnd() {
      return (this.chunkXPos << 4) + 15;
   }

   public BlockPos getBlock(int n, int n2, int n3) {
      return new BlockPos((this.chunkXPos << 4) + n, n2, (this.chunkZPos << 4) + n3);
   }

   public int getZEnd() {
      return (this.chunkZPos << 4) + 15;
   }

   public String toString() {
      return "[" + this.chunkXPos + ", " + this.chunkZPos + "]";
   }

   public int getCenterXPos() {
      return (this.chunkXPos << 4) + 8;
   }

   public int getCenterZPosition() {
      return (this.chunkZPos << 4) + 8;
   }

   public int getZStart() {
      return this.chunkZPos << 4;
   }

   public int hashCode() {
      if (this.cachedHashCode == 0) {
         int n = 1664525 * this.chunkXPos + 1013904223;
         int n2 = 1664525 * (this.chunkZPos ^ -559038737) + 1013904223;
         this.cachedHashCode = n ^ n2;
      }

      return this.cachedHashCode;
   }

   public static long chunkXZ2Int(int n, int n2) {
      return n & 4294967295L | (n2 & 4294967295L) << 32;
   }

   public int getXStart() {
      return this.chunkXPos << 4;
   }

   public BlockPos getCenterBlock(int n) {
      return new BlockPos(this.getCenterXPos(), n, this.getCenterZPosition());
   }

   public ChunkCoordIntPair(int chunkXPos, int chunkZPos) {
      this.chunkXPos = chunkXPos;
      this.chunkZPos = chunkZPos;
   }
}
