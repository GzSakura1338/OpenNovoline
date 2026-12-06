package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.block.BlockFlower;
import net.minecraft.block.BlockStone;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.ChunkProviderSettings;
import net.minecraft.world.gen.GeneratorBushFeature;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;
import net.minecraft.world.gen.feature.WorldGenBigMushroom;
import net.minecraft.world.gen.feature.WorldGenCactus;
import net.minecraft.world.gen.feature.WorldGenClay;
import net.minecraft.world.gen.feature.WorldGenDeadBush;
import net.minecraft.world.gen.feature.WorldGenFlowers;
import net.minecraft.world.gen.feature.WorldGenLiquids;
import net.minecraft.world.gen.feature.WorldGenMinable;
import net.minecraft.world.gen.feature.WorldGenPumpkin;
import net.minecraft.world.gen.feature.WorldGenReed;
import net.minecraft.world.gen.feature.WorldGenSand;
import net.minecraft.world.gen.feature.WorldGenWaterlily;
import net.minecraft.world.gen.feature.WorldGenerator;

public class BiomeDecorator {
   public WorldGenerator waterlilyGen;
   public WorldGenerator mushroomBrownGen;
   public WorldGenerator dioriteGen;
   public int sandPerChunk;
   public int sandPerChunk2;
   public WorldGenerator gravelAsSandGen;
   public WorldGenerator graniteGen;
   public WorldGenFlowers yellowFlowerGen;
   public int deadBushPerChunk;
   public WorldGenerator lapisGen;
   public Random randomGenerator;
   public int grassPerChunk;
   public WorldGenerator redstoneGen;
   public WorldGenerator mushroomRedGen;
   public WorldGenerator coalGen;
   public int treesPerChunk;
   public WorldGenerator clayGen = new WorldGenClay(4);
   public ChunkProviderSettings chunkProviderSettings;
   public WorldGenerator goldGen;
   public int bigMushroomsPerChunk;
   public int clayPerChunk;
   public WorldGenerator cactusGen;
   public WorldGenerator diamondGen;
   public int mushroomsPerChunk;
   public WorldGenerator dirtGen;
   public WorldGenerator ironGen;
   public BlockPos chunkPos;
   public WorldGenerator sandGen = new WorldGenSand(Blocks.sand, 7);
   public boolean generateLakes;
   public World currentWorld;
   public int reedsPerChunk;
   public int waterlilyPerChunk;
   public int flowersPerChunk;
   public WorldGenerator bigMushroomGen;
   public WorldGenerator reedGen;
   public WorldGenerator gravelGen;
   public WorldGenerator andesiteGen;
   public int cactiPerChunk;

   public void decorate(World world, Random random, BiomeGenBase biomeGenBase, BlockPos blockPos) {
      if (this.currentWorld != null) {
         throw new RuntimeException("Already decorating");
      } else {
         this.currentWorld = world;
         String generatorOptions = world.getWorldInfo().getGeneratorOptions();
         if (generatorOptions != null) {
            this.chunkProviderSettings = ChunkProviderSettings.Factory.jsonToFactory(generatorOptions).build();
         } else {
            this.chunkProviderSettings = ChunkProviderSettings.Factory.jsonToFactory("").build();
         }

         this.randomGenerator = random;
         this.chunkPos = blockPos;
         this.dirtGen = new WorldGenMinable(Blocks.dirt.getDefaultState(), this.chunkProviderSettings.dirtSize);
         this.gravelGen = new WorldGenMinable(Blocks.gravel.getDefaultState(), this.chunkProviderSettings.gravelSize);
         this.graniteGen = new WorldGenMinable(
            Blocks.stone.getDefaultState().withProperty(BlockStone.VARIANT, BlockStone.EnumType.GRANITE), this.chunkProviderSettings.graniteSize
         );
         this.dioriteGen = new WorldGenMinable(
            Blocks.stone.getDefaultState().withProperty(BlockStone.VARIANT, BlockStone.EnumType.DIORITE), this.chunkProviderSettings.dioriteSize
         );
         this.andesiteGen = new WorldGenMinable(
            Blocks.stone.getDefaultState().withProperty(BlockStone.VARIANT, BlockStone.EnumType.ANDESITE), this.chunkProviderSettings.andesiteSize
         );
         this.coalGen = new WorldGenMinable(Blocks.coal_ore.getDefaultState(), this.chunkProviderSettings.coalSize);
         this.ironGen = new WorldGenMinable(Blocks.iron_ore.getDefaultState(), this.chunkProviderSettings.ironSize);
         this.goldGen = new WorldGenMinable(Blocks.gold_ore.getDefaultState(), this.chunkProviderSettings.goldSize);
         this.redstoneGen = new WorldGenMinable(Blocks.redstone_ore.getDefaultState(), this.chunkProviderSettings.redstoneSize);
         this.diamondGen = new WorldGenMinable(Blocks.diamond_ore.getDefaultState(), this.chunkProviderSettings.diamondSize);
         this.lapisGen = new WorldGenMinable(Blocks.lapis_ore.getDefaultState(), this.chunkProviderSettings.lapisSize);
         this.genDecorations(biomeGenBase);
         this.currentWorld = null;
         this.randomGenerator = null;
      }
   }

   public void genDecorations(BiomeGenBase biomeGenBase) {
      this.generateOres();

      for (int i = 0; i < this.sandPerChunk2; i++) {
         int n = this.randomGenerator.nextInt(16) + 8;
         int n2 = this.randomGenerator.nextInt(16) + 8;
         this.sandGen.generate(this.currentWorld, this.randomGenerator, this.currentWorld.getTopSolidOrLiquidBlock(this.chunkPos.add(n, 0, n2)));
      }

      for (int j = 0; j < this.clayPerChunk; j++) {
         int n3 = this.randomGenerator.nextInt(16) + 8;
         int n4 = this.randomGenerator.nextInt(16) + 8;
         this.clayGen.generate(this.currentWorld, this.randomGenerator, this.currentWorld.getTopSolidOrLiquidBlock(this.chunkPos.add(n3, 0, n4)));
      }

      for (int k = 0; k < this.sandPerChunk; k++) {
         int n5 = this.randomGenerator.nextInt(16) + 8;
         int n6 = this.randomGenerator.nextInt(16) + 8;
         this.gravelAsSandGen.generate(this.currentWorld, this.randomGenerator, this.currentWorld.getTopSolidOrLiquidBlock(this.chunkPos.add(n5, 0, n6)));
      }

      int n7 = this.treesPerChunk;
      if (this.randomGenerator.nextInt(10) == 0) {
         n7++;
      }

      for (int l = 0; l < n7; l++) {
         int n8 = this.randomGenerator.nextInt(16) + 8;
         int n9 = this.randomGenerator.nextInt(16) + 8;
         WorldGenAbstractTree worldGenAbstractTree = biomeGenBase.genBigTreeChance(this.randomGenerator);
         worldGenAbstractTree.setDecorationDefaults();
         BlockPos blockPos = this.currentWorld.getHeight(this.chunkPos.add(n8, 0, n9));
         if (worldGenAbstractTree.generate(this.currentWorld, this.randomGenerator, blockPos)) {
            worldGenAbstractTree.generateExtraTreeFeatures(this.currentWorld, this.randomGenerator, blockPos);
         }
      }

      for (int m = 0; m < this.bigMushroomsPerChunk; m++) {
         int n10 = this.randomGenerator.nextInt(16) + 8;
         int n11 = this.randomGenerator.nextInt(16) + 8;
         this.bigMushroomGen.generate(this.currentWorld, this.randomGenerator, this.currentWorld.getHeight(this.chunkPos.add(n10, 0, n11)));
      }

      for (int index = 0; index < this.flowersPerChunk; index++) {
         int n12 = this.randomGenerator.nextInt(16) + 8;
         int n13 = this.randomGenerator.nextInt(16) + 8;
         int n14 = this.currentWorld.getHeight(this.chunkPos.add(n12, 0, n13)).getY() + 32;
         if (n14 > 0) {
            int n15 = this.randomGenerator.nextInt(n14);
            BlockPos blockPos2 = this.chunkPos.add(n12, n15, n13);
            BlockFlower.EnumFlowerType enumFlowerType = biomeGenBase.pickRandomFlower(this.randomGenerator, blockPos2);
            BlockFlower block = enumFlowerType.getBlockType().getBlock();
            if (block.getMaterial() != Material.air) {
               this.yellowFlowerGen.setGeneratedBlock(block, enumFlowerType);
               this.yellowFlowerGen.generate(this.currentWorld, this.randomGenerator, blockPos2);
            }
         }
      }

      for (int index2 = 0; index2 < this.grassPerChunk; index2++) {
         int n16 = this.randomGenerator.nextInt(16) + 8;
         int n17 = this.randomGenerator.nextInt(16) + 8;
         int n18 = this.currentWorld.getHeight(this.chunkPos.add(n16, 0, n17)).getY() * 2;
         if (n18 > 0) {
            int n19 = this.randomGenerator.nextInt(n18);
            biomeGenBase.getRandomWorldGenForGrass(this.randomGenerator).generate(this.currentWorld, this.randomGenerator, this.chunkPos.add(n16, n19, n17));
         }
      }

      for (int index3 = 0; index3 < this.deadBushPerChunk; index3++) {
         int n20 = this.randomGenerator.nextInt(16) + 8;
         int n21 = this.randomGenerator.nextInt(16) + 8;
         int n22 = this.currentWorld.getHeight(this.chunkPos.add(n20, 0, n21)).getY() * 2;
         if (n22 > 0) {
            int n23 = this.randomGenerator.nextInt(n22);
            new WorldGenDeadBush().generate(this.currentWorld, this.randomGenerator, this.chunkPos.add(n20, n23, n21));
         }
      }

      for (int index4 = 0; index4 < this.waterlilyPerChunk; index4++) {
         int n24 = this.randomGenerator.nextInt(16) + 8;
         int n25 = this.randomGenerator.nextInt(16) + 8;
         int n26 = this.currentWorld.getHeight(this.chunkPos.add(n24, 0, n25)).getY() * 2;
         if (n26 > 0) {
            int n27 = this.randomGenerator.nextInt(n26);
            BlockPos blockPos3 = this.chunkPos.add(n24, n27, n25);

            while (blockPos3.getY() > 0) {
               BlockPos blockPos4 = blockPos3.down();
               if (!this.currentWorld.isAirBlock(blockPos4)) {
                  break;
               }

               blockPos3 = blockPos4;
            }

            this.waterlilyGen.generate(this.currentWorld, this.randomGenerator, blockPos3);
         }
      }

      for (int index5 = 0; index5 < this.mushroomsPerChunk; index5++) {
         if (this.randomGenerator.nextInt(4) == 0) {
            int n28 = this.randomGenerator.nextInt(16) + 8;
            int n29 = this.randomGenerator.nextInt(16) + 8;
            BlockPos blockPos5 = this.currentWorld.getHeight(this.chunkPos.add(n28, 0, n29));
            this.mushroomBrownGen.generate(this.currentWorld, this.randomGenerator, blockPos5);
         }

         if (this.randomGenerator.nextInt(8) == 0) {
            int n30 = this.randomGenerator.nextInt(16) + 8;
            int n31 = this.randomGenerator.nextInt(16) + 8;
            int n32 = this.currentWorld.getHeight(this.chunkPos.add(n30, 0, n31)).getY() * 2;
            if (n32 > 0) {
               int n33 = this.randomGenerator.nextInt(n32);
               BlockPos blockPos6 = this.chunkPos.add(n30, n33, n31);
               this.mushroomRedGen.generate(this.currentWorld, this.randomGenerator, blockPos6);
            }
         }
      }

      if (this.randomGenerator.nextInt(4) == 0) {
         int n34 = this.randomGenerator.nextInt(16) + 8;
         int n35 = this.randomGenerator.nextInt(16) + 8;
         int n36 = this.currentWorld.getHeight(this.chunkPos.add(n34, 0, n35)).getY() * 2;
         if (n36 > 0) {
            int n37 = this.randomGenerator.nextInt(n36);
            this.mushroomBrownGen.generate(this.currentWorld, this.randomGenerator, this.chunkPos.add(n34, n37, n35));
         }
      }

      if (this.randomGenerator.nextInt(8) == 0) {
         int n38 = this.randomGenerator.nextInt(16) + 8;
         int n39 = this.randomGenerator.nextInt(16) + 8;
         int n40 = this.currentWorld.getHeight(this.chunkPos.add(n38, 0, n39)).getY() * 2;
         if (n40 > 0) {
            int n41 = this.randomGenerator.nextInt(n40);
            this.mushroomRedGen.generate(this.currentWorld, this.randomGenerator, this.chunkPos.add(n38, n41, n39));
         }
      }

      for (int index6 = 0; index6 < this.reedsPerChunk; index6++) {
         int n42 = this.randomGenerator.nextInt(16) + 8;
         int n43 = this.randomGenerator.nextInt(16) + 8;
         int n44 = this.currentWorld.getHeight(this.chunkPos.add(n42, 0, n43)).getY() * 2;
         if (n44 > 0) {
            int n45 = this.randomGenerator.nextInt(n44);
            this.reedGen.generate(this.currentWorld, this.randomGenerator, this.chunkPos.add(n42, n45, n43));
         }
      }

      for (int index7 = 0; index7 < 10; index7++) {
         int n46 = this.randomGenerator.nextInt(16) + 8;
         int n47 = this.randomGenerator.nextInt(16) + 8;
         int n48 = this.currentWorld.getHeight(this.chunkPos.add(n46, 0, n47)).getY() * 2;
         if (n48 > 0) {
            int n49 = this.randomGenerator.nextInt(n48);
            this.reedGen.generate(this.currentWorld, this.randomGenerator, this.chunkPos.add(n46, n49, n47));
         }
      }

      if (this.randomGenerator.nextInt(32) == 0) {
         int n50 = this.randomGenerator.nextInt(16) + 8;
         int n51 = this.randomGenerator.nextInt(16) + 8;
         int n52 = this.currentWorld.getHeight(this.chunkPos.add(n50, 0, n51)).getY() * 2;
         if (n52 > 0) {
            int n53 = this.randomGenerator.nextInt(n52);
            new WorldGenPumpkin().generate(this.currentWorld, this.randomGenerator, this.chunkPos.add(n50, n53, n51));
         }
      }

      for (int index8 = 0; index8 < this.cactiPerChunk; index8++) {
         int n54 = this.randomGenerator.nextInt(16) + 8;
         int n55 = this.randomGenerator.nextInt(16) + 8;
         int n56 = this.currentWorld.getHeight(this.chunkPos.add(n54, 0, n55)).getY() * 2;
         if (n56 > 0) {
            int n57 = this.randomGenerator.nextInt(n56);
            this.cactusGen.generate(this.currentWorld, this.randomGenerator, this.chunkPos.add(n54, n57, n55));
         }
      }

      if (this.generateLakes) {
         for (int index9 = 0; index9 < 50; index9++) {
            int n58 = this.randomGenerator.nextInt(16) + 8;
            int n59 = this.randomGenerator.nextInt(16) + 8;
            int n60 = this.randomGenerator.nextInt(248) + 8;
            if (n60 > 0) {
               int n61 = this.randomGenerator.nextInt(n60);
               BlockPos blockPos7 = this.chunkPos.add(n58, n61, n59);
               new WorldGenLiquids(Blocks.flowing_water).generate(this.currentWorld, this.randomGenerator, blockPos7);
            }
         }

         for (int index10 = 0; index10 < 20; index10++) {
            int n62 = this.randomGenerator.nextInt(16) + 8;
            int n63 = this.randomGenerator.nextInt(16) + 8;
            int n64 = this.randomGenerator.nextInt(this.randomGenerator.nextInt(this.randomGenerator.nextInt(240) + 8) + 8);
            BlockPos blockPos8 = this.chunkPos.add(n62, n64, n63);
            new WorldGenLiquids(Blocks.flowing_lava).generate(this.currentWorld, this.randomGenerator, blockPos8);
         }
      }
   }

   public BiomeDecorator() {
      this.gravelAsSandGen = new WorldGenSand(Blocks.gravel, 6);
      this.yellowFlowerGen = new WorldGenFlowers(Blocks.yellow_flower, BlockFlower.EnumFlowerType.DANDELION);
      this.mushroomBrownGen = new GeneratorBushFeature(Blocks.brown_mushroom);
      this.mushroomRedGen = new GeneratorBushFeature(Blocks.red_mushroom);
      this.bigMushroomGen = new WorldGenBigMushroom();
      this.reedGen = new WorldGenReed();
      this.cactusGen = new WorldGenCactus();
      this.waterlilyGen = new WorldGenWaterlily();
      this.flowersPerChunk = 2;
      this.grassPerChunk = 1;
      this.sandPerChunk = 1;
      this.sandPerChunk2 = 3;
      this.clayPerChunk = 1;
      this.generateLakes = true;
   }

   public void generateOres() {
      this.genStandardOre1(
         this.chunkProviderSettings.dirtCount, this.dirtGen, this.chunkProviderSettings.dirtMinHeight, this.chunkProviderSettings.dirtMaxHeight
      );
      this.genStandardOre1(
         this.chunkProviderSettings.gravelCount, this.gravelGen, this.chunkProviderSettings.gravelMinHeight, this.chunkProviderSettings.gravelMaxHeight
      );
      this.genStandardOre1(
         this.chunkProviderSettings.dioriteCount, this.dioriteGen, this.chunkProviderSettings.dioriteMinHeight, this.chunkProviderSettings.dioriteMaxHeight
      );
      this.genStandardOre1(
         this.chunkProviderSettings.graniteCount, this.graniteGen, this.chunkProviderSettings.graniteMinHeight, this.chunkProviderSettings.graniteMaxHeight
      );
      this.genStandardOre1(
         this.chunkProviderSettings.andesiteCount, this.andesiteGen, this.chunkProviderSettings.andesiteMinHeight, this.chunkProviderSettings.andesiteMaxHeight
      );
      this.genStandardOre1(
         this.chunkProviderSettings.coalCount, this.coalGen, this.chunkProviderSettings.coalMinHeight, this.chunkProviderSettings.coalMaxHeight
      );
      this.genStandardOre1(
         this.chunkProviderSettings.ironCount, this.ironGen, this.chunkProviderSettings.ironMinHeight, this.chunkProviderSettings.ironMaxHeight
      );
      this.genStandardOre1(
         this.chunkProviderSettings.goldCount, this.goldGen, this.chunkProviderSettings.goldMinHeight, this.chunkProviderSettings.goldMaxHeight
      );
      this.genStandardOre1(
         this.chunkProviderSettings.redstoneCount, this.redstoneGen, this.chunkProviderSettings.redstoneMinHeight, this.chunkProviderSettings.redstoneMaxHeight
      );
      this.genStandardOre1(
         this.chunkProviderSettings.diamondCount, this.diamondGen, this.chunkProviderSettings.diamondMinHeight, this.chunkProviderSettings.diamondMaxHeight
      );
      this.genStandardOre2(
         this.chunkProviderSettings.lapisCount, this.lapisGen, this.chunkProviderSettings.lapisCenterHeight, this.chunkProviderSettings.lapisSpread
      );
   }

   public void genStandardOre2(int n, WorldGenerator worldGenerator, int n2, int n3) {
      for (int i = 0; i < n; i++) {
         BlockPos blockPos = this.chunkPos
            .add(
               this.randomGenerator.nextInt(16),
               this.randomGenerator.nextInt(n3) + this.randomGenerator.nextInt(n3) + n2 - n3,
               this.randomGenerator.nextInt(16)
            );
         worldGenerator.generate(this.currentWorld, this.randomGenerator, blockPos);
      }
   }

   public void genStandardOre1(int n, WorldGenerator worldGenerator, int n2, int n3) {
      if (n3 < n2) {
         int n4 = n2;
         n2 = n3;
         n3 = n4;
      } else if (n3 == n2) {
         if (n2 < 255) {
            n3++;
         } else {
            n2--;
         }
      }

      for (int i = 0; i < n; i++) {
         BlockPos blockPos = this.chunkPos
            .add(this.randomGenerator.nextInt(16), this.randomGenerator.nextInt(n3 - n2) + n2, this.randomGenerator.nextInt(16));
         worldGenerator.generate(this.currentWorld, this.randomGenerator, blockPos);
      }
   }
}
