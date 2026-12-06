package net.minecraft.world.gen;

import java.util.List;
import java.util.Random;
import net.minecraft.block.BlockFalling;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.block.state.pattern.BlockHelper;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.IProgressUpdate;
import net.minecraft.util.MathHelper;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkPrimer;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.feature.WorldGenFire;
import net.minecraft.world.gen.feature.WorldGenGlowStone1;
import net.minecraft.world.gen.feature.WorldGenGlowStone2;
import net.minecraft.world.gen.feature.WorldGenHellLava;
import net.minecraft.world.gen.feature.WorldGenMinable;
import net.minecraft.world.gen.feature.WorldGenerator;
import net.minecraft.world.gen.structure.MapGenNetherBridge;

public class ChunkProviderHell implements IChunkProvider {
   private final MapGenBase netherCaveGenerator;
   public double[] noiseData5;
   public double[] noiseData3;
   private final GeneratorBushFeature brownMushroomGenerator;
   private final MapGenNetherBridge genNetherBridge;
   private final WorldGenHellLava lavaFallGenerator;
   private final NoiseGeneratorOctaves netherNoiseGen3;
   private final NoiseGeneratorOctaves netherNoiseGen1;
   private final GeneratorBushFeature redMushroomGenerator;
   public final NoiseGeneratorOctaves netherNoiseGen6;
   private final WorldGenerator quartzOreGenerator;
   public final NoiseGeneratorOctaves netherNoiseGen7;
   private double[] netherrackExclusivityNoise;
   private final WorldGenGlowStone1 glowstoneClusterGenerator;
   public double[] noiseData2;
   private final Random hellRNG;
   public double[] noiseData4;
   private double[] gravelNoise;
   private final WorldGenGlowStone2 glowstoneGenerator;
   private final WorldGenFire fireGenerator;
   private final boolean mapFeaturesEnabled;
   private final World worldObj;
   private final NoiseGeneratorOctaves slowsandGravelNoiseGen;
   private double[] noiseField;
   public double[] noiseData1;
   private final NoiseGeneratorOctaves netherNoiseGen2;
   private double[] slowsandNoise = new double[256];
   private final WorldGenHellLava lavaPocketGenerator;
   private final NoiseGeneratorOctaves netherrackExculsivityNoiseGen;

   @Override
   public void recreateStructures(Chunk chunk, int n, int n2) {
      this.genNetherBridge.generate(this, this.worldObj, n, n2, null);
   }

   @Override
   public boolean populateChunk(IChunkProvider iChunkProvider, Chunk chunk, int n, int n2) {
      return false;
   }

   @Override
   public boolean canSave() {
      return true;
   }

   @Override
   public String makeString() {
      return "HellRandomLevelSource";
   }

   @Override
   public List<BiomeGenBase.SpawnListEntry> getPossibleCreatures(EnumCreatureType enumCreatureType, BlockPos blockPos) {
      if (enumCreatureType == EnumCreatureType.MONSTER) {
         if (this.genNetherBridge.isInsideStructure(blockPos)) {
            return this.genNetherBridge.getSpawnList();
         }

         if (this.genNetherBridge.isPositionInStructure(this.worldObj, blockPos) && this.worldObj.getBlockState(blockPos.down()).getBlock() == Blocks.nether_brick) {
            return this.genNetherBridge.getSpawnList();
         }
      }

      BiomeGenBase biomeGenBase = this.worldObj.getBiomeGenForCoords(blockPos);
      return biomeGenBase.getSpawnableList(enumCreatureType);
   }

   public void replaceBiomeBlocks(int n, int n2, ChunkPrimer chunkPrimer) {
      int n3 = this.worldObj.getSeaLevel() + 1;
      double d = 0.03125;
      this.slowsandNoise = this.slowsandGravelNoiseGen.generateNoiseOctaves(this.slowsandNoise, n * 16, n2 * 16, 0, 16, 16, 1, d, d, 1.0);
      this.gravelNoise = this.slowsandGravelNoiseGen.generateNoiseOctaves(this.gravelNoise, n * 16, 109, n2 * 16, 16, 1, 16, d, 1.0, d);
      this.netherrackExclusivityNoise = this.netherrackExculsivityNoiseGen
         .generateNoiseOctaves(this.netherrackExclusivityNoise, n * 16, n2 * 16, 0, 16, 16, 1, d * 2.0, d * 2.0, d * 2.0);

      for (int i = 0; i < 16; i++) {
         for (int j = 0; j < 16; j++) {
            boolean flag = this.slowsandNoise[i + j * 16] + this.hellRNG.nextDouble() * 0.2 > 0.0;
            boolean flag2 = this.gravelNoise[i + j * 16] + this.hellRNG.nextDouble() * 0.2 > 0.0;
            int n4 = (int)(this.netherrackExclusivityNoise[i + j * 16] / 3.0 + 3.0 + this.hellRNG.nextDouble() * 0.25);
            int n5 = -1;
            IBlockState defaultState = Blocks.netherrack.getDefaultState();
            IBlockState iBlockState2 = Blocks.netherrack.getDefaultState();

            for (int k = 127; k >= 0; k--) {
               if (k < 127 - this.hellRNG.nextInt(5) && k > this.hellRNG.nextInt(5)) {
                  IBlockState iBlockState = chunkPrimer.getBlockState(j, k, i);
                  if (iBlockState.getBlock() == null || iBlockState.getBlock().getMaterial() == Material.air) {
                     n5 = -1;
                  } else if (iBlockState.getBlock() == Blocks.netherrack) {
                     if (n5 == -1) {
                        if (n4 <= 0) {
                           defaultState = null;
                           iBlockState2 = Blocks.netherrack.getDefaultState();
                        } else if (k >= n3 - 4 && k <= n3 + 1) {
                           defaultState = Blocks.netherrack.getDefaultState();
                           iBlockState2 = Blocks.netherrack.getDefaultState();
                           if (flag2) {
                              defaultState = Blocks.gravel.getDefaultState();
                              iBlockState2 = Blocks.netherrack.getDefaultState();
                           }

                           if (flag) {
                              defaultState = Blocks.soul_sand.getDefaultState();
                              iBlockState2 = Blocks.soul_sand.getDefaultState();
                           }
                        }

                        if (k < n3 && (defaultState == null || defaultState.getBlock().getMaterial() == Material.air)) {
                           defaultState = Blocks.lava.getDefaultState();
                        }

                        n5 = n4;
                        if (k >= n3 - 1) {
                           chunkPrimer.setBlockState(j, k, i, defaultState);
                        } else {
                           chunkPrimer.setBlockState(j, k, i, iBlockState2);
                        }
                     } else if (n5 > 0) {
                        n5--;
                        chunkPrimer.setBlockState(j, k, i, iBlockState2);
                     }
                  }
               } else {
                  chunkPrimer.setBlockState(j, k, i, Blocks.bedrock.getDefaultState());
               }
            }
         }
      }
   }

   public void setBlocksInChunk(int n, int n2, ChunkPrimer chunkPrimer) {
      int n3 = 4;
      int n4 = this.worldObj.getSeaLevel() / 2 + 1;
      int n5 = n3 + 1;
      int n6 = 17;
      int n7 = n3 + 1;
      this.noiseField = this.initializeNoiseField(this.noiseField, n * n3, 0, n2 * n3, n5, n6, n7);

      for (int i = 0; i < n3; i++) {
         for (int j = 0; j < n3; j++) {
            for (int k = 0; k < 16; k++) {
               double d = 0.125;
               int n8 = (i * n7 + j) * n6;
               double d2 = this.noiseField[n8 + k];
               int n9 = (i * n7 + j + 1) * n6;
               double d3 = this.noiseField[n9 + k];
               int n10 = ((i + 1) * n7 + j) * n6;
               double d4 = this.noiseField[n10 + k];
               int n11 = ((i + 1) * n7 + j + 1) * n6;
               double d5 = this.noiseField[n11 + k];
               double d6 = (this.noiseField[n8 + k + 1] - d2) * d;
               double d7 = (this.noiseField[n9 + k + 1] - d3) * d;
               double d8 = (this.noiseField[n10 + k + 1] - d4) * d;
               double d9 = (this.noiseField[n11 + k + 1] - d5) * d;

               for (int l = 0; l < 8; l++) {
                  double d10 = 0.25;
                  double d11 = d2;
                  double d12 = d3;
                  double d13 = (d4 - d2) * d10;
                  double d14 = (d5 - d3) * d10;

                  for (int m = 0; m < 4; m++) {
                     double d15 = 0.25;
                     double d16 = d11;
                     double d17 = (d12 - d11) * d15;

                     for (int index = 0; index < 4; index++) {
                        IBlockState iBlockState = null;
                        if (k * 8 + l < n4) {
                           iBlockState = Blocks.lava.getDefaultState();
                        }

                        if (d16 > 0.0) {
                           iBlockState = Blocks.netherrack.getDefaultState();
                        }

                        int n12 = m + i * 4;
                        int n13 = l + k * 8;
                        int n14 = index + j * 4;
                        chunkPrimer.setBlockState(n12, n13, n14, iBlockState);
                        d16 += d17;
                     }

                     d11 += d13;
                     d12 += d14;
                  }

                  d2 += d6;
                  d3 += d7;
                  d4 += d8;
                  d5 += d9;
               }
            }
         }
      }
   }

   @Override
   public boolean saveChunks(boolean flag, IProgressUpdate iProgressUpdate) {
      return true;
   }

   @Override
   public BlockPos getStrongholdGen(World world, String string, BlockPos blockPos) {
      return null;
   }

   @Override
   public void populate(IChunkProvider iChunkProvider, int n, int n2) {
      BlockFalling.fallInstantly = true;
      BlockPos blockPos = new BlockPos(n * 16, 0, n2 * 16);
      ChunkCoordIntPair chunkCoordIntPair = new ChunkCoordIntPair(n, n2);
      this.genNetherBridge.generateStructure(this.worldObj, this.hellRNG, chunkCoordIntPair);

      for (int i = 0; i < 8; i++) {
         this.lavaFallGenerator
            .generate(this.worldObj, this.hellRNG, blockPos.add(this.hellRNG.nextInt(16) + 8, this.hellRNG.nextInt(120) + 4, this.hellRNG.nextInt(16) + 8));
      }

      for (int j = 0; j < this.hellRNG.nextInt(this.hellRNG.nextInt(10) + 1) + 1; j++) {
         this.fireGenerator
            .generate(this.worldObj, this.hellRNG, blockPos.add(this.hellRNG.nextInt(16) + 8, this.hellRNG.nextInt(120) + 4, this.hellRNG.nextInt(16) + 8));
      }

      for (int k = 0; k < this.hellRNG.nextInt(this.hellRNG.nextInt(10) + 1); k++) {
         this.glowstoneClusterGenerator
            .generate(this.worldObj, this.hellRNG, blockPos.add(this.hellRNG.nextInt(16) + 8, this.hellRNG.nextInt(120) + 4, this.hellRNG.nextInt(16) + 8));
      }

      for (int l = 0; l < 10; l++) {
         this.glowstoneGenerator
            .generate(this.worldObj, this.hellRNG, blockPos.add(this.hellRNG.nextInt(16) + 8, this.hellRNG.nextInt(128), this.hellRNG.nextInt(16) + 8));
      }

      if (this.hellRNG.nextBoolean()) {
         this.brownMushroomGenerator
            .generate(this.worldObj, this.hellRNG, blockPos.add(this.hellRNG.nextInt(16) + 8, this.hellRNG.nextInt(128), this.hellRNG.nextInt(16) + 8));
      }

      if (this.hellRNG.nextBoolean()) {
         this.redMushroomGenerator
            .generate(this.worldObj, this.hellRNG, blockPos.add(this.hellRNG.nextInt(16) + 8, this.hellRNG.nextInt(128), this.hellRNG.nextInt(16) + 8));
      }

      for (int m = 0; m < 16; m++) {
         this.quartzOreGenerator
            .generate(this.worldObj, this.hellRNG, blockPos.add(this.hellRNG.nextInt(16), this.hellRNG.nextInt(108) + 10, this.hellRNG.nextInt(16)));
      }

      for (int index = 0; index < 16; index++) {
         this.lavaPocketGenerator
            .generate(this.worldObj, this.hellRNG, blockPos.add(this.hellRNG.nextInt(16), this.hellRNG.nextInt(108) + 10, this.hellRNG.nextInt(16)));
      }

      BlockFalling.fallInstantly = false;
   }

   @Override
   public Chunk provideChunk(BlockPos blockPos) {
      return this.provideChunk(blockPos.getX() >> 4, blockPos.getZ() >> 4);
   }

   @Override
   public boolean unloadQueuedChunks() {
      return false;
   }

   private double[] initializeNoiseField(double[] dArray, int n, int n2, int n3, int n4, int n5, int n6) {
      if (dArray == null) {
         dArray = new double[n4 * n5 * n6];
      }

      double d = 684.412;
      double d2 = 2053.236;
      this.noiseData4 = this.netherNoiseGen6.generateNoiseOctaves(this.noiseData4, n, n2, n3, n4, 1, n6, 1.0, 0.0, 1.0);
      this.noiseData5 = this.netherNoiseGen7.generateNoiseOctaves(this.noiseData5, n, n2, n3, n4, 1, n6, 100.0, 0.0, 100.0);
      this.noiseData1 = this.netherNoiseGen3.generateNoiseOctaves(this.noiseData1, n, n2, n3, n4, n5, n6, d / 80.0, d2 / 60.0, d / 80.0);
      this.noiseData2 = this.netherNoiseGen1.generateNoiseOctaves(this.noiseData2, n, n2, n3, n4, n5, n6, d, d2, d);
      this.noiseData3 = this.netherNoiseGen2.generateNoiseOctaves(this.noiseData3, n, n2, n3, n4, n5, n6, d, d2, d);
      int n7 = 0;
      double[] dArray2 = new double[n5];

      for (int i = 0; i < n5; i++) {
         dArray2[i] = MathHelper.calculateAmount2(i * Math.PI * 6.0 / n5) * 2.0;
         double d3 = i;
         if (i > n5 / 2) {
            d3 = n5 - 1 - i;
         }

         if (d3 < 4.0) {
            d3 = 4.0 - d3;
            dArray2[i] -= d3 * d3 * d3 * 10.0;
         }
      }

      for (int j = 0; j < n4; j++) {
         for (int k = 0; k < n6; k++) {
            double d4 = 0.0;

            for (int l = 0; l < n5; l++) {
               double d5 = dArray2[l];
               double d6 = this.noiseData2[n7] / 512.0;
               double d7 = this.noiseData3[n7] / 512.0;
               double d8 = (this.noiseData1[n7] / 10.0 + 1.0) / 2.0;
               double d9;
               if (d8 < 0.0) {
                  d9 = d6;
               } else if (d8 > 1.0) {
                  d9 = d7;
               } else {
                  d9 = d6 + (d7 - d6) * d8;
               }

               d9 -= d5;
               if (l > n5 - 4) {
                  double d10 = (l - (n5 - 4)) / 3.0F;
                  d9 = d9 * (1.0 - d10) + -10.0 * d10;
               }

               if (l < d4) {
                  double d11 = (d4 - l) / 4.0;
                  d11 = MathHelper.clamp_double(d11, 0.0, 1.0);
                  d9 = d9 * (1.0 - d11) + -10.0 * d11;
               }

               dArray[n7] = d9;
               n7++;
            }
         }
      }

      return dArray;
   }

   public ChunkProviderHell(World world, boolean mapFeaturesEnabled, long l) {
      this.gravelNoise = new double[256];
      this.netherrackExclusivityNoise = new double[256];
      this.fireGenerator = new WorldGenFire();
      this.glowstoneClusterGenerator = new WorldGenGlowStone1();
      this.glowstoneGenerator = new WorldGenGlowStone2();
      this.quartzOreGenerator = new WorldGenMinable(Blocks.quartz_ore.getDefaultState(), 14, BlockHelper.forBlock(Blocks.netherrack));
      this.lavaPocketGenerator = new WorldGenHellLava(Blocks.flowing_lava, true);
      this.lavaFallGenerator = new WorldGenHellLava(Blocks.flowing_lava, false);
      this.brownMushroomGenerator = new GeneratorBushFeature(Blocks.brown_mushroom);
      this.redMushroomGenerator = new GeneratorBushFeature(Blocks.red_mushroom);
      this.genNetherBridge = new MapGenNetherBridge();
      this.netherCaveGenerator = new MapGenCavesHell();
      this.worldObj = world;
      this.mapFeaturesEnabled = mapFeaturesEnabled;
      this.hellRNG = new Random(l);
      this.netherNoiseGen1 = new NoiseGeneratorOctaves(this.hellRNG, 16);
      this.netherNoiseGen2 = new NoiseGeneratorOctaves(this.hellRNG, 16);
      this.netherNoiseGen3 = new NoiseGeneratorOctaves(this.hellRNG, 8);
      this.slowsandGravelNoiseGen = new NoiseGeneratorOctaves(this.hellRNG, 4);
      this.netherrackExculsivityNoiseGen = new NoiseGeneratorOctaves(this.hellRNG, 4);
      this.netherNoiseGen6 = new NoiseGeneratorOctaves(this.hellRNG, 10);
      this.netherNoiseGen7 = new NoiseGeneratorOctaves(this.hellRNG, 16);
      world.setSeaLevel(63);
   }

   @Override
   public void saveExtraData() {
   }

   @Override
   public int getLoadedChunkCount() {
      return 0;
   }

   @Override
   public boolean chunkExists(int n, int n2) {
      return true;
   }

   @Override
   public Chunk provideChunk(int n, int n2) {
      this.hellRNG.setSeed(n * 341873128712L + n2 * 132897987541L);
      ChunkPrimer chunkPrimer = new ChunkPrimer();
      this.setBlocksInChunk(n, n2, chunkPrimer);
      this.replaceBiomeBlocks(n, n2, chunkPrimer);
      this.netherCaveGenerator.generate(this, this.worldObj, n, n2, chunkPrimer);
      if (this.mapFeaturesEnabled) {
         this.genNetherBridge.generate(this, this.worldObj, n, n2, chunkPrimer);
      }

      Chunk chunk = new Chunk(this.worldObj, chunkPrimer, n, n2);
      BiomeGenBase[] biomeGenBaseArray = this.worldObj.getWorldChunkManager().loadBlockGeneratorData(null, n * 16, n2 * 16, 16, 16);
      byte[] biomeArray = chunk.getBiomeArray();

      for (int i = 0; i < biomeArray.length; i++) {
         biomeArray[i] = (byte)biomeGenBaseArray[i].biomeID;
      }

      chunk.resetRelightChecks();
      return chunk;
   }
}
