package net.minecraft.world.gen.structure;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.minecraft.block.BlockEndPortalFrame;
import net.minecraft.block.BlockStoneSlab;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityMobSpawner;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.world.World;

public class StructureStrongholdPieces {
   private static final StructureStrongholdPieces.PieceWeight[] pieceWeightArray = new StructureStrongholdPieces.PieceWeight[]{
      new StructureStrongholdPieces.PieceWeight(StructureStrongholdPieces.Straight.class, 40, 0),
      new StructureStrongholdPieces.PieceWeight(StructureStrongholdPiecesPrison.class, 5, 5),
      new StructureStrongholdPieces.PieceWeight(StructureStrongholdPieces.LeftTurn.class, 20, 0),
      new StructureStrongholdPieces.PieceWeight(StructureStrongholdPieces.RightTurn.class, 20, 0),
      new StructureStrongholdPieces.PieceWeight(StructureStrongholdPieces.RoomCrossing.class, 10, 6),
      new StructureStrongholdPieces.PieceWeight(StructureStrongholdPiecesStairsStraight.class, 5, 5),
      new StructureStrongholdPieces.PieceWeight(StructureStrongholdPieces.Stairs.class, 5, 5),
      new StructureStrongholdPieces.PieceWeight(StructureStrongholdPieces.Crossing.class, 5, 4),
      new StructureStrongholdPieces.PieceWeight(StructureStrongholdPieces.ChestCorridor.class, 5, 4),
      new StructureStrongholdPieces.PieceWeight(StructureStrongholdPieces.Library.class, 10, 2) {
         @Override
         public boolean canSpawnMoreStructuresOfType(int n) {
            return super.canSpawnMoreStructuresOfType(n) && n > 4;
         }
      },
      new StructureStrongholdPieces.PieceWeight(StructureStrongholdPieces.PortalRoom.class, 20, 1) {
         @Override
         public boolean canSpawnMoreStructuresOfType(int n2) {
            return super.canSpawnMoreStructuresOfType(n2) && n2 > 5;
         }
      }
   };
   private static final StructureStrongholdPiecesStones strongholdStones = new StructureStrongholdPiecesStones();
   private static List<StructureStrongholdPieces.PieceWeight> structurePieceList;
   public static int totalWeight;
   private static Class<? extends StructureStrongholdPieces.Stronghold> strongComponentType;

   public static StructureStrongholdPiecesStones getStrongholdStones() {
      return strongholdStones;
   }

   public static StructureComponent createStructureComponent(
      StructureStrongholdPieces.Stairs2 stairs2, List list, Random random, int n, int n2, int n3, EnumFacing enumFacing, int n4
   ) {
      return generateAndAddPiece(stairs2, list, random, n, n2, n3, enumFacing, n4);
   }

   private static StructureComponent generateAndAddPiece(
      StructureStrongholdPieces.Stairs2 stairs2, List<StructureComponent> list, Random random, int n, int n2, int n3, EnumFacing enumFacing, int n4
   ) {
      if (n4 > 50) {
         return null;
      } else if (Math.abs(n - stairs2.getBoundingBox().minX) <= 112 && Math.abs(n3 - stairs2.getBoundingBox().minZ) <= 112) {
         StructureStrongholdPieces.Stronghold stronghold = generatePiece(stairs2, list, random, n, n2, n3, enumFacing, n4 + 1);
         if (stronghold != null) {
            list.add(stronghold);
            stairs2.pendingChildren.add(stronghold);
         }

         return stronghold;
      } else {
         return null;
      }
   }

   private static StructureStrongholdPieces.Stronghold createStrongholdPiece(
      Class<? extends StructureStrongholdPieces.Stronghold> clazz,
      List<StructureComponent> list,
      Random random,
      int n,
      int n2,
      int n3,
      EnumFacing enumFacing,
      int n4
   ) {
      Object object = null;
      if (clazz == StructureStrongholdPieces.Straight.class) {
         object = StructureStrongholdPieces.Straight.createPiece(list, random, n, n2, n3, enumFacing, n4);
      } else if (clazz == StructureStrongholdPiecesPrison.class) {
         object = StructureStrongholdPiecesPrison.createPiece(list, random, n, n2, n3, enumFacing, n4);
      } else if (clazz == StructureStrongholdPieces.LeftTurn.class) {
         object = StructureStrongholdPieces.LeftTurn.createPiece(list, random, n, n2, n3, enumFacing, n4);
      } else if (clazz == StructureStrongholdPieces.RightTurn.class) {
         object = StructureStrongholdPieces.LeftTurn.createPiece(list, random, n, n2, n3, enumFacing, n4);
      } else if (clazz == StructureStrongholdPieces.RoomCrossing.class) {
         object = StructureStrongholdPieces.RoomCrossing.createPiece(list, random, n, n2, n3, enumFacing, n4);
      } else if (clazz == StructureStrongholdPiecesStairsStraight.class) {
         object = StructureStrongholdPiecesStairsStraight.createPiece(list, random, n, n2, n3, enumFacing, n4);
      } else if (clazz == StructureStrongholdPieces.Stairs.class) {
         object = StructureStrongholdPieces.Stairs.createPiece(list, random, n, n2, n3, enumFacing, n4);
      } else if (clazz == StructureStrongholdPieces.Crossing.class) {
         object = StructureStrongholdPieces.Crossing.createPiece(list, random, n, n2, n3, enumFacing, n4);
      } else if (clazz == StructureStrongholdPieces.ChestCorridor.class) {
         object = StructureStrongholdPieces.ChestCorridor.createPiece(list, random, n, n2, n3, enumFacing, n4);
      } else if (clazz == StructureStrongholdPieces.Library.class) {
         object = StructureStrongholdPieces.Library.createPiece(list, random, n, n2, n3, enumFacing, n4);
      } else if (clazz == StructureStrongholdPieces.PortalRoom.class) {
         object = StructureStrongholdPieces.PortalRoom.createPiece(list, random, n, n2, n3, enumFacing, n4);
      }

      return (StructureStrongholdPieces.Stronghold)object;
   }

   private static StructureStrongholdPieces.Stronghold generatePiece(
      StructureStrongholdPieces.Stairs2 stairs2, List<StructureComponent> list, Random random, int n, int n2, int n3, EnumFacing enumFacing, int n4
   ) {
      if (!canAddStructurePieces()) {
         return null;
      } else {
         if (strongComponentType != null) {
            StructureStrongholdPieces.Stronghold stronghold = createStrongholdPiece(strongComponentType, list, random, n, n2, n3, enumFacing, n4);
            strongComponentType = null;
            if (stronghold != null) {
               return stronghold;
            }
         }

         int n5 = 0;

         while (n5 < 5) {
            n5++;
            int n6 = random.nextInt(totalWeight);

            for (StructureStrongholdPieces.PieceWeight pieceWeight : structurePieceList) {
               n6 -= pieceWeight.pieceWeight;
               if (n6 < 0) {
                  if (!pieceWeight.canSpawnMoreStructuresOfType(n4) || pieceWeight == stairs2.strongholdPieceWeight) {
                     break;
                  }

                  StructureStrongholdPieces.Stronghold stronghold2 = createStrongholdPiece(pieceWeight.pieceClass, list, random, n, n2, n3, enumFacing, n4);
                  if (stronghold2 != null) {
                     pieceWeight.instancesSpawned++;
                     stairs2.strongholdPieceWeight = pieceWeight;
                     if (!pieceWeight.canSpawnMoreStructures()) {
                        structurePieceList.remove(pieceWeight);
                     }

                     return stronghold2;
                  }
               }
            }
         }

         StructureBoundingBox structureBoundingBox = StructureStrongholdPieces.Corridor.findCorridorBoundingBox(list, random, n, n2, n3, enumFacing);
         return structureBoundingBox != null && structureBoundingBox.minY > 1 ? new StructureStrongholdPieces.Corridor(n4, random, structureBoundingBox, enumFacing) : null;
      }
   }

   private static boolean canAddStructurePieces() {
      boolean flag = false;
      totalWeight = 0;

      for (StructureStrongholdPieces.PieceWeight pieceWeight : structurePieceList) {
         if (pieceWeight.instancesLimit > 0 && pieceWeight.instancesSpawned < pieceWeight.instancesLimit) {
            flag = true;
         }

         totalWeight = totalWeight + pieceWeight.pieceWeight;
      }

      return flag;
   }

   public static void prepareStructurePieces() {
      structurePieceList = Lists.<StructureStrongholdPieces.PieceWeight>newArrayList();

      for (StructureStrongholdPieces.PieceWeight pieceWeight : pieceWeightArray) {
         pieceWeight.instancesSpawned = 0;
         structurePieceList.add(pieceWeight);
      }

      strongComponentType = null;
   }

   public static Class createClass(Class clazz) {
      strongComponentType = clazz;
      return clazz;
   }

   public static class ChestCorridor extends StructureStrongholdPieces.Stronghold {
      private static final List<WeightedRandomChestContent> strongholdChestContents = Lists.<WeightedRandomChestContent>newArrayList(
         new WeightedRandomChestContent(Items.ender_pearl, 0, 1, 1, 10),
         new WeightedRandomChestContent(Items.diamond, 0, 1, 3, 3),
         new WeightedRandomChestContent(Items.iron_ingot, 0, 1, 5, 10),
         new WeightedRandomChestContent(Items.gold_ingot, 0, 1, 3, 5),
         new WeightedRandomChestContent(Items.redstone, 0, 4, 9, 5),
         new WeightedRandomChestContent(Items.bread, 0, 1, 3, 15),
         new WeightedRandomChestContent(Items.apple, 0, 1, 3, 15),
         new WeightedRandomChestContent(Items.iron_pickaxe, 0, 1, 1, 5),
         new WeightedRandomChestContent(Items.iron_sword, 0, 1, 1, 5),
         new WeightedRandomChestContent(Items.iron_chestplate, 0, 1, 1, 5),
         new WeightedRandomChestContent(Items.iron_helmet, 0, 1, 1, 5),
         new WeightedRandomChestContent(Items.iron_leggings, 0, 1, 1, 5),
         new WeightedRandomChestContent(Items.iron_boots, 0, 1, 1, 5),
         new WeightedRandomChestContent(Items.golden_apple, 0, 1, 1, 1),
         new WeightedRandomChestContent(Items.saddle, 0, 1, 1, 1),
         new WeightedRandomChestContent(Items.iron_horse_armor, 0, 1, 1, 1),
         new WeightedRandomChestContent(Items.golden_horse_armor, 0, 1, 1, 1),
         new WeightedRandomChestContent(Items.diamond_horse_armor, 0, 1, 1, 1)
      );
      private boolean hasMadeChest;

      @Override
      public void buildComponent(StructureComponent structureComponent, List<StructureComponent> list, Random random) {
         this.getNextComponentNormal((StructureStrongholdPieces.Stairs2)structureComponent, list, random, 1, 1);
      }

      public ChestCorridor() {
      }

      public ChestCorridor(int componentType, Random random, StructureBoundingBox boundingBox, EnumFacing coordBaseMode) {
         super(componentType);
         this.coordBaseMode = coordBaseMode;
         this.entryDoor = this.getRandomDoor(random);
         this.boundingBox = boundingBox;
      }

      @Override
      public boolean addComponentParts(World world, Random random, StructureBoundingBox structureBoundingBox) {
         if (this.isLiquidInStructureBoundingBox(world, structureBoundingBox)) {
            return false;
         } else {
            this.fillWithRandomizedBlocks(world, structureBoundingBox, 0, 0, 0, 4, 4, 6, true, random, StructureStrongholdPieces.getStrongholdStones());
            this.placeDoor(world, random, structureBoundingBox, this.entryDoor, 1, 1, 0);
            this.placeDoor(world, random, structureBoundingBox, StructureStrongholdPieces.Stronghold.Door.OPENING, 1, 1, 6);
            this.fillWithBlocks(world, structureBoundingBox, 3, 1, 2, 3, 1, 4, Blocks.stonebrick.getDefaultState(), Blocks.stonebrick.getDefaultState(), false);
            this.setBlockState(world, Blocks.stone_slab.getStateFromMeta(BlockStoneSlab.EnumType.SMOOTHBRICK.getMetadata()), 3, 1, 1, structureBoundingBox);
            this.setBlockState(world, Blocks.stone_slab.getStateFromMeta(BlockStoneSlab.EnumType.SMOOTHBRICK.getMetadata()), 3, 1, 5, structureBoundingBox);
            this.setBlockState(world, Blocks.stone_slab.getStateFromMeta(BlockStoneSlab.EnumType.SMOOTHBRICK.getMetadata()), 3, 2, 2, structureBoundingBox);
            this.setBlockState(world, Blocks.stone_slab.getStateFromMeta(BlockStoneSlab.EnumType.SMOOTHBRICK.getMetadata()), 3, 2, 4, structureBoundingBox);

            for (int i = 2; i <= 4; i++) {
               this.setBlockState(world, Blocks.stone_slab.getStateFromMeta(BlockStoneSlab.EnumType.SMOOTHBRICK.getMetadata()), 2, 1, i, structureBoundingBox);
            }

            if (!this.hasMadeChest && structureBoundingBox.isVecInside(new BlockPos(this.getXWithOffset(3, 3), this.getYWithOffset(2), this.getZWithOffset(3, 3)))) {
               this.hasMadeChest = true;
               this.generateChestContents(
                  world,
                  structureBoundingBox,
                  random,
                  3,
                  2,
                  3,
                  WeightedRandomChestContent.copyWithAddition(strongholdChestContents, Items.enchanted_book.getRandom(random)),
                  2 + random.nextInt(2)
               );
            }

            return true;
         }
      }

      @Override
      public void readStructureFromNBT(NBTTagCompound nbtTagCompound) {
         super.readStructureFromNBT(nbtTagCompound);
         this.hasMadeChest = nbtTagCompound.getBoolean("Chest");
      }

      public static StructureStrongholdPieces.ChestCorridor createPiece(
         List<StructureComponent> list, Random random, int n, int n2, int n3, EnumFacing enumFacing, int n4
      ) {
         StructureBoundingBox structureBoundingBox = StructureBoundingBox.getComponentToAddBoundingBox(n, n2, n3, -1, -1, 0, 5, 5, 7, enumFacing);
         return StructureStrongholdPieces.Stronghold.canStrongholdGoDeeper(structureBoundingBox) && StructureComponent.findIntersecting(list, structureBoundingBox) == null
            ? new StructureStrongholdPieces.ChestCorridor(n4, random, structureBoundingBox, enumFacing)
            : null;
      }

      @Override
      public void writeStructureToNBT(NBTTagCompound nbtTagCompound) {
         super.writeStructureToNBT(nbtTagCompound);
         nbtTagCompound.setBoolean("Chest", this.hasMadeChest);
      }
   }

   public static class Corridor extends StructureStrongholdPieces.Stronghold {
      private int corridorLength;

      @Override
      public void writeStructureToNBT(NBTTagCompound nbtTagCompound) {
         super.writeStructureToNBT(nbtTagCompound);
         nbtTagCompound.setInteger("Steps", this.corridorLength);
      }

      @Override
      public boolean addComponentParts(World world, Random random, StructureBoundingBox structureBoundingBox) {
         if (this.isLiquidInStructureBoundingBox(world, structureBoundingBox)) {
            return false;
         } else {
            for (int i = 0; i < this.corridorLength; i++) {
               this.setBlockState(world, Blocks.stonebrick.getDefaultState(), 0, 0, i, structureBoundingBox);
               this.setBlockState(world, Blocks.stonebrick.getDefaultState(), 1, 0, i, structureBoundingBox);
               this.setBlockState(world, Blocks.stonebrick.getDefaultState(), 2, 0, i, structureBoundingBox);
               this.setBlockState(world, Blocks.stonebrick.getDefaultState(), 3, 0, i, structureBoundingBox);
               this.setBlockState(world, Blocks.stonebrick.getDefaultState(), 4, 0, i, structureBoundingBox);

               for (int j = 1; j <= 3; j++) {
                  this.setBlockState(world, Blocks.stonebrick.getDefaultState(), 0, j, i, structureBoundingBox);
                  this.setBlockState(world, Blocks.air.getDefaultState(), 1, j, i, structureBoundingBox);
                  this.setBlockState(world, Blocks.air.getDefaultState(), 2, j, i, structureBoundingBox);
                  this.setBlockState(world, Blocks.air.getDefaultState(), 3, j, i, structureBoundingBox);
                  this.setBlockState(world, Blocks.stonebrick.getDefaultState(), 4, j, i, structureBoundingBox);
               }

               this.setBlockState(world, Blocks.stonebrick.getDefaultState(), 0, 4, i, structureBoundingBox);
               this.setBlockState(world, Blocks.stonebrick.getDefaultState(), 1, 4, i, structureBoundingBox);
               this.setBlockState(world, Blocks.stonebrick.getDefaultState(), 2, 4, i, structureBoundingBox);
               this.setBlockState(world, Blocks.stonebrick.getDefaultState(), 3, 4, i, structureBoundingBox);
               this.setBlockState(world, Blocks.stonebrick.getDefaultState(), 4, 4, i, structureBoundingBox);
            }

            return true;
         }
      }

      public static StructureBoundingBox findCorridorBoundingBox(List<StructureComponent> list, Random random, int n, int n2, int n3, EnumFacing enumFacing) {
         StructureBoundingBox structureBoundingBox = StructureBoundingBox.getComponentToAddBoundingBox(n, n2, n3, -1, -1, 0, 5, 5, 4, enumFacing);
         StructureComponent structureComponent = StructureComponent.findIntersecting(list, structureBoundingBox);
         if (structureComponent != null && structureComponent.getBoundingBox().minY == structureBoundingBox.minY) {
            for (int i = 3; i >= 1; i--) {
               structureBoundingBox = StructureBoundingBox.getComponentToAddBoundingBox(n, n2, n3, -1, -1, 0, 5, 5, i - 1, enumFacing);
               if (!structureComponent.getBoundingBox().intersectsWith(structureBoundingBox)) {
                  return StructureBoundingBox.getComponentToAddBoundingBox(n, n2, n3, -1, -1, 0, 5, 5, i, enumFacing);
               }
            }
         }

         return null;
      }

      public Corridor(int componentType, Random random, StructureBoundingBox structureBoundingBox, EnumFacing enumFacing) {
         super(componentType);
         this.coordBaseMode = enumFacing;
         this.boundingBox = structureBoundingBox;
         this.corridorLength = enumFacing != EnumFacing.NORTH && enumFacing != EnumFacing.SOUTH ? structureBoundingBox.getXSize() : structureBoundingBox.getZSize();
      }

      public Corridor() {
      }

      @Override
      public void readStructureFromNBT(NBTTagCompound nbtTagCompound) {
         super.readStructureFromNBT(nbtTagCompound);
         this.corridorLength = nbtTagCompound.getInteger("Steps");
      }
   }

   public static class Crossing extends StructureStrongholdPieces.Stronghold {
      private boolean leftHigh;
      private boolean leftLow;
      private boolean rightLow;
      private boolean rightHigh;

      @Override
      public void readStructureFromNBT(NBTTagCompound nbtTagCompound) {
         super.readStructureFromNBT(nbtTagCompound);
         this.leftLow = nbtTagCompound.getBoolean("leftLow");
         this.leftHigh = nbtTagCompound.getBoolean("leftHigh");
         this.rightLow = nbtTagCompound.getBoolean("rightLow");
         this.rightHigh = nbtTagCompound.getBoolean("rightHigh");
      }

      @Override
      public boolean addComponentParts(World world, Random random, StructureBoundingBox structureBoundingBox) {
         if (this.isLiquidInStructureBoundingBox(world, structureBoundingBox)) {
            return false;
         } else {
            this.fillWithRandomizedBlocks(world, structureBoundingBox, 0, 0, 0, 9, 8, 10, true, random, StructureStrongholdPieces.getStrongholdStones());
            this.placeDoor(world, random, structureBoundingBox, this.entryDoor, 4, 3, 0);
            if (this.leftLow) {
               this.fillWithBlocks(world, structureBoundingBox, 0, 3, 1, 0, 5, 3, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
            }

            if (this.rightLow) {
               this.fillWithBlocks(world, structureBoundingBox, 9, 3, 1, 9, 5, 3, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
            }

            if (this.leftHigh) {
               this.fillWithBlocks(world, structureBoundingBox, 0, 5, 7, 0, 7, 9, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
            }

            if (this.rightHigh) {
               this.fillWithBlocks(world, structureBoundingBox, 9, 5, 7, 9, 7, 9, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
            }

            this.fillWithBlocks(world, structureBoundingBox, 5, 1, 10, 7, 3, 10, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
            this.fillWithRandomizedBlocks(world, structureBoundingBox, 1, 2, 1, 8, 2, 6, false, random, StructureStrongholdPieces.getStrongholdStones());
            this.fillWithRandomizedBlocks(world, structureBoundingBox, 4, 1, 5, 4, 4, 9, false, random, StructureStrongholdPieces.getStrongholdStones());
            this.fillWithRandomizedBlocks(world, structureBoundingBox, 8, 1, 5, 8, 4, 9, false, random, StructureStrongholdPieces.getStrongholdStones());
            this.fillWithRandomizedBlocks(world, structureBoundingBox, 1, 4, 7, 3, 4, 9, false, random, StructureStrongholdPieces.getStrongholdStones());
            this.fillWithRandomizedBlocks(world, structureBoundingBox, 1, 3, 5, 3, 3, 6, false, random, StructureStrongholdPieces.getStrongholdStones());
            this.fillWithBlocks(world, structureBoundingBox, 1, 3, 4, 3, 3, 4, Blocks.stone_slab.getDefaultState(), Blocks.stone_slab.getDefaultState(), false);
            this.fillWithBlocks(world, structureBoundingBox, 1, 4, 6, 3, 4, 6, Blocks.stone_slab.getDefaultState(), Blocks.stone_slab.getDefaultState(), false);
            this.fillWithRandomizedBlocks(world, structureBoundingBox, 5, 1, 7, 7, 1, 8, false, random, StructureStrongholdPieces.getStrongholdStones());
            this.fillWithBlocks(world, structureBoundingBox, 5, 1, 9, 7, 1, 9, Blocks.stone_slab.getDefaultState(), Blocks.stone_slab.getDefaultState(), false);
            this.fillWithBlocks(world, structureBoundingBox, 5, 2, 7, 7, 2, 7, Blocks.stone_slab.getDefaultState(), Blocks.stone_slab.getDefaultState(), false);
            this.fillWithBlocks(world, structureBoundingBox, 4, 5, 7, 4, 5, 9, Blocks.stone_slab.getDefaultState(), Blocks.stone_slab.getDefaultState(), false);
            this.fillWithBlocks(world, structureBoundingBox, 8, 5, 7, 8, 5, 9, Blocks.stone_slab.getDefaultState(), Blocks.stone_slab.getDefaultState(), false);
            this.fillWithBlocks(world, structureBoundingBox, 5, 5, 7, 7, 5, 9, Blocks.double_stone_slab.getDefaultState(), Blocks.double_stone_slab.getDefaultState(), false);
            this.setBlockState(world, Blocks.torch.getDefaultState(), 6, 5, 6, structureBoundingBox);
            return true;
         }
      }

      public static StructureStrongholdPieces.Crossing createPiece(
         List<StructureComponent> list, Random random, int n, int n2, int n3, EnumFacing enumFacing, int n4
      ) {
         StructureBoundingBox structureBoundingBox = StructureBoundingBox.getComponentToAddBoundingBox(n, n2, n3, -4, -3, 0, 10, 9, 11, enumFacing);
         return StructureStrongholdPieces.Stronghold.canStrongholdGoDeeper(structureBoundingBox) && StructureComponent.findIntersecting(list, structureBoundingBox) == null
            ? new StructureStrongholdPieces.Crossing(n4, random, structureBoundingBox, enumFacing)
            : null;
      }

      public Crossing(int componentType, Random random, StructureBoundingBox boundingBox, EnumFacing coordBaseMode) {
         super(componentType);
         this.coordBaseMode = coordBaseMode;
         this.entryDoor = this.getRandomDoor(random);
         this.boundingBox = boundingBox;
         this.leftLow = random.nextBoolean();
         this.leftHigh = random.nextBoolean();
         this.rightLow = random.nextBoolean();
         this.rightHigh = random.nextInt(3) > 0;
      }

      public Crossing() {
      }

      @Override
      public void buildComponent(StructureComponent structureComponent, List<StructureComponent> list, Random random) {
         int n = 3;
         int n2 = 5;
         if (this.coordBaseMode == EnumFacing.WEST || this.coordBaseMode == EnumFacing.NORTH) {
            n = 8 - n;
            n2 = 8 - n2;
         }

         this.getNextComponentNormal((StructureStrongholdPieces.Stairs2)structureComponent, list, random, 5, 1);
         if (this.leftLow) {
            this.getNextComponentX((StructureStrongholdPieces.Stairs2)structureComponent, list, random, n, 1);
         }

         if (this.leftHigh) {
            this.getNextComponentX((StructureStrongholdPieces.Stairs2)structureComponent, list, random, n2, 7);
         }

         if (this.rightLow) {
            this.getNextComponentZ((StructureStrongholdPieces.Stairs2)structureComponent, list, random, n, 1);
         }

         if (this.rightHigh) {
            this.getNextComponentZ((StructureStrongholdPieces.Stairs2)structureComponent, list, random, n2, 7);
         }
      }

      @Override
      public void writeStructureToNBT(NBTTagCompound nbtTagCompound) {
         super.writeStructureToNBT(nbtTagCompound);
         nbtTagCompound.setBoolean("leftLow", this.leftLow);
         nbtTagCompound.setBoolean("leftHigh", this.leftHigh);
         nbtTagCompound.setBoolean("rightLow", this.rightLow);
         nbtTagCompound.setBoolean("rightHigh", this.rightHigh);
      }
   }

   public static class LeftTurn extends StructureStrongholdPieces.Stronghold {
      public static StructureStrongholdPieces.LeftTurn createPiece(
         List<StructureComponent> list, Random random, int n, int n2, int n3, EnumFacing enumFacing, int n4
      ) {
         StructureBoundingBox structureBoundingBox = StructureBoundingBox.getComponentToAddBoundingBox(n, n2, n3, -1, -1, 0, 5, 5, 5, enumFacing);
         return StructureStrongholdPieces.Stronghold.canStrongholdGoDeeper(structureBoundingBox) && StructureComponent.findIntersecting(list, structureBoundingBox) == null
            ? new StructureStrongholdPieces.LeftTurn(n4, random, structureBoundingBox, enumFacing)
            : null;
      }

      @Override
      public boolean addComponentParts(World world, Random random, StructureBoundingBox structureBoundingBox) {
         if (this.isLiquidInStructureBoundingBox(world, structureBoundingBox)) {
            return false;
         } else {
            this.fillWithRandomizedBlocks(world, structureBoundingBox, 0, 0, 0, 4, 4, 4, true, random, StructureStrongholdPieces.getStrongholdStones());
            this.placeDoor(world, random, structureBoundingBox, this.entryDoor, 1, 1, 0);
            if (this.coordBaseMode != EnumFacing.NORTH && this.coordBaseMode != EnumFacing.EAST) {
               this.fillWithBlocks(world, structureBoundingBox, 4, 1, 1, 4, 3, 3, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
            } else {
               this.fillWithBlocks(world, structureBoundingBox, 0, 1, 1, 0, 3, 3, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
            }

            return true;
         }
      }

      @Override
      public void buildComponent(StructureComponent structureComponent, List<StructureComponent> list, Random random) {
         if (this.coordBaseMode != EnumFacing.NORTH && this.coordBaseMode != EnumFacing.EAST) {
            this.getNextComponentZ((StructureStrongholdPieces.Stairs2)structureComponent, list, random, 1, 1);
         } else {
            this.getNextComponentX((StructureStrongholdPieces.Stairs2)structureComponent, list, random, 1, 1);
         }
      }

      public LeftTurn(int componentType, Random random, StructureBoundingBox boundingBox, EnumFacing coordBaseMode) {
         super(componentType);
         this.coordBaseMode = coordBaseMode;
         this.entryDoor = this.getRandomDoor(random);
         this.boundingBox = boundingBox;
      }

      public LeftTurn() {
      }
   }

   public static class Library extends StructureStrongholdPieces.Stronghold {
      private static final List<WeightedRandomChestContent> strongholdLibraryChestContents = Lists.<WeightedRandomChestContent>newArrayList(
         new WeightedRandomChestContent(Items.book, 0, 1, 3, 20),
         new WeightedRandomChestContent(Items.paper, 0, 2, 7, 20),
         new WeightedRandomChestContent(Items.map, 0, 1, 1, 1),
         new WeightedRandomChestContent(Items.compass, 0, 1, 1, 1)
      );
      private boolean isLargeRoom;

      @Override
      public boolean addComponentParts(World world, Random random, StructureBoundingBox structureBoundingBox) {
         if (this.isLiquidInStructureBoundingBox(world, structureBoundingBox)) {
            return false;
         } else {
            int n = 11;
            if (!this.isLargeRoom) {
               n = 6;
            }

            this.fillWithRandomizedBlocks(world, structureBoundingBox, 0, 0, 0, 13, n - 1, 14, true, random, StructureStrongholdPieces.getStrongholdStones());
            this.placeDoor(world, random, structureBoundingBox, this.entryDoor, 4, 1, 0);
            this.handleWorld(world, structureBoundingBox, random, 0.07F, 2, 1, 1, 11, 4, 13, Blocks.web.getDefaultState(), Blocks.web.getDefaultState());

            for (int i = 1; i <= 13; i++) {
               if ((i - 1) % 4 == 0) {
                  this.fillWithBlocks(world, structureBoundingBox, 1, 1, i, 1, 4, i, Blocks.planks.getDefaultState(), Blocks.planks.getDefaultState(), false);
                  this.fillWithBlocks(world, structureBoundingBox, 12, 1, i, 12, 4, i, Blocks.planks.getDefaultState(), Blocks.planks.getDefaultState(), false);
                  this.setBlockState(world, Blocks.torch.getDefaultState(), 2, 3, i, structureBoundingBox);
                  this.setBlockState(world, Blocks.torch.getDefaultState(), 11, 3, i, structureBoundingBox);
                  if (this.isLargeRoom) {
                     this.fillWithBlocks(world, structureBoundingBox, 1, 6, i, 1, 9, i, Blocks.planks.getDefaultState(), Blocks.planks.getDefaultState(), false);
                     this.fillWithBlocks(world, structureBoundingBox, 12, 6, i, 12, 9, i, Blocks.planks.getDefaultState(), Blocks.planks.getDefaultState(), false);
                  }
               } else {
                  this.fillWithBlocks(world, structureBoundingBox, 1, 1, i, 1, 4, i, Blocks.bookshelf.getDefaultState(), Blocks.bookshelf.getDefaultState(), false);
                  this.fillWithBlocks(world, structureBoundingBox, 12, 1, i, 12, 4, i, Blocks.bookshelf.getDefaultState(), Blocks.bookshelf.getDefaultState(), false);
                  if (this.isLargeRoom) {
                     this.fillWithBlocks(world, structureBoundingBox, 1, 6, i, 1, 9, i, Blocks.bookshelf.getDefaultState(), Blocks.bookshelf.getDefaultState(), false);
                     this.fillWithBlocks(world, structureBoundingBox, 12, 6, i, 12, 9, i, Blocks.bookshelf.getDefaultState(), Blocks.bookshelf.getDefaultState(), false);
                  }
               }
            }

            for (int j = 3; j < 12; j += 2) {
               this.fillWithBlocks(world, structureBoundingBox, 3, 1, j, 4, 3, j, Blocks.bookshelf.getDefaultState(), Blocks.bookshelf.getDefaultState(), false);
               this.fillWithBlocks(world, structureBoundingBox, 6, 1, j, 7, 3, j, Blocks.bookshelf.getDefaultState(), Blocks.bookshelf.getDefaultState(), false);
               this.fillWithBlocks(world, structureBoundingBox, 9, 1, j, 10, 3, j, Blocks.bookshelf.getDefaultState(), Blocks.bookshelf.getDefaultState(), false);
            }

            if (this.isLargeRoom) {
               this.fillWithBlocks(world, structureBoundingBox, 1, 5, 1, 3, 5, 13, Blocks.planks.getDefaultState(), Blocks.planks.getDefaultState(), false);
               this.fillWithBlocks(world, structureBoundingBox, 10, 5, 1, 12, 5, 13, Blocks.planks.getDefaultState(), Blocks.planks.getDefaultState(), false);
               this.fillWithBlocks(world, structureBoundingBox, 4, 5, 1, 9, 5, 2, Blocks.planks.getDefaultState(), Blocks.planks.getDefaultState(), false);
               this.fillWithBlocks(world, structureBoundingBox, 4, 5, 12, 9, 5, 13, Blocks.planks.getDefaultState(), Blocks.planks.getDefaultState(), false);
               this.setBlockState(world, Blocks.planks.getDefaultState(), 9, 5, 11, structureBoundingBox);
               this.setBlockState(world, Blocks.planks.getDefaultState(), 8, 5, 11, structureBoundingBox);
               this.setBlockState(world, Blocks.planks.getDefaultState(), 9, 5, 10, structureBoundingBox);
               this.fillWithBlocks(world, structureBoundingBox, 3, 6, 2, 3, 6, 12, Blocks.oak_fence.getDefaultState(), Blocks.oak_fence.getDefaultState(), false);
               this.fillWithBlocks(world, structureBoundingBox, 10, 6, 2, 10, 6, 10, Blocks.oak_fence.getDefaultState(), Blocks.oak_fence.getDefaultState(), false);
               this.fillWithBlocks(world, structureBoundingBox, 4, 6, 2, 9, 6, 2, Blocks.oak_fence.getDefaultState(), Blocks.oak_fence.getDefaultState(), false);
               this.fillWithBlocks(world, structureBoundingBox, 4, 6, 12, 8, 6, 12, Blocks.oak_fence.getDefaultState(), Blocks.oak_fence.getDefaultState(), false);
               this.setBlockState(world, Blocks.oak_fence.getDefaultState(), 9, 6, 11, structureBoundingBox);
               this.setBlockState(world, Blocks.oak_fence.getDefaultState(), 8, 6, 11, structureBoundingBox);
               this.setBlockState(world, Blocks.oak_fence.getDefaultState(), 9, 6, 10, structureBoundingBox);
               int n2 = this.getMetadataWithOffset(Blocks.ladder, 3);
               this.setBlockState(world, Blocks.ladder.getStateFromMeta(n2), 10, 1, 13, structureBoundingBox);
               this.setBlockState(world, Blocks.ladder.getStateFromMeta(n2), 10, 2, 13, structureBoundingBox);
               this.setBlockState(world, Blocks.ladder.getStateFromMeta(n2), 10, 3, 13, structureBoundingBox);
               this.setBlockState(world, Blocks.ladder.getStateFromMeta(n2), 10, 4, 13, structureBoundingBox);
               this.setBlockState(world, Blocks.ladder.getStateFromMeta(n2), 10, 5, 13, structureBoundingBox);
               this.setBlockState(world, Blocks.ladder.getStateFromMeta(n2), 10, 6, 13, structureBoundingBox);
               this.setBlockState(world, Blocks.ladder.getStateFromMeta(n2), 10, 7, 13, structureBoundingBox);
               int n3 = 7;
               int n4 = 7;
               this.setBlockState(world, Blocks.oak_fence.getDefaultState(), n3 - 1, 9, n4, structureBoundingBox);
               this.setBlockState(world, Blocks.oak_fence.getDefaultState(), n3, 9, n4, structureBoundingBox);
               this.setBlockState(world, Blocks.oak_fence.getDefaultState(), n3 - 1, 8, n4, structureBoundingBox);
               this.setBlockState(world, Blocks.oak_fence.getDefaultState(), n3, 8, n4, structureBoundingBox);
               this.setBlockState(world, Blocks.oak_fence.getDefaultState(), n3 - 1, 7, n4, structureBoundingBox);
               this.setBlockState(world, Blocks.oak_fence.getDefaultState(), n3, 7, n4, structureBoundingBox);
               this.setBlockState(world, Blocks.oak_fence.getDefaultState(), n3 - 2, 7, n4, structureBoundingBox);
               this.setBlockState(world, Blocks.oak_fence.getDefaultState(), n3 + 1, 7, n4, structureBoundingBox);
               this.setBlockState(world, Blocks.oak_fence.getDefaultState(), n3 - 1, 7, n4 - 1, structureBoundingBox);
               this.setBlockState(world, Blocks.oak_fence.getDefaultState(), n3 - 1, 7, n4 + 1, structureBoundingBox);
               this.setBlockState(world, Blocks.oak_fence.getDefaultState(), n3, 7, n4 - 1, structureBoundingBox);
               this.setBlockState(world, Blocks.oak_fence.getDefaultState(), n3, 7, n4 + 1, structureBoundingBox);
               this.setBlockState(world, Blocks.torch.getDefaultState(), n3 - 2, 8, n4, structureBoundingBox);
               this.setBlockState(world, Blocks.torch.getDefaultState(), n3 + 1, 8, n4, structureBoundingBox);
               this.setBlockState(world, Blocks.torch.getDefaultState(), n3 - 1, 8, n4 - 1, structureBoundingBox);
               this.setBlockState(world, Blocks.torch.getDefaultState(), n3 - 1, 8, n4 + 1, structureBoundingBox);
               this.setBlockState(world, Blocks.torch.getDefaultState(), n3, 8, n4 - 1, structureBoundingBox);
               this.setBlockState(world, Blocks.torch.getDefaultState(), n3, 8, n4 + 1, structureBoundingBox);
            }

            this.generateChestContents(
               world,
               structureBoundingBox,
               random,
               3,
               3,
               5,
               WeightedRandomChestContent.copyWithAddition(strongholdLibraryChestContents, Items.enchanted_book.getRandom(random, 1, 5, 2)),
               1 + random.nextInt(4)
            );
            if (this.isLargeRoom) {
               this.setBlockState(world, Blocks.air.getDefaultState(), 12, 9, 1, structureBoundingBox);
               this.generateChestContents(
                  world,
                  structureBoundingBox,
                  random,
                  12,
                  8,
                  1,
                  WeightedRandomChestContent.copyWithAddition(strongholdLibraryChestContents, Items.enchanted_book.getRandom(random, 1, 5, 2)),
                  1 + random.nextInt(4)
               );
            }

            return true;
         }
      }

      public Library(int componentType, Random random, StructureBoundingBox structureBoundingBox, EnumFacing coordBaseMode) {
         super(componentType);
         this.coordBaseMode = coordBaseMode;
         this.entryDoor = this.getRandomDoor(random);
         this.boundingBox = structureBoundingBox;
         this.isLargeRoom = structureBoundingBox.getYSize() > 6;
      }

      @Override
      public void writeStructureToNBT(NBTTagCompound nbtTagCompound) {
         super.writeStructureToNBT(nbtTagCompound);
         nbtTagCompound.setBoolean("Tall", this.isLargeRoom);
      }

      public Library() {
      }

      @Override
      public void readStructureFromNBT(NBTTagCompound nbtTagCompound) {
         super.readStructureFromNBT(nbtTagCompound);
         this.isLargeRoom = nbtTagCompound.getBoolean("Tall");
      }

      public static StructureStrongholdPieces.Library createPiece(
         List<StructureComponent> list, Random random, int n, int n2, int n3, EnumFacing enumFacing, int n4
      ) {
         StructureBoundingBox structureBoundingBox = StructureBoundingBox.getComponentToAddBoundingBox(n, n2, n3, -4, -1, 0, 14, 11, 15, enumFacing);
         if (!StructureStrongholdPieces.Stronghold.canStrongholdGoDeeper(structureBoundingBox) || StructureComponent.findIntersecting(list, structureBoundingBox) != null) {
            structureBoundingBox = StructureBoundingBox.getComponentToAddBoundingBox(n, n2, n3, -4, -1, 0, 14, 6, 15, enumFacing);
            if (!StructureStrongholdPieces.Stronghold.canStrongholdGoDeeper(structureBoundingBox) || StructureComponent.findIntersecting(list, structureBoundingBox) != null) {
               return null;
            }
         }

         return new StructureStrongholdPieces.Library(n4, random, structureBoundingBox, enumFacing);
      }
   }

   public static class PieceWeight {
      public final int pieceWeight;
      public Class<? extends StructureStrongholdPieces.Stronghold> pieceClass;
      public int instancesLimit;
      public int instancesSpawned;

      public PieceWeight(Class<? extends StructureStrongholdPieces.Stronghold> pieceClass, int pieceWeight, int instancesLimit) {
         this.pieceClass = pieceClass;
         this.pieceWeight = pieceWeight;
         this.instancesLimit = instancesLimit;
      }

      public boolean canSpawnMoreStructuresOfType(int n) {
         return this.instancesLimit == 0 || this.instancesSpawned < this.instancesLimit;
      }

      public boolean canSpawnMoreStructures() {
         return this.instancesLimit == 0 || this.instancesSpawned < this.instancesLimit;
      }
   }

   public static class PortalRoom extends StructureStrongholdPieces.Stronghold {
      private boolean hasSpawner;

      public static StructureStrongholdPieces.PortalRoom createPiece(
         List<StructureComponent> list, Random random, int n, int n2, int n3, EnumFacing enumFacing, int n4
      ) {
         StructureBoundingBox structureBoundingBox = StructureBoundingBox.getComponentToAddBoundingBox(n, n2, n3, -4, -1, 0, 11, 8, 16, enumFacing);
         return StructureStrongholdPieces.Stronghold.canStrongholdGoDeeper(structureBoundingBox) && StructureComponent.findIntersecting(list, structureBoundingBox) == null
            ? new StructureStrongholdPieces.PortalRoom(n4, random, structureBoundingBox, enumFacing)
            : null;
      }

      @Override
      public void writeStructureToNBT(NBTTagCompound nbtTagCompound) {
         super.writeStructureToNBT(nbtTagCompound);
         nbtTagCompound.setBoolean("Mob", this.hasSpawner);
      }

      @Override
      public boolean addComponentParts(World world, Random random, StructureBoundingBox structureBoundingBox) {
         this.fillWithRandomizedBlocks(world, structureBoundingBox, 0, 0, 0, 10, 7, 15, false, random, StructureStrongholdPieces.getStrongholdStones());
         this.placeDoor(world, random, structureBoundingBox, StructureStrongholdPieces.Stronghold.Door.GRATES, 4, 1, 0);
         int n = 6;
         this.fillWithRandomizedBlocks(world, structureBoundingBox, 1, n, 1, 1, n, 14, false, random, StructureStrongholdPieces.getStrongholdStones());
         this.fillWithRandomizedBlocks(world, structureBoundingBox, 9, n, 1, 9, n, 14, false, random, StructureStrongholdPieces.getStrongholdStones());
         this.fillWithRandomizedBlocks(world, structureBoundingBox, 2, n, 1, 8, n, 2, false, random, StructureStrongholdPieces.getStrongholdStones());
         this.fillWithRandomizedBlocks(world, structureBoundingBox, 2, n, 14, 8, n, 14, false, random, StructureStrongholdPieces.getStrongholdStones());
         this.fillWithRandomizedBlocks(world, structureBoundingBox, 1, 1, 1, 2, 1, 4, false, random, StructureStrongholdPieces.getStrongholdStones());
         this.fillWithRandomizedBlocks(world, structureBoundingBox, 8, 1, 1, 9, 1, 4, false, random, StructureStrongholdPieces.getStrongholdStones());
         this.fillWithBlocks(world, structureBoundingBox, 1, 1, 1, 1, 1, 3, Blocks.flowing_lava.getDefaultState(), Blocks.flowing_lava.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 9, 1, 1, 9, 1, 3, Blocks.flowing_lava.getDefaultState(), Blocks.flowing_lava.getDefaultState(), false);
         this.fillWithRandomizedBlocks(world, structureBoundingBox, 3, 1, 8, 7, 1, 12, false, random, StructureStrongholdPieces.getStrongholdStones());
         this.fillWithBlocks(world, structureBoundingBox, 4, 1, 9, 6, 1, 11, Blocks.flowing_lava.getDefaultState(), Blocks.flowing_lava.getDefaultState(), false);

         for (int i = 3; i < 14; i += 2) {
            this.fillWithBlocks(world, structureBoundingBox, 0, 3, i, 0, 4, i, Blocks.iron_bars.getDefaultState(), Blocks.iron_bars.getDefaultState(), false);
            this.fillWithBlocks(world, structureBoundingBox, 10, 3, i, 10, 4, i, Blocks.iron_bars.getDefaultState(), Blocks.iron_bars.getDefaultState(), false);
         }

         for (int j = 2; j < 9; j += 2) {
            this.fillWithBlocks(world, structureBoundingBox, j, 3, 15, j, 4, 15, Blocks.iron_bars.getDefaultState(), Blocks.iron_bars.getDefaultState(), false);
         }

         int n2 = this.getMetadataWithOffset(Blocks.stone_brick_stairs, 3);
         this.fillWithRandomizedBlocks(world, structureBoundingBox, 4, 1, 5, 6, 1, 7, false, random, StructureStrongholdPieces.getStrongholdStones());
         this.fillWithRandomizedBlocks(world, structureBoundingBox, 4, 2, 6, 6, 2, 7, false, random, StructureStrongholdPieces.getStrongholdStones());
         this.fillWithRandomizedBlocks(world, structureBoundingBox, 4, 3, 7, 6, 3, 7, false, random, StructureStrongholdPieces.getStrongholdStones());

         for (int k = 4; k <= 6; k++) {
            this.setBlockState(world, Blocks.stone_brick_stairs.getStateFromMeta(n2), k, 1, 4, structureBoundingBox);
            this.setBlockState(world, Blocks.stone_brick_stairs.getStateFromMeta(n2), k, 2, 5, structureBoundingBox);
            this.setBlockState(world, Blocks.stone_brick_stairs.getStateFromMeta(n2), k, 3, 6, structureBoundingBox);
         }

         int n3 = EnumFacing.NORTH.getHorizontalIndex();
         int horizontalIndex = EnumFacing.SOUTH.getHorizontalIndex();
         int n5 = EnumFacing.EAST.getHorizontalIndex();
         int n6 = EnumFacing.WEST.getHorizontalIndex();
         if (this.coordBaseMode != null) {
            switch (this.coordBaseMode) {
               case SOUTH:
                  n3 = EnumFacing.SOUTH.getHorizontalIndex();
                  horizontalIndex = EnumFacing.NORTH.getHorizontalIndex();
                  break;
               case WEST:
                  n3 = EnumFacing.WEST.getHorizontalIndex();
                  horizontalIndex = EnumFacing.EAST.getHorizontalIndex();
                  n5 = EnumFacing.SOUTH.getHorizontalIndex();
                  n6 = EnumFacing.NORTH.getHorizontalIndex();
                  break;
               case EAST:
                  n3 = EnumFacing.EAST.getHorizontalIndex();
                  horizontalIndex = EnumFacing.WEST.getHorizontalIndex();
                  n5 = EnumFacing.SOUTH.getHorizontalIndex();
                  n6 = EnumFacing.NORTH.getHorizontalIndex();
            }
         }

         this.setBlockState(world, Blocks.end_portal_frame.getStateFromMeta(n3).withProperty(BlockEndPortalFrame.EYE, random.nextFloat() > 0.9F), 4, 3, 8, structureBoundingBox);
         this.setBlockState(world, Blocks.end_portal_frame.getStateFromMeta(n3).withProperty(BlockEndPortalFrame.EYE, random.nextFloat() > 0.9F), 5, 3, 8, structureBoundingBox);
         this.setBlockState(world, Blocks.end_portal_frame.getStateFromMeta(n3).withProperty(BlockEndPortalFrame.EYE, random.nextFloat() > 0.9F), 6, 3, 8, structureBoundingBox);
         this.setBlockState(world, Blocks.end_portal_frame.getStateFromMeta(horizontalIndex).withProperty(BlockEndPortalFrame.EYE, random.nextFloat() > 0.9F), 4, 3, 12, structureBoundingBox);
         this.setBlockState(world, Blocks.end_portal_frame.getStateFromMeta(horizontalIndex).withProperty(BlockEndPortalFrame.EYE, random.nextFloat() > 0.9F), 5, 3, 12, structureBoundingBox);
         this.setBlockState(world, Blocks.end_portal_frame.getStateFromMeta(horizontalIndex).withProperty(BlockEndPortalFrame.EYE, random.nextFloat() > 0.9F), 6, 3, 12, structureBoundingBox);
         this.setBlockState(world, Blocks.end_portal_frame.getStateFromMeta(n5).withProperty(BlockEndPortalFrame.EYE, random.nextFloat() > 0.9F), 3, 3, 9, structureBoundingBox);
         this.setBlockState(world, Blocks.end_portal_frame.getStateFromMeta(n5).withProperty(BlockEndPortalFrame.EYE, random.nextFloat() > 0.9F), 3, 3, 10, structureBoundingBox);
         this.setBlockState(world, Blocks.end_portal_frame.getStateFromMeta(n5).withProperty(BlockEndPortalFrame.EYE, random.nextFloat() > 0.9F), 3, 3, 11, structureBoundingBox);
         this.setBlockState(world, Blocks.end_portal_frame.getStateFromMeta(n6).withProperty(BlockEndPortalFrame.EYE, random.nextFloat() > 0.9F), 7, 3, 9, structureBoundingBox);
         this.setBlockState(world, Blocks.end_portal_frame.getStateFromMeta(n6).withProperty(BlockEndPortalFrame.EYE, random.nextFloat() > 0.9F), 7, 3, 10, structureBoundingBox);
         this.setBlockState(world, Blocks.end_portal_frame.getStateFromMeta(n6).withProperty(BlockEndPortalFrame.EYE, random.nextFloat() > 0.9F), 7, 3, 11, structureBoundingBox);
         if (!this.hasSpawner) {
            n = this.getYWithOffset(3);
            BlockPos blockPos = new BlockPos(this.getXWithOffset(5, 6), n, this.getZWithOffset(5, 6));
            if (structureBoundingBox.isVecInside(blockPos)) {
               this.hasSpawner = true;
               world.setBlockState(blockPos, Blocks.mob_spawner.getDefaultState(), 2);
               TileEntity tileEntity = world.getTileEntity(blockPos);
               if (tileEntity instanceof TileEntityMobSpawner) {
                  ((TileEntityMobSpawner)tileEntity).getSpawnerBaseLogic().setEntityName("Silverfish");
               }
            }
         }

         return true;
      }

      @Override
      public void buildComponent(StructureComponent structureComponent, List<StructureComponent> list, Random random) {
         if (structureComponent != null) {
            ((StructureStrongholdPieces.Stairs2)structureComponent).strongholdPortalRoom = this;
         }
      }

      @Override
      public void readStructureFromNBT(NBTTagCompound nbtTagCompound) {
         super.readStructureFromNBT(nbtTagCompound);
         this.hasSpawner = nbtTagCompound.getBoolean("Mob");
      }

      public PortalRoom() {
      }

      public PortalRoom(int componentType, Random random, StructureBoundingBox boundingBox, EnumFacing coordBaseMode) {
         super(componentType);
         this.coordBaseMode = coordBaseMode;
         this.boundingBox = boundingBox;
      }
   }

   public static class RightTurn extends StructureStrongholdPieces.LeftTurn {
      @Override
      public boolean addComponentParts(World world, Random random, StructureBoundingBox structureBoundingBox) {
         if (this.isLiquidInStructureBoundingBox(world, structureBoundingBox)) {
            return false;
         } else {
            this.fillWithRandomizedBlocks(world, structureBoundingBox, 0, 0, 0, 4, 4, 4, true, random, StructureStrongholdPieces.getStrongholdStones());
            this.placeDoor(world, random, structureBoundingBox, this.entryDoor, 1, 1, 0);
            if (this.coordBaseMode != EnumFacing.NORTH && this.coordBaseMode != EnumFacing.EAST) {
               this.fillWithBlocks(world, structureBoundingBox, 0, 1, 1, 0, 3, 3, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
            } else {
               this.fillWithBlocks(world, structureBoundingBox, 4, 1, 1, 4, 3, 3, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
            }

            return true;
         }
      }

      @Override
      public void buildComponent(StructureComponent structureComponent, List<StructureComponent> list, Random random) {
         if (this.coordBaseMode != EnumFacing.NORTH && this.coordBaseMode != EnumFacing.EAST) {
            this.getNextComponentX((StructureStrongholdPieces.Stairs2)structureComponent, list, random, 1, 1);
         } else {
            this.getNextComponentZ((StructureStrongholdPieces.Stairs2)structureComponent, list, random, 1, 1);
         }
      }
   }

   public static class RoomCrossing extends StructureStrongholdPieces.Stronghold {
      private static final List<WeightedRandomChestContent> strongholdRoomCrossingChestContents = Lists.<WeightedRandomChestContent>newArrayList(
         new WeightedRandomChestContent(Items.iron_ingot, 0, 1, 5, 10),
         new WeightedRandomChestContent(Items.gold_ingot, 0, 1, 3, 5),
         new WeightedRandomChestContent(Items.redstone, 0, 4, 9, 5),
         new WeightedRandomChestContent(Items.coal, 0, 3, 8, 10),
         new WeightedRandomChestContent(Items.bread, 0, 1, 3, 15),
         new WeightedRandomChestContent(Items.apple, 0, 1, 3, 15),
         new WeightedRandomChestContent(Items.iron_pickaxe, 0, 1, 1, 1)
      );
      public int roomType;

      @Override
      public void readStructureFromNBT(NBTTagCompound nbtTagCompound) {
         super.readStructureFromNBT(nbtTagCompound);
         this.roomType = nbtTagCompound.getInteger("Type");
      }

      public RoomCrossing() {
      }

      @Override
      public void writeStructureToNBT(NBTTagCompound nbtTagCompound) {
         super.writeStructureToNBT(nbtTagCompound);
         nbtTagCompound.setInteger("Type", this.roomType);
      }

      @Override
      public void buildComponent(StructureComponent structureComponent, List<StructureComponent> list, Random random) {
         this.getNextComponentNormal((StructureStrongholdPieces.Stairs2)structureComponent, list, random, 4, 1);
         this.getNextComponentX((StructureStrongholdPieces.Stairs2)structureComponent, list, random, 1, 4);
         this.getNextComponentZ((StructureStrongholdPieces.Stairs2)structureComponent, list, random, 1, 4);
      }

      public RoomCrossing(int componentType, Random random, StructureBoundingBox boundingBox, EnumFacing coordBaseMode) {
         super(componentType);
         this.coordBaseMode = coordBaseMode;
         this.entryDoor = this.getRandomDoor(random);
         this.boundingBox = boundingBox;
         this.roomType = random.nextInt(5);
      }

      @Override
      public boolean addComponentParts(World world, Random random, StructureBoundingBox structureBoundingBox) {
         if (this.isLiquidInStructureBoundingBox(world, structureBoundingBox)) {
            return false;
         } else {
            this.fillWithRandomizedBlocks(world, structureBoundingBox, 0, 0, 0, 10, 6, 10, true, random, StructureStrongholdPieces.getStrongholdStones());
            this.placeDoor(world, random, structureBoundingBox, this.entryDoor, 4, 1, 0);
            this.fillWithBlocks(world, structureBoundingBox, 4, 1, 10, 6, 3, 10, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
            this.fillWithBlocks(world, structureBoundingBox, 0, 1, 4, 0, 3, 6, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
            this.fillWithBlocks(world, structureBoundingBox, 10, 1, 4, 10, 3, 6, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
            switch (this.roomType) {
               case 0:
                  this.setBlockState(world, Blocks.stonebrick.getDefaultState(), 5, 1, 5, structureBoundingBox);
                  this.setBlockState(world, Blocks.stonebrick.getDefaultState(), 5, 2, 5, structureBoundingBox);
                  this.setBlockState(world, Blocks.stonebrick.getDefaultState(), 5, 3, 5, structureBoundingBox);
                  this.setBlockState(world, Blocks.torch.getDefaultState(), 4, 3, 5, structureBoundingBox);
                  this.setBlockState(world, Blocks.torch.getDefaultState(), 6, 3, 5, structureBoundingBox);
                  this.setBlockState(world, Blocks.torch.getDefaultState(), 5, 3, 4, structureBoundingBox);
                  this.setBlockState(world, Blocks.torch.getDefaultState(), 5, 3, 6, structureBoundingBox);
                  this.setBlockState(world, Blocks.stone_slab.getDefaultState(), 4, 1, 4, structureBoundingBox);
                  this.setBlockState(world, Blocks.stone_slab.getDefaultState(), 4, 1, 5, structureBoundingBox);
                  this.setBlockState(world, Blocks.stone_slab.getDefaultState(), 4, 1, 6, structureBoundingBox);
                  this.setBlockState(world, Blocks.stone_slab.getDefaultState(), 6, 1, 4, structureBoundingBox);
                  this.setBlockState(world, Blocks.stone_slab.getDefaultState(), 6, 1, 5, structureBoundingBox);
                  this.setBlockState(world, Blocks.stone_slab.getDefaultState(), 6, 1, 6, structureBoundingBox);
                  this.setBlockState(world, Blocks.stone_slab.getDefaultState(), 5, 1, 4, structureBoundingBox);
                  this.setBlockState(world, Blocks.stone_slab.getDefaultState(), 5, 1, 6, structureBoundingBox);
                  break;
               case 1:
                  for (int i = 0; i < 5; i++) {
                     this.setBlockState(world, Blocks.stonebrick.getDefaultState(), 3, 1, 3 + i, structureBoundingBox);
                     this.setBlockState(world, Blocks.stonebrick.getDefaultState(), 7, 1, 3 + i, structureBoundingBox);
                     this.setBlockState(world, Blocks.stonebrick.getDefaultState(), 3 + i, 1, 3, structureBoundingBox);
                     this.setBlockState(world, Blocks.stonebrick.getDefaultState(), 3 + i, 1, 7, structureBoundingBox);
                  }

                  this.setBlockState(world, Blocks.stonebrick.getDefaultState(), 5, 1, 5, structureBoundingBox);
                  this.setBlockState(world, Blocks.stonebrick.getDefaultState(), 5, 2, 5, structureBoundingBox);
                  this.setBlockState(world, Blocks.stonebrick.getDefaultState(), 5, 3, 5, structureBoundingBox);
                  this.setBlockState(world, Blocks.flowing_water.getDefaultState(), 5, 4, 5, structureBoundingBox);
                  break;
               case 2:
                  for (int j = 1; j <= 9; j++) {
                     this.setBlockState(world, Blocks.cobblestone.getDefaultState(), 1, 3, j, structureBoundingBox);
                     this.setBlockState(world, Blocks.cobblestone.getDefaultState(), 9, 3, j, structureBoundingBox);
                  }

                  for (int k = 1; k <= 9; k++) {
                     this.setBlockState(world, Blocks.cobblestone.getDefaultState(), k, 3, 1, structureBoundingBox);
                     this.setBlockState(world, Blocks.cobblestone.getDefaultState(), k, 3, 9, structureBoundingBox);
                  }

                  this.setBlockState(world, Blocks.cobblestone.getDefaultState(), 5, 1, 4, structureBoundingBox);
                  this.setBlockState(world, Blocks.cobblestone.getDefaultState(), 5, 1, 6, structureBoundingBox);
                  this.setBlockState(world, Blocks.cobblestone.getDefaultState(), 5, 3, 4, structureBoundingBox);
                  this.setBlockState(world, Blocks.cobblestone.getDefaultState(), 5, 3, 6, structureBoundingBox);
                  this.setBlockState(world, Blocks.cobblestone.getDefaultState(), 4, 1, 5, structureBoundingBox);
                  this.setBlockState(world, Blocks.cobblestone.getDefaultState(), 6, 1, 5, structureBoundingBox);
                  this.setBlockState(world, Blocks.cobblestone.getDefaultState(), 4, 3, 5, structureBoundingBox);
                  this.setBlockState(world, Blocks.cobblestone.getDefaultState(), 6, 3, 5, structureBoundingBox);

                  for (int l = 1; l <= 3; l++) {
                     this.setBlockState(world, Blocks.cobblestone.getDefaultState(), 4, l, 4, structureBoundingBox);
                     this.setBlockState(world, Blocks.cobblestone.getDefaultState(), 6, l, 4, structureBoundingBox);
                     this.setBlockState(world, Blocks.cobblestone.getDefaultState(), 4, l, 6, structureBoundingBox);
                     this.setBlockState(world, Blocks.cobblestone.getDefaultState(), 6, l, 6, structureBoundingBox);
                  }

                  this.setBlockState(world, Blocks.torch.getDefaultState(), 5, 3, 5, structureBoundingBox);

                  for (int m = 2; m <= 8; m++) {
                     this.setBlockState(world, Blocks.planks.getDefaultState(), 2, 3, m, structureBoundingBox);
                     this.setBlockState(world, Blocks.planks.getDefaultState(), 3, 3, m, structureBoundingBox);
                     if (m <= 3 || m >= 7) {
                        this.setBlockState(world, Blocks.planks.getDefaultState(), 4, 3, m, structureBoundingBox);
                        this.setBlockState(world, Blocks.planks.getDefaultState(), 5, 3, m, structureBoundingBox);
                        this.setBlockState(world, Blocks.planks.getDefaultState(), 6, 3, m, structureBoundingBox);
                     }

                     this.setBlockState(world, Blocks.planks.getDefaultState(), 7, 3, m, structureBoundingBox);
                     this.setBlockState(world, Blocks.planks.getDefaultState(), 8, 3, m, structureBoundingBox);
                  }

                  this.setBlockState(world, Blocks.ladder.getStateFromMeta(this.getMetadataWithOffset(Blocks.ladder, EnumFacing.WEST.getIndex())), 9, 1, 3, structureBoundingBox);
                  this.setBlockState(world, Blocks.ladder.getStateFromMeta(this.getMetadataWithOffset(Blocks.ladder, EnumFacing.WEST.getIndex())), 9, 2, 3, structureBoundingBox);
                  this.setBlockState(world, Blocks.ladder.getStateFromMeta(this.getMetadataWithOffset(Blocks.ladder, EnumFacing.WEST.getIndex())), 9, 3, 3, structureBoundingBox);
                  this.generateChestContents(
                     world,
                     structureBoundingBox,
                     random,
                     3,
                     4,
                     8,
                     WeightedRandomChestContent.copyWithAddition(strongholdRoomCrossingChestContents, Items.enchanted_book.getRandom(random)),
                     1 + random.nextInt(4)
                  );
            }

            return true;
         }
      }

      public static StructureStrongholdPieces.RoomCrossing createPiece(
         List<StructureComponent> list, Random random, int n, int n2, int n3, EnumFacing enumFacing, int n4
      ) {
         StructureBoundingBox structureBoundingBox = StructureBoundingBox.getComponentToAddBoundingBox(n, n2, n3, -4, -1, 0, 11, 7, 11, enumFacing);
         return StructureStrongholdPieces.Stronghold.canStrongholdGoDeeper(structureBoundingBox) && StructureComponent.findIntersecting(list, structureBoundingBox) == null
            ? new StructureStrongholdPieces.RoomCrossing(n4, random, structureBoundingBox, enumFacing)
            : null;
      }
   }

   public static class Stairs extends StructureStrongholdPieces.Stronghold {
      private boolean source;

      public static StructureStrongholdPieces.Stairs createPiece(
         List<StructureComponent> list, Random random, int n, int n2, int n3, EnumFacing enumFacing, int n4
      ) {
         StructureBoundingBox structureBoundingBox = StructureBoundingBox.getComponentToAddBoundingBox(n, n2, n3, -1, -7, 0, 5, 11, 5, enumFacing);
         return StructureStrongholdPieces.Stronghold.canStrongholdGoDeeper(structureBoundingBox) && StructureComponent.findIntersecting(list, structureBoundingBox) == null
            ? new StructureStrongholdPieces.Stairs(n4, random, structureBoundingBox, enumFacing)
            : null;
      }

      @Override
      public boolean addComponentParts(World world, Random random, StructureBoundingBox structureBoundingBox) {
         if (this.isLiquidInStructureBoundingBox(world, structureBoundingBox)) {
            return false;
         } else {
            this.fillWithRandomizedBlocks(world, structureBoundingBox, 0, 0, 0, 4, 10, 4, true, random, StructureStrongholdPieces.getStrongholdStones());
            this.placeDoor(world, random, structureBoundingBox, this.entryDoor, 1, 7, 0);
            this.placeDoor(world, random, structureBoundingBox, StructureStrongholdPieces.Stronghold.Door.OPENING, 1, 1, 4);
            this.setBlockState(world, Blocks.stonebrick.getDefaultState(), 2, 6, 1, structureBoundingBox);
            this.setBlockState(world, Blocks.stonebrick.getDefaultState(), 1, 5, 1, structureBoundingBox);
            this.setBlockState(world, Blocks.stone_slab.getStateFromMeta(BlockStoneSlab.EnumType.STONE.getMetadata()), 1, 6, 1, structureBoundingBox);
            this.setBlockState(world, Blocks.stonebrick.getDefaultState(), 1, 5, 2, structureBoundingBox);
            this.setBlockState(world, Blocks.stonebrick.getDefaultState(), 1, 4, 3, structureBoundingBox);
            this.setBlockState(world, Blocks.stone_slab.getStateFromMeta(BlockStoneSlab.EnumType.STONE.getMetadata()), 1, 5, 3, structureBoundingBox);
            this.setBlockState(world, Blocks.stonebrick.getDefaultState(), 2, 4, 3, structureBoundingBox);
            this.setBlockState(world, Blocks.stonebrick.getDefaultState(), 3, 3, 3, structureBoundingBox);
            this.setBlockState(world, Blocks.stone_slab.getStateFromMeta(BlockStoneSlab.EnumType.STONE.getMetadata()), 3, 4, 3, structureBoundingBox);
            this.setBlockState(world, Blocks.stonebrick.getDefaultState(), 3, 3, 2, structureBoundingBox);
            this.setBlockState(world, Blocks.stonebrick.getDefaultState(), 3, 2, 1, structureBoundingBox);
            this.setBlockState(world, Blocks.stone_slab.getStateFromMeta(BlockStoneSlab.EnumType.STONE.getMetadata()), 3, 3, 1, structureBoundingBox);
            this.setBlockState(world, Blocks.stonebrick.getDefaultState(), 2, 2, 1, structureBoundingBox);
            this.setBlockState(world, Blocks.stonebrick.getDefaultState(), 1, 1, 1, structureBoundingBox);
            this.setBlockState(world, Blocks.stone_slab.getStateFromMeta(BlockStoneSlab.EnumType.STONE.getMetadata()), 1, 2, 1, structureBoundingBox);
            this.setBlockState(world, Blocks.stonebrick.getDefaultState(), 1, 1, 2, structureBoundingBox);
            this.setBlockState(world, Blocks.stone_slab.getStateFromMeta(BlockStoneSlab.EnumType.STONE.getMetadata()), 1, 1, 3, structureBoundingBox);
            return true;
         }
      }

      public Stairs(int componentType, Random random, StructureBoundingBox boundingBox, EnumFacing coordBaseMode) {
         super(componentType);
         this.source = false;
         this.coordBaseMode = coordBaseMode;
         this.entryDoor = this.getRandomDoor(random);
         this.boundingBox = boundingBox;
      }

      public Stairs(int componentType, Random random, int n, int n3) {
         super(componentType);
         this.source = true;
         this.coordBaseMode = EnumFacing.Plane.HORIZONTAL.random(random);
         this.entryDoor = StructureStrongholdPieces.Stronghold.Door.OPENING;
         switch (this.coordBaseMode) {
            case SOUTH:
            case NORTH:
               this.boundingBox = new StructureBoundingBox(n, 64, n3, n + 5 - 1, 74, n3 + 5 - 1);
               break;
            default:
               this.boundingBox = new StructureBoundingBox(n, 64, n3, n + 5 - 1, 74, n3 + 5 - 1);
         }
      }

      @Override
      public void writeStructureToNBT(NBTTagCompound nbtTagCompound) {
         super.writeStructureToNBT(nbtTagCompound);
         nbtTagCompound.setBoolean("Source", this.source);
      }

      public Stairs() {
      }

      @Override
      public void readStructureFromNBT(NBTTagCompound nbtTagCompound) {
         super.readStructureFromNBT(nbtTagCompound);
         this.source = nbtTagCompound.getBoolean("Source");
      }

      @Override
      public void buildComponent(StructureComponent structureComponent, List<StructureComponent> list, Random random) {
         if (this.source) {
            StructureStrongholdPieces.createClass(StructureStrongholdPieces.Crossing.class);
         }

         this.getNextComponentNormal((StructureStrongholdPieces.Stairs2)structureComponent, list, random, 1, 1);
      }
   }

   public static class Stairs2 extends StructureStrongholdPieces.Stairs {
      public StructureStrongholdPieces.PieceWeight strongholdPieceWeight;
      public List<StructureComponent> pendingChildren = Lists.<StructureComponent>newArrayList();
      public StructureStrongholdPieces.PortalRoom strongholdPortalRoom;

      public Stairs2(Random random, int n, int n2) {
         super(0, random, n, n2);
      }

      @Override
      public BlockPos getBoundingBoxCenter() {
         return this.strongholdPortalRoom != null ? this.strongholdPortalRoom.getBoundingBoxCenter() : super.getBoundingBoxCenter();
      }

      public Stairs2() {
      }
   }

   public static class Straight extends StructureStrongholdPieces.Stronghold {
      private boolean expandsX;
      private boolean expandsZ;

      @Override
      public boolean addComponentParts(World world, Random random, StructureBoundingBox structureBoundingBox) {
         if (this.isLiquidInStructureBoundingBox(world, structureBoundingBox)) {
            return false;
         } else {
            this.fillWithRandomizedBlocks(world, structureBoundingBox, 0, 0, 0, 4, 4, 6, true, random, StructureStrongholdPieces.getStrongholdStones());
            this.placeDoor(world, random, structureBoundingBox, this.entryDoor, 1, 1, 0);
            this.placeDoor(world, random, structureBoundingBox, StructureStrongholdPieces.Stronghold.Door.OPENING, 1, 1, 6);
            this.randomlyPlaceBlock(world, structureBoundingBox, random, 0.1F, 1, 2, 1, Blocks.torch.getDefaultState());
            this.randomlyPlaceBlock(world, structureBoundingBox, random, 0.1F, 3, 2, 1, Blocks.torch.getDefaultState());
            this.randomlyPlaceBlock(world, structureBoundingBox, random, 0.1F, 1, 2, 5, Blocks.torch.getDefaultState());
            this.randomlyPlaceBlock(world, structureBoundingBox, random, 0.1F, 3, 2, 5, Blocks.torch.getDefaultState());
            if (this.expandsX) {
               this.fillWithBlocks(world, structureBoundingBox, 0, 1, 2, 0, 3, 4, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
            }

            if (this.expandsZ) {
               this.fillWithBlocks(world, structureBoundingBox, 4, 1, 2, 4, 3, 4, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
            }

            return true;
         }
      }

      public Straight() {
      }

      @Override
      public void readStructureFromNBT(NBTTagCompound nbtTagCompound) {
         super.readStructureFromNBT(nbtTagCompound);
         this.expandsX = nbtTagCompound.getBoolean("Left");
         this.expandsZ = nbtTagCompound.getBoolean("Right");
      }

      public static StructureStrongholdPieces.Straight createPiece(
         List<StructureComponent> list, Random random, int n, int n2, int n3, EnumFacing enumFacing, int n4
      ) {
         StructureBoundingBox structureBoundingBox = StructureBoundingBox.getComponentToAddBoundingBox(n, n2, n3, -1, -1, 0, 5, 5, 7, enumFacing);
         return StructureStrongholdPieces.Stronghold.canStrongholdGoDeeper(structureBoundingBox) && StructureComponent.findIntersecting(list, structureBoundingBox) == null
            ? new StructureStrongholdPieces.Straight(n4, random, structureBoundingBox, enumFacing)
            : null;
      }

      @Override
      public void buildComponent(StructureComponent structureComponent, List<StructureComponent> list, Random random) {
         this.getNextComponentNormal((StructureStrongholdPieces.Stairs2)structureComponent, list, random, 1, 1);
         if (this.expandsX) {
            this.getNextComponentX((StructureStrongholdPieces.Stairs2)structureComponent, list, random, 1, 2);
         }

         if (this.expandsZ) {
            this.getNextComponentZ((StructureStrongholdPieces.Stairs2)structureComponent, list, random, 1, 2);
         }
      }

      public Straight(int componentType, Random random, StructureBoundingBox boundingBox, EnumFacing coordBaseMode) {
         super(componentType);
         this.coordBaseMode = coordBaseMode;
         this.entryDoor = this.getRandomDoor(random);
         this.boundingBox = boundingBox;
         this.expandsX = random.nextInt(2) == 0;
         this.expandsZ = random.nextInt(2) == 0;
      }

      @Override
      public void writeStructureToNBT(NBTTagCompound nbtTagCompound) {
         super.writeStructureToNBT(nbtTagCompound);
         nbtTagCompound.setBoolean("Left", this.expandsX);
         nbtTagCompound.setBoolean("Right", this.expandsZ);
      }
   }

   public abstract static class Stronghold extends StructureComponent {
      public StructureStrongholdPieces.Stronghold.Door entryDoor = StructureStrongholdPieces.Stronghold.Door.OPENING;

      public static boolean canStrongholdGoDeeper(StructureBoundingBox structureBoundingBox) {
         return structureBoundingBox != null && structureBoundingBox.minY > 10;
      }

      @Override
      public void writeStructureToNBT(NBTTagCompound nbtTagCompound) {
         nbtTagCompound.setString("EntryDoor", this.entryDoor.name());
      }

      public void placeDoor(World world, Random random, StructureBoundingBox structureBoundingBox, StructureStrongholdPieces.Stronghold.Door door, int n, int n2, int n3) {
         switch (door) {
            case OPENING:
            default:
               this.fillWithBlocks(
                  world, structureBoundingBox, n, n2, n3, n + 3 - 1, n2 + 3 - 1, n3, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false
               );
               break;
            case WOOD_DOOR:
               this.setBlockState(world, Blocks.stonebrick.getDefaultState(), n, n2, n3, structureBoundingBox);
               this.setBlockState(world, Blocks.stonebrick.getDefaultState(), n, n2 + 1, n3, structureBoundingBox);
               this.setBlockState(world, Blocks.stonebrick.getDefaultState(), n, n2 + 2, n3, structureBoundingBox);
               this.setBlockState(world, Blocks.stonebrick.getDefaultState(), n + 1, n2 + 2, n3, structureBoundingBox);
               this.setBlockState(world, Blocks.stonebrick.getDefaultState(), n + 2, n2 + 2, n3, structureBoundingBox);
               this.setBlockState(world, Blocks.stonebrick.getDefaultState(), n + 2, n2 + 1, n3, structureBoundingBox);
               this.setBlockState(world, Blocks.stonebrick.getDefaultState(), n + 2, n2, n3, structureBoundingBox);
               this.setBlockState(world, Blocks.oak_door.getDefaultState(), n + 1, n2, n3, structureBoundingBox);
               this.setBlockState(world, Blocks.oak_door.getStateFromMeta(8), n + 1, n2 + 1, n3, structureBoundingBox);
               break;
            case GRATES:
               this.setBlockState(world, Blocks.air.getDefaultState(), n + 1, n2, n3, structureBoundingBox);
               this.setBlockState(world, Blocks.air.getDefaultState(), n + 1, n2 + 1, n3, structureBoundingBox);
               this.setBlockState(world, Blocks.iron_bars.getDefaultState(), n, n2, n3, structureBoundingBox);
               this.setBlockState(world, Blocks.iron_bars.getDefaultState(), n, n2 + 1, n3, structureBoundingBox);
               this.setBlockState(world, Blocks.iron_bars.getDefaultState(), n, n2 + 2, n3, structureBoundingBox);
               this.setBlockState(world, Blocks.iron_bars.getDefaultState(), n + 1, n2 + 2, n3, structureBoundingBox);
               this.setBlockState(world, Blocks.iron_bars.getDefaultState(), n + 2, n2 + 2, n3, structureBoundingBox);
               this.setBlockState(world, Blocks.iron_bars.getDefaultState(), n + 2, n2 + 1, n3, structureBoundingBox);
               this.setBlockState(world, Blocks.iron_bars.getDefaultState(), n + 2, n2, n3, structureBoundingBox);
               break;
            case IRON_DOOR:
               this.setBlockState(world, Blocks.stonebrick.getDefaultState(), n, n2, n3, structureBoundingBox);
               this.setBlockState(world, Blocks.stonebrick.getDefaultState(), n, n2 + 1, n3, structureBoundingBox);
               this.setBlockState(world, Blocks.stonebrick.getDefaultState(), n, n2 + 2, n3, structureBoundingBox);
               this.setBlockState(world, Blocks.stonebrick.getDefaultState(), n + 1, n2 + 2, n3, structureBoundingBox);
               this.setBlockState(world, Blocks.stonebrick.getDefaultState(), n + 2, n2 + 2, n3, structureBoundingBox);
               this.setBlockState(world, Blocks.stonebrick.getDefaultState(), n + 2, n2 + 1, n3, structureBoundingBox);
               this.setBlockState(world, Blocks.stonebrick.getDefaultState(), n + 2, n2, n3, structureBoundingBox);
               this.setBlockState(world, Blocks.iron_door.getDefaultState(), n + 1, n2, n3, structureBoundingBox);
               this.setBlockState(world, Blocks.iron_door.getStateFromMeta(8), n + 1, n2 + 1, n3, structureBoundingBox);
               this.setBlockState(
                  world, Blocks.stone_button.getStateFromMeta(this.getMetadataWithOffset(Blocks.stone_button, 4)), n + 2, n2 + 1, n3 + 1, structureBoundingBox
               );
               this.setBlockState(
                  world, Blocks.stone_button.getStateFromMeta(this.getMetadataWithOffset(Blocks.stone_button, 3)), n + 2, n2 + 1, n3 - 1, structureBoundingBox
               );
         }
      }

      public Stronghold() {
      }

      public StructureComponent getNextComponentNormal(StructureStrongholdPieces.Stairs2 stairs2, List<StructureComponent> list, Random random, int n, int n2) {
         if (this.coordBaseMode != null) {
            switch (this.coordBaseMode) {
               case SOUTH:
                  return StructureStrongholdPieces.createStructureComponent(
                     stairs2,
                     list,
                     random,
                     this.boundingBox.minX + n,
                     this.boundingBox.minY + n2,
                     this.boundingBox.maxZ + 1,
                     this.coordBaseMode,
                     this.getComponentType()
                  );
               case WEST:
                  return StructureStrongholdPieces.createStructureComponent(
                     stairs2,
                     list,
                     random,
                     this.boundingBox.minX - 1,
                     this.boundingBox.minY + n2,
                     this.boundingBox.minZ + n,
                     this.coordBaseMode,
                     this.getComponentType()
                  );
               case EAST:
                  return StructureStrongholdPieces.createStructureComponent(
                     stairs2,
                     list,
                     random,
                     this.boundingBox.maxX + 1,
                     this.boundingBox.minY + n2,
                     this.boundingBox.minZ + n,
                     this.coordBaseMode,
                     this.getComponentType()
                  );
               case NORTH:
                  return StructureStrongholdPieces.createStructureComponent(
                     stairs2,
                     list,
                     random,
                     this.boundingBox.minX + n,
                     this.boundingBox.minY + n2,
                     this.boundingBox.minZ - 1,
                     this.coordBaseMode,
                     this.getComponentType()
                  );
            }
         }

         return null;
      }

      public StructureStrongholdPieces.Stronghold.Door getRandomDoor(Random random) {
         int n = random.nextInt(5);
         switch (n) {
            case 0:
            case 1:
            default:
               return StructureStrongholdPieces.Stronghold.Door.OPENING;
            case 2:
               return StructureStrongholdPieces.Stronghold.Door.WOOD_DOOR;
            case 3:
               return StructureStrongholdPieces.Stronghold.Door.GRATES;
            case 4:
               return StructureStrongholdPieces.Stronghold.Door.IRON_DOOR;
         }
      }

      public StructureComponent getNextComponentZ(StructureStrongholdPieces.Stairs2 stairs2, List<StructureComponent> list, Random random, int n, int n2) {
         if (this.coordBaseMode != null) {
            switch (this.coordBaseMode) {
               case SOUTH:
                  return StructureStrongholdPieces.createStructureComponent(
                     stairs2,
                     list,
                     random,
                     this.boundingBox.maxX + 1,
                     this.boundingBox.minY + n,
                     this.boundingBox.minZ + n2,
                     EnumFacing.EAST,
                     this.getComponentType()
                  );
               case WEST:
                  return StructureStrongholdPieces.createStructureComponent(
                     stairs2,
                     list,
                     random,
                     this.boundingBox.minX + n2,
                     this.boundingBox.minY + n,
                     this.boundingBox.maxZ + 1,
                     EnumFacing.SOUTH,
                     this.getComponentType()
                  );
               case EAST:
                  return StructureStrongholdPieces.createStructureComponent(
                     stairs2,
                     list,
                     random,
                     this.boundingBox.minX + n2,
                     this.boundingBox.minY + n,
                     this.boundingBox.maxZ + 1,
                     EnumFacing.SOUTH,
                     this.getComponentType()
                  );
               case NORTH:
                  return StructureStrongholdPieces.createStructureComponent(
                     stairs2,
                     list,
                     random,
                     this.boundingBox.maxX + 1,
                     this.boundingBox.minY + n,
                     this.boundingBox.minZ + n2,
                     EnumFacing.EAST,
                     this.getComponentType()
                  );
            }
         }

         return null;
      }

      public Stronghold(int componentType) {
         super(componentType);
      }

      public StructureComponent getNextComponentX(StructureStrongholdPieces.Stairs2 stairs2, List<StructureComponent> list, Random random, int n, int n2) {
         if (this.coordBaseMode != null) {
            switch (this.coordBaseMode) {
               case SOUTH:
                  return StructureStrongholdPieces.createStructureComponent(
                     stairs2,
                     list,
                     random,
                     this.boundingBox.minX - 1,
                     this.boundingBox.minY + n,
                     this.boundingBox.minZ + n2,
                     EnumFacing.WEST,
                     this.getComponentType()
                  );
               case WEST:
                  return StructureStrongholdPieces.createStructureComponent(
                     stairs2,
                     list,
                     random,
                     this.boundingBox.minX + n2,
                     this.boundingBox.minY + n,
                     this.boundingBox.minZ - 1,
                     EnumFacing.NORTH,
                     this.getComponentType()
                  );
               case EAST:
                  return StructureStrongholdPieces.createStructureComponent(
                     stairs2,
                     list,
                     random,
                     this.boundingBox.minX + n2,
                     this.boundingBox.minY + n,
                     this.boundingBox.minZ - 1,
                     EnumFacing.NORTH,
                     this.getComponentType()
                  );
               case NORTH:
                  return StructureStrongholdPieces.createStructureComponent(
                     stairs2,
                     list,
                     random,
                     this.boundingBox.minX - 1,
                     this.boundingBox.minY + n,
                     this.boundingBox.minZ + n2,
                     EnumFacing.WEST,
                     this.getComponentType()
                  );
            }
         }

         return null;
      }

      @Override
      public void readStructureFromNBT(NBTTagCompound nbtTagCompound) {
         this.entryDoor = StructureStrongholdPieces.Stronghold.Door.valueOf(nbtTagCompound.getString("EntryDoor"));
      }

      public static enum Door {
         OPENING,
         WOOD_DOOR,
         GRATES,
         IRON_DOOR;
      }
   }
}
