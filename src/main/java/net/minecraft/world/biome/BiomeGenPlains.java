package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.block.BlockDoublePlant;
import net.minecraft.block.BlockFlower;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class BiomeGenPlains extends BiomeGenBase {
   public boolean sunflowerPlains;

   public BiomeGenPlains(int n) {
      super(n);
      this.setTemperatureRainfall(0.8F, 0.4F);
      this.setHeight(BiomeGenBase.height_LowPlains);
      this.spawnableCreatureList.add(new BiomeGenBase.SpawnListEntry(EntityHorse.class, 5, 2, 6));
      this.theBiomeDecorator.treesPerChunk = -999;
      this.theBiomeDecorator.flowersPerChunk = 4;
      this.theBiomeDecorator.grassPerChunk = 10;
   }

   @Override
   public BlockFlower.EnumFlowerType pickRandomFlower(Random random, BlockPos blockPos) {
      double d = BiomeGenBase.GRASS_COLOR_NOISE.getValue(blockPos.getX() / 200.0, blockPos.getZ() / 200.0);
      if (d < -0.8) {
         int n = random.nextInt(4);
         switch (n) {
            case 0:
               return BlockFlower.EnumFlowerType.ORANGE_TULIP;
            case 1:
               return BlockFlower.EnumFlowerType.RED_TULIP;
            case 2:
               return BlockFlower.EnumFlowerType.PINK_TULIP;
            case 3:
            default:
               return BlockFlower.EnumFlowerType.WHITE_TULIP;
         }
      } else if (random.nextInt(3) > 0) {
         int n2 = random.nextInt(3);
         return n2 == 0 ? BlockFlower.EnumFlowerType.POPPY : (n2 == 1 ? BlockFlower.EnumFlowerType.HOUSTONIA : BlockFlower.EnumFlowerType.OXEYE_DAISY);
      } else {
         return BlockFlower.EnumFlowerType.DANDELION;
      }
   }

   @Override
   public BiomeGenBase createMutatedBiome(int n) {
      BiomeGenPlains biomeGenPlains = new BiomeGenPlains(n);
      biomeGenPlains.setBiomeName("Sunflower Plains");
      biomeGenPlains.sunflowerPlains = true;
      biomeGenPlains.setColor(9286496);
      biomeGenPlains.mapColor = 14273354;
      return biomeGenPlains;
   }

   @Override
   public void decorate(World world, Random random, BlockPos blockPos) {
      double d = BiomeGenBase.GRASS_COLOR_NOISE.getValue((blockPos.getX() + 8) / 200.0, (blockPos.getZ() + 8) / 200.0);
      if (d < -0.8) {
         this.theBiomeDecorator.flowersPerChunk = 15;
         this.theBiomeDecorator.grassPerChunk = 5;
      } else {
         this.theBiomeDecorator.flowersPerChunk = 4;
         this.theBiomeDecorator.grassPerChunk = 10;
         BiomeGenBase.DOUBLE_PLANT_GENERATOR.setPlantType(BlockDoublePlant.EnumPlantType.GRASS);

         for (int i = 0; i < 7; i++) {
            int n = random.nextInt(16) + 8;
            int n2 = random.nextInt(16) + 8;
            int n3 = random.nextInt(world.getHeight(blockPos.add(n, 0, n2)).getY() + 32);
            BiomeGenBase.DOUBLE_PLANT_GENERATOR.generate(world, random, blockPos.add(n, n3, n2));
         }
      }

      if (this.sunflowerPlains) {
         BiomeGenBase.DOUBLE_PLANT_GENERATOR.setPlantType(BlockDoublePlant.EnumPlantType.SUNFLOWER);

         for (int j = 0; j < 10; j++) {
            int n4 = random.nextInt(16) + 8;
            int n5 = random.nextInt(16) + 8;
            int n6 = random.nextInt(world.getHeight(blockPos.add(n4, 0, n5)).getY() + 32);
            BiomeGenBase.DOUBLE_PLANT_GENERATOR.generate(world, random, blockPos.add(n4, n6, n5));
         }
      }

      super.decorate(world, random, blockPos);
   }
}
