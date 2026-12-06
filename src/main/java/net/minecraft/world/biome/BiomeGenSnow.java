package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;
import net.minecraft.world.gen.feature.WorldGenIcePath;
import net.minecraft.world.gen.feature.WorldGenIceSpike;
import net.minecraft.world.gen.feature.WorldGenTaiga2;

public class BiomeGenSnow extends BiomeGenBase {
   private WorldGenIceSpike iceSpikeGen = new WorldGenIceSpike();
   private WorldGenIcePath icePathGen = new WorldGenIcePath(4);
   private boolean spikes;

   @Override
   public void decorate(World world, Random random, BlockPos blockPos) {
      if (this.spikes) {
         for (int i = 0; i < 3; i++) {
            int n = random.nextInt(16) + 8;
            int n2 = random.nextInt(16) + 8;
            this.iceSpikeGen.generate(world, random, world.getHeight(blockPos.add(n, 0, n2)));
         }

         for (int j = 0; j < 2; j++) {
            int n3 = random.nextInt(16) + 8;
            int n4 = random.nextInt(16) + 8;
            this.icePathGen.generate(world, random, world.getHeight(blockPos.add(n3, 0, n4)));
         }
      }

      super.decorate(world, random, blockPos);
   }

   @Override
   public WorldGenAbstractTree genBigTreeChance(Random random) {
      return new WorldGenTaiga2(false);
   }

   @Override
   public BiomeGenBase createMutatedBiome(int n) {
      BiomeGenBase biomeGenBase = new BiomeGenSnow(n, true)
         .setBiomeColor(13828095, true)
         .setBiomeName(this.biomeName + " Spikes")
         .setEnableSnow()
         .setTemperatureRainfall(0.0F, 0.5F)
         .setHeight(new BiomeGenBase.Height(this.minHeight + 0.1F, this.maxHeight + 0.1F));
      biomeGenBase.minHeight = this.minHeight + 0.3F;
      biomeGenBase.maxHeight = this.maxHeight + 0.4F;
      return biomeGenBase;
   }

   public BiomeGenSnow(int n, boolean flag) {
      super(n);
      this.spikes = flag;
      if (flag) {
         this.topBlock = Blocks.snow.getDefaultState();
      }

      this.spawnableCreatureList.clear();
   }
}
