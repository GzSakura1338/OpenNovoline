package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLeaves;
import net.minecraft.block.BlockNewLeaf;
import net.minecraft.block.BlockNewLog;
import net.minecraft.block.BlockPlanks;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class WorldGenCanopyTree extends WorldGenAbstractTree {
   private static final IBlockState DARK_OAK_LOG = Blocks.log2.getDefaultState().withProperty(BlockNewLog.VARIANT, BlockPlanks.EnumType.DARK_OAK);
   private static final IBlockState DARK_OAK_LEAVES = Blocks.leaves2
      .getDefaultState()
      .withProperty(BlockNewLeaf.VARIANT, BlockPlanks.EnumType.DARK_OAK)
      .withProperty(BlockLeaves.CHECK_DECAY, Boolean.FALSE);

   private void placeLeafIfPossible(World world, int n, int n2, int n3) {
      BlockPos blockPos = new BlockPos(n, n2, n3);
      Block block = world.getBlockState(blockPos).getBlock();
      if (block.getMaterial() == Material.air) {
         this.setBlockAndNotifyAdequately(world, blockPos, DARK_OAK_LEAVES);
      }
   }

   private boolean canGenerateTree(World world, BlockPos blockPos, int n) {
      int n2 = blockPos.getX();
      int n3 = blockPos.getY();
      int n4 = blockPos.getZ();
      BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

      for (int i = 0; i <= n + 1; i++) {
         int n5 = 1;
         if (i == 0) {
            n5 = 0;
         }

         if (i >= n - 1) {
            n5 = 2;
         }

         for (int j = -n5; j <= n5; j++) {
            for (int k = -n5; k <= n5; k++) {
               if (!this.canGrowInto(world.getBlockState(mutableBlockPos.set(n2 + j, n3 + i, n4 + k)).getBlock())) {
                  return false;
               }
            }
         }
      }

      return true;
   }

   public WorldGenCanopyTree(boolean doBlockNotify) {
      super(doBlockNotify);
   }

   private void placeLogIfPossible(World world, BlockPos blockPos) {
      if (this.canGrowInto(world.getBlockState(blockPos).getBlock())) {
         this.setBlockAndNotifyAdequately(world, blockPos, DARK_OAK_LOG);
      }
   }

   @Override
   public boolean generate(World world, Random random, BlockPos blockPos) {
      int n = random.nextInt(3) + random.nextInt(2) + 6;
      int n2 = blockPos.getX();
      int n3 = blockPos.getY();
      int n4 = blockPos.getZ();
      if (n3 >= 1 && n3 + n + 1 < 256) {
         BlockPos blockPos2 = blockPos.down();
         Block block = world.getBlockState(blockPos2).getBlock();
         if (block != Blocks.grass && block != Blocks.dirt) {
            return false;
         } else if (!this.canGenerateTree(world, blockPos, n)) {
            return false;
         } else {
            this.setDirtAt(world, blockPos2);
            this.setDirtAt(world, blockPos2.east());
            this.setDirtAt(world, blockPos2.south());
            this.setDirtAt(world, blockPos2.south().east());
            EnumFacing enumFacing = EnumFacing.Plane.HORIZONTAL.random(random);
            int n5 = n - random.nextInt(4);
            int n6 = 2 - random.nextInt(3);
            int n7 = n2;
            int n8 = n4;
            int n9 = n3 + n - 1;

            for (int i = 0; i < n; i++) {
               if (i >= n5 && n6 > 0) {
                  n7 += enumFacing.getFrontOffsetX();
                  n8 += enumFacing.getFrontOffsetZ();
                  n6--;
               }

               int n10 = n3 + i;
               BlockPos blockPos3 = new BlockPos(n7, n10, n8);
               Material material = world.getBlockState(blockPos3).getBlock().getMaterial();
               if (material == Material.air || material == Material.leaves) {
                  this.placeLogIfPossible(world, blockPos3);
                  this.placeLogIfPossible(world, blockPos3.east());
                  this.placeLogIfPossible(world, blockPos3.south());
                  this.placeLogIfPossible(world, blockPos3.east().south());
               }
            }

            for (int j = -2; j <= 0; j++) {
               for (int k = -2; k <= 0; k++) {
                  int n11 = -1;
                  this.placeLeafIfPossible(world, n7 + j, n9 + n11, n8 + k);
                  this.placeLeafIfPossible(world, 1 + n7 - j, n9 + n11, n8 + k);
                  this.placeLeafIfPossible(world, n7 + j, n9 + n11, 1 + n8 - k);
                  this.placeLeafIfPossible(world, 1 + n7 - j, n9 + n11, 1 + n8 - k);
                  if ((j > -2 || k > -1) && (j != -1 || k != -2)) {
                     n11 = 1;
                     this.placeLeafIfPossible(world, n7 + j, n9 + n11, n8 + k);
                     this.placeLeafIfPossible(world, 1 + n7 - j, n9 + n11, n8 + k);
                     this.placeLeafIfPossible(world, n7 + j, n9 + n11, 1 + n8 - k);
                     this.placeLeafIfPossible(world, 1 + n7 - j, n9 + n11, 1 + n8 - k);
                  }
               }
            }

            if (random.nextBoolean()) {
               this.placeLeafIfPossible(world, n7, n9 + 2, n8);
               this.placeLeafIfPossible(world, n7 + 1, n9 + 2, n8);
               this.placeLeafIfPossible(world, n7 + 1, n9 + 2, n8 + 1);
               this.placeLeafIfPossible(world, n7, n9 + 2, n8 + 1);
            }

            for (int l = -3; l <= 4; l++) {
               for (int m = -3; m <= 4; m++) {
                  if ((l != -3 || m != -3)
                     && (l != -3 || m != 4)
                     && (l != 4 || m != -3)
                     && (l != 4 || m != 4)
                     && (Math.abs(l) < 3 || Math.abs(m) < 3)) {
                     this.placeLeafIfPossible(world, n7 + l, n9, n8 + m);
                  }
               }
            }

            for (int index = -1; index <= 2; index++) {
               for (int index2 = -1; index2 <= 2; index2++) {
                  if ((index < 0 || index > 1 || index2 < 0 || index2 > 1) && random.nextInt(3) <= 0) {
                     int n12 = random.nextInt(3) + 2;

                     for (int index3 = 0; index3 < n12; index3++) {
                        this.placeLogIfPossible(world, new BlockPos(n2 + index, n9 - index3 - 1, n4 + index2));
                     }

                     for (int index4 = -1; index4 <= 1; index4++) {
                        for (int index5 = -1; index5 <= 1; index5++) {
                           this.placeLeafIfPossible(world, n7 + index + index4, n9, n8 + index2 + index5);
                        }
                     }

                     for (int index6 = -2; index6 <= 2; index6++) {
                        for (int index7 = -2; index7 <= 2; index7++) {
                           if (Math.abs(index6) != 2 || Math.abs(index7) != 2) {
                              this.placeLeafIfPossible(world, n7 + index + index6, n9 - 1, n8 + index2 + index7);
                           }
                        }
                     }
                  }
               }
            }

            return true;
         }
      } else {
         return false;
      }
   }
}
