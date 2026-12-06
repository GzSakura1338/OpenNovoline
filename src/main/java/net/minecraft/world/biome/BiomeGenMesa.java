package net.minecraft.world.biome;

import java.util.Arrays;
import java.util.Random;
import net.minecraft.block.BlockColored;
import net.minecraft.block.BlockDirt;
import net.minecraft.block.BlockSand;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkPrimer;
import net.minecraft.world.gen.NoiseGeneratorPerlin;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;

public class BiomeGenMesa extends BiomeGenBase {
   private NoiseGeneratorPerlin clayBandOffsetNoise;
   private NoiseGeneratorPerlin brycePillarNoise;
   private boolean forest;
   private boolean brycePillars;
   private long worldSeed;
   private NoiseGeneratorPerlin brycePillarRoofNoise;
   private IBlockState[] clayBands;

   @Override
   public int getGrassColorAtPos(BlockPos blockPos) {
      return 9470285;
   }

   private void generateBands(long l) {
      this.clayBands = new IBlockState[64];
      Arrays.fill(this.clayBands, Blocks.hardened_clay.getDefaultState());
      Random random = new Random(l);
      this.clayBandOffsetNoise = new NoiseGeneratorPerlin(random, 1);

      for (int i = 0; i < 64; i++) {
         i += random.nextInt(5) + 1;
         if (i < 64) {
            this.clayBands[i] = Blocks.stained_hardened_clay.getDefaultState().withProperty(BlockColored.COLOR, EnumDyeColor.ORANGE);
         }
      }

      int n = random.nextInt(4) + 2;

      for (int j = 0; j < n; j++) {
         int n2 = random.nextInt(3) + 1;
         int n3 = random.nextInt(64);

         for (int k = 0; n3 + k < 64 && k < n2; k++) {
            this.clayBands[n3 + k] = Blocks.stained_hardened_clay.getDefaultState().withProperty(BlockColored.COLOR, EnumDyeColor.YELLOW);
         }
      }

      int n4 = random.nextInt(4) + 2;

      for (int m = 0; m < n4; m++) {
         int n5 = random.nextInt(3) + 2;
         int n6 = random.nextInt(64);

         for (int index = 0; n6 + index < 64 && index < n5; index++) {
            this.clayBands[n6 + index] = Blocks.stained_hardened_clay.getDefaultState().withProperty(BlockColored.COLOR, EnumDyeColor.BROWN);
         }
      }

      int n7 = random.nextInt(4) + 2;

      for (int index2 = 0; index2 < n7; index2++) {
         int n8 = random.nextInt(3) + 1;
         int n9 = random.nextInt(64);

         for (int index3 = 0; n9 + index3 < 64 && index3 < n8; index3++) {
            this.clayBands[n9 + index3] = Blocks.stained_hardened_clay.getDefaultState().withProperty(BlockColored.COLOR, EnumDyeColor.RED);
         }
      }

      int n10 = random.nextInt(3) + 3;
      int n11 = 0;

      for (int index4 = 0; index4 < n10; index4++) {
         int n12 = 1;
         n11 += random.nextInt(16) + 4;

         for (int index5 = 0; n11 + index5 < 64 && index5 < n12; index5++) {
            this.clayBands[n11 + index5] = Blocks.stained_hardened_clay.getDefaultState().withProperty(BlockColored.COLOR, EnumDyeColor.WHITE);
            if (n11 + index5 > 1 && random.nextBoolean()) {
               this.clayBands[n11 + index5 - 1] = Blocks.stained_hardened_clay.getDefaultState().withProperty(BlockColored.COLOR, EnumDyeColor.SILVER);
            }

            if (n11 + index5 < 63 && random.nextBoolean()) {
               this.clayBands[n11 + index5 + 1] = Blocks.stained_hardened_clay.getDefaultState().withProperty(BlockColored.COLOR, EnumDyeColor.SILVER);
            }
         }
      }
   }

   public BiomeGenMesa(int n, boolean brycePillars, boolean flag) {
      super(n);
      this.brycePillars = brycePillars;
      this.forest = flag;
      this.setDisableRain();
      this.setTemperatureRainfall(2.0F, 0.0F);
      this.spawnableCreatureList.clear();
      this.topBlock = Blocks.sand.getDefaultState().withProperty(BlockSand.VARIANT, BlockSand.EnumType.RED_SAND);
      this.fillerBlock = Blocks.stained_hardened_clay.getDefaultState();
      this.theBiomeDecorator.treesPerChunk = -999;
      this.theBiomeDecorator.deadBushPerChunk = 20;
      this.theBiomeDecorator.reedsPerChunk = 3;
      this.theBiomeDecorator.cactiPerChunk = 5;
      this.theBiomeDecorator.flowersPerChunk = 0;
      this.spawnableCreatureList.clear();
      if (flag) {
         this.theBiomeDecorator.treesPerChunk = 5;
      }
   }

   @Override
   public void genTerrainBlocks(World world, Random random, ChunkPrimer chunkPrimer, int n, int n2, double d) {
      if (this.clayBands == null || this.worldSeed != world.getSeed()) {
         this.generateBands(world.getSeed());
      }

      if (this.brycePillarNoise == null || this.brycePillarRoofNoise == null || this.worldSeed != world.getSeed()) {
         Random random2 = new Random(this.worldSeed);
         this.brycePillarNoise = new NoiseGeneratorPerlin(random2, 4);
         this.brycePillarRoofNoise = new NoiseGeneratorPerlin(random2, 1);
      }

      this.worldSeed = world.getSeed();
      double d2 = 0.0;
      if (this.brycePillars) {
         int n3 = (n & -16) + (n2 & 15);
         int n4 = (n2 & -16) + (n & 15);
         double d3 = Math.min(Math.abs(d), this.brycePillarNoise.getValue(n3 * 0.25, n4 * 0.25));
         if (d3 > 0.0) {
            double d4 = 0.001953125;
            double d5 = Math.abs(this.brycePillarRoofNoise.getValue(n3 * d4, n4 * d4));
            d2 = d3 * d3 * 2.5;
            double d6 = Math.ceil(d5 * 50.0) + 14.0;
            if (d2 > d6) {
               d2 = d6;
            }

            d2 += 64.0;
         }
      }

      int n5 = n & 15;
      int n6 = n2 & 15;
      int seaLevel = world.getSeaLevel();
      IBlockState defaultState = Blocks.stained_hardened_clay.getDefaultState();
      IBlockState iBlockState2 = this.fillerBlock;
      int n8 = (int)(d / 3.0 + 3.0 + random.nextDouble() * 0.25);
      boolean flag = MathHelper.calculateAmount2(d / 3.0 * Math.PI) > 0.0;
      int n9 = -1;
      boolean flag2 = false;

      for (int i = 255; i >= 0; i--) {
         if (chunkPrimer.getBlockState(n6, i, n5).getBlock().getMaterial() == Material.air && i < (int)d2) {
            chunkPrimer.setBlockState(n6, i, n5, Blocks.stone.getDefaultState());
         }

         if (i <= random.nextInt(5)) {
            chunkPrimer.setBlockState(n6, i, n5, Blocks.bedrock.getDefaultState());
         } else {
            IBlockState iBlockState3 = chunkPrimer.getBlockState(n6, i, n5);
            if (iBlockState3.getBlock().getMaterial() == Material.air) {
               n9 = -1;
            } else if (iBlockState3.getBlock() == Blocks.stone) {
               if (n9 == -1) {
                  flag2 = false;
                  if (n8 <= 0) {
                     defaultState = null;
                     iBlockState2 = Blocks.stone.getDefaultState();
                  } else if (i >= seaLevel - 4 && i <= seaLevel + 1) {
                     defaultState = Blocks.stained_hardened_clay.getDefaultState();
                     iBlockState2 = this.fillerBlock;
                  }

                  if (i < seaLevel && (defaultState == null || defaultState.getBlock().getMaterial() == Material.air)) {
                     defaultState = Blocks.water.getDefaultState();
                  }

                  n9 = n8 + Math.max(0, i - seaLevel);
                  if (i < seaLevel - 1) {
                     chunkPrimer.setBlockState(n6, i, n5, iBlockState2);
                     if (iBlockState2.getBlock() == Blocks.stained_hardened_clay) {
                        chunkPrimer.setBlockState(n6, i, n5, iBlockState2.getBlock().getDefaultState().withProperty(BlockColored.COLOR, EnumDyeColor.ORANGE));
                     }
                  } else if (!this.forest || i <= 86 + n8 * 2) {
                     if (i <= seaLevel + 3 + n8) {
                        chunkPrimer.setBlockState(n6, i, n5, this.topBlock);
                        flag2 = true;
                     } else {
                        IBlockState iBlockState4;
                        if (i < 64 || i > 127) {
                           iBlockState4 = Blocks.stained_hardened_clay.getDefaultState().withProperty(BlockColored.COLOR, EnumDyeColor.ORANGE);
                        } else if (flag) {
                           iBlockState4 = Blocks.hardened_clay.getDefaultState();
                        } else {
                           iBlockState4 = this.computeIBlockState(n, i);
                        }

                        chunkPrimer.setBlockState(n6, i, n5, iBlockState4);
                     }
                  } else if (flag) {
                     chunkPrimer.setBlockState(n6, i, n5, Blocks.dirt.getDefaultState().withProperty(BlockDirt.VARIANT, BlockDirt.DirtType.COARSE_DIRT));
                  } else {
                     chunkPrimer.setBlockState(n6, i, n5, Blocks.grass.getDefaultState());
                  }
               } else if (n9 > 0) {
                  n9--;
                  if (flag2) {
                     chunkPrimer.setBlockState(
                        n6, i, n5, Blocks.stained_hardened_clay.getDefaultState().withProperty(BlockColored.COLOR, EnumDyeColor.ORANGE)
                     );
                  } else {
                     IBlockState iBlockState = this.computeIBlockState(n, i);
                     chunkPrimer.setBlockState(n6, i, n5, iBlockState);
                  }
               }
            }
         }
      }
   }

   @Override
   public int getFoliageColorAtPos(BlockPos blockPos) {
      return 10387789;
   }

   private IBlockState computeIBlockState(int n, int n2) {
      int n3 = (int)Math.round(this.clayBandOffsetNoise.getValue(n * 1.0 / 512.0, n * 1.0 / 512.0) * 2.0);
      return this.clayBands[(n2 + n3 + 64) % 64];
   }

   @Override
   public BiomeGenBase createMutatedBiome(int n) {
      boolean flag = this.biomeID == BiomeGenBase.mesa.biomeID;
      BiomeGenMesa biomeGenMesa = new BiomeGenMesa(n, flag, this.forest);
      if (!flag) {
         biomeGenMesa.setHeight(BiomeGenBase.height_LowHills);
         biomeGenMesa.setBiomeName(this.biomeName + " M");
      } else {
         biomeGenMesa.setBiomeName(this.biomeName + " (Bryce)");
      }

      biomeGenMesa.setBiomeColor(this.color, true);
      return biomeGenMesa;
   }

   @Override
   public void decorate(World world, Random random, BlockPos blockPos) {
      super.decorate(world, random, blockPos);
   }

   @Override
   public WorldGenAbstractTree genBigTreeChance(Random random) {
      return this.worldGeneratorTrees;
   }
}
