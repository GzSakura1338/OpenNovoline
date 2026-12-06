package net.minecraft.world.biome;

import com.google.common.collect.Lists;
import java.util.Random;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkPrimer;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;

public class BiomeGenMutated extends BiomeGenBase {
   public BiomeGenBase baseBiome;

   @Override
   public boolean isEqualTo(BiomeGenBase biomeGenBase) {
      return this.baseBiome.isEqualTo(biomeGenBase);
   }

   @Override
   public void decorate(World world, Random random, BlockPos blockPos) {
      this.baseBiome.theBiomeDecorator.decorate(world, random, this, blockPos);
   }

   @Override
   public float getSpawningChance() {
      return this.baseBiome.getSpawningChance();
   }

   @Override
   public void genTerrainBlocks(World world, Random random, ChunkPrimer chunkPrimer, int n, int n2, double d) {
      this.baseBiome.genTerrainBlocks(world, random, chunkPrimer, n, n2, d);
   }

   @Override
   public WorldGenAbstractTree genBigTreeChance(Random random) {
      return this.baseBiome.genBigTreeChance(random);
   }

   public BiomeGenMutated(int n, BiomeGenBase biomeGenBase) {
      super(n);
      this.baseBiome = biomeGenBase;
      this.setBiomeColor(biomeGenBase.color, true);
      this.biomeName = biomeGenBase.biomeName + " M";
      this.topBlock = biomeGenBase.topBlock;
      this.fillerBlock = biomeGenBase.fillerBlock;
      this.fillerBlockMetadata = biomeGenBase.fillerBlockMetadata;
      this.minHeight = biomeGenBase.minHeight;
      this.maxHeight = biomeGenBase.maxHeight;
      this.temperature = biomeGenBase.temperature;
      this.rainfall = biomeGenBase.rainfall;
      this.waterColorMultiplier = biomeGenBase.waterColorMultiplier;
      this.enableSnow = biomeGenBase.enableSnow;
      this.enableRain = biomeGenBase.enableRain;
      this.spawnableCreatureList = Lists.<BiomeGenBase.SpawnListEntry>newArrayList(biomeGenBase.spawnableCreatureList);
      this.spawnableMonsterList = Lists.<BiomeGenBase.SpawnListEntry>newArrayList(biomeGenBase.spawnableMonsterList);
      this.spawnableCaveCreatureList = Lists.<BiomeGenBase.SpawnListEntry>newArrayList(biomeGenBase.spawnableCaveCreatureList);
      this.spawnableWaterCreatureList = Lists.<BiomeGenBase.SpawnListEntry>newArrayList(biomeGenBase.spawnableWaterCreatureList);
      this.temperature = biomeGenBase.temperature;
      this.rainfall = biomeGenBase.rainfall;
      this.minHeight = biomeGenBase.minHeight + 0.1F;
      this.maxHeight = biomeGenBase.maxHeight + 0.2F;
   }

   @Override
   public BiomeGenBase.TempCategory getTempCategory() {
      return this.baseBiome.getTempCategory();
   }

   @Override
   public Class<? extends BiomeGenBase> getBiomeClass() {
      return this.baseBiome.getBiomeClass();
   }

   @Override
   public int getFoliageColorAtPos(BlockPos blockPos) {
      return this.baseBiome.getFoliageColorAtPos(blockPos);
   }

   @Override
   public int getGrassColorAtPos(BlockPos blockPos) {
      return this.baseBiome.getGrassColorAtPos(blockPos);
   }
}
