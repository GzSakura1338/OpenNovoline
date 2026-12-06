package net.optifine.shaders;

import java.util.Iterator;
import java.util.NoSuchElementException;
import net.minecraft.util.BlockPos;
import net.optifine.BlockPosM;

public class IteratorAxis implements Iterator<BlockPos> {
   private double zNext;
   private boolean hasNext;
   private int xEnd;
   private BlockPosM pos = new BlockPosM(0, 0, 0);
   private double yStart;
   private double yNext;
   private double yEnd;
   private double zEnd;
   private double zStart;
   private int xStart;
   private int xNext;
   private double yDelta;
   private double zDelta;

   public IteratorAxis(BlockPos blockPos, BlockPos blockPos2, double yDelta, double zDelta) {
      this.yDelta = yDelta;
      this.zDelta = zDelta;
      this.xStart = blockPos.getX();
      this.xEnd = blockPos2.getX();
      this.yStart = blockPos.getY();
      this.yEnd = blockPos2.getY() - 0.5;
      this.zStart = blockPos.getZ();
      this.zEnd = blockPos2.getZ() - 0.5;
      this.xNext = this.xStart;
      this.yNext = this.yStart;
      this.zNext = this.zStart;
      this.hasNext = this.xNext < this.xEnd && this.yNext < this.yEnd && this.zNext < this.zEnd;
   }

   public boolean hasNext() {
      return this.hasNext;
   }

   public void remove() {
      throw new RuntimeException("Not implemented");
   }

   private void nextPos() {
      this.zNext++;
      boolean flag = true;
      if (this.zNext >= this.zEnd) {
         this.zNext = this.zStart;
         this.yNext++;
         if (this.yNext >= this.yEnd) {
            this.yNext = this.yStart;
            this.yStart = this.yStart + this.yDelta;
            this.yEnd = this.yEnd + this.yDelta;
            this.yNext = this.yStart;
            this.zStart = this.zStart + this.zDelta;
            this.zEnd = this.zEnd + this.zDelta;
            this.zNext = this.zStart;
            this.xNext++;
         }
      }
   }

   public BlockPos next() {
      if (!this.hasNext) {
         throw new NoSuchElementException();
      } else {
         this.pos.setXyz((double)this.xNext, this.yNext, this.zNext);
         this.nextPos();
         this.hasNext = this.xNext < this.xEnd && this.yNext < this.yEnd && this.zNext < this.zEnd;
         return this.pos;
      }
   }
}
