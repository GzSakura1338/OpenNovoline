package net.minecraft.world.gen.feature;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLeaves;
import net.minecraft.block.BlockLog;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class WorldGenBigTree extends WorldGenAbstractTree {
   public int height;
   public double leafDensity;
   private World world;
   public double branchSlope;
   public int leafDistanceLimit;
   public int heightLimit;
   public double heightAttenuation;
   public int trunkSize;
   public List<WorldGenBigTree.FoliageCoordinates> foliageNodes;
   private BlockPos basePos = BlockPos.ORIGIN;
   private Random rand;
   public double scaleWidth;
   public int heightLimitLimit;

   @Override
   public void setDecorationDefaults() {
      this.leafDistanceLimit = 5;
   }

   public WorldGenBigTree(boolean doBlockNotify) {
      super(doBlockNotify);
      this.heightAttenuation = 0.618;
      this.branchSlope = 0.381;
      this.scaleWidth = 1.0;
      this.leafDensity = 1.0;
      this.trunkSize = 1;
      this.heightLimitLimit = 12;
      this.leafDistanceLimit = 4;
   }

   public void generateLeafNodeList() {
      this.height = (int)(this.heightLimit * this.heightAttenuation);
      if (this.height >= this.heightLimit) {
         this.height = this.heightLimit - 1;
      }

      int n = (int)(1.382 + Math.pow(this.leafDensity * this.heightLimit / 13.0, 2.0));
      if (n < 1) {
         n = 1;
      }

      int n2 = this.basePos.getY() + this.height;
      int n3 = this.heightLimit - this.leafDistanceLimit;
      this.foliageNodes = Lists.<WorldGenBigTree.FoliageCoordinates>newArrayList();
      this.foliageNodes.add(new WorldGenBigTree.FoliageCoordinates(this.basePos.up(n3), n2));

      for (; n3 >= 0; n3--) {
         float f = this.layerSize(n3);
         if (f >= 0.0F) {
            for (int i = 0; i < n; i++) {
               double d = this.scaleWidth * f * (this.rand.nextFloat() + 0.328);
               double d2 = this.rand.nextFloat() * 2.0F * Math.PI;
               double d3 = d * MathHelper.calculateAmount(d2) + 0.5;
               double d4 = d * MathHelper.calculateAmount2(d2) + 0.5;
               BlockPos blockPos = this.basePos.add(d3, (double)(n3 - 1), d4);
               BlockPos blockPos2 = blockPos.up(this.leafDistanceLimit);
               if (this.checkBlockLine(blockPos, blockPos2) == -1) {
                  int n4 = this.basePos.getX() - blockPos.getX();
                  int n5 = this.basePos.getZ() - blockPos.getZ();
                  double d5 = blockPos.getY() - Math.sqrt(n4 * n4 + n5 * n5) * this.branchSlope;
                  int n6 = d5 > n2 ? n2 : (int)d5;
                  BlockPos blockPos3 = new BlockPos(this.basePos.getX(), n6, this.basePos.getZ());
                  if (this.checkBlockLine(blockPos3, blockPos) == -1) {
                     this.foliageNodes.add(new WorldGenBigTree.FoliageCoordinates(blockPos, blockPos3.getY()));
                  }
               }
            }
         }
      }
   }

   public int checkBlockLine(BlockPos blockPos, BlockPos blockPos2) {
      BlockPos blockPos3 = blockPos2.add(-blockPos.getX(), -blockPos.getY(), -blockPos.getZ());
      int n = this.getGreatestDistance(blockPos3);
      float f = (float)blockPos3.getX() / n;
      float f2 = (float)blockPos3.getY() / n;
      float f3 = (float)blockPos3.getZ() / n;
      if (n != 0) {
         for (int i = 0; i <= n; i++) {
            BlockPos blockPos4 = blockPos.add((double)(0.5F + i * f), (double)(0.5F + i * f2), (double)(0.5F + i * f3));
            if (!this.canGrowInto(this.world.getBlockState(blockPos4).getBlock())) {
               return i;
            }
         }
      }

      return -1;
   }

   private BlockLog.EnumAxis getLogAxis(BlockPos blockPos, BlockPos blockPos2) {
      BlockLog.EnumAxis enumAxis = BlockLog.EnumAxis.Y;
      int n = Math.abs(blockPos2.getX() - blockPos.getX());
      int n2 = Math.abs(blockPos2.getZ() - blockPos.getZ());
      int n3 = Math.max(n, n2);
      if (n3 > 0) {
         if (n == n3) {
            enumAxis = BlockLog.EnumAxis.X;
         } else {
            enumAxis = BlockLog.EnumAxis.Z;
         }
      }

      return enumAxis;
   }

   public void generateTrunk() {
      BlockPos blockPos = this.basePos;
      BlockPos blockPos2 = this.basePos.up(this.height);
      Block block = Blocks.log;
      this.placeBlockLine(blockPos, blockPos2, block);
      if (this.trunkSize == 2) {
         this.placeBlockLine(blockPos.east(), blockPos2.east(), block);
         this.placeBlockLine(blockPos.east().south(), blockPos2.east().south(), block);
         this.placeBlockLine(blockPos.south(), blockPos2.south(), block);
      }
   }

   @Override
   public boolean generate(World world, Random random, BlockPos blockPos) {
      this.world = world;
      this.basePos = blockPos;
      this.rand = new Random(random.nextLong());
      if (this.heightLimit == 0) {
         this.heightLimit = 5 + this.rand.nextInt(this.heightLimitLimit);
      }

      if (!this.validTreeLocation()) {
         return false;
      } else {
         this.generateLeafNodeList();
         this.generateLeaves();
         this.generateTrunk();
         this.generateLeafNodeBases();
         return true;
      }
   }

   public void generateLeafNode(BlockPos blockPos) {
      for (int i = 0; i < this.leafDistanceLimit; i++) {
         this.generateLeafLayer(blockPos.up(i), this.leafSize(i), Blocks.leaves.getDefaultState().withProperty(BlockLeaves.CHECK_DECAY, Boolean.FALSE));
      }
   }

   public void generateLeaves() {
      for (WorldGenBigTree.FoliageCoordinates foliageCoordinates : this.foliageNodes) {
         this.generateLeafNode(foliageCoordinates);
      }
   }

   public void generateLeafLayer(BlockPos blockPos, float f, IBlockState iBlockState) {
      int n = (int)(f + 0.618);

      for (int i = -n; i <= n; i++) {
         for (int j = -n; j <= n; j++) {
            if (Math.pow(Math.abs(i) + 0.5, 2.0) + Math.pow(Math.abs(j) + 0.5, 2.0) <= f * f) {
               BlockPos blockPos2 = blockPos.add(i, 0, j);
               Material material = this.world.getBlockState(blockPos2).getBlock().getMaterial();
               if (material == Material.air || material == Material.leaves) {
                  this.setBlockAndNotifyAdequately(this.world, blockPos2, iBlockState);
               }
            }
         }
      }
   }

   public float leafSize(int n) {
      return n >= 0 && n < this.leafDistanceLimit ? (n != 0 && n != this.leafDistanceLimit - 1 ? 3.0F : 2.0F) : -1.0F;
   }

   public void placeBlockLine(BlockPos blockPos, BlockPos blockPos2, Block block) {
      BlockPos blockPos3 = blockPos2.add(-blockPos.getX(), -blockPos.getY(), -blockPos.getZ());
      int n = this.getGreatestDistance(blockPos3);
      float f = (float)blockPos3.getX() / n;
      float f2 = (float)blockPos3.getY() / n;
      float f3 = (float)blockPos3.getZ() / n;

      for (int i = 0; i <= n; i++) {
         BlockPos blockPos4 = blockPos.add((double)(0.5F + i * f), (double)(0.5F + i * f2), (double)(0.5F + i * f3));
         BlockLog.EnumAxis enumAxis = this.getLogAxis(blockPos, blockPos4);
         this.setBlockAndNotifyAdequately(this.world, blockPos4, block.getDefaultState().withProperty(BlockLog.LOG_AXIS, enumAxis));
      }
   }

   public boolean leafNodeNeedsBase(int n) {
      return n >= this.heightLimit * 0.2;
   }

   public void generateLeafNodeBases() {
      for (WorldGenBigTree.FoliageCoordinates foliageCoordinates : this.foliageNodes) {
         int baseY = foliageCoordinates.getBaseY();
         BlockPos blockPos = new BlockPos(this.basePos.getX(), baseY, this.basePos.getZ());
         if (!blockPos.equals(foliageCoordinates) && this.leafNodeNeedsBase(baseY - this.basePos.getY())) {
            this.placeBlockLine(blockPos, foliageCoordinates, Blocks.log);
         }
      }
   }

   private boolean validTreeLocation() {
      Block block = this.world.getBlockState(this.basePos.down()).getBlock();
      if (block != Blocks.dirt && block != Blocks.grass && block != Blocks.farmland) {
         return false;
      } else {
         int n = this.checkBlockLine(this.basePos, this.basePos.up(this.heightLimit - 1));
         if (n == -1) {
            return true;
         } else if (n < 6) {
            return false;
         } else {
            this.heightLimit = n;
            return true;
         }
      }
   }

   public float layerSize(int n) {
      if (n < this.heightLimit * 0.3F) {
         return -1.0F;
      } else {
         float f = this.heightLimit / 2.0F;
         float f2 = f - n;
         float f3 = (float)Math.sqrt(f * f - f2 * f2);
         if (f2 == 0.0F) {
            f3 = f;
         } else if (Math.abs(f2) >= f) {
            return 0.0F;
         }

         return f3 * 0.5F;
      }
   }

   private int getGreatestDistance(BlockPos blockPos) {
      int n = MathHelper.abs_int(blockPos.getX());
      int n2 = MathHelper.abs_int(blockPos.getY());
      int n3 = MathHelper.abs_int(blockPos.getZ());
      return n3 > n && n3 > n2 ? n3 : Math.max(n2, n);
   }

   public static class FoliageCoordinates extends BlockPos {
      private final int baseY;

      public FoliageCoordinates(BlockPos blockPos, int baseY) {
         super(blockPos.getX(), blockPos.getY(), blockPos.getZ());
         this.baseY = baseY;
      }

      public int getBaseY() {
         return this.baseY;
      }
   }
}
