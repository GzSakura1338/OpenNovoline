package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockCocoa;
import net.minecraft.block.BlockDirectional;
import net.minecraft.block.BlockLeaves;
import net.minecraft.block.BlockOldLeaf;
import net.minecraft.block.BlockOldLog;
import net.minecraft.block.BlockPlanks;
import net.minecraft.block.BlockVine;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class WorldGenTrees extends WorldGenAbstractTree {
   private static final IBlockState OAK_LOG = Blocks.log.getDefaultState().withProperty(BlockOldLog.VARIANT, BlockPlanks.EnumType.OAK);
   private static final IBlockState OAK_LEAVES = Blocks.leaves
      .getDefaultState()
      .withProperty(BlockOldLeaf.VARIANT, BlockPlanks.EnumType.OAK)
      .withProperty(BlockLeaves.CHECK_DECAY, Boolean.FALSE);
   private final int minTreeHeight;
   private final IBlockState metaWood;
   private final boolean vinesGrow;
   private final IBlockState metaLeaves;

   @Override
   public boolean generate(World world, Random random, BlockPos blockPos) {
      int n = random.nextInt(3) + this.minTreeHeight;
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
            if ((block == Blocks.grass || block == Blocks.dirt || block == Blocks.farmland) && blockPos.getY() < 256 - n - 1) {
               this.setDirtAt(world, blockPos.down());
               int n3 = 3;
               int n4 = 0;

               for (int l = blockPos.getY() - n3 + n; l <= blockPos.getY() + n; l++) {
                  int n5 = l - (blockPos.getY() + n);
                  int n6 = n4 + 1 - n5 / 2;

                  for (int m = blockPos.getX() - n6; m <= blockPos.getX() + n6; m++) {
                     int n7 = m - blockPos.getX();

                     for (int index = blockPos.getZ() - n6; index <= blockPos.getZ() + n6; index++) {
                        int n8 = index - blockPos.getZ();
                        if (Math.abs(n7) != n6 || Math.abs(n8) != n6 || random.nextInt(2) != 0 && n5 != 0) {
                           BlockPos blockPos2 = new BlockPos(m, l, index);
                           Block block2 = world.getBlockState(blockPos2).getBlock();
                           if (block2.getMaterial() == Material.air || block2.getMaterial() == Material.leaves || block2.getMaterial() == Material.vine) {
                              this.setBlockAndNotifyAdequately(world, blockPos2, this.metaLeaves);
                           }
                        }
                     }
                  }
               }

               for (int index2 = 0; index2 < n; index2++) {
                  Block block3 = world.getBlockState(blockPos.up(index2)).getBlock();
                  if (block3.getMaterial() == Material.air || block3.getMaterial() == Material.leaves || block3.getMaterial() == Material.vine) {
                     this.setBlockAndNotifyAdequately(world, blockPos.up(index2), this.metaWood);
                     if (this.vinesGrow && index2 > 0) {
                        if (random.nextInt(3) > 0 && world.isAirBlock(blockPos.add(-1, index2, 0))) {
                           this.placeVine(world, blockPos.add(-1, index2, 0), BlockVine.EAST);
                        }

                        if (random.nextInt(3) > 0 && world.isAirBlock(blockPos.add(1, index2, 0))) {
                           this.placeVine(world, blockPos.add(1, index2, 0), BlockVine.WEST);
                        }

                        if (random.nextInt(3) > 0 && world.isAirBlock(blockPos.add(0, index2, -1))) {
                           this.placeVine(world, blockPos.add(0, index2, -1), BlockVine.SOUTH);
                        }

                        if (random.nextInt(3) > 0 && world.isAirBlock(blockPos.add(0, index2, 1))) {
                           this.placeVine(world, blockPos.add(0, index2, 1), BlockVine.NORTH);
                        }
                     }
                  }
               }

               if (this.vinesGrow) {
                  for (int index3 = blockPos.getY() - 3 + n; index3 <= blockPos.getY() + n; index3++) {
                     int n9 = index3 - (blockPos.getY() + n);
                     int n10 = 2 - n9 / 2;
                     BlockPos.MutableBlockPos mutableBlockPos2 = new BlockPos.MutableBlockPos();

                     for (int index4 = blockPos.getX() - n10; index4 <= blockPos.getX() + n10; index4++) {
                        for (int index5 = blockPos.getZ() - n10; index5 <= blockPos.getZ() + n10; index5++) {
                           mutableBlockPos2.set(index4, index3, index5);
                           if (world.getBlockState(mutableBlockPos2).getBlock().getMaterial() == Material.leaves) {
                              BlockPos blockPos3 = mutableBlockPos2.west();
                              BlockPos blockPos4 = mutableBlockPos2.east();
                              BlockPos blockPos5 = mutableBlockPos2.north();
                              BlockPos blockPos6 = mutableBlockPos2.south();
                              if (random.nextInt(4) == 0 && world.getBlockState(blockPos3).getBlock().getMaterial() == Material.air) {
                                 this.growVineColumn(world, blockPos3, BlockVine.EAST);
                              }

                              if (random.nextInt(4) == 0 && world.getBlockState(blockPos4).getBlock().getMaterial() == Material.air) {
                                 this.growVineColumn(world, blockPos4, BlockVine.WEST);
                              }

                              if (random.nextInt(4) == 0 && world.getBlockState(blockPos5).getBlock().getMaterial() == Material.air) {
                                 this.growVineColumn(world, blockPos5, BlockVine.SOUTH);
                              }

                              if (random.nextInt(4) == 0 && world.getBlockState(blockPos6).getBlock().getMaterial() == Material.air) {
                                 this.growVineColumn(world, blockPos6, BlockVine.NORTH);
                              }
                           }
                        }
                     }
                  }

                  if (random.nextInt(5) == 0 && n > 5) {
                     for (int index6 = 0; index6 < 2; index6++) {
                        for (Object object : EnumFacing.Plane.HORIZONTAL) {
                           if (random.nextInt(4 - index6) == 0) {
                              EnumFacing opposite = ((EnumFacing)object).getOpposite();
                              this.placeCocoa(
                                 world, random.nextInt(3), blockPos.add(opposite.getFrontOffsetX(), n - 5 + index6, opposite.getFrontOffsetZ()), (EnumFacing)object
                              );
                           }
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

   public WorldGenTrees(boolean doBlockNotify, int minTreeHeight, IBlockState metaWood, IBlockState metaLeaves, boolean vinesGrow) {
      super(doBlockNotify);
      this.minTreeHeight = minTreeHeight;
      this.metaWood = metaWood;
      this.metaLeaves = metaLeaves;
      this.vinesGrow = vinesGrow;
   }

   private void growVineColumn(World world, BlockPos blockPos, PropertyBool propertyBool) {
      this.placeVine(world, blockPos, propertyBool);
      int n = 4;

      for (BlockPos blockPos2 = blockPos.down(); world.getBlockState(blockPos2).getBlock().getMaterial() == Material.air && n > 0; n--) {
         this.placeVine(world, blockPos2, propertyBool);
         blockPos2 = blockPos2.down();
      }
   }

   private void placeVine(World world, BlockPos blockPos, PropertyBool propertyBool) {
      this.setBlockAndNotifyAdequately(world, blockPos, Blocks.vine.getDefaultState().withProperty(propertyBool, Boolean.TRUE));
   }

   private void placeCocoa(World world, int n, BlockPos blockPos, EnumFacing enumFacing) {
      this.setBlockAndNotifyAdequately(
         world, blockPos, Blocks.cocoa.getDefaultState().withProperty(BlockCocoa.AGE, n).withProperty(BlockDirectional.FACING, enumFacing)
      );
   }

   public WorldGenTrees(boolean doBlockNotify) {
      this(doBlockNotify, 4, OAK_LOG, OAK_LEAVES, false);
   }
}
