package net.minecraft.world.gen;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockFalling;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.IProgressUpdate;
import net.minecraft.util.MathHelper;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.SpawnerAnimals;
import net.minecraft.world.World;
import net.minecraft.world.WorldType;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkPrimer;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.feature.WorldGenDungeons;
import net.minecraft.world.gen.feature.WorldGenLakes;
import net.minecraft.world.gen.structure.MapGenMineshaft;
import net.minecraft.world.gen.structure.MapGenScatteredFeature;
import net.minecraft.world.gen.structure.MapGenStronghold;
import net.minecraft.world.gen.structure.MapGenVillage;
import net.minecraft.world.gen.structure.StructureOceanMonument;

public class ChunkProviderGenerate implements IChunkProvider {
   private double[] stoneNoise;
   private final float[] parabolicField;
   private BiomeGenBase[] biomesForGeneration;
   private final double[] heightMap;
   private MapGenMineshaft mineshaftGenerator;
   private World worldObj;
   private NoiseGeneratorOctaves lowerLimitNoiseGenerator;
   private MapGenVillage villageGenerator;
   private ChunkProviderSettings settings;
   private Block oceanBlockTmpl = Blocks.water;
   public NoiseGeneratorOctaves noiseGen6;
   private MapGenBase caveGenerator;
   public double[] depthNoiseArray;
   public double[] mainNoiseArray;
   public NoiseGeneratorOctaves mobSpawnerNoise;
   private NoiseGeneratorPerlin surfaceNoiseGenerator;
   private WorldType terrainType;
   private StructureOceanMonument oceanMonumentGenerator;
   private final boolean mapFeaturesEnabled;
   private MapGenScatteredFeature scatteredFeatureGenerator;
   private MapGenBase ravineGenerator;
   public NoiseGeneratorOctaves noiseGen5;
   public double[] lowerLimitNoiseArray;
   public double[] upperLimitNoiseArray;
   private Random rand;
   private MapGenStronghold strongholdGenerator;
   private NoiseGeneratorOctaves upperLimitNoiseGenerator;
   private NoiseGeneratorOctaves mainNoiseGenerator;

   public void replaceBlocksForBiome(int n, int n2, ChunkPrimer chunkPrimer, BiomeGenBase[] biomeGenBaseArray) {
      double d = 0.03125;
      this.stoneNoise = this.surfaceNoiseGenerator.populateNoise(this.stoneNoise, n * 16, n2 * 16, 16, 16, d * 2.0, d * 2.0, 1.0);

      for (int i = 0; i < 16; i++) {
         for (int j = 0; j < 16; j++) {
            BiomeGenBase biomeGenBase = biomeGenBaseArray[j + i * 16];
            biomeGenBase.genTerrainBlocks(this.worldObj, this.rand, chunkPrimer, n * 16 + i, n2 * 16 + j, this.stoneNoise[j + i * 16]);
         }
      }
   }

   @Override
   public boolean canSave() {
      return true;
   }

   @Override
   public BlockPos getStrongholdGen(World world, String string, BlockPos blockPos) {
      return "Stronghold".equals(string) && this.strongholdGenerator != null ? this.strongholdGenerator.getClosestStrongholdPos(world, blockPos) : null;
   }

   private void generateHeightmap(int n, int n2, int n3) {
      this.depthNoiseArray = this.noiseGen6
         .generateNoiseOctaves(
            this.depthNoiseArray, n, n3, 5, 5, this.settings.depthNoiseScaleX, this.settings.depthNoiseScaleZ, this.settings.depthNoiseScaleExponent
         );
      float f = this.settings.coordinateScale;
      float f2 = this.settings.heightScale;
      this.mainNoiseArray = this.mainNoiseGenerator
         .generateNoiseOctaves(
            this.mainNoiseArray,
            n,
            n2,
            n3,
            5,
            33,
            5,
            f / this.settings.mainNoiseScaleX,
            f2 / this.settings.mainNoiseScaleY,
            f / this.settings.mainNoiseScaleZ
         );
      this.lowerLimitNoiseArray = this.lowerLimitNoiseGenerator.generateNoiseOctaves(this.lowerLimitNoiseArray, n, n2, n3, 5, 33, 5, f, f2, f);
      this.upperLimitNoiseArray = this.upperLimitNoiseGenerator.generateNoiseOctaves(this.upperLimitNoiseArray, n, n2, n3, 5, 33, 5, f, f2, f);
      int n4 = 0;
      int n5 = 0;

      for (int i = 0; i < 5; i++) {
         for (int j = 0; j < 5; j++) {
            float f3 = 0.0F;
            float f4 = 0.0F;
            float f5 = 0.0F;
            int n6 = 2;
            BiomeGenBase biomeGenBase = this.biomesForGeneration[i + 2 + (j + 2) * 10];

            for (int k = -n6; k <= n6; k++) {
               for (int l = -n6; l <= n6; l++) {
                  BiomeGenBase biomeGenBase2 = this.biomesForGeneration[i + k + 2 + (j + l + 2) * 10];
                  float f6 = this.settings.biomeDepthOffSet + biomeGenBase2.minHeight * this.settings.biomeDepthWeight;
                  float f7 = this.settings.biomeScaleOffset + biomeGenBase2.maxHeight * this.settings.biomeScaleWeight;
                  if (this.terrainType == WorldType.AMPLIFIED && f6 > 0.0F) {
                     f6 = 1.0F + f6 * 2.0F;
                     f7 = 1.0F + f7 * 4.0F;
                  }

                  float f8 = this.parabolicField[k + 2 + (l + 2) * 5] / (f6 + 2.0F);
                  if (biomeGenBase2.minHeight > biomeGenBase.minHeight) {
                     f8 /= 2.0F;
                  }

                  f3 += f7 * f8;
                  f4 += f6 * f8;
                  f5 += f8;
               }
            }

            f3 /= f5;
            f4 /= f5;
            f3 = f3 * 0.9F + 0.1F;
            f4 = (f4 * 4.0F - 1.0F) / 8.0F;
            double d = this.depthNoiseArray[n5] / 8000.0;
            if (d < 0.0) {
               d = -d * 0.3;
            }

            d = d * 3.0 - 2.0;
            if (d < 0.0) {
               d /= 2.0;
               if (d < -1.0) {
                  d = -1.0;
               }

               d /= 1.4;
               d /= 2.0;
            } else {
               if (d > 1.0) {
                  d = 1.0;
               }

               d /= 8.0;
            }

            n5++;
            double d2 = f4;
            double d3 = f3;
            d2 += d * 0.2;
            d2 = d2 * this.settings.baseSize / 8.0;
            double d4 = this.settings.baseSize + d2 * 4.0;

            for (int m = 0; m < 33; m++) {
               double d5 = (m - d4) * this.settings.stretchY * 128.0 / 256.0 / d3;
               if (d5 < 0.0) {
                  d5 *= 4.0;
               }

               double d6 = this.lowerLimitNoiseArray[n4] / this.settings.lowerLimitScale;
               double d7 = this.upperLimitNoiseArray[n4] / this.settings.upperLimitScale;
               double d8 = (this.mainNoiseArray[n4] / 10.0 + 1.0) / 2.0;
               double d9 = MathHelper.denormalizeClamp(d6, d7, d8) - d5;
               if (m > 29) {
                  double d10 = (m - 29) / 3.0F;
                  d9 = d9 * (1.0 - d10) + -10.0 * d10;
               }

               this.heightMap[n4] = d9;
               n4++;
            }
         }
      }
   }

   @Override
   public void populate(IChunkProvider iChunkProvider, int n, int n2) {
      BlockFalling.fallInstantly = true;
      int n3 = n * 16;
      int n4 = n2 * 16;
      BlockPos blockPos = new BlockPos(n3, 0, n4);
      BiomeGenBase biomeGenBase = this.worldObj.getBiomeGenForCoords(blockPos.add(16, 0, 16));
      this.rand.setSeed(this.worldObj.getSeed());
      long l = this.rand.nextLong() / 2L * 2L + 1L;
      long l2 = this.rand.nextLong() / 2L * 2L + 1L;
      this.rand.setSeed(n * l + n2 * l2 ^ this.worldObj.getSeed());
      boolean flag = false;
      ChunkCoordIntPair chunkCoordIntPair = new ChunkCoordIntPair(n, n2);
      if (this.settings.useMineShafts && this.mapFeaturesEnabled) {
         this.mineshaftGenerator.generateStructure(this.worldObj, this.rand, chunkCoordIntPair);
      }

      if (this.settings.useVillages && this.mapFeaturesEnabled) {
         flag = this.villageGenerator.generateStructure(this.worldObj, this.rand, chunkCoordIntPair);
      }

      if (this.settings.useStrongholds && this.mapFeaturesEnabled) {
         this.strongholdGenerator.generateStructure(this.worldObj, this.rand, chunkCoordIntPair);
      }

      if (this.settings.useTemples && this.mapFeaturesEnabled) {
         this.scatteredFeatureGenerator.generateStructure(this.worldObj, this.rand, chunkCoordIntPair);
      }

      if (this.settings.useMonuments && this.mapFeaturesEnabled) {
         this.oceanMonumentGenerator.generateStructure(this.worldObj, this.rand, chunkCoordIntPair);
      }

      if (biomeGenBase != BiomeGenBase.desert
         && biomeGenBase != BiomeGenBase.desertHills
         && this.settings.useWaterLakes
         && !flag
         && this.rand.nextInt(this.settings.waterLakeChance) == 0) {
         int n5 = this.rand.nextInt(16) + 8;
         int n6 = this.rand.nextInt(256);
         int n7 = this.rand.nextInt(16) + 8;
         new WorldGenLakes(Blocks.water).generate(this.worldObj, this.rand, blockPos.add(n5, n6, n7));
      }

      if (!flag && this.rand.nextInt(this.settings.lavaLakeChance / 10) == 0 && this.settings.useLavaLakes) {
         int n8 = this.rand.nextInt(16) + 8;
         int n9 = this.rand.nextInt(this.rand.nextInt(248) + 8);
         int n10 = this.rand.nextInt(16) + 8;
         if (n9 < this.worldObj.getSeaLevel() || this.rand.nextInt(this.settings.lavaLakeChance / 8) == 0) {
            new WorldGenLakes(Blocks.lava).generate(this.worldObj, this.rand, blockPos.add(n8, n9, n10));
         }
      }

      if (this.settings.useDungeons) {
         for (int i = 0; i < this.settings.dungeonChance; i++) {
            int n11 = this.rand.nextInt(16) + 8;
            int n12 = this.rand.nextInt(256);
            int n13 = this.rand.nextInt(16) + 8;
            new WorldGenDungeons().generate(this.worldObj, this.rand, blockPos.add(n11, n12, n13));
         }
      }

      biomeGenBase.decorate(this.worldObj, this.rand, new BlockPos(n3, 0, n4));
      SpawnerAnimals.performWorldGenSpawning(this.worldObj, biomeGenBase, n3 + 8, n4 + 8, 16, 16, this.rand);
      blockPos = blockPos.add(8, 0, 8);

      for (int j = 0; j < 16; j++) {
         for (int k = 0; k < 16; k++) {
            BlockPos blockPos2 = this.worldObj.getPrecipitationHeight(blockPos.add(j, 0, k));
            BlockPos blockPos3 = blockPos2.down();
            if (this.worldObj.canBlockFreezeWater(blockPos3)) {
               this.worldObj.setBlockState(blockPos3, Blocks.ice.getDefaultState(), 2);
            }

            if (this.worldObj.canSnowAt(blockPos2, true)) {
               this.worldObj.setBlockState(blockPos2, Blocks.snow_layer.getDefaultState(), 2);
            }
         }
      }

      BlockFalling.fallInstantly = false;
   }

   @Override
   public boolean populateChunk(IChunkProvider iChunkProvider, Chunk chunk, int n, int n2) {
      boolean flag = false;
      if (this.settings.useMonuments && this.mapFeaturesEnabled && chunk.getInhabitedTime() < 3600L) {
         flag |= this.oceanMonumentGenerator.generateStructure(this.worldObj, this.rand, new ChunkCoordIntPair(n, n2));
      }

      return flag;
   }

   @Override
   public void saveExtraData() {
   }

   public void setBlocksInChunk(int n, int n2, ChunkPrimer chunkPrimer) {
      this.biomesForGeneration = this.worldObj.getWorldChunkManager().getBiomesForGeneration(this.biomesForGeneration, n * 4 - 2, n2 * 4 - 2, 10, 10);
      this.generateHeightmap(n * 4, 0, n2 * 4);

      for (int i = 0; i < 4; i++) {
         int n3 = i * 5;
         int n4 = (i + 1) * 5;

         for (int j = 0; j < 4; j++) {
            int n5 = (n3 + j) * 33;
            int n6 = (n3 + j + 1) * 33;
            int n7 = (n4 + j) * 33;
            int n8 = (n4 + j + 1) * 33;

            for (int k = 0; k < 32; k++) {
               double d = 0.125;
               double d2 = this.heightMap[n5 + k];
               double d3 = this.heightMap[n6 + k];
               double d4 = this.heightMap[n7 + k];
               double d5 = this.heightMap[n8 + k];
               double d6 = (this.heightMap[n5 + k + 1] - d2) * d;
               double d7 = (this.heightMap[n6 + k + 1] - d3) * d;
               double d8 = (this.heightMap[n7 + k + 1] - d4) * d;
               double d9 = (this.heightMap[n8 + k + 1] - d5) * d;

               for (int l = 0; l < 8; l++) {
                  double d10 = 0.25;
                  double d11 = d2;
                  double d12 = d3;
                  double d13 = (d4 - d2) * d10;
                  double d14 = (d5 - d3) * d10;

                  for (int m = 0; m < 4; m++) {
                     double d15 = 0.25;
                     double d16 = (d12 - d11) * d15;
                     double d17 = d11 - d16;

                     for (int index = 0; index < 4; index++) {
                        if ((d17 += d16) > 0.0) {
                           chunkPrimer.setBlockState(i * 4 + m, k * 8 + l, j * 4 + index, Blocks.stone.getDefaultState());
                        } else if (k * 8 + l < this.settings.seaLevel) {
                           chunkPrimer.setBlockState(i * 4 + m, k * 8 + l, j * 4 + index, this.oceanBlockTmpl.getDefaultState());
                        }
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

   public ChunkProviderGenerate(World world, long l, boolean mapFeaturesEnabled, String string) {
      this.stoneNoise = new double[256];
      this.caveGenerator = new MapGenCaves();
      this.strongholdGenerator = new MapGenStronghold();
      this.villageGenerator = new MapGenVillage();
      this.mineshaftGenerator = new MapGenMineshaft();
      this.scatteredFeatureGenerator = new MapGenScatteredFeature();
      this.ravineGenerator = new MapGenRavine();
      this.oceanMonumentGenerator = new StructureOceanMonument();
      this.worldObj = world;
      this.mapFeaturesEnabled = mapFeaturesEnabled;
      this.terrainType = world.getWorldInfo().getTerrainType();
      this.rand = new Random(l);
      this.lowerLimitNoiseGenerator = new NoiseGeneratorOctaves(this.rand, 16);
      this.upperLimitNoiseGenerator = new NoiseGeneratorOctaves(this.rand, 16);
      this.mainNoiseGenerator = new NoiseGeneratorOctaves(this.rand, 8);
      this.surfaceNoiseGenerator = new NoiseGeneratorPerlin(this.rand, 4);
      this.noiseGen5 = new NoiseGeneratorOctaves(this.rand, 10);
      this.noiseGen6 = new NoiseGeneratorOctaves(this.rand, 16);
      this.mobSpawnerNoise = new NoiseGeneratorOctaves(this.rand, 8);
      this.heightMap = new double[825];
      this.parabolicField = new float[25];

      for (int i = -2; i <= 2; i++) {
         for (int j = -2; j <= 2; j++) {
            float f = 10.0F / (float)Math.sqrt(i * i + j * j + 0.2F);
            this.parabolicField[i + 2 + (j + 2) * 5] = f;
         }
      }

      if (string != null) {
         this.settings = ChunkProviderSettings.Factory.jsonToFactory(string).build();
         this.oceanBlockTmpl = this.settings.useLavaOceans ? Blocks.lava : Blocks.water;
         world.setSeaLevel(this.settings.seaLevel);
      }
   }

   @Override
   public List<BiomeGenBase.SpawnListEntry> getPossibleCreatures(EnumCreatureType enumCreatureType, BlockPos blockPos) {
      BiomeGenBase biomeGenBase = this.worldObj.getBiomeGenForCoords(blockPos);
      if (this.mapFeaturesEnabled) {
         if (enumCreatureType == EnumCreatureType.MONSTER && this.scatteredFeatureGenerator.isSwampHut(blockPos)) {
            return this.scatteredFeatureGenerator.getScatteredFeatureSpawnList();
         }

         if (enumCreatureType == EnumCreatureType.MONSTER && this.settings.useMonuments && this.oceanMonumentGenerator.isPositionInStructure(this.worldObj, blockPos)) {
            return this.oceanMonumentGenerator.getScatteredFeatureSpawnList();
         }
      }

      return biomeGenBase.getSpawnableList(enumCreatureType);
   }

   @Override
   public String makeString() {
      return "RandomLevelSource";
   }

   @Override
   public boolean unloadQueuedChunks() {
      return false;
   }

   @Override
   public Chunk provideChunk(int n, int n2) {
      this.rand.setSeed(n * 341873128712L + n2 * 132897987541L);
      ChunkPrimer chunkPrimer = new ChunkPrimer();
      this.setBlocksInChunk(n, n2, chunkPrimer);
      this.biomesForGeneration = this.worldObj.getWorldChunkManager().loadBlockGeneratorData(this.biomesForGeneration, n * 16, n2 * 16, 16, 16);
      this.replaceBlocksForBiome(n, n2, chunkPrimer, this.biomesForGeneration);
      if (this.settings.useCaves) {
         this.caveGenerator.generate(this, this.worldObj, n, n2, chunkPrimer);
      }

      if (this.settings.useRavines) {
         this.ravineGenerator.generate(this, this.worldObj, n, n2, chunkPrimer);
      }

      if (this.settings.useMineShafts && this.mapFeaturesEnabled) {
         this.mineshaftGenerator.generate(this, this.worldObj, n, n2, chunkPrimer);
      }

      if (this.settings.useVillages && this.mapFeaturesEnabled) {
         this.villageGenerator.generate(this, this.worldObj, n, n2, chunkPrimer);
      }

      if (this.settings.useStrongholds && this.mapFeaturesEnabled) {
         this.strongholdGenerator.generate(this, this.worldObj, n, n2, chunkPrimer);
      }

      if (this.settings.useTemples && this.mapFeaturesEnabled) {
         this.scatteredFeatureGenerator.generate(this, this.worldObj, n, n2, chunkPrimer);
      }

      if (this.settings.useMonuments && this.mapFeaturesEnabled) {
         this.oceanMonumentGenerator.generate(this, this.worldObj, n, n2, chunkPrimer);
      }

      Chunk chunk = new Chunk(this.worldObj, chunkPrimer, n, n2);
      byte[] biomeArray = chunk.getBiomeArray();

      for (int i = 0; i < biomeArray.length; i++) {
         biomeArray[i] = (byte)this.biomesForGeneration[i].biomeID;
      }

      chunk.generateSkylightMap();
      return chunk;
   }

   @Override
   public boolean saveChunks(boolean flag, IProgressUpdate iProgressUpdate) {
      return true;
   }

   @Override
   public Chunk provideChunk(BlockPos blockPos) {
      return this.provideChunk(blockPos.getX() >> 4, blockPos.getZ() >> 4);
   }

   @Override
   public boolean chunkExists(int n, int n2) {
      return true;
   }

   @Override
   public int getLoadedChunkCount() {
      return 0;
   }

   @Override
   public void recreateStructures(Chunk chunk, int n, int n2) {
      if (this.settings.useMineShafts && this.mapFeaturesEnabled) {
         this.mineshaftGenerator.generate(this, this.worldObj, n, n2, (ChunkPrimer)null);
      }

      if (this.settings.useVillages && this.mapFeaturesEnabled) {
         this.villageGenerator.generate(this, this.worldObj, n, n2, (ChunkPrimer)null);
      }

      if (this.settings.useStrongholds && this.mapFeaturesEnabled) {
         this.strongholdGenerator.generate(this, this.worldObj, n, n2, (ChunkPrimer)null);
      }

      if (this.settings.useTemples && this.mapFeaturesEnabled) {
         this.scatteredFeatureGenerator.generate(this, this.worldObj, n, n2, (ChunkPrimer)null);
      }

      if (this.settings.useMonuments && this.mapFeaturesEnabled) {
         this.oceanMonumentGenerator.generate(this, this.worldObj, n, n2, (ChunkPrimer)null);
      }
   }
}
