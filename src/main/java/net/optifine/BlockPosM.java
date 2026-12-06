package net.optifine;

import com.google.common.collect.AbstractIterator;
import java.util.Iterator;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;

public class BlockPosM extends BlockPos {
   private boolean needsUpdate;
   private int mz;
   private int mx;
   private int my;
   private BlockPosM[] facings;
   private int level;

   private void update() {
      for (int i = 0; i < 6; i++) {
         BlockPosM blockPosM = this.facings[i];
         if (blockPosM != null) {
            EnumFacing enumFacing = EnumFacing.VALUES[i];
            int n = this.mx + enumFacing.getFrontOffsetX();
            int n2 = this.my + enumFacing.getFrontOffsetY();
            int n3 = this.mz + enumFacing.getFrontOffsetZ();
            blockPosM.setXyz(n, n2, n3);
         }
      }

      this.needsUpdate = false;
   }

   public BlockPosM(int mx, int my, int mz) {
      this(mx, my, mz, 0);
   }

   public BlockPosM(int mx, int my, int mz, int level) {
      super(0, 0, 0);
      this.mx = mx;
      this.my = my;
      this.mz = mz;
      this.level = level;
   }

   @Override
   public BlockPos offset(EnumFacing enumFacing) {
      if (this.level <= 0) {
         return super.offset(enumFacing, 1);
      } else {
         if (this.facings == null) {
            this.facings = new BlockPosM[EnumFacing.VALUES.length];
         }

         if (this.needsUpdate) {
            this.update();
         }

         int index = enumFacing.getIndex();
         BlockPosM blockPosM = this.facings[index];
         if (blockPosM == null) {
            int n2 = this.mx + enumFacing.getFrontOffsetX();
            int n = this.my + enumFacing.getFrontOffsetY();
            int n4 = this.mz + enumFacing.getFrontOffsetZ();
            blockPosM = new BlockPosM(n2, n, n4, this.level - 1);
            this.facings[index] = blockPosM;
         }

         return blockPosM;
      }
   }

   public static Iterable getAllInBoxMutable2(BlockPos blockPos, BlockPos blockPos2) {
      BlockPos blockPos3 = new BlockPos(Math.min(blockPos.getX(), blockPos2.getX()), Math.min(blockPos.getY(), blockPos2.getY()), Math.min(blockPos.getZ(), blockPos2.getZ()));
      BlockPos blockPos4 = new BlockPos(Math.max(blockPos.getX(), blockPos2.getX()), Math.max(blockPos.getY(), blockPos2.getY()), Math.max(blockPos.getZ(), blockPos2.getZ()));
      return new BlockPosM.Anon1(blockPos3, blockPos4);
   }

   @Override
   public BlockPos offset(EnumFacing enumFacing, int n) {
      return n == 1 ? this.offset(enumFacing) : super.offset(enumFacing, n);
   }

   @Override
   public int getZ() {
      return this.mz;
   }

   public void setXyz(int n, int n2, int n3) {
      this.mx = n;
      this.my = n2;
      this.mz = n3;
      this.needsUpdate = true;
   }

   public BlockPos toImmutable() {
      return new BlockPos(this.getX(), this.getY(), this.getZ());
   }

   @Override
   public int getX() {
      return this.mx;
   }

   public void setXyz(double d, double d2, double d3) {
      this.setXyz(MathHelper.floor_double(d), MathHelper.floor_double(d2), MathHelper.floor_double(d3));
   }

   @Override
   public int getY() {
      return this.my;
   }

   public BlockPosM(double d, double d2, double d3) {
      this(MathHelper.floor_double(d), MathHelper.floor_double(d2), MathHelper.floor_double(d3));
   }

   public static final class Anon1 implements Iterable {
      public final BlockPos val$blockPos;
      public final BlockPos val$blockPos2;

      public Iterator iterator() {
         return new AbstractIterator<BlockPosM>() {
            private BlockPosM theBlockPosM = null;

            public BlockPosM computeNext() {
               if (this.theBlockPosM == null) {
                  this.theBlockPosM = new BlockPosM(Anon1.this.val$blockPos2.getX(), Anon1.this.val$blockPos2.getY(), Anon1.this.val$blockPos2.getZ(), 3);
                  return this.theBlockPosM;
               } else if (this.theBlockPosM.equals(Anon1.this.val$blockPos)) {
                  return this.endOfData();
               } else {
                  int n = this.theBlockPosM.getX();
                  int n2 = this.theBlockPosM.getY();
                  int n3 = this.theBlockPosM.getZ();
                  if (n < Anon1.this.val$blockPos.getX()) {
                     n++;
                  } else if (n2 < Anon1.this.val$blockPos.getY()) {
                     n = Anon1.this.val$blockPos2.getX();
                     n2++;
                  } else if (n3 < Anon1.this.val$blockPos.getZ()) {
                     n = Anon1.this.val$blockPos2.getX();
                     n2 = Anon1.this.val$blockPos2.getY();
                     n3++;
                  }

                  this.theBlockPosM.setXyz(n, n2, n3);
                  return this.theBlockPosM;
               }
            }
         };
      }

      public Anon1(BlockPos val$blockPos2, BlockPos val$blockPos) {
         this.val$blockPos2 = val$blockPos2;
         this.val$blockPos = val$blockPos;
      }
   }
}
