package net.minecraft.world.gen.structure;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockSandStone;
import net.minecraft.block.BlockStairs;
import net.minecraft.block.BlockTorch;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.Item;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.WorldChunkManager;

public class StructureVillagePieces {
   private static int getTotalWeight(List<StructureVillagePieces.PieceWeight> list) {
      boolean flag = false;
      int n = 0;

      for (StructureVillagePieces.PieceWeight pieceWeight : list) {
         if (pieceWeight.villagePiecesLimit > 0 && pieceWeight.villagePiecesSpawned < pieceWeight.villagePiecesLimit) {
            flag = true;
         }

         n += pieceWeight.villagePieceWeight;
      }

      return flag ? n : -1;
   }

   private static StructureComponent addVillagePath(
      StructureVillagePieces.Start start, List<StructureComponent> list, Random random, int n, int n2, int n3, EnumFacing enumFacing, int n4
   ) {
      if (n4 > 3 + start.terrainType) {
         return null;
      } else if (Math.abs(n - start.getBoundingBox().minX) <= 112 && Math.abs(n3 - start.getBoundingBox().minZ) <= 112) {
         StructureBoundingBox structureBoundingBox = StructureVillagePieces.Path.createBoundingBox(start, list, random, n, n2, n3, enumFacing);
         if (structureBoundingBox != null && structureBoundingBox.minY > 10) {
            StructureVillagePieces.Path path = new StructureVillagePieces.Path(start, n4, random, structureBoundingBox, enumFacing);
            int n5 = (path.boundingBox.minX + path.boundingBox.maxX) / 2;
            int n6 = (path.boundingBox.minZ + path.boundingBox.maxZ) / 2;
            int n7 = path.boundingBox.maxX - path.boundingBox.minX;
            int n8 = path.boundingBox.maxZ - path.boundingBox.minZ;
            int n9 = n7 > n8 ? n7 : n8;
            if (start.getWorldChunkManager().areBiomesViable(n5, n6, n9 / 2 + 4, MapGenVillage.villageSpawnBiomes)) {
               list.add(path);
               start.villageRoads.add(path);
               return path;
            }
         }

         return null;
      } else {
         return null;
      }
   }

   public static List<StructureVillagePieces.PieceWeight> getStructureVillageWeightedPieceList(Random random, int n) {
      ArrayList arrayList = Lists.newArrayList();
      arrayList.add(
         new StructureVillagePieces.PieceWeight(StructureVillagePieces.House4Garden.class, 4, MathHelper.getRandomIntegerInRange(random, 2 + n, 4 + n * 2))
      );
      arrayList.add(new StructureVillagePieces.PieceWeight(StructureVillagePiecesChurch.class, 20, MathHelper.getRandomIntegerInRange(random, 0 + n, 1 + n)));
      arrayList.add(new StructureVillagePieces.PieceWeight(StructureVillagePiecesHouse1.class, 20, MathHelper.getRandomIntegerInRange(random, 0 + n, 2 + n)));
      arrayList.add(
         new StructureVillagePieces.PieceWeight(StructureVillagePieces.WoodHut.class, 3, MathHelper.getRandomIntegerInRange(random, 2 + n, 5 + n * 3))
      );
      arrayList.add(new StructureVillagePieces.PieceWeight(StructureVillagePiecesHall.class, 15, MathHelper.getRandomIntegerInRange(random, 0 + n, 2 + n)));
      arrayList.add(new StructureVillagePieces.PieceWeight(StructureVillagePieces.Field1.class, 3, MathHelper.getRandomIntegerInRange(random, 1 + n, 4 + n)));
      arrayList.add(new StructureVillagePieces.PieceWeight(StructureVillagePieces.Field2.class, 3, MathHelper.getRandomIntegerInRange(random, 2 + n, 4 + n * 2)));
      arrayList.add(new StructureVillagePieces.PieceWeight(StructureVillagePieces.House2.class, 15, MathHelper.getRandomIntegerInRange(random, 0, 1 + n)));
      arrayList.add(new StructureVillagePieces.PieceWeight(StructureVillagePieces.House3.class, 8, MathHelper.getRandomIntegerInRange(random, 0 + n, 3 + n * 2)));
      Iterator iterator = arrayList.iterator();

      while (iterator.hasNext()) {
         if (((StructureVillagePieces.PieceWeight)iterator.next()).villagePiecesLimit == 0) {
            iterator.remove();
         }
      }

      return arrayList;
   }

   private static StructureVillagePieces.Village createVillagePiece(
      StructureVillagePieces.Start start,
      StructureVillagePieces.PieceWeight pieceWeight,
      List<StructureComponent> list,
      Random random,
      int n,
      int n2,
      int n3,
      EnumFacing enumFacing,
      int n4
   ) {
      Class clazz = pieceWeight.villagePieceClass;
      Object object = null;
      if (clazz == StructureVillagePieces.House4Garden.class) {
         object = StructureVillagePieces.House4Garden.createComponent(start, list, random, n, n2, n3, enumFacing, n4);
      } else if (clazz == StructureVillagePiecesChurch.class) {
         object = StructureVillagePiecesChurch.createComponent(start, list, random, n, n2, n3, enumFacing, n4);
      } else if (clazz == StructureVillagePiecesHouse1.class) {
         object = StructureVillagePiecesHouse1.createComponent(start, list, random, n, n2, n3, enumFacing, n4);
      } else if (clazz == StructureVillagePieces.WoodHut.class) {
         object = StructureVillagePieces.WoodHut.createComponent(start, list, random, n, n2, n3, enumFacing, n4);
      } else if (clazz == StructureVillagePiecesHall.class) {
         object = StructureVillagePiecesHall.createComponent(start, list, random, n, n2, n3, enumFacing, n4);
      } else if (clazz == StructureVillagePieces.Field1.class) {
         object = StructureVillagePieces.Field1.createComponent(start, list, random, n, n2, n3, enumFacing, n4);
      } else if (clazz == StructureVillagePieces.Field2.class) {
         object = StructureVillagePieces.Field2.createComponent(start, list, random, n, n2, n3, enumFacing, n4);
      } else if (clazz == StructureVillagePieces.House2.class) {
         object = StructureVillagePieces.House2.createComponent(start, list, random, n, n2, n3, enumFacing, n4);
      } else if (clazz == StructureVillagePieces.House3.class) {
         object = StructureVillagePieces.House3.createComponent(start, list, random, n, n2, n3, enumFacing, n4);
      }

      return (StructureVillagePieces.Village)object;
   }

   private static StructureComponent addVillageStructure(
      StructureVillagePieces.Start start, List<StructureComponent> list, Random random, int n, int n2, int n3, EnumFacing enumFacing, int n4
   ) {
      if (n4 > 50) {
         return null;
      } else if (Math.abs(n - start.getBoundingBox().minX) <= 112 && Math.abs(n3 - start.getBoundingBox().minZ) <= 112) {
         StructureVillagePieces.Village village = addVillageComponent(start, list, random, n, n2, n3, enumFacing, n4 + 1);
         if (village != null) {
            int n5 = (village.boundingBox.minX + village.boundingBox.maxX) / 2;
            int n6 = (village.boundingBox.minZ + village.boundingBox.maxZ) / 2;
            int n7 = village.boundingBox.maxX - village.boundingBox.minX;
            int n8 = village.boundingBox.maxZ - village.boundingBox.minZ;
            int n9 = n7 > n8 ? n7 : n8;
            if (start.getWorldChunkManager().areBiomesViable(n5, n6, n9 / 2 + 4, MapGenVillage.villageSpawnBiomes)) {
               list.add(village);
               start.villageComponents.add(village);
               return village;
            }
         }

         return null;
      } else {
         return null;
      }
   }

   public static StructureComponent createStructureComponent(
      StructureVillagePieces.Start start, List list, Random random, int n, int n2, int n3, EnumFacing enumFacing, int n4
   ) {
      return addVillageStructure(start, list, random, n, n2, n3, enumFacing, n4);
   }

   private static StructureVillagePieces.Village addVillageComponent(
      StructureVillagePieces.Start start, List<StructureComponent> list, Random random, int n, int n2, int n3, EnumFacing enumFacing, int n4
   ) {
      int n5 = getTotalWeight(start.structureVillageWeightedPieceList);
      if (n5 <= 0) {
         return null;
      } else {
         int n6 = 0;

         while (n6 < 5) {
            n6++;
            int n7 = random.nextInt(n5);

            for (StructureVillagePieces.PieceWeight pieceWeight : start.structureVillageWeightedPieceList) {
               n7 -= pieceWeight.villagePieceWeight;
               if (n7 < 0) {
                  if (!pieceWeight.canSpawnMoreVillagePiecesOfType(n4)
                     || pieceWeight == start.structVillagePieceWeight && start.structureVillageWeightedPieceList.size() > 1) {
                     break;
                  }

                  StructureVillagePieces.Village village = createVillagePiece(start, pieceWeight, list, random, n, n2, n3, enumFacing, n4);
                  if (village != null) {
                     pieceWeight.villagePiecesSpawned++;
                     start.structVillagePieceWeight = pieceWeight;
                     if (!pieceWeight.canSpawnMoreVillagePieces()) {
                        start.structureVillageWeightedPieceList.remove(pieceWeight);
                     }

                     return village;
                  }
               }
            }
         }

         StructureBoundingBox structureBoundingBox = StructureVillagePieces.Torch.createBoundingBox(start, list, random, n, n2, n3, enumFacing);
         return structureBoundingBox != null ? new StructureVillagePieces.Torch(start, n4, random, structureBoundingBox, enumFacing) : null;
      }
   }

   public static StructureComponent createStructureComponent2(
      StructureVillagePieces.Start start, List list, Random random, int n, int n2, int n3, EnumFacing enumFacing, int n4
   ) {
      return addVillagePath(start, list, random, n, n2, n3, enumFacing, n4);
   }

   public static class Field1 extends StructureVillagePieces.Village {
      private Block cropTypeD;
      private Block cropTypeB;
      private Block cropTypeA;
      private Block cropTypeC;

      private Block getRandomCrop(Random random) {
         switch (random.nextInt(5)) {
            case 0:
               return Blocks.carrots;
            case 1:
               return Blocks.potatoes;
            default:
               return Blocks.wheat;
         }
      }

      public Field1() {
      }

      @Override
      public void readStructureFromNBT(NBTTagCompound nbtTagCompound) {
         super.readStructureFromNBT(nbtTagCompound);
         this.cropTypeA = Block.getBlockById(nbtTagCompound.getInteger("CA"));
         this.cropTypeB = Block.getBlockById(nbtTagCompound.getInteger("CB"));
         this.cropTypeC = Block.getBlockById(nbtTagCompound.getInteger("CC"));
         this.cropTypeD = Block.getBlockById(nbtTagCompound.getInteger("CD"));
      }

      public static StructureVillagePieces.Field1 createComponent(
         StructureVillagePieces.Start start, List<StructureComponent> list, Random random, int n, int n2, int n3, EnumFacing enumFacing, int n4
      ) {
         StructureBoundingBox structureBoundingBox = StructureBoundingBox.getComponentToAddBoundingBox(n, n2, n3, 0, 0, 0, 13, 4, 9, enumFacing);
         return StructureVillagePieces.Village.canVillageGoDeeper(structureBoundingBox) && StructureComponent.findIntersecting(list, structureBoundingBox) == null
            ? new StructureVillagePieces.Field1(start, n4, random, structureBoundingBox, enumFacing)
            : null;
      }

      @Override
      public boolean addComponentParts(World world, Random random, StructureBoundingBox structureBoundingBox) {
         if (this.averageGroundLevel < 0) {
            this.averageGroundLevel = this.getAverageGroundLevel(world, structureBoundingBox);
            if (this.averageGroundLevel < 0) {
               return true;
            }

            this.boundingBox.offset(0, this.averageGroundLevel - this.boundingBox.maxY + 4 - 1, 0);
         }

         this.fillWithBlocks(world, structureBoundingBox, 0, 1, 0, 12, 4, 8, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 1, 0, 1, 2, 0, 7, Blocks.farmland.getDefaultState(), Blocks.farmland.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 4, 0, 1, 5, 0, 7, Blocks.farmland.getDefaultState(), Blocks.farmland.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 7, 0, 1, 8, 0, 7, Blocks.farmland.getDefaultState(), Blocks.farmland.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 10, 0, 1, 11, 0, 7, Blocks.farmland.getDefaultState(), Blocks.farmland.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 0, 0, 0, 0, 0, 8, Blocks.log.getDefaultState(), Blocks.log.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 6, 0, 0, 6, 0, 8, Blocks.log.getDefaultState(), Blocks.log.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 12, 0, 0, 12, 0, 8, Blocks.log.getDefaultState(), Blocks.log.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 1, 0, 0, 11, 0, 0, Blocks.log.getDefaultState(), Blocks.log.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 1, 0, 8, 11, 0, 8, Blocks.log.getDefaultState(), Blocks.log.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 3, 0, 1, 3, 0, 7, Blocks.water.getDefaultState(), Blocks.water.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 9, 0, 1, 9, 0, 7, Blocks.water.getDefaultState(), Blocks.water.getDefaultState(), false);

         for (int i = 1; i <= 7; i++) {
            this.setBlockState(world, this.cropTypeA.getStateFromMeta(MathHelper.getRandomIntegerInRange(random, 2, 7)), 1, 1, i, structureBoundingBox);
            this.setBlockState(world, this.cropTypeA.getStateFromMeta(MathHelper.getRandomIntegerInRange(random, 2, 7)), 2, 1, i, structureBoundingBox);
            this.setBlockState(world, this.cropTypeB.getStateFromMeta(MathHelper.getRandomIntegerInRange(random, 2, 7)), 4, 1, i, structureBoundingBox);
            this.setBlockState(world, this.cropTypeB.getStateFromMeta(MathHelper.getRandomIntegerInRange(random, 2, 7)), 5, 1, i, structureBoundingBox);
            this.setBlockState(world, this.cropTypeC.getStateFromMeta(MathHelper.getRandomIntegerInRange(random, 2, 7)), 7, 1, i, structureBoundingBox);
            this.setBlockState(world, this.cropTypeC.getStateFromMeta(MathHelper.getRandomIntegerInRange(random, 2, 7)), 8, 1, i, structureBoundingBox);
            this.setBlockState(world, this.cropTypeD.getStateFromMeta(MathHelper.getRandomIntegerInRange(random, 2, 7)), 10, 1, i, structureBoundingBox);
            this.setBlockState(world, this.cropTypeD.getStateFromMeta(MathHelper.getRandomIntegerInRange(random, 2, 7)), 11, 1, i, structureBoundingBox);
         }

         for (int j = 0; j < 9; j++) {
            for (int k = 0; k < 13; k++) {
               this.clearCurrentPositionBlocksUpwards(world, k, 4, j, structureBoundingBox);
               this.replaceAirAndLiquidDownwards(world, Blocks.dirt.getDefaultState(), k, -1, j, structureBoundingBox);
            }
         }

         return true;
      }

      @Override
      public void writeStructureToNBT(NBTTagCompound nbtTagCompound) {
         super.writeStructureToNBT(nbtTagCompound);
         nbtTagCompound.setInteger("CA", Block.blockRegistry.getIDForObject(this.cropTypeA));
         nbtTagCompound.setInteger("CB", Block.blockRegistry.getIDForObject(this.cropTypeB));
         nbtTagCompound.setInteger("CC", Block.blockRegistry.getIDForObject(this.cropTypeC));
         nbtTagCompound.setInteger("CD", Block.blockRegistry.getIDForObject(this.cropTypeD));
      }

      public Field1(StructureVillagePieces.Start start, int componentType, Random random, StructureBoundingBox boundingBox, EnumFacing coordBaseMode) {
         super(start, componentType);
         this.coordBaseMode = coordBaseMode;
         this.boundingBox = boundingBox;
         this.cropTypeA = this.getRandomCrop(random);
         this.cropTypeB = this.getRandomCrop(random);
         this.cropTypeC = this.getRandomCrop(random);
         this.cropTypeD = this.getRandomCrop(random);
      }
   }

   public static class Field2 extends StructureVillagePieces.Village {
      private Block cropTypeB;
      private Block cropTypeA;

      public Field2(StructureVillagePieces.Start start, int componentType, Random random, StructureBoundingBox boundingBox, EnumFacing coordBaseMode) {
         super(start, componentType);
         this.coordBaseMode = coordBaseMode;
         this.boundingBox = boundingBox;
         this.cropTypeA = this.getRandomCrop(random);
         this.cropTypeB = this.getRandomCrop(random);
      }

      public Field2() {
      }

      private Block getRandomCrop(Random random) {
         switch (random.nextInt(5)) {
            case 0:
               return Blocks.carrots;
            case 1:
               return Blocks.potatoes;
            default:
               return Blocks.wheat;
         }
      }

      @Override
      public void writeStructureToNBT(NBTTagCompound nbtTagCompound) {
         super.writeStructureToNBT(nbtTagCompound);
         nbtTagCompound.setInteger("CA", Block.blockRegistry.getIDForObject(this.cropTypeA));
         nbtTagCompound.setInteger("CB", Block.blockRegistry.getIDForObject(this.cropTypeB));
      }

      public static StructureVillagePieces.Field2 createComponent(
         StructureVillagePieces.Start start, List<StructureComponent> list, Random random, int n, int n2, int n3, EnumFacing enumFacing, int n4
      ) {
         StructureBoundingBox structureBoundingBox = StructureBoundingBox.getComponentToAddBoundingBox(n, n2, n3, 0, 0, 0, 7, 4, 9, enumFacing);
         return StructureVillagePieces.Village.canVillageGoDeeper(structureBoundingBox) && StructureComponent.findIntersecting(list, structureBoundingBox) == null
            ? new StructureVillagePieces.Field2(start, n4, random, structureBoundingBox, enumFacing)
            : null;
      }

      @Override
      public void readStructureFromNBT(NBTTagCompound nbtTagCompound) {
         super.readStructureFromNBT(nbtTagCompound);
         this.cropTypeA = Block.getBlockById(nbtTagCompound.getInteger("CA"));
         this.cropTypeB = Block.getBlockById(nbtTagCompound.getInteger("CB"));
      }

      @Override
      public boolean addComponentParts(World world, Random random, StructureBoundingBox structureBoundingBox) {
         if (this.averageGroundLevel < 0) {
            this.averageGroundLevel = this.getAverageGroundLevel(world, structureBoundingBox);
            if (this.averageGroundLevel < 0) {
               return true;
            }

            this.boundingBox.offset(0, this.averageGroundLevel - this.boundingBox.maxY + 4 - 1, 0);
         }

         this.fillWithBlocks(world, structureBoundingBox, 0, 1, 0, 6, 4, 8, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 1, 0, 1, 2, 0, 7, Blocks.farmland.getDefaultState(), Blocks.farmland.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 4, 0, 1, 5, 0, 7, Blocks.farmland.getDefaultState(), Blocks.farmland.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 0, 0, 0, 0, 0, 8, Blocks.log.getDefaultState(), Blocks.log.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 6, 0, 0, 6, 0, 8, Blocks.log.getDefaultState(), Blocks.log.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 1, 0, 0, 5, 0, 0, Blocks.log.getDefaultState(), Blocks.log.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 1, 0, 8, 5, 0, 8, Blocks.log.getDefaultState(), Blocks.log.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 3, 0, 1, 3, 0, 7, Blocks.water.getDefaultState(), Blocks.water.getDefaultState(), false);

         for (int i = 1; i <= 7; i++) {
            this.setBlockState(world, this.cropTypeA.getStateFromMeta(MathHelper.getRandomIntegerInRange(random, 2, 7)), 1, 1, i, structureBoundingBox);
            this.setBlockState(world, this.cropTypeA.getStateFromMeta(MathHelper.getRandomIntegerInRange(random, 2, 7)), 2, 1, i, structureBoundingBox);
            this.setBlockState(world, this.cropTypeB.getStateFromMeta(MathHelper.getRandomIntegerInRange(random, 2, 7)), 4, 1, i, structureBoundingBox);
            this.setBlockState(world, this.cropTypeB.getStateFromMeta(MathHelper.getRandomIntegerInRange(random, 2, 7)), 5, 1, i, structureBoundingBox);
         }

         for (int j = 0; j < 9; j++) {
            for (int k = 0; k < 7; k++) {
               this.clearCurrentPositionBlocksUpwards(world, k, 4, j, structureBoundingBox);
               this.replaceAirAndLiquidDownwards(world, Blocks.dirt.getDefaultState(), k, -1, j, structureBoundingBox);
            }
         }

         return true;
      }
   }

   public static class House2 extends StructureVillagePieces.Village {
      private static final List<WeightedRandomChestContent> villageBlacksmithChestContents = Lists.<WeightedRandomChestContent>newArrayList(
         new WeightedRandomChestContent(Items.diamond, 0, 1, 3, 3),
         new WeightedRandomChestContent(Items.iron_ingot, 0, 1, 5, 10),
         new WeightedRandomChestContent(Items.gold_ingot, 0, 1, 3, 5),
         new WeightedRandomChestContent(Items.bread, 0, 1, 3, 15),
         new WeightedRandomChestContent(Items.apple, 0, 1, 3, 15),
         new WeightedRandomChestContent(Items.iron_pickaxe, 0, 1, 1, 5),
         new WeightedRandomChestContent(Items.iron_sword, 0, 1, 1, 5),
         new WeightedRandomChestContent(Items.iron_chestplate, 0, 1, 1, 5),
         new WeightedRandomChestContent(Items.iron_helmet, 0, 1, 1, 5),
         new WeightedRandomChestContent(Items.iron_leggings, 0, 1, 1, 5),
         new WeightedRandomChestContent(Items.iron_boots, 0, 1, 1, 5),
         new WeightedRandomChestContent(Item.getItemFromBlock(Blocks.obsidian), 0, 3, 7, 5),
         new WeightedRandomChestContent(Item.getItemFromBlock(Blocks.sapling), 0, 3, 7, 5),
         new WeightedRandomChestContent(Items.saddle, 0, 1, 1, 3),
         new WeightedRandomChestContent(Items.iron_horse_armor, 0, 1, 1, 1),
         new WeightedRandomChestContent(Items.golden_horse_armor, 0, 1, 1, 1),
         new WeightedRandomChestContent(Items.diamond_horse_armor, 0, 1, 1, 1)
      );
      private boolean hasMadeChest;

      @Override
      public void readStructureFromNBT(NBTTagCompound nbtTagCompound) {
         super.readStructureFromNBT(nbtTagCompound);
         this.hasMadeChest = nbtTagCompound.getBoolean("Chest");
      }

      @Override
      public boolean addComponentParts(World world, Random random, StructureBoundingBox structureBoundingBox) {
         if (this.averageGroundLevel < 0) {
            this.averageGroundLevel = this.getAverageGroundLevel(world, structureBoundingBox);
            if (this.averageGroundLevel < 0) {
               return true;
            }

            this.boundingBox.offset(0, this.averageGroundLevel - this.boundingBox.maxY + 6 - 1, 0);
         }

         this.fillWithBlocks(world, structureBoundingBox, 0, 1, 0, 9, 4, 6, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 0, 0, 0, 9, 0, 6, Blocks.cobblestone.getDefaultState(), Blocks.cobblestone.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 0, 4, 0, 9, 4, 6, Blocks.cobblestone.getDefaultState(), Blocks.cobblestone.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 0, 5, 0, 9, 5, 6, Blocks.stone_slab.getDefaultState(), Blocks.stone_slab.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 1, 5, 1, 8, 5, 5, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 1, 1, 0, 2, 3, 0, Blocks.planks.getDefaultState(), Blocks.planks.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 0, 1, 0, 0, 4, 0, Blocks.log.getDefaultState(), Blocks.log.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 3, 1, 0, 3, 4, 0, Blocks.log.getDefaultState(), Blocks.log.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 0, 1, 6, 0, 4, 6, Blocks.log.getDefaultState(), Blocks.log.getDefaultState(), false);
         this.setBlockState(world, Blocks.planks.getDefaultState(), 3, 3, 1, structureBoundingBox);
         this.fillWithBlocks(world, structureBoundingBox, 3, 1, 2, 3, 3, 2, Blocks.planks.getDefaultState(), Blocks.planks.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 4, 1, 3, 5, 3, 3, Blocks.planks.getDefaultState(), Blocks.planks.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 0, 1, 1, 0, 3, 5, Blocks.planks.getDefaultState(), Blocks.planks.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 1, 1, 6, 5, 3, 6, Blocks.planks.getDefaultState(), Blocks.planks.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 5, 1, 0, 5, 3, 0, Blocks.oak_fence.getDefaultState(), Blocks.oak_fence.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 9, 1, 0, 9, 3, 0, Blocks.oak_fence.getDefaultState(), Blocks.oak_fence.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 6, 1, 4, 9, 4, 6, Blocks.cobblestone.getDefaultState(), Blocks.cobblestone.getDefaultState(), false);
         this.setBlockState(world, Blocks.flowing_lava.getDefaultState(), 7, 1, 5, structureBoundingBox);
         this.setBlockState(world, Blocks.flowing_lava.getDefaultState(), 8, 1, 5, structureBoundingBox);
         this.setBlockState(world, Blocks.iron_bars.getDefaultState(), 9, 2, 5, structureBoundingBox);
         this.setBlockState(world, Blocks.iron_bars.getDefaultState(), 9, 2, 4, structureBoundingBox);
         this.fillWithBlocks(world, structureBoundingBox, 7, 2, 4, 8, 2, 5, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
         this.setBlockState(world, Blocks.cobblestone.getDefaultState(), 6, 1, 3, structureBoundingBox);
         this.setBlockState(world, Blocks.furnace.getDefaultState(), 6, 2, 3, structureBoundingBox);
         this.setBlockState(world, Blocks.furnace.getDefaultState(), 6, 3, 3, structureBoundingBox);
         this.setBlockState(world, Blocks.double_stone_slab.getDefaultState(), 8, 1, 1, structureBoundingBox);
         this.setBlockState(world, Blocks.glass_pane.getDefaultState(), 0, 2, 2, structureBoundingBox);
         this.setBlockState(world, Blocks.glass_pane.getDefaultState(), 0, 2, 4, structureBoundingBox);
         this.setBlockState(world, Blocks.glass_pane.getDefaultState(), 2, 2, 6, structureBoundingBox);
         this.setBlockState(world, Blocks.glass_pane.getDefaultState(), 4, 2, 6, structureBoundingBox);
         this.setBlockState(world, Blocks.oak_fence.getDefaultState(), 2, 1, 4, structureBoundingBox);
         this.setBlockState(world, Blocks.wooden_pressure_plate.getDefaultState(), 2, 2, 4, structureBoundingBox);
         this.setBlockState(world, Blocks.planks.getDefaultState(), 1, 1, 5, structureBoundingBox);
         this.setBlockState(world, Blocks.oak_stairs.getStateFromMeta(this.getMetadataWithOffset(Blocks.oak_stairs, 3)), 2, 1, 5, structureBoundingBox);
         this.setBlockState(world, Blocks.oak_stairs.getStateFromMeta(this.getMetadataWithOffset(Blocks.oak_stairs, 1)), 1, 1, 4, structureBoundingBox);
         if (!this.hasMadeChest && structureBoundingBox.isVecInside(new BlockPos(this.getXWithOffset(5, 5), this.getYWithOffset(1), this.getZWithOffset(5, 5)))) {
            this.hasMadeChest = true;
            this.generateChestContents(world, structureBoundingBox, random, 5, 1, 5, villageBlacksmithChestContents, 3 + random.nextInt(6));
         }

         for (int i = 6; i <= 8; i++) {
            if (this.getBlockStateFromPos(world, i, 0, -1, structureBoundingBox).getBlock().getMaterial() == Material.air
               && this.getBlockStateFromPos(world, i, -1, -1, structureBoundingBox).getBlock().getMaterial() != Material.air) {
               this.setBlockState(world, Blocks.stone_stairs.getStateFromMeta(this.getMetadataWithOffset(Blocks.stone_stairs, 3)), i, 0, -1, structureBoundingBox);
            }
         }

         for (int j = 0; j < 7; j++) {
            for (int k = 0; k < 10; k++) {
               this.clearCurrentPositionBlocksUpwards(world, k, 6, j, structureBoundingBox);
               this.replaceAirAndLiquidDownwards(world, Blocks.cobblestone.getDefaultState(), k, -1, j, structureBoundingBox);
            }
         }

         this.spawnVillagers(world, structureBoundingBox, 7, 1, 1, 1);
         return true;
      }

      @Override
      public void writeStructureToNBT(NBTTagCompound nbtTagCompound) {
         super.writeStructureToNBT(nbtTagCompound);
         nbtTagCompound.setBoolean("Chest", this.hasMadeChest);
      }

      @Override
      public int getVillagerType(int n, int n2) {
         return 3;
      }

      public House2(StructureVillagePieces.Start start, int componentType, Random random, StructureBoundingBox boundingBox, EnumFacing coordBaseMode) {
         super(start, componentType);
         this.coordBaseMode = coordBaseMode;
         this.boundingBox = boundingBox;
      }

      public House2() {
      }

      public static StructureVillagePieces.House2 createComponent(
         StructureVillagePieces.Start start, List<StructureComponent> list, Random random, int n, int n2, int n3, EnumFacing enumFacing, int n4
      ) {
         StructureBoundingBox structureBoundingBox = StructureBoundingBox.getComponentToAddBoundingBox(n, n2, n3, 0, 0, 0, 10, 6, 7, enumFacing);
         return StructureVillagePieces.Village.canVillageGoDeeper(structureBoundingBox) && StructureComponent.findIntersecting(list, structureBoundingBox) == null
            ? new StructureVillagePieces.House2(start, n4, random, structureBoundingBox, enumFacing)
            : null;
      }
   }

   public static class House3 extends StructureVillagePieces.Village {
      public static StructureVillagePieces.House3 createComponent(
         StructureVillagePieces.Start start, List<StructureComponent> list, Random random, int n, int n2, int n3, EnumFacing enumFacing, int n4
      ) {
         StructureBoundingBox structureBoundingBox = StructureBoundingBox.getComponentToAddBoundingBox(n, n2, n3, 0, 0, 0, 9, 7, 12, enumFacing);
         return StructureVillagePieces.Village.canVillageGoDeeper(structureBoundingBox) && StructureComponent.findIntersecting(list, structureBoundingBox) == null
            ? new StructureVillagePieces.House3(start, n4, random, structureBoundingBox, enumFacing)
            : null;
      }

      public House3() {
      }

      public House3(StructureVillagePieces.Start start, int componentType, Random random, StructureBoundingBox boundingBox, EnumFacing coordBaseMode) {
         super(start, componentType);
         this.coordBaseMode = coordBaseMode;
         this.boundingBox = boundingBox;
      }

      @Override
      public boolean addComponentParts(World world, Random random, StructureBoundingBox structureBoundingBox) {
         if (this.averageGroundLevel < 0) {
            this.averageGroundLevel = this.getAverageGroundLevel(world, structureBoundingBox);
            if (this.averageGroundLevel < 0) {
               return true;
            }

            this.boundingBox.offset(0, this.averageGroundLevel - this.boundingBox.maxY + 7 - 1, 0);
         }

         this.fillWithBlocks(world, structureBoundingBox, 1, 1, 1, 7, 4, 4, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 2, 1, 6, 8, 4, 10, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 2, 0, 5, 8, 0, 10, Blocks.planks.getDefaultState(), Blocks.planks.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 1, 0, 1, 7, 0, 4, Blocks.planks.getDefaultState(), Blocks.planks.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 0, 0, 0, 0, 3, 5, Blocks.cobblestone.getDefaultState(), Blocks.cobblestone.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 8, 0, 0, 8, 3, 10, Blocks.cobblestone.getDefaultState(), Blocks.cobblestone.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 1, 0, 0, 7, 2, 0, Blocks.cobblestone.getDefaultState(), Blocks.cobblestone.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 1, 0, 5, 2, 1, 5, Blocks.cobblestone.getDefaultState(), Blocks.cobblestone.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 2, 0, 6, 2, 3, 10, Blocks.cobblestone.getDefaultState(), Blocks.cobblestone.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 3, 0, 10, 7, 3, 10, Blocks.cobblestone.getDefaultState(), Blocks.cobblestone.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 1, 2, 0, 7, 3, 0, Blocks.planks.getDefaultState(), Blocks.planks.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 1, 2, 5, 2, 3, 5, Blocks.planks.getDefaultState(), Blocks.planks.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 0, 4, 1, 8, 4, 1, Blocks.planks.getDefaultState(), Blocks.planks.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 0, 4, 4, 3, 4, 4, Blocks.planks.getDefaultState(), Blocks.planks.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 0, 5, 2, 8, 5, 3, Blocks.planks.getDefaultState(), Blocks.planks.getDefaultState(), false);
         this.setBlockState(world, Blocks.planks.getDefaultState(), 0, 4, 2, structureBoundingBox);
         this.setBlockState(world, Blocks.planks.getDefaultState(), 0, 4, 3, structureBoundingBox);
         this.setBlockState(world, Blocks.planks.getDefaultState(), 8, 4, 2, structureBoundingBox);
         this.setBlockState(world, Blocks.planks.getDefaultState(), 8, 4, 3, structureBoundingBox);
         this.setBlockState(world, Blocks.planks.getDefaultState(), 8, 4, 4, structureBoundingBox);
         int n = this.getMetadataWithOffset(Blocks.oak_stairs, 3);
         int n2 = this.getMetadataWithOffset(Blocks.oak_stairs, 2);

         for (int i = -1; i <= 2; i++) {
            for (int j = 0; j <= 8; j++) {
               this.setBlockState(world, Blocks.oak_stairs.getStateFromMeta(n), j, 4 + i, i, structureBoundingBox);
               if ((i > -1 || j <= 1) && (i > 0 || j <= 3) && (i > 1 || j <= 4 || j >= 6)) {
                  this.setBlockState(world, Blocks.oak_stairs.getStateFromMeta(n2), j, 4 + i, 5 - i, structureBoundingBox);
               }
            }
         }

         this.fillWithBlocks(world, structureBoundingBox, 3, 4, 5, 3, 4, 10, Blocks.planks.getDefaultState(), Blocks.planks.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 7, 4, 2, 7, 4, 10, Blocks.planks.getDefaultState(), Blocks.planks.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 4, 5, 4, 4, 5, 10, Blocks.planks.getDefaultState(), Blocks.planks.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 6, 5, 4, 6, 5, 10, Blocks.planks.getDefaultState(), Blocks.planks.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 5, 6, 3, 5, 6, 10, Blocks.planks.getDefaultState(), Blocks.planks.getDefaultState(), false);
         int n3 = this.getMetadataWithOffset(Blocks.oak_stairs, 0);

         for (int k = 4; k >= 1; k--) {
            this.setBlockState(world, Blocks.planks.getDefaultState(), k, 2 + k, 7 - k, structureBoundingBox);

            for (int l = 8 - k; l <= 10; l++) {
               this.setBlockState(world, Blocks.oak_stairs.getStateFromMeta(n3), k, 2 + k, l, structureBoundingBox);
            }
         }

         int n4 = this.getMetadataWithOffset(Blocks.oak_stairs, 1);
         this.setBlockState(world, Blocks.planks.getDefaultState(), 6, 6, 3, structureBoundingBox);
         this.setBlockState(world, Blocks.planks.getDefaultState(), 7, 5, 4, structureBoundingBox);
         this.setBlockState(world, Blocks.oak_stairs.getStateFromMeta(n4), 6, 6, 4, structureBoundingBox);

         for (int m = 6; m <= 8; m++) {
            for (int index = 5; index <= 10; index++) {
               this.setBlockState(world, Blocks.oak_stairs.getStateFromMeta(n4), m, 12 - m, index, structureBoundingBox);
            }
         }

         this.setBlockState(world, Blocks.log.getDefaultState(), 0, 2, 1, structureBoundingBox);
         this.setBlockState(world, Blocks.log.getDefaultState(), 0, 2, 4, structureBoundingBox);
         this.setBlockState(world, Blocks.glass_pane.getDefaultState(), 0, 2, 2, structureBoundingBox);
         this.setBlockState(world, Blocks.glass_pane.getDefaultState(), 0, 2, 3, structureBoundingBox);
         this.setBlockState(world, Blocks.log.getDefaultState(), 4, 2, 0, structureBoundingBox);
         this.setBlockState(world, Blocks.glass_pane.getDefaultState(), 5, 2, 0, structureBoundingBox);
         this.setBlockState(world, Blocks.log.getDefaultState(), 6, 2, 0, structureBoundingBox);
         this.setBlockState(world, Blocks.log.getDefaultState(), 8, 2, 1, structureBoundingBox);
         this.setBlockState(world, Blocks.glass_pane.getDefaultState(), 8, 2, 2, structureBoundingBox);
         this.setBlockState(world, Blocks.glass_pane.getDefaultState(), 8, 2, 3, structureBoundingBox);
         this.setBlockState(world, Blocks.log.getDefaultState(), 8, 2, 4, structureBoundingBox);
         this.setBlockState(world, Blocks.planks.getDefaultState(), 8, 2, 5, structureBoundingBox);
         this.setBlockState(world, Blocks.log.getDefaultState(), 8, 2, 6, structureBoundingBox);
         this.setBlockState(world, Blocks.glass_pane.getDefaultState(), 8, 2, 7, structureBoundingBox);
         this.setBlockState(world, Blocks.glass_pane.getDefaultState(), 8, 2, 8, structureBoundingBox);
         this.setBlockState(world, Blocks.log.getDefaultState(), 8, 2, 9, structureBoundingBox);
         this.setBlockState(world, Blocks.log.getDefaultState(), 2, 2, 6, structureBoundingBox);
         this.setBlockState(world, Blocks.glass_pane.getDefaultState(), 2, 2, 7, structureBoundingBox);
         this.setBlockState(world, Blocks.glass_pane.getDefaultState(), 2, 2, 8, structureBoundingBox);
         this.setBlockState(world, Blocks.log.getDefaultState(), 2, 2, 9, structureBoundingBox);
         this.setBlockState(world, Blocks.log.getDefaultState(), 4, 4, 10, structureBoundingBox);
         this.setBlockState(world, Blocks.glass_pane.getDefaultState(), 5, 4, 10, structureBoundingBox);
         this.setBlockState(world, Blocks.log.getDefaultState(), 6, 4, 10, structureBoundingBox);
         this.setBlockState(world, Blocks.planks.getDefaultState(), 5, 5, 10, structureBoundingBox);
         this.setBlockState(world, Blocks.air.getDefaultState(), 2, 1, 0, structureBoundingBox);
         this.setBlockState(world, Blocks.air.getDefaultState(), 2, 2, 0, structureBoundingBox);
         this.setBlockState(world, Blocks.torch.getDefaultState().withProperty(BlockTorch.FACING, this.coordBaseMode), 2, 3, 1, structureBoundingBox);
         this.placeDoorCurrentPosition(world, structureBoundingBox, random, 2, 1, 0, EnumFacing.getHorizontal(this.getMetadataWithOffset(Blocks.oak_door, 1)));
         this.fillWithBlocks(world, structureBoundingBox, 1, 0, -1, 3, 2, -1, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
         if (this.getBlockStateFromPos(world, 2, 0, -1, structureBoundingBox).getBlock().getMaterial() == Material.air
            && this.getBlockStateFromPos(world, 2, -1, -1, structureBoundingBox).getBlock().getMaterial() != Material.air) {
            this.setBlockState(world, Blocks.stone_stairs.getStateFromMeta(this.getMetadataWithOffset(Blocks.stone_stairs, 3)), 2, 0, -1, structureBoundingBox);
         }

         for (int index2 = 0; index2 < 5; index2++) {
            for (int index3 = 0; index3 < 9; index3++) {
               this.clearCurrentPositionBlocksUpwards(world, index3, 7, index2, structureBoundingBox);
               this.replaceAirAndLiquidDownwards(world, Blocks.cobblestone.getDefaultState(), index3, -1, index2, structureBoundingBox);
            }
         }

         for (int index4 = 5; index4 < 11; index4++) {
            for (int index5 = 2; index5 < 9; index5++) {
               this.clearCurrentPositionBlocksUpwards(world, index5, 7, index4, structureBoundingBox);
               this.replaceAirAndLiquidDownwards(world, Blocks.cobblestone.getDefaultState(), index5, -1, index4, structureBoundingBox);
            }
         }

         this.spawnVillagers(world, structureBoundingBox, 4, 1, 2, 2);
         return true;
      }
   }

   public static class House4Garden extends StructureVillagePieces.Village {
      private boolean isRoofAccessible;

      @Override
      public boolean addComponentParts(World world, Random random, StructureBoundingBox structureBoundingBox) {
         if (this.averageGroundLevel < 0) {
            this.averageGroundLevel = this.getAverageGroundLevel(world, structureBoundingBox);
            if (this.averageGroundLevel < 0) {
               return true;
            }

            this.boundingBox.offset(0, this.averageGroundLevel - this.boundingBox.maxY + 6 - 1, 0);
         }

         this.fillWithBlocks(world, structureBoundingBox, 0, 0, 0, 4, 0, 4, Blocks.cobblestone.getDefaultState(), Blocks.cobblestone.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 0, 4, 0, 4, 4, 4, Blocks.log.getDefaultState(), Blocks.log.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 1, 4, 1, 3, 4, 3, Blocks.planks.getDefaultState(), Blocks.planks.getDefaultState(), false);
         this.setBlockState(world, Blocks.cobblestone.getDefaultState(), 0, 1, 0, structureBoundingBox);
         this.setBlockState(world, Blocks.cobblestone.getDefaultState(), 0, 2, 0, structureBoundingBox);
         this.setBlockState(world, Blocks.cobblestone.getDefaultState(), 0, 3, 0, structureBoundingBox);
         this.setBlockState(world, Blocks.cobblestone.getDefaultState(), 4, 1, 0, structureBoundingBox);
         this.setBlockState(world, Blocks.cobblestone.getDefaultState(), 4, 2, 0, structureBoundingBox);
         this.setBlockState(world, Blocks.cobblestone.getDefaultState(), 4, 3, 0, structureBoundingBox);
         this.setBlockState(world, Blocks.cobblestone.getDefaultState(), 0, 1, 4, structureBoundingBox);
         this.setBlockState(world, Blocks.cobblestone.getDefaultState(), 0, 2, 4, structureBoundingBox);
         this.setBlockState(world, Blocks.cobblestone.getDefaultState(), 0, 3, 4, structureBoundingBox);
         this.setBlockState(world, Blocks.cobblestone.getDefaultState(), 4, 1, 4, structureBoundingBox);
         this.setBlockState(world, Blocks.cobblestone.getDefaultState(), 4, 2, 4, structureBoundingBox);
         this.setBlockState(world, Blocks.cobblestone.getDefaultState(), 4, 3, 4, structureBoundingBox);
         this.fillWithBlocks(world, structureBoundingBox, 0, 1, 1, 0, 3, 3, Blocks.planks.getDefaultState(), Blocks.planks.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 4, 1, 1, 4, 3, 3, Blocks.planks.getDefaultState(), Blocks.planks.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 1, 1, 4, 3, 3, 4, Blocks.planks.getDefaultState(), Blocks.planks.getDefaultState(), false);
         this.setBlockState(world, Blocks.glass_pane.getDefaultState(), 0, 2, 2, structureBoundingBox);
         this.setBlockState(world, Blocks.glass_pane.getDefaultState(), 2, 2, 4, structureBoundingBox);
         this.setBlockState(world, Blocks.glass_pane.getDefaultState(), 4, 2, 2, structureBoundingBox);
         this.setBlockState(world, Blocks.planks.getDefaultState(), 1, 1, 0, structureBoundingBox);
         this.setBlockState(world, Blocks.planks.getDefaultState(), 1, 2, 0, structureBoundingBox);
         this.setBlockState(world, Blocks.planks.getDefaultState(), 1, 3, 0, structureBoundingBox);
         this.setBlockState(world, Blocks.planks.getDefaultState(), 2, 3, 0, structureBoundingBox);
         this.setBlockState(world, Blocks.planks.getDefaultState(), 3, 3, 0, structureBoundingBox);
         this.setBlockState(world, Blocks.planks.getDefaultState(), 3, 2, 0, structureBoundingBox);
         this.setBlockState(world, Blocks.planks.getDefaultState(), 3, 1, 0, structureBoundingBox);
         if (this.getBlockStateFromPos(world, 2, 0, -1, structureBoundingBox).getBlock().getMaterial() == Material.air
            && this.getBlockStateFromPos(world, 2, -1, -1, structureBoundingBox).getBlock().getMaterial() != Material.air) {
            this.setBlockState(world, Blocks.stone_stairs.getStateFromMeta(this.getMetadataWithOffset(Blocks.stone_stairs, 3)), 2, 0, -1, structureBoundingBox);
         }

         this.fillWithBlocks(world, structureBoundingBox, 1, 1, 1, 3, 3, 3, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
         if (this.isRoofAccessible) {
            this.setBlockState(world, Blocks.oak_fence.getDefaultState(), 0, 5, 0, structureBoundingBox);
            this.setBlockState(world, Blocks.oak_fence.getDefaultState(), 1, 5, 0, structureBoundingBox);
            this.setBlockState(world, Blocks.oak_fence.getDefaultState(), 2, 5, 0, structureBoundingBox);
            this.setBlockState(world, Blocks.oak_fence.getDefaultState(), 3, 5, 0, structureBoundingBox);
            this.setBlockState(world, Blocks.oak_fence.getDefaultState(), 4, 5, 0, structureBoundingBox);
            this.setBlockState(world, Blocks.oak_fence.getDefaultState(), 0, 5, 4, structureBoundingBox);
            this.setBlockState(world, Blocks.oak_fence.getDefaultState(), 1, 5, 4, structureBoundingBox);
            this.setBlockState(world, Blocks.oak_fence.getDefaultState(), 2, 5, 4, structureBoundingBox);
            this.setBlockState(world, Blocks.oak_fence.getDefaultState(), 3, 5, 4, structureBoundingBox);
            this.setBlockState(world, Blocks.oak_fence.getDefaultState(), 4, 5, 4, structureBoundingBox);
            this.setBlockState(world, Blocks.oak_fence.getDefaultState(), 4, 5, 1, structureBoundingBox);
            this.setBlockState(world, Blocks.oak_fence.getDefaultState(), 4, 5, 2, structureBoundingBox);
            this.setBlockState(world, Blocks.oak_fence.getDefaultState(), 4, 5, 3, structureBoundingBox);
            this.setBlockState(world, Blocks.oak_fence.getDefaultState(), 0, 5, 1, structureBoundingBox);
            this.setBlockState(world, Blocks.oak_fence.getDefaultState(), 0, 5, 2, structureBoundingBox);
            this.setBlockState(world, Blocks.oak_fence.getDefaultState(), 0, 5, 3, structureBoundingBox);
         }

         if (this.isRoofAccessible) {
            int n = this.getMetadataWithOffset(Blocks.ladder, 3);
            this.setBlockState(world, Blocks.ladder.getStateFromMeta(n), 3, 1, 3, structureBoundingBox);
            this.setBlockState(world, Blocks.ladder.getStateFromMeta(n), 3, 2, 3, structureBoundingBox);
            this.setBlockState(world, Blocks.ladder.getStateFromMeta(n), 3, 3, 3, structureBoundingBox);
            this.setBlockState(world, Blocks.ladder.getStateFromMeta(n), 3, 4, 3, structureBoundingBox);
         }

         this.setBlockState(world, Blocks.torch.getDefaultState().withProperty(BlockTorch.FACING, this.coordBaseMode), 2, 3, 1, structureBoundingBox);

         for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 5; j++) {
               this.clearCurrentPositionBlocksUpwards(world, j, 6, i, structureBoundingBox);
               this.replaceAirAndLiquidDownwards(world, Blocks.cobblestone.getDefaultState(), j, -1, i, structureBoundingBox);
            }
         }

         this.spawnVillagers(world, structureBoundingBox, 1, 1, 2, 1);
         return true;
      }

      public static StructureVillagePieces.House4Garden createComponent(
         StructureVillagePieces.Start start, List<StructureComponent> list, Random random, int n, int n2, int n3, EnumFacing enumFacing, int n4
      ) {
         StructureBoundingBox structureBoundingBox = StructureBoundingBox.getComponentToAddBoundingBox(n, n2, n3, 0, 0, 0, 5, 6, 5, enumFacing);
         return StructureComponent.findIntersecting(list, structureBoundingBox) != null ? null : new StructureVillagePieces.House4Garden(start, n4, random, structureBoundingBox, enumFacing);
      }

      public House4Garden(StructureVillagePieces.Start start, int componentType, Random random, StructureBoundingBox boundingBox, EnumFacing coordBaseMode) {
         super(start, componentType);
         this.coordBaseMode = coordBaseMode;
         this.boundingBox = boundingBox;
         this.isRoofAccessible = random.nextBoolean();
      }

      @Override
      public void readStructureFromNBT(NBTTagCompound nbtTagCompound) {
         super.readStructureFromNBT(nbtTagCompound);
         this.isRoofAccessible = nbtTagCompound.getBoolean("Terrace");
      }

      @Override
      public void writeStructureToNBT(NBTTagCompound nbtTagCompound) {
         super.writeStructureToNBT(nbtTagCompound);
         nbtTagCompound.setBoolean("Terrace", this.isRoofAccessible);
      }

      public House4Garden() {
      }
   }

   public static class Path extends StructureVillagePieces.Road {
      private int length;

      @Override
      public void buildComponent(StructureComponent structureComponent, List<StructureComponent> list, Random random) {
         boolean flag = false;

         for (int i = random.nextInt(5); i < this.length - 8; i += 2 + random.nextInt(5)) {
            StructureComponent structureComponent2 = this.getNextComponentNN((StructureVillagePieces.Start)structureComponent, list, random, 0, i);
            if (structureComponent2 != null) {
               i += Math.max(structureComponent2.boundingBox.getXSize(), structureComponent2.boundingBox.getZSize());
               flag = true;
            }
         }

         for (int j = random.nextInt(5); j < this.length - 8; j += 2 + random.nextInt(5)) {
            StructureComponent structureComponent3 = this.getNextComponentPP((StructureVillagePieces.Start)structureComponent, list, random, 0, j);
            if (structureComponent3 != null) {
               j += Math.max(structureComponent3.boundingBox.getXSize(), structureComponent3.boundingBox.getZSize());
               flag = true;
            }
         }

         if (flag && random.nextInt(3) > 0 && this.coordBaseMode != null) {
            switch (this.coordBaseMode) {
               case NORTH:
                  StructureVillagePieces.createStructureComponent2(
                     (StructureVillagePieces.Start)structureComponent,
                     list,
                     random,
                     this.boundingBox.minX - 1,
                     this.boundingBox.minY,
                     this.boundingBox.minZ,
                     EnumFacing.WEST,
                     this.getComponentType()
                  );
                  break;
               case SOUTH:
                  StructureVillagePieces.createStructureComponent2(
                     (StructureVillagePieces.Start)structureComponent,
                     list,
                     random,
                     this.boundingBox.minX - 1,
                     this.boundingBox.minY,
                     this.boundingBox.maxZ - 2,
                     EnumFacing.WEST,
                     this.getComponentType()
                  );
                  break;
               case WEST:
                  StructureVillagePieces.createStructureComponent2(
                     (StructureVillagePieces.Start)structureComponent,
                     list,
                     random,
                     this.boundingBox.minX,
                     this.boundingBox.minY,
                     this.boundingBox.minZ - 1,
                     EnumFacing.NORTH,
                     this.getComponentType()
                  );
                  break;
               case EAST:
                  StructureVillagePieces.createStructureComponent2(
                     (StructureVillagePieces.Start)structureComponent,
                     list,
                     random,
                     this.boundingBox.maxX - 2,
                     this.boundingBox.minY,
                     this.boundingBox.minZ - 1,
                     EnumFacing.NORTH,
                     this.getComponentType()
                  );
            }
         }

         if (flag && random.nextInt(3) > 0 && this.coordBaseMode != null) {
            switch (this.coordBaseMode) {
               case NORTH:
                  StructureVillagePieces.createStructureComponent2(
                     (StructureVillagePieces.Start)structureComponent,
                     list,
                     random,
                     this.boundingBox.maxX + 1,
                     this.boundingBox.minY,
                     this.boundingBox.minZ,
                     EnumFacing.EAST,
                     this.getComponentType()
                  );
                  break;
               case SOUTH:
                  StructureVillagePieces.createStructureComponent2(
                     (StructureVillagePieces.Start)structureComponent,
                     list,
                     random,
                     this.boundingBox.maxX + 1,
                     this.boundingBox.minY,
                     this.boundingBox.maxZ - 2,
                     EnumFacing.EAST,
                     this.getComponentType()
                  );
                  break;
               case WEST:
                  StructureVillagePieces.createStructureComponent2(
                     (StructureVillagePieces.Start)structureComponent,
                     list,
                     random,
                     this.boundingBox.minX,
                     this.boundingBox.minY,
                     this.boundingBox.maxZ + 1,
                     EnumFacing.SOUTH,
                     this.getComponentType()
                  );
                  break;
               case EAST:
                  StructureVillagePieces.createStructureComponent2(
                     (StructureVillagePieces.Start)structureComponent,
                     list,
                     random,
                     this.boundingBox.maxX - 2,
                     this.boundingBox.minY,
                     this.boundingBox.maxZ + 1,
                     EnumFacing.SOUTH,
                     this.getComponentType()
                  );
            }
         }
      }

      @Override
      public void readStructureFromNBT(NBTTagCompound nbtTagCompound) {
         super.readStructureFromNBT(nbtTagCompound);
         this.length = nbtTagCompound.getInteger("Length");
      }

      @Override
      public void writeStructureToNBT(NBTTagCompound nbtTagCompound) {
         super.writeStructureToNBT(nbtTagCompound);
         nbtTagCompound.setInteger("Length", this.length);
      }

      public Path() {
      }

      public static StructureBoundingBox createBoundingBox(
         StructureVillagePieces.Start start, List<StructureComponent> list, Random random, int n, int n2, int n3, EnumFacing enumFacing
      ) {
         for (int i = 7 * MathHelper.getRandomIntegerInRange(random, 3, 5); i >= 7; i -= 7) {
            StructureBoundingBox structureBoundingBox = StructureBoundingBox.getComponentToAddBoundingBox(n, n2, n3, 0, 0, 0, 3, 3, i, enumFacing);
            if (StructureComponent.findIntersecting(list, structureBoundingBox) == null) {
               return structureBoundingBox;
            }
         }

         return null;
      }

      @Override
      public boolean addComponentParts(World world, Random random, StructureBoundingBox structureBoundingBox) {
         IBlockState iBlockState = this.getBiomeBlockState(Blocks.gravel.getDefaultState());
         IBlockState iBlockState2 = this.getBiomeBlockState(Blocks.cobblestone.getDefaultState());

         for (int i = this.boundingBox.minX; i <= this.boundingBox.maxX; i++) {
            for (int j = this.boundingBox.minZ; j <= this.boundingBox.maxZ; j++) {
               BlockPos blockPos = new BlockPos(i, 64, j);
               if (structureBoundingBox.isVecInside(blockPos)) {
                  blockPos = world.getTopSolidOrLiquidBlock(blockPos).down();
                  world.setBlockState(blockPos, iBlockState, 2);
                  world.setBlockState(blockPos.down(), iBlockState2, 2);
               }
            }
         }

         return true;
      }

      public Path(StructureVillagePieces.Start start, int componentType, Random random, StructureBoundingBox structureBoundingBox, EnumFacing coordBaseMode) {
         super(start, componentType);
         this.coordBaseMode = coordBaseMode;
         this.boundingBox = structureBoundingBox;
         this.length = Math.max(structureBoundingBox.getXSize(), structureBoundingBox.getZSize());
      }
   }

   public static class PieceWeight {
      public int villagePiecesSpawned;
      public final int villagePieceWeight;
      public int villagePiecesLimit;
      public Class<? extends StructureVillagePieces.Village> villagePieceClass;

      public boolean canSpawnMoreVillagePieces() {
         return this.villagePiecesLimit == 0 || this.villagePiecesSpawned < this.villagePiecesLimit;
      }

      public boolean canSpawnMoreVillagePiecesOfType(int n) {
         return this.villagePiecesLimit == 0 || this.villagePiecesSpawned < this.villagePiecesLimit;
      }

      public PieceWeight(Class<? extends StructureVillagePieces.Village> villagePieceClass, int villagePieceWeight, int villagePiecesLimit) {
         this.villagePieceClass = villagePieceClass;
         this.villagePieceWeight = villagePieceWeight;
         this.villagePiecesLimit = villagePiecesLimit;
      }
   }

   public abstract static class Road extends StructureVillagePieces.Village {
      public Road() {
      }

      public Road(StructureVillagePieces.Start start, int componentType) {
         super(start, componentType);
      }
   }

   public static class Start extends StructureVillagePieces.Well {
      public StructureVillagePieces.PieceWeight structVillagePieceWeight;
      public WorldChunkManager worldChunkMngr;
      public int terrainType;
      public List<StructureComponent> villageComponents = Lists.<StructureComponent>newArrayList();
      public boolean inDesert;
      public List<StructureVillagePieces.PieceWeight> structureVillageWeightedPieceList;
      public List<StructureComponent> villageRoads = Lists.<StructureComponent>newArrayList();

      public Start() {
      }

      public Start(WorldChunkManager worldChunkManager, Random random, int n, int n2, List structureVillageWeightedPieceList, int terrainType) {
         super((StructureVillagePieces.Start)null, 0, random, n, n2);
         this.worldChunkMngr = worldChunkManager;
         this.structureVillageWeightedPieceList = structureVillageWeightedPieceList;
         this.terrainType = terrainType;
         BiomeGenBase biomeGenBase = worldChunkManager.getBiomeGenerator(new BlockPos(n, 0, n2), BiomeGenBase.DEFAULT_BIOME);
         this.inDesert = biomeGenBase == BiomeGenBase.desert || biomeGenBase == BiomeGenBase.desertHills;
         this.setDesertMaterials(this.inDesert);
      }

      public WorldChunkManager getWorldChunkManager() {
         return this.worldChunkMngr;
      }
   }

   public static class Torch extends StructureVillagePieces.Village {
      public Torch() {
      }

      public static StructureBoundingBox createBoundingBox(
         StructureVillagePieces.Start start, List<StructureComponent> list, Random random, int n, int n2, int n3, EnumFacing enumFacing
      ) {
         StructureBoundingBox structureBoundingBox = StructureBoundingBox.getComponentToAddBoundingBox(n, n2, n3, 0, 0, 0, 3, 4, 2, enumFacing);
         return StructureComponent.findIntersecting(list, structureBoundingBox) != null ? null : structureBoundingBox;
      }

      @Override
      public boolean addComponentParts(World world, Random random, StructureBoundingBox structureBoundingBox) {
         if (this.averageGroundLevel < 0) {
            this.averageGroundLevel = this.getAverageGroundLevel(world, structureBoundingBox);
            if (this.averageGroundLevel < 0) {
               return true;
            }

            this.boundingBox.offset(0, this.averageGroundLevel - this.boundingBox.maxY + 4 - 1, 0);
         }

         this.fillWithBlocks(world, structureBoundingBox, 0, 0, 0, 2, 3, 1, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
         this.setBlockState(world, Blocks.oak_fence.getDefaultState(), 1, 0, 0, structureBoundingBox);
         this.setBlockState(world, Blocks.oak_fence.getDefaultState(), 1, 1, 0, structureBoundingBox);
         this.setBlockState(world, Blocks.oak_fence.getDefaultState(), 1, 2, 0, structureBoundingBox);
         this.setBlockState(world, Blocks.wool.getStateFromMeta(EnumDyeColor.WHITE.getDyeDamage()), 1, 3, 0, structureBoundingBox);
         boolean flag = this.coordBaseMode == EnumFacing.EAST || this.coordBaseMode == EnumFacing.NORTH;
         this.setBlockState(world, Blocks.torch.getDefaultState().withProperty(BlockTorch.FACING, this.coordBaseMode.rotateY()), flag ? 2 : 0, 3, 0, structureBoundingBox);
         this.setBlockState(world, Blocks.torch.getDefaultState().withProperty(BlockTorch.FACING, this.coordBaseMode), 1, 3, 1, structureBoundingBox);
         this.setBlockState(world, Blocks.torch.getDefaultState().withProperty(BlockTorch.FACING, this.coordBaseMode.rotateYCCW()), flag ? 0 : 2, 3, 0, structureBoundingBox);
         this.setBlockState(world, Blocks.torch.getDefaultState().withProperty(BlockTorch.FACING, this.coordBaseMode.getOpposite()), 1, 3, -1, structureBoundingBox);
         return true;
      }

      public Torch(StructureVillagePieces.Start start, int componentType, Random random, StructureBoundingBox boundingBox, EnumFacing coordBaseMode) {
         super(start, componentType);
         this.coordBaseMode = coordBaseMode;
         this.boundingBox = boundingBox;
      }
   }

   public abstract static class Village extends StructureComponent {
      public int averageGroundLevel = -1;
      private int villagersSpawned;
      private boolean isDesertVillage;

      public StructureComponent getNextComponentPP(StructureVillagePieces.Start start, List<StructureComponent> list, Random random, int n, int n2) {
         if (this.coordBaseMode != null) {
            switch (this.coordBaseMode) {
               case NORTH:
                  return StructureVillagePieces.createStructureComponent(
                     start,
                     list,
                     random,
                     this.boundingBox.maxX + 1,
                     this.boundingBox.minY + n,
                     this.boundingBox.minZ + n2,
                     EnumFacing.EAST,
                     this.getComponentType()
                  );
               case SOUTH:
                  return StructureVillagePieces.createStructureComponent(
                     start,
                     list,
                     random,
                     this.boundingBox.maxX + 1,
                     this.boundingBox.minY + n,
                     this.boundingBox.minZ + n2,
                     EnumFacing.EAST,
                     this.getComponentType()
                  );
               case WEST:
                  return StructureVillagePieces.createStructureComponent(
                     start,
                     list,
                     random,
                     this.boundingBox.minX + n2,
                     this.boundingBox.minY + n,
                     this.boundingBox.maxZ + 1,
                     EnumFacing.SOUTH,
                     this.getComponentType()
                  );
               case EAST:
                  return StructureVillagePieces.createStructureComponent(
                     start,
                     list,
                     random,
                     this.boundingBox.minX + n2,
                     this.boundingBox.minY + n,
                     this.boundingBox.maxZ + 1,
                     EnumFacing.SOUTH,
                     this.getComponentType()
                  );
            }
         }

         return null;
      }

      @Override
      public void replaceAirAndLiquidDownwards(World world, IBlockState iBlockState, int n, int n2, int n3, StructureBoundingBox structureBoundingBox) {
         IBlockState iBlockState2 = this.getBiomeBlockState(iBlockState);
         super.replaceAirAndLiquidDownwards(world, iBlockState2, n, n2, n3, structureBoundingBox);
      }

      public StructureComponent getNextComponentNN(StructureVillagePieces.Start start, List<StructureComponent> list, Random random, int n, int n2) {
         if (this.coordBaseMode != null) {
            switch (this.coordBaseMode) {
               case NORTH:
                  return StructureVillagePieces.createStructureComponent(
                     start,
                     list,
                     random,
                     this.boundingBox.minX - 1,
                     this.boundingBox.minY + n,
                     this.boundingBox.minZ + n2,
                     EnumFacing.WEST,
                     this.getComponentType()
                  );
               case SOUTH:
                  return StructureVillagePieces.createStructureComponent(
                     start,
                     list,
                     random,
                     this.boundingBox.minX - 1,
                     this.boundingBox.minY + n,
                     this.boundingBox.minZ + n2,
                     EnumFacing.WEST,
                     this.getComponentType()
                  );
               case WEST:
                  return StructureVillagePieces.createStructureComponent(
                     start,
                     list,
                     random,
                     this.boundingBox.minX + n2,
                     this.boundingBox.minY + n,
                     this.boundingBox.minZ - 1,
                     EnumFacing.NORTH,
                     this.getComponentType()
                  );
               case EAST:
                  return StructureVillagePieces.createStructureComponent(
                     start,
                     list,
                     random,
                     this.boundingBox.minX + n2,
                     this.boundingBox.minY + n,
                     this.boundingBox.minZ - 1,
                     EnumFacing.NORTH,
                     this.getComponentType()
                  );
            }
         }

         return null;
      }

      @Override
      public void writeStructureToNBT(NBTTagCompound nbtTagCompound) {
         nbtTagCompound.setInteger("HPos", this.averageGroundLevel);
         nbtTagCompound.setInteger("VCount", this.villagersSpawned);
         nbtTagCompound.setBoolean("Desert", this.isDesertVillage);
      }

      public void setDesertMaterials(boolean flag) {
         this.isDesertVillage = flag;
      }

      public int getVillagerType(int n, int n2) {
         return n2;
      }

      public int getAverageGroundLevel(World world, StructureBoundingBox structureBoundingBox) {
         int n = 0;
         int n2 = 0;
         BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

         for (int i = this.boundingBox.minZ; i <= this.boundingBox.maxZ; i++) {
            for (int j = this.boundingBox.minX; j <= this.boundingBox.maxX; j++) {
               mutableBlockPos.set(j, 64, i);
               if (structureBoundingBox.isVecInside(mutableBlockPos)) {
                  n += Math.max(world.getTopSolidOrLiquidBlock(mutableBlockPos).getY(), world.provider.getAverageGroundLevel());
                  n2++;
               }
            }
         }

         return n2 == 0 ? -1 : n / n2;
      }

      public Village() {
      }

      @Override
      public void setBlockState(World world, IBlockState iBlockState, int n, int n2, int n3, StructureBoundingBox structureBoundingBox) {
         IBlockState iBlockState2 = this.getBiomeBlockState(iBlockState);
         super.setBlockState(world, iBlockState2, n, n2, n3, structureBoundingBox);
      }

      @Override
      public void fillWithBlocks(
         World world, StructureBoundingBox structureBoundingBox, int n, int n2, int n3, int n4, int n5, int n6, IBlockState iBlockState, IBlockState iBlockState2, boolean flag
      ) {
         IBlockState iBlockState3 = this.getBiomeBlockState(iBlockState);
         IBlockState iBlockState4 = this.getBiomeBlockState(iBlockState2);
         super.fillWithBlocks(world, structureBoundingBox, n, n2, n3, n4, n5, n6, iBlockState3, iBlockState4, flag);
      }

      @Override
      public void readStructureFromNBT(NBTTagCompound nbtTagCompound) {
         this.averageGroundLevel = nbtTagCompound.getInteger("HPos");
         this.villagersSpawned = nbtTagCompound.getInteger("VCount");
         this.isDesertVillage = nbtTagCompound.getBoolean("Desert");
      }

      public static boolean canVillageGoDeeper(StructureBoundingBox structureBoundingBox) {
         return structureBoundingBox != null && structureBoundingBox.minY > 10;
      }

      public void spawnVillagers(World world, StructureBoundingBox structureBoundingBox, int n, int n2, int n3, int n4) {
         if (this.villagersSpawned < n4) {
            for (int i = this.villagersSpawned; i < n4; i++) {
               int n5 = this.getXWithOffset(n + i, n3);
               int n6 = this.getYWithOffset(n2);
               int n7 = this.getZWithOffset(n + i, n3);
               if (!structureBoundingBox.isVecInside(new BlockPos(n5, n6, n7))) {
                  break;
               }

               this.villagersSpawned++;
               EntityVillager entityVillager = new EntityVillager(world);
               entityVillager.setLocationAndAngles(n5 + 0.5, n6, n7 + 0.5, 0.0F, 0.0F);
               entityVillager.onInitialSpawn(world.getDifficultyForLocation(new BlockPos(entityVillager)), (IEntityLivingData)null);
               entityVillager.setProfession(this.getVillagerType(i, entityVillager.getProfession()));
               world.spawnEntityInWorld(entityVillager);
            }
         }
      }

      public Village(StructureVillagePieces.Start start, int componentType) {
         super(componentType);
         if (start != null) {
            this.isDesertVillage = start.inDesert;
         }
      }

      public IBlockState getBiomeBlockState(IBlockState iBlockState) {
         if (this.isDesertVillage) {
            if (iBlockState.getBlock() == Blocks.log || iBlockState.getBlock() == Blocks.log2) {
               return Blocks.sandstone.getDefaultState();
            }

            if (iBlockState.getBlock() == Blocks.cobblestone) {
               return Blocks.sandstone.getStateFromMeta(BlockSandStone.EnumType.DEFAULT.getMetadata());
            }

            if (iBlockState.getBlock() == Blocks.planks) {
               return Blocks.sandstone.getStateFromMeta(BlockSandStone.EnumType.SMOOTH.getMetadata());
            }

            if (iBlockState.getBlock() == Blocks.oak_stairs) {
               return Blocks.sandstone_stairs.getDefaultState().withProperty(BlockStairs.FACING, iBlockState.getValue(BlockStairs.FACING));
            }

            if (iBlockState.getBlock() == Blocks.stone_stairs) {
               return Blocks.sandstone_stairs.getDefaultState().withProperty(BlockStairs.FACING, iBlockState.getValue(BlockStairs.FACING));
            }

            if (iBlockState.getBlock() == Blocks.gravel) {
               return Blocks.sandstone.getDefaultState();
            }
         }

         return iBlockState;
      }
   }

   public static class Well extends StructureVillagePieces.Village {
      @Override
      public void buildComponent(StructureComponent structureComponent, List<StructureComponent> list, Random random) {
         StructureVillagePieces.createStructureComponent2(
            (StructureVillagePieces.Start)structureComponent,
            list,
            random,
            this.boundingBox.minX - 1,
            this.boundingBox.maxY - 4,
            this.boundingBox.minZ + 1,
            EnumFacing.WEST,
            this.getComponentType()
         );
         StructureVillagePieces.createStructureComponent2(
            (StructureVillagePieces.Start)structureComponent,
            list,
            random,
            this.boundingBox.maxX + 1,
            this.boundingBox.maxY - 4,
            this.boundingBox.minZ + 1,
            EnumFacing.EAST,
            this.getComponentType()
         );
         StructureVillagePieces.createStructureComponent2(
            (StructureVillagePieces.Start)structureComponent,
            list,
            random,
            this.boundingBox.minX + 1,
            this.boundingBox.maxY - 4,
            this.boundingBox.minZ - 1,
            EnumFacing.NORTH,
            this.getComponentType()
         );
         StructureVillagePieces.createStructureComponent2(
            (StructureVillagePieces.Start)structureComponent,
            list,
            random,
            this.boundingBox.minX + 1,
            this.boundingBox.maxY - 4,
            this.boundingBox.maxZ + 1,
            EnumFacing.SOUTH,
            this.getComponentType()
         );
      }

      public Well(StructureVillagePieces.Start start, int componentType, Random random, int n2, int n) {
         super(start, componentType);
         this.coordBaseMode = EnumFacing.Plane.HORIZONTAL.random(random);
         switch (this.coordBaseMode) {
            case NORTH:
            case SOUTH:
               this.boundingBox = new StructureBoundingBox(n2, 64, n, n2 + 6 - 1, 78, n + 6 - 1);
               break;
            default:
               this.boundingBox = new StructureBoundingBox(n2, 64, n, n2 + 6 - 1, 78, n + 6 - 1);
         }
      }

      public Well() {
      }

      @Override
      public boolean addComponentParts(World world, Random random, StructureBoundingBox structureBoundingBox) {
         if (this.averageGroundLevel < 0) {
            this.averageGroundLevel = this.getAverageGroundLevel(world, structureBoundingBox);
            if (this.averageGroundLevel < 0) {
               return true;
            }

            this.boundingBox.offset(0, this.averageGroundLevel - this.boundingBox.maxY + 3, 0);
         }

         this.fillWithBlocks(world, structureBoundingBox, 1, 0, 1, 4, 12, 4, Blocks.cobblestone.getDefaultState(), Blocks.flowing_water.getDefaultState(), false);
         this.setBlockState(world, Blocks.air.getDefaultState(), 2, 12, 2, structureBoundingBox);
         this.setBlockState(world, Blocks.air.getDefaultState(), 3, 12, 2, structureBoundingBox);
         this.setBlockState(world, Blocks.air.getDefaultState(), 2, 12, 3, structureBoundingBox);
         this.setBlockState(world, Blocks.air.getDefaultState(), 3, 12, 3, structureBoundingBox);
         this.setBlockState(world, Blocks.oak_fence.getDefaultState(), 1, 13, 1, structureBoundingBox);
         this.setBlockState(world, Blocks.oak_fence.getDefaultState(), 1, 14, 1, structureBoundingBox);
         this.setBlockState(world, Blocks.oak_fence.getDefaultState(), 4, 13, 1, structureBoundingBox);
         this.setBlockState(world, Blocks.oak_fence.getDefaultState(), 4, 14, 1, structureBoundingBox);
         this.setBlockState(world, Blocks.oak_fence.getDefaultState(), 1, 13, 4, structureBoundingBox);
         this.setBlockState(world, Blocks.oak_fence.getDefaultState(), 1, 14, 4, structureBoundingBox);
         this.setBlockState(world, Blocks.oak_fence.getDefaultState(), 4, 13, 4, structureBoundingBox);
         this.setBlockState(world, Blocks.oak_fence.getDefaultState(), 4, 14, 4, structureBoundingBox);
         this.fillWithBlocks(world, structureBoundingBox, 1, 15, 1, 4, 15, 4, Blocks.cobblestone.getDefaultState(), Blocks.cobblestone.getDefaultState(), false);

         for (int i = 0; i <= 5; i++) {
            for (int j = 0; j <= 5; j++) {
               if (j == 0 || j == 5 || i == 0 || i == 5) {
                  this.setBlockState(world, Blocks.gravel.getDefaultState(), j, 11, i, structureBoundingBox);
                  this.clearCurrentPositionBlocksUpwards(world, j, 12, i, structureBoundingBox);
               }
            }
         }

         return true;
      }
   }

   public static class WoodHut extends StructureVillagePieces.Village {
      private boolean isTallHouse;
      private int tablePosition;

      @Override
      public void writeStructureToNBT(NBTTagCompound nbtTagCompound) {
         super.writeStructureToNBT(nbtTagCompound);
         nbtTagCompound.setInteger("T", this.tablePosition);
         nbtTagCompound.setBoolean("C", this.isTallHouse);
      }

      public WoodHut() {
      }

      public static StructureVillagePieces.WoodHut createComponent(
         StructureVillagePieces.Start start, List<StructureComponent> list, Random random, int n, int n2, int n3, EnumFacing enumFacing, int n4
      ) {
         StructureBoundingBox structureBoundingBox = StructureBoundingBox.getComponentToAddBoundingBox(n, n2, n3, 0, 0, 0, 4, 6, 5, enumFacing);
         return StructureVillagePieces.Village.canVillageGoDeeper(structureBoundingBox) && StructureComponent.findIntersecting(list, structureBoundingBox) == null
            ? new StructureVillagePieces.WoodHut(start, n4, random, structureBoundingBox, enumFacing)
            : null;
      }

      public WoodHut(StructureVillagePieces.Start start, int componentType, Random random, StructureBoundingBox boundingBox, EnumFacing coordBaseMode) {
         super(start, componentType);
         this.coordBaseMode = coordBaseMode;
         this.boundingBox = boundingBox;
         this.isTallHouse = random.nextBoolean();
         this.tablePosition = random.nextInt(3);
      }

      @Override
      public void readStructureFromNBT(NBTTagCompound nbtTagCompound) {
         super.readStructureFromNBT(nbtTagCompound);
         this.tablePosition = nbtTagCompound.getInteger("T");
         this.isTallHouse = nbtTagCompound.getBoolean("C");
      }

      @Override
      public boolean addComponentParts(World world, Random random, StructureBoundingBox structureBoundingBox) {
         if (this.averageGroundLevel < 0) {
            this.averageGroundLevel = this.getAverageGroundLevel(world, structureBoundingBox);
            if (this.averageGroundLevel < 0) {
               return true;
            }

            this.boundingBox.offset(0, this.averageGroundLevel - this.boundingBox.maxY + 6 - 1, 0);
         }

         this.fillWithBlocks(world, structureBoundingBox, 1, 1, 1, 3, 5, 4, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 0, 0, 0, 3, 0, 4, Blocks.cobblestone.getDefaultState(), Blocks.cobblestone.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 1, 0, 1, 2, 0, 3, Blocks.dirt.getDefaultState(), Blocks.dirt.getDefaultState(), false);
         if (this.isTallHouse) {
            this.fillWithBlocks(world, structureBoundingBox, 1, 4, 1, 2, 4, 3, Blocks.log.getDefaultState(), Blocks.log.getDefaultState(), false);
         } else {
            this.fillWithBlocks(world, structureBoundingBox, 1, 5, 1, 2, 5, 3, Blocks.log.getDefaultState(), Blocks.log.getDefaultState(), false);
         }

         this.setBlockState(world, Blocks.log.getDefaultState(), 1, 4, 0, structureBoundingBox);
         this.setBlockState(world, Blocks.log.getDefaultState(), 2, 4, 0, structureBoundingBox);
         this.setBlockState(world, Blocks.log.getDefaultState(), 1, 4, 4, structureBoundingBox);
         this.setBlockState(world, Blocks.log.getDefaultState(), 2, 4, 4, structureBoundingBox);
         this.setBlockState(world, Blocks.log.getDefaultState(), 0, 4, 1, structureBoundingBox);
         this.setBlockState(world, Blocks.log.getDefaultState(), 0, 4, 2, structureBoundingBox);
         this.setBlockState(world, Blocks.log.getDefaultState(), 0, 4, 3, structureBoundingBox);
         this.setBlockState(world, Blocks.log.getDefaultState(), 3, 4, 1, structureBoundingBox);
         this.setBlockState(world, Blocks.log.getDefaultState(), 3, 4, 2, structureBoundingBox);
         this.setBlockState(world, Blocks.log.getDefaultState(), 3, 4, 3, structureBoundingBox);
         this.fillWithBlocks(world, structureBoundingBox, 0, 1, 0, 0, 3, 0, Blocks.log.getDefaultState(), Blocks.log.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 3, 1, 0, 3, 3, 0, Blocks.log.getDefaultState(), Blocks.log.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 0, 1, 4, 0, 3, 4, Blocks.log.getDefaultState(), Blocks.log.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 3, 1, 4, 3, 3, 4, Blocks.log.getDefaultState(), Blocks.log.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 0, 1, 1, 0, 3, 3, Blocks.planks.getDefaultState(), Blocks.planks.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 3, 1, 1, 3, 3, 3, Blocks.planks.getDefaultState(), Blocks.planks.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 1, 1, 0, 2, 3, 0, Blocks.planks.getDefaultState(), Blocks.planks.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 1, 1, 4, 2, 3, 4, Blocks.planks.getDefaultState(), Blocks.planks.getDefaultState(), false);
         this.setBlockState(world, Blocks.glass_pane.getDefaultState(), 0, 2, 2, structureBoundingBox);
         this.setBlockState(world, Blocks.glass_pane.getDefaultState(), 3, 2, 2, structureBoundingBox);
         if (this.tablePosition > 0) {
            this.setBlockState(world, Blocks.oak_fence.getDefaultState(), this.tablePosition, 1, 3, structureBoundingBox);
            this.setBlockState(world, Blocks.wooden_pressure_plate.getDefaultState(), this.tablePosition, 2, 3, structureBoundingBox);
         }

         this.setBlockState(world, Blocks.air.getDefaultState(), 1, 1, 0, structureBoundingBox);
         this.setBlockState(world, Blocks.air.getDefaultState(), 1, 2, 0, structureBoundingBox);
         this.placeDoorCurrentPosition(world, structureBoundingBox, random, 1, 1, 0, EnumFacing.getHorizontal(this.getMetadataWithOffset(Blocks.oak_door, 1)));
         if (this.getBlockStateFromPos(world, 1, 0, -1, structureBoundingBox).getBlock().getMaterial() == Material.air
            && this.getBlockStateFromPos(world, 1, -1, -1, structureBoundingBox).getBlock().getMaterial() != Material.air) {
            this.setBlockState(world, Blocks.stone_stairs.getStateFromMeta(this.getMetadataWithOffset(Blocks.stone_stairs, 3)), 1, 0, -1, structureBoundingBox);
         }

         for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 4; j++) {
               this.clearCurrentPositionBlocksUpwards(world, j, 6, i, structureBoundingBox);
               this.replaceAirAndLiquidDownwards(world, Blocks.cobblestone.getDefaultState(), j, -1, i, structureBoundingBox);
            }
         }

         this.spawnVillagers(world, structureBoundingBox, 1, 1, 2, 1);
         return true;
      }
   }
}
