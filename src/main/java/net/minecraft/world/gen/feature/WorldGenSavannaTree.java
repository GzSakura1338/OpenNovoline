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

public class WorldGenSavannaTree extends WorldGenAbstractTree {
   private static final IBlockState ACACIA_LOG = Blocks.log2.getDefaultState().withProperty(BlockNewLog.VARIANT, BlockPlanks.EnumType.ACACIA);
   private static final IBlockState ACACIA_LEAVES = Blocks.leaves2
      .getDefaultState()
      .withProperty(BlockNewLeaf.VARIANT, BlockPlanks.EnumType.ACACIA)
      .withProperty(BlockLeaves.CHECK_DECAY, Boolean.FALSE);

   public WorldGenSavannaTree(boolean doBlockNotify) {
      super(doBlockNotify);
   }

   @Override
   public boolean generate(World world, Random random, BlockPos blockPos) {
      int n = random.nextInt(3) + random.nextInt(3) + 5;
      boolean flag = true;
      if (blockPos.getY() >= 1 && blockPos.getY() + n + 1 <= 256) {
         for (int i = blockPos.getY(); i <= blockPos.getY() + 1 + n; i++) {
            int n2 = 1;
            if (i == blockPos.getY()) {
               n2 = 0;
            }

            if (i >= blockPos.getY() + 1 + n - 2) {
               n2 = 2;
            }

            BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

            for (int j = blockPos.getX() - n2; j <= blockPos.getX() + n2 && flag; j++) {
               for (int k = blockPos.getZ() - n2; k <= blockPos.getZ() + n2 && flag; k++) {
                  if (i < 0 || i >= 256) {
                     flag = false;
                  } else if (!this.canGrowInto(world.getBlockState(mutableBlockPos.set(j, i, k)).getBlock())) {
                     flag = false;
                  }
               }
            }
         }

         if (!flag) {
            return false;
         } else {
            Block block = world.getBlockState(blockPos.down()).getBlock();
            if ((block == Blocks.grass || block == Blocks.dirt) && blockPos.getY() < 256 - n - 1) {
               this.setDirtAt(world, blockPos.down());
               EnumFacing enumFacing = EnumFacing.Plane.HORIZONTAL.random(random);
               int n3 = n - random.nextInt(4) - 1;
               int n4 = 3 - random.nextInt(3);
               int n5 = blockPos.getX();
               int n6 = blockPos.getZ();
               int n7 = 0;

               for (int l = 0; l < n; l++) {
                  int n8 = blockPos.getY() + l;
                  if (l >= n3 && n4 > 0) {
                     n5 += enumFacing.getFrontOffsetX();
                     n6 += enumFacing.getFrontOffsetZ();
                     n4--;
                  }

                  BlockPos blockPos2 = new BlockPos(n5, n8, n6);
                  Material material = world.getBlockState(blockPos2).getBlock().getMaterial();
                  if (material == Material.air || material == Material.leaves) {
                     this.placeLog(world, blockPos2);
                     n7 = n8;
                  }
               }

               BlockPos blockPos3 = new BlockPos(n5, n7, n6);

               for (int m = -3; m <= 3; m++) {
                  for (int index = -3; index <= 3; index++) {
                     if (Math.abs(m) != 3 || Math.abs(index) != 3) {
                        this.placeLeafIfPossible(world, blockPos3.add(m, 0, index));
                     }
                  }
               }

               blockPos3 = blockPos3.up();

               for (int index2 = -1; index2 <= 1; index2++) {
                  for (int index3 = -1; index3 <= 1; index3++) {
                     this.placeLeafIfPossible(world, blockPos3.add(index2, 0, index3));
                  }
               }

               this.placeLeafIfPossible(world, blockPos3.east(2));
               this.placeLeafIfPossible(world, blockPos3.west(2));
               this.placeLeafIfPossible(world, blockPos3.south(2));
               this.placeLeafIfPossible(world, blockPos3.north(2));
               n5 = blockPos.getX();
               n6 = blockPos.getZ();
               EnumFacing enumFacing2 = EnumFacing.Plane.HORIZONTAL.random(random);
               if (enumFacing2 != enumFacing) {
                  int n9 = n3 - random.nextInt(2) - 1;
                  int n10 = 1 + random.nextInt(3);
                  n7 = 0;

                  for (int index4 = n9; index4 < n && n10 > 0; n10--) {
                     if (index4 >= 1) {
                        int n11 = blockPos.getY() + index4;
                        n5 += enumFacing2.getFrontOffsetX();
                        n6 += enumFacing2.getFrontOffsetZ();
                        BlockPos blockPos4 = new BlockPos(n5, n11, n6);
                        Material material2 = world.getBlockState(blockPos4).getBlock().getMaterial();
                        if (material2 == Material.air || material2 == Material.leaves) {
                           this.placeLog(world, blockPos4);
                           n7 = n11;
                        }
                     }

                     index4++;
                  }

                  if (n7 > 0) {
                     BlockPos blockPos5 = new BlockPos(n5, n7, n6);

                     for (int index5 = -2; index5 <= 2; index5++) {
                        for (int index6 = -2; index6 <= 2; index6++) {
                           if (Math.abs(index5) != 2 || Math.abs(index6) != 2) {
                              this.placeLeafIfPossible(world, blockPos5.add(index5, 0, index6));
                           }
                        }
                     }

                     blockPos5 = blockPos5.up();

                     for (int index7 = -1; index7 <= 1; index7++) {
                        for (int index8 = -1; index8 <= 1; index8++) {
                           this.placeLeafIfPossible(world, blockPos5.add(index7, 0, index8));
                        }
                     }
                  }
               }

               return true;
            } else {
               return false;
            }
         }
      } else {
         return false;
      }
   }

   private void placeLeafIfPossible(World world, BlockPos blockPos) {
      Material material = world.getBlockState(blockPos).getBlock().getMaterial();
      if (material == Material.air || material == Material.leaves) {
         this.setBlockAndNotifyAdequately(world, blockPos, ACACIA_LEAVES);
      }
   }

   private void placeLog(World world, BlockPos blockPos) {
      this.setBlockAndNotifyAdequately(world, blockPos, ACACIA_LOG);
   }
}
