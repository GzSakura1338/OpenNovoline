package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.block.BlockDoublePlant;
import net.minecraft.block.BlockFlower;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;
import net.minecraft.world.gen.feature.WorldGenBigMushroom;
import net.minecraft.world.gen.feature.WorldGenCanopyTree;
import net.minecraft.world.gen.feature.WorldGenForest;

public class BiomeGenForest extends BiomeGenBase {
   public static final WorldGenForest SUPER_BIRCH_TREE = new WorldGenForest(false, true);
   public static final WorldGenForest BIRCH_TREE = new WorldGenForest(false, false);
   public static final WorldGenCanopyTree CANOPY_TREE = new WorldGenCanopyTree(false);
   private int forestType;

   @Override
   public BiomeGenBase setBiomeColor(int n, boolean flag) {
      if (this.forestType == 2) {
         this.mapColor = 353825;
         this.color = n;
         if (flag) {
            this.mapColor = (this.mapColor & 16711422) >> 1;
         }

         return this;
      } else {
         return super.setBiomeColor(n, flag);
      }
   }

   @Override
   public BiomeGenBase createMutatedBiome(int n) {
      if (this.biomeID == BiomeGenBase.forest2.biomeID) {
         BiomeGenForest biomeGenForest = new BiomeGenForest(n, 1);
         biomeGenForest.setHeight(new BiomeGenBase.Height(this.minHeight, this.maxHeight + 0.2F));
         biomeGenForest.setBiomeName("Flower Forest");
         biomeGenForest.setBiomeColor(6976549, true);
         biomeGenForest.setFillerBlockMetadata(8233509);
         return biomeGenForest;
      } else {
         return this.biomeID != BiomeGenBase.birchForest.biomeID && this.biomeID != BiomeGenBase.birchForestHills.biomeID ? new BiomeGenMutated(n, this) {
            @Override
            public void decorate(World world, Random random, BlockPos blockPos) {
               this.baseBiome.decorate(world, random, blockPos);
            }
         } : new BiomeGenMutated(n, this) {
            @Override
            public WorldGenAbstractTree genBigTreeChance(Random random2) {
               return random2.nextBoolean() ? BiomeGenForest.SUPER_BIRCH_TREE : BiomeGenForest.BIRCH_TREE;
            }
         };
      }
   }

   @Override
   public void decorate(World world, Random random, BlockPos blockPos) {
      if (this.forestType == 3) {
         for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
               int n = i * 4 + 1 + 8 + random.nextInt(3);
               int n2 = j * 4 + 1 + 8 + random.nextInt(3);
               BlockPos blockPos2 = world.getHeight(blockPos.add(n, 0, n2));
               if (random.nextInt(20) == 0) {
                  WorldGenBigMushroom worldGenBigMushroom = new WorldGenBigMushroom();
                  worldGenBigMushroom.generate(world, random, blockPos2);
               } else {
                  WorldGenAbstractTree worldGenAbstractTree = this.genBigTreeChance(random);
                  worldGenAbstractTree.setDecorationDefaults();
                  if (worldGenAbstractTree.generate(world, random, blockPos2)) {
                     worldGenAbstractTree.generateExtraTreeFeatures(world, random, blockPos2);
                  }
               }
            }
         }
      }

      int n3 = random.nextInt(5) - 3;
      if (this.forestType == 1) {
         n3 += 2;
      }

      for (int k = 0; k < n3; k++) {
         int n4 = random.nextInt(3);
         if (n4 == 0) {
            BiomeGenBase.DOUBLE_PLANT_GENERATOR.setPlantType(BlockDoublePlant.EnumPlantType.SYRINGA);
         } else if (n4 == 1) {
            BiomeGenBase.DOUBLE_PLANT_GENERATOR.setPlantType(BlockDoublePlant.EnumPlantType.ROSE);
         } else if (n4 == 2) {
            BiomeGenBase.DOUBLE_PLANT_GENERATOR.setPlantType(BlockDoublePlant.EnumPlantType.PAEONIA);
         }

         for (int l = 0; l < 5; l++) {
            int n5 = random.nextInt(16) + 8;
            int n6 = random.nextInt(16) + 8;
            int n7 = random.nextInt(world.getHeight(blockPos.add(n5, 0, n6)).getY() + 32);
            if (BiomeGenBase.DOUBLE_PLANT_GENERATOR.generate(world, random, new BlockPos(blockPos.getX() + n5, n7, blockPos.getZ() + n6))) {
               break;
            }
         }
      }

      super.decorate(world, random, blockPos);
   }

   @Override
   public WorldGenAbstractTree genBigTreeChance(Random random) {
      return (WorldGenAbstractTree)(this.forestType == 3 && random.nextInt(3) > 0
         ? CANOPY_TREE
         : (this.forestType != 2 && random.nextInt(5) != 0 ? this.worldGeneratorTrees : BIRCH_TREE));
   }

   @Override
   public int getGrassColorAtPos(BlockPos blockPos) {
      int n = super.getGrassColorAtPos(blockPos);
      return this.forestType == 3 ? (n & 16711422) + 2634762 >> 1 : n;
   }

   @Override
   public BlockFlower.EnumFlowerType pickRandomFlower(Random random, BlockPos blockPos) {
      if (this.forestType == 1) {
         double d = MathHelper.clamp_double((1.0 + BiomeGenBase.GRASS_COLOR_NOISE.getValue(blockPos.getX() / 48.0, blockPos.getZ() / 48.0)) / 2.0, 0.0, 0.9999);
         BlockFlower.EnumFlowerType enumFlowerType = BlockFlower.EnumFlowerType.values()[(int)(d * BlockFlower.EnumFlowerType.values().length)];
         return enumFlowerType == BlockFlower.EnumFlowerType.BLUE_ORCHID ? BlockFlower.EnumFlowerType.POPPY : enumFlowerType;
      } else {
         return super.pickRandomFlower(random, blockPos);
      }
   }

   public BiomeGenForest(int n, int forestType) {
      super(n);
      this.forestType = forestType;
      this.theBiomeDecorator.treesPerChunk = 10;
      this.theBiomeDecorator.grassPerChunk = 2;
      if (this.forestType == 1) {
         this.theBiomeDecorator.treesPerChunk = 6;
         this.theBiomeDecorator.flowersPerChunk = 100;
         this.theBiomeDecorator.grassPerChunk = 1;
      }

      this.setFillerBlockMetadata(5159473);
      this.setTemperatureRainfall(0.7F, 0.8F);
      if (this.forestType == 2) {
         this.mapColor = 353825;
         this.color = 3175492;
         this.setTemperatureRainfall(0.6F, 0.6F);
      }

      if (this.forestType == 0) {
         this.spawnableCreatureList.add(new BiomeGenBase.SpawnListEntry(EntityWolf.class, 5, 4, 4));
      }

      if (this.forestType == 3) {
         this.theBiomeDecorator.treesPerChunk = -999;
      }
   }
}
