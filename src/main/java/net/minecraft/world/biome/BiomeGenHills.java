package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.block.BlockSilverfish;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkPrimer;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;
import net.minecraft.world.gen.feature.WorldGenMinable;
import net.minecraft.world.gen.feature.WorldGenTaiga2;
import net.minecraft.world.gen.feature.WorldGenerator;

public class BiomeGenHills extends BiomeGenBase {
   private final int extraTreesType;
   private final WorldGenerator theWorldGenerator = new WorldGenMinable(
      Blocks.monster_egg.getDefaultState().withProperty(BlockSilverfish.VARIANT, BlockSilverfish.EnumType.STONE), 9
   );
   private final int defaultHillsType;
   private int hillsType;
   private final int mutatedHillsType;
   private final WorldGenTaiga2 taigaTreeGenerator = new WorldGenTaiga2(false);

   @Override
   public WorldGenAbstractTree genBigTreeChance(Random random) {
      return (WorldGenAbstractTree)(random.nextInt(3) > 0 ? this.taigaTreeGenerator : super.genBigTreeChance(random));
   }

   public BiomeGenHills(int n, boolean flag) {
      super(n);
      this.defaultHillsType = 0;
      this.extraTreesType = 1;
      this.mutatedHillsType = 2;
      this.hillsType = 0;
      if (flag) {
         this.theBiomeDecorator.treesPerChunk = 3;
         this.hillsType = 1;
      }
   }

   private BiomeGenHills mutateHills(BiomeGenBase biomeGenBase) {
      this.hillsType = 2;
      this.setBiomeColor(biomeGenBase.color, true);
      this.setBiomeName(biomeGenBase.biomeName + " M");
      this.setHeight(new BiomeGenBase.Height(biomeGenBase.minHeight, biomeGenBase.maxHeight));
      this.setTemperatureRainfall(biomeGenBase.temperature, biomeGenBase.rainfall);
      return this;
   }

   @Override
   public void decorate(World world, Random random, BlockPos blockPos) {
      super.decorate(world, random, blockPos);
      int n = 3 + random.nextInt(6);

      for (int i = 0; i < n; i++) {
         int n2 = random.nextInt(16);
         int n3 = random.nextInt(28) + 4;
         int n4 = random.nextInt(16);
         BlockPos blockPos2 = blockPos.add(n2, n3, n4);
         if (world.getBlockState(blockPos2).getBlock() == Blocks.stone) {
            world.setBlockState(blockPos2, Blocks.emerald_ore.getDefaultState(), 2);
         }
      }

      for (int j = 0; j < 7; j++) {
         int n5 = random.nextInt(16);
         int n6 = random.nextInt(64);
         int n7 = random.nextInt(16);
         this.theWorldGenerator.generate(world, random, blockPos.add(n5, n6, n7));
      }
   }

   @Override
   public BiomeGenBase createMutatedBiome(int n) {
      return new BiomeGenHills(n, false).mutateHills(this);
   }

   @Override
   public void genTerrainBlocks(World world, Random random, ChunkPrimer chunkPrimer, int n, int n2, double d) {
      this.topBlock = Blocks.grass.getDefaultState();
      this.fillerBlock = Blocks.dirt.getDefaultState();
      if ((d < -1.0 || d > 2.0) && this.hillsType == 2) {
         this.topBlock = Blocks.gravel.getDefaultState();
         this.fillerBlock = Blocks.gravel.getDefaultState();
      } else if (d > 1.0 && this.hillsType != 1) {
         this.topBlock = Blocks.stone.getDefaultState();
         this.fillerBlock = Blocks.stone.getDefaultState();
      }

      this.generateBiomeTerrain(world, random, chunkPrimer, n, n2, d);
   }
}
