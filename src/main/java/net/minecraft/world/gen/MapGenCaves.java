package net.minecraft.world.gen;

import com.google.common.base.Objects;
import java.util.Random;
import net.minecraft.block.BlockSand;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkPrimer;

public class MapGenCaves extends MapGenBase {
   @Override
   public void recursiveGenerate(World world, int n, int n2, int n3, int n4, ChunkPrimer chunkPrimer) {
      int n5 = this.rand.nextInt(this.rand.nextInt(this.rand.nextInt(15) + 1) + 1);
      if (this.rand.nextInt(7) != 0) {
         n5 = 0;
      }

      for (int i = 0; i < n5; i++) {
         double d = n * 16 + this.rand.nextInt(16);
         double d2 = this.rand.nextInt(this.rand.nextInt(120) + 8);
         double d3 = n2 * 16 + this.rand.nextInt(16);
         int n6 = 1;
         if (this.rand.nextInt(4) == 0) {
            this.addRoom(this.rand.nextLong(), n3, n4, chunkPrimer, d, d2, d3);
            n6 += this.rand.nextInt(4);
         }

         for (int j = 0; j < n6; j++) {
            float f = this.rand.nextFloat() * (float) Math.PI * 2.0F;
            float f2 = (this.rand.nextFloat() - 0.5F) * 2.0F / 8.0F;
            float f3 = this.rand.nextFloat() * 2.0F + this.rand.nextFloat();
            if (this.rand.nextInt(10) == 0) {
               f3 *= this.rand.nextFloat() * this.rand.nextFloat() * 3.0F + 1.0F;
            }

            this.addTunnel(this.rand.nextLong(), n3, n4, chunkPrimer, d, d2, d3, f3, f, f2, 0, 0, 1.0);
         }
      }
   }

   public boolean canReplaceBlock(IBlockState iBlockState, IBlockState iBlockState2) {
      return iBlockState.getBlock() == Blocks.stone
         || iBlockState.getBlock() == Blocks.dirt
         || iBlockState.getBlock() == Blocks.grass
         || iBlockState.getBlock() == Blocks.hardened_clay
         || iBlockState.getBlock() == Blocks.stained_hardened_clay
         || iBlockState.getBlock() == Blocks.sandstone
         || iBlockState.getBlock() == Blocks.red_sandstone
         || iBlockState.getBlock() == Blocks.mycelium
         || iBlockState.getBlock() == Blocks.snow_layer
         || (iBlockState.getBlock() == Blocks.sand || iBlockState.getBlock() == Blocks.gravel) && iBlockState2.getBlock().getMaterial() != Material.water;
   }

   public void addTunnel(
      long l,
      int n,
      int n2,
      ChunkPrimer chunkPrimer,
      double d,
      double d2,
      double d3,
      float f,
      float f2,
      float f3,
      int n3,
      int n4,
      double d4
   ) {
      double d5 = n * 16 + 8;
      double d6 = n2 * 16 + 8;
      float f4 = 0.0F;
      float f5 = 0.0F;
      Random random = new Random(l);
      if (n4 <= 0) {
         int n5 = this.range * 16 - 16;
         n4 = n5 - random.nextInt(n5 / 4);
      }

      boolean flag = false;
      if (n3 == -1) {
         n3 = n4 / 2;
         flag = true;
      }

      int n6 = random.nextInt(n4 / 2) + n4 / 4;

      for (boolean flag2 = random.nextInt(6) == 0; n3 < n4; n3++) {
         double d7 = 1.5 + MathHelper.sin(n3 * (float) Math.PI / n4) * f * 1.0F;
         double d8 = d7 * d4;
         float f6 = MathHelper.cos(f3);
         float f7 = MathHelper.sin(f3);
         d += MathHelper.cos(f2) * f6;
         d2 += f7;
         d3 += MathHelper.sin(f2) * f6;
         if (flag2) {
            f3 *= 0.92F;
         } else {
            f3 *= 0.7F;
         }

         f3 += f5 * 0.1F;
         f2 += f4 * 0.1F;
         f5 *= 0.9F;
         f4 *= 0.75F;
         f5 += (random.nextFloat() - random.nextFloat()) * random.nextFloat() * 2.0F;
         f4 += (random.nextFloat() - random.nextFloat()) * random.nextFloat() * 4.0F;
         if (!flag && n3 == n6 && f > 1.0F && n4 > 0) {
            this.addTunnel(
               random.nextLong(),
               n,
               n2,
               chunkPrimer,
               d,
               d2,
               d3,
               random.nextFloat() * 0.5F + 0.5F,
               f2 - (float) (Math.PI / 2),
               f3 / 3.0F,
               n3,
               n4,
               1.0
            );
            this.addTunnel(
               random.nextLong(),
               n,
               n2,
               chunkPrimer,
               d,
               d2,
               d3,
               random.nextFloat() * 0.5F + 0.5F,
               f2 + (float) (Math.PI / 2),
               f3 / 3.0F,
               n3,
               n4,
               1.0
            );
            return;
         }

         if (flag || random.nextInt(4) != 0) {
            double d9 = d - d5;
            double d10 = d3 - d6;
            double d11 = n4 - n3;
            double d12 = f + 2.0F + 16.0F;
            if (d9 * d9 + d10 * d10 - d11 * d11 > d12 * d12) {
               return;
            }

            if (d >= d5 - 16.0 - d7 * 2.0
               && d3 >= d6 - 16.0 - d7 * 2.0
               && d <= d5 + 16.0 + d7 * 2.0
               && d3 <= d6 + 16.0 + d7 * 2.0) {
               int n7 = MathHelper.floor_double(d - d7) - n * 16 - 1;
               int n8 = MathHelper.floor_double(d + d7) - n * 16 + 1;
               int n9 = MathHelper.floor_double(d2 - d8) - 1;
               int n10 = MathHelper.floor_double(d2 + d8) + 1;
               int n11 = MathHelper.floor_double(d3 - d7) - n2 * 16 - 1;
               int n12 = MathHelper.floor_double(d3 + d7) - n2 * 16 + 1;
               if (n7 < 0) {
                  n7 = 0;
               }

               if (n8 > 16) {
                  n8 = 16;
               }

               if (n9 < 1) {
                  n9 = 1;
               }

               if (n10 > 248) {
                  n10 = 248;
               }

               if (n11 < 0) {
                  n11 = 0;
               }

               if (n12 > 16) {
                  n12 = 16;
               }

               boolean flag3 = false;

               for (int i = n7; !flag3 && i < n8; i++) {
                  for (int j = n11; !flag3 && j < n12; j++) {
                     for (int k = n10 + 1; !flag3 && k >= n9 - 1; k--) {
                        if (k >= 0 && k < 256) {
                           IBlockState iBlockState = chunkPrimer.getBlockState(i, k, j);
                           if (iBlockState.getBlock() == Blocks.flowing_water || iBlockState.getBlock() == Blocks.water) {
                              flag3 = true;
                           }

                           if (k != n9 - 1 && i != n7 && i != n8 - 1 && j != n11 && j != n12 - 1) {
                              k = n9;
                           }
                        }
                     }
                  }
               }

               if (!flag3) {
                  BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

                  for (int m = n7; m < n8; m++) {
                     double d13 = (m + n * 16 + 0.5 - d) / d7;

                     for (int index = n11; index < n12; index++) {
                        double d14 = (index + n2 * 16 + 0.5 - d3) / d7;
                        boolean flag4 = false;
                        if (d13 * d13 + d14 * d14 < 1.0) {
                           for (int index2 = n10; index2 > n9; index2--) {
                              double d15 = (index2 - 1 + 0.5 - d2) / d8;
                              if (d15 > -0.7 && d13 * d13 + d15 * d15 + d14 * d14 < 1.0) {
                                 IBlockState iBlockState2 = chunkPrimer.getBlockState(m, index2, index);
                                 IBlockState iBlockState3 = Objects.firstNonNull(chunkPrimer.getBlockState(m, index2 + 1, index), Blocks.air.getDefaultState());
                                 if (iBlockState2.getBlock() == Blocks.grass || iBlockState2.getBlock() == Blocks.mycelium) {
                                    flag4 = true;
                                 }

                                 if (this.canReplaceBlock(iBlockState2, iBlockState3)) {
                                    if (index2 - 1 < 10) {
                                       chunkPrimer.setBlockState(m, index2, index, Blocks.lava.getDefaultState());
                                    } else {
                                       chunkPrimer.setBlockState(m, index2, index, Blocks.air.getDefaultState());
                                       if (iBlockState3.getBlock() == Blocks.sand) {
                                          chunkPrimer.setBlockState(
                                             m,
                                             index2 + 1,
                                             index,
                                             iBlockState3.getValue(BlockSand.VARIANT) == BlockSand.EnumType.RED_SAND
                                                ? Blocks.red_sandstone.getDefaultState()
                                                : Blocks.sandstone.getDefaultState()
                                          );
                                       }

                                       if (flag4 && chunkPrimer.getBlockState(m, index2 - 1, index).getBlock() == Blocks.dirt) {
                                          mutableBlockPos.set(m + n * 16, 0, index + n2 * 16);
                                          chunkPrimer.setBlockState(
                                             m, index2 - 1, index, this.worldObj.getBiomeGenForCoords(mutableBlockPos).topBlock.getBlock().getDefaultState()
                                          );
                                       }
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }

                  if (flag) {
                     break;
                  }
               }
            }
         }
      }
   }

   public void addRoom(long l, int n, int n2, ChunkPrimer chunkPrimer, double d, double d2, double d3) {
      this.addTunnel(l, n, n2, chunkPrimer, d, d2, d3, 1.0F + this.rand.nextFloat() * 6.0F, 0.0F, 0.0F, -1, -1, 0.5);
   }
}
