package net.minecraft.world.gen.structure;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityMobSpawner;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.world.World;

public class StructureNetherBridgePieces {
   private static final StructureNetherBridgePieces.PieceWeight[] primaryComponents = new StructureNetherBridgePieces.PieceWeight[]{
      new StructureNetherBridgePieces.PieceWeight(StructureNetherBridgePiecesStraight.class, 30, 0, true),
      new StructureNetherBridgePieces.PieceWeight(StructureNetherBridgePieces.Crossing3.class, 10, 4),
      new StructureNetherBridgePieces.PieceWeight(StructureNetherBridgePiecesCrossing.class, 10, 4),
      new StructureNetherBridgePieces.PieceWeight(StructureNetherBridgePieces.Stairs.class, 10, 3),
      new StructureNetherBridgePieces.PieceWeight(StructureNetherBridgePieces.Throne.class, 5, 2),
      new StructureNetherBridgePieces.PieceWeight(StructureNetherBridgePiecesEntrance.class, 5, 1)
   };
   private static final StructureNetherBridgePieces.PieceWeight[] secondaryComponents = new StructureNetherBridgePieces.PieceWeight[]{
      new StructureNetherBridgePieces.PieceWeight(StructureNetherBridgePiecesCorridor5.class, 25, 0, true),
      new StructureNetherBridgePieces.PieceWeight(StructureNetherBridgePiecesCrossing2.class, 15, 5),
      new StructureNetherBridgePieces.PieceWeight(StructureNetherBridgePiecesCorridor.class, 5, 10),
      new StructureNetherBridgePieces.PieceWeight(StructureNetherBridgePiecesCorridor2.class, 5, 10),
      new StructureNetherBridgePieces.PieceWeight(StructureNetherBridgePiecesCorridor3.class, 10, 3, true),
      new StructureNetherBridgePieces.PieceWeight(StructureNetherBridgePiecesCorridor4.class, 7, 2),
      new StructureNetherBridgePieces.PieceWeight(StructureNetherBridgePiecesNetherStalkRoom.class, 5, 2)
   };

   public static StructureNetherBridgePieces.PieceWeight[] getSecondaryComponents() {
      return secondaryComponents;
   }

   private static StructureNetherBridgePieces.Piece createPiece2(
      StructureNetherBridgePieces.PieceWeight pieceWeight, List<StructureComponent> list, Random random, int n, int n2, int n3, EnumFacing enumFacing, int n4
   ) {
      Class clazz = pieceWeight.weightClass;
      Object object = null;
      if (clazz == StructureNetherBridgePiecesStraight.class) {
         object = StructureNetherBridgePiecesStraight.createPiece(list, random, n, n2, n3, enumFacing, n4);
      } else if (clazz == StructureNetherBridgePieces.Crossing3.class) {
         object = StructureNetherBridgePieces.Crossing3.createPiece(list, random, n, n2, n3, enumFacing, n4);
      } else if (clazz == StructureNetherBridgePiecesCrossing.class) {
         object = StructureNetherBridgePiecesCrossing.createPiece(list, random, n, n2, n3, enumFacing, n4);
      } else if (clazz == StructureNetherBridgePieces.Stairs.class) {
         object = StructureNetherBridgePieces.Stairs.createPiece(list, random, n, n2, n3, n4, enumFacing);
      } else if (clazz == StructureNetherBridgePieces.Throne.class) {
         object = StructureNetherBridgePieces.Throne.createPiece(list, random, n, n2, n3, n4, enumFacing);
      } else if (clazz == StructureNetherBridgePiecesEntrance.class) {
         object = StructureNetherBridgePiecesEntrance.createPiece(list, random, n, n2, n3, enumFacing, n4);
      } else if (clazz == StructureNetherBridgePiecesCorridor5.class) {
         object = StructureNetherBridgePiecesCorridor5.createPiece(list, random, n, n2, n3, enumFacing, n4);
      } else if (clazz == StructureNetherBridgePiecesCorridor.class) {
         object = StructureNetherBridgePiecesCorridor.createPiece(list, random, n, n2, n3, enumFacing, n4);
      } else if (clazz == StructureNetherBridgePiecesCorridor2.class) {
         object = StructureNetherBridgePiecesCorridor2.createPiece(list, random, n, n2, n3, enumFacing, n4);
      } else if (clazz == StructureNetherBridgePiecesCorridor3.class) {
         object = StructureNetherBridgePiecesCorridor3.createPiece(list, random, n, n2, n3, enumFacing, n4);
      } else if (clazz == StructureNetherBridgePiecesCorridor4.class) {
         object = StructureNetherBridgePiecesCorridor4.createPiece(list, random, n, n2, n3, enumFacing, n4);
      } else if (clazz == StructureNetherBridgePiecesCrossing2.class) {
         object = StructureNetherBridgePiecesCrossing2.createPiece(list, random, n, n2, n3, enumFacing, n4);
      } else if (clazz == StructureNetherBridgePiecesNetherStalkRoom.class) {
         object = StructureNetherBridgePiecesNetherStalkRoom.createPiece(list, random, n, n2, n3, enumFacing, n4);
      }

      return (StructureNetherBridgePieces.Piece)object;
   }

   public static StructureNetherBridgePieces.PieceWeight[] getPrimaryComponents() {
      return primaryComponents;
   }

   public static StructureNetherBridgePieces.Piece createPiece(
      StructureNetherBridgePieces.PieceWeight pieceWeight, List list, Random random, int n, int n2, int n3, EnumFacing enumFacing, int n4
   ) {
      return createPiece2(pieceWeight, list, random, n, n2, n3, enumFacing, n4);
   }

   public static class Crossing3 extends StructureNetherBridgePieces.Piece {
      public Crossing3() {
      }

      @Override
      public void buildComponent(StructureComponent structureComponent, List<StructureComponent> list, Random random) {
         this.getNextComponentNormal((StructureNetherBridgePieces.Start)structureComponent, list, random, 8, 3, false);
         this.getNextComponentX((StructureNetherBridgePieces.Start)structureComponent, list, random, 3, 8, false);
         this.getNextComponentZ((StructureNetherBridgePieces.Start)structureComponent, list, random, 3, 8, false);
      }

      public Crossing3(Random random, int n, int n2) {
         super(0);
         this.coordBaseMode = EnumFacing.Plane.HORIZONTAL.random(random);
         switch (this.coordBaseMode) {
            case NORTH:
            case SOUTH:
               this.boundingBox = new StructureBoundingBox(n, 64, n2, n + 19 - 1, 73, n2 + 19 - 1);
               break;
            default:
               this.boundingBox = new StructureBoundingBox(n, 64, n2, n + 19 - 1, 73, n2 + 19 - 1);
         }
      }

      public static StructureNetherBridgePieces.Crossing3 createPiece(
         List<StructureComponent> list, Random random, int n, int n2, int n3, EnumFacing enumFacing, int n4
      ) {
         StructureBoundingBox structureBoundingBox = StructureBoundingBox.getComponentToAddBoundingBox(n, n2, n3, -8, -3, 0, 19, 10, 19, enumFacing);
         return StructureNetherBridgePieces.Piece.isAboveGround(structureBoundingBox) && StructureComponent.findIntersecting(list, structureBoundingBox) == null
            ? new StructureNetherBridgePieces.Crossing3(n4, random, structureBoundingBox, enumFacing)
            : null;
      }

      @Override
      public boolean addComponentParts(World world, Random random, StructureBoundingBox structureBoundingBox) {
         this.fillWithBlocks(world, structureBoundingBox, 7, 3, 0, 11, 4, 18, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 0, 3, 7, 18, 4, 11, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 8, 5, 0, 10, 7, 18, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 0, 5, 8, 18, 7, 10, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 7, 5, 0, 7, 5, 7, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 7, 5, 11, 7, 5, 18, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 11, 5, 0, 11, 5, 7, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 11, 5, 11, 11, 5, 18, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 0, 5, 7, 7, 5, 7, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 11, 5, 7, 18, 5, 7, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 0, 5, 11, 7, 5, 11, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 11, 5, 11, 18, 5, 11, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 7, 2, 0, 11, 2, 5, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 7, 2, 13, 11, 2, 18, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 7, 0, 0, 11, 1, 3, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 7, 0, 15, 11, 1, 18, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);

         for (int i = 7; i <= 11; i++) {
            for (int j = 0; j <= 2; j++) {
               this.replaceAirAndLiquidDownwards(world, Blocks.nether_brick.getDefaultState(), i, -1, j, structureBoundingBox);
               this.replaceAirAndLiquidDownwards(world, Blocks.nether_brick.getDefaultState(), i, -1, 18 - j, structureBoundingBox);
            }
         }

         this.fillWithBlocks(world, structureBoundingBox, 0, 2, 7, 5, 2, 11, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 13, 2, 7, 18, 2, 11, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 0, 0, 7, 3, 1, 11, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 15, 0, 7, 18, 1, 11, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);

         for (int k = 0; k <= 2; k++) {
            for (int l = 7; l <= 11; l++) {
               this.replaceAirAndLiquidDownwards(world, Blocks.nether_brick.getDefaultState(), k, -1, l, structureBoundingBox);
               this.replaceAirAndLiquidDownwards(world, Blocks.nether_brick.getDefaultState(), 18 - k, -1, l, structureBoundingBox);
            }
         }

         return true;
      }

      public Crossing3(int componentType, Random random, StructureBoundingBox boundingBox, EnumFacing coordBaseMode) {
         super(componentType);
         this.coordBaseMode = coordBaseMode;
         this.boundingBox = boundingBox;
      }
   }

   public static class End extends StructureNetherBridgePieces.Piece {
      private int fillSeed;

      @Override
      public boolean addComponentParts(World world, Random random, StructureBoundingBox structureBoundingBox) {
         Random random2 = new Random(this.fillSeed);

         for (int i = 0; i <= 4; i++) {
            for (int j = 3; j <= 4; j++) {
               int n = random2.nextInt(8);
               this.fillWithBlocks(
                  world, structureBoundingBox, i, j, 0, i, j, n, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false
               );
            }
         }

         int n2 = random2.nextInt(8);
         this.fillWithBlocks(world, structureBoundingBox, 0, 5, 0, 0, 5, n2, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
         n2 = random2.nextInt(8);
         this.fillWithBlocks(world, structureBoundingBox, 4, 5, 0, 4, 5, n2, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);

         for (int k = 0; k <= 4; k++) {
            int n3 = random2.nextInt(5);
            this.fillWithBlocks(world, structureBoundingBox, k, 2, 0, k, 2, n3, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
         }

         for (int l = 0; l <= 4; l++) {
            for (int m = 0; m <= 1; m++) {
               int n4 = random2.nextInt(3);
               this.fillWithBlocks(
                  world, structureBoundingBox, l, m, 0, l, m, n4, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false
               );
            }
         }

         return true;
      }

      public End() {
      }

      @Override
      public void writeStructureToNBT(NBTTagCompound nbtTagCompound) {
         super.writeStructureToNBT(nbtTagCompound);
         nbtTagCompound.setInteger("Seed", this.fillSeed);
      }

      public static StructureNetherBridgePieces.End createPiece(
         List<StructureComponent> list, Random random, int n, int n2, int n3, EnumFacing enumFacing, int n4
      ) {
         StructureBoundingBox structureBoundingBox = StructureBoundingBox.getComponentToAddBoundingBox(n, n2, n3, -1, -3, 0, 5, 10, 8, enumFacing);
         return StructureNetherBridgePieces.Piece.isAboveGround(structureBoundingBox) && StructureComponent.findIntersecting(list, structureBoundingBox) == null
            ? new StructureNetherBridgePieces.End(n4, random, structureBoundingBox, enumFacing)
            : null;
      }

      @Override
      public void readStructureFromNBT(NBTTagCompound nbtTagCompound) {
         super.readStructureFromNBT(nbtTagCompound);
         this.fillSeed = nbtTagCompound.getInteger("Seed");
      }

      public End(int componentType, Random random, StructureBoundingBox boundingBox, EnumFacing coordBaseMode) {
         super(componentType);
         this.coordBaseMode = coordBaseMode;
         this.boundingBox = boundingBox;
         this.fillSeed = random.nextInt();
      }
   }

   public abstract static class Piece extends StructureComponent {
      public static final List<WeightedRandomChestContent> fortressChestContents = Lists.<WeightedRandomChestContent>newArrayList(
         new WeightedRandomChestContent(Items.diamond, 0, 1, 3, 5),
         new WeightedRandomChestContent(Items.iron_ingot, 0, 1, 5, 5),
         new WeightedRandomChestContent(Items.gold_ingot, 0, 1, 3, 15),
         new WeightedRandomChestContent(Items.golden_sword, 0, 1, 1, 5),
         new WeightedRandomChestContent(Items.golden_chestplate, 0, 1, 1, 5),
         new WeightedRandomChestContent(Items.flint_and_steel, 0, 1, 1, 5),
         new WeightedRandomChestContent(Items.nether_wart, 0, 3, 7, 5),
         new WeightedRandomChestContent(Items.saddle, 0, 1, 1, 10),
         new WeightedRandomChestContent(Items.golden_horse_armor, 0, 1, 1, 8),
         new WeightedRandomChestContent(Items.iron_horse_armor, 0, 1, 1, 5),
         new WeightedRandomChestContent(Items.diamond_horse_armor, 0, 1, 1, 3),
         new WeightedRandomChestContent(Item.getItemFromBlock(Blocks.obsidian), 0, 2, 4, 2)
      );

      public StructureComponent getNextComponentNormal(
         StructureNetherBridgePieces.Start start, List<StructureComponent> list, Random random, int n, int n2, boolean flag
      ) {
         if (this.coordBaseMode != null) {
            switch (this.coordBaseMode) {
               case NORTH:
                  return this.generateAndAddPiece(
                     start,
                     list,
                     random,
                     this.boundingBox.minX + n,
                     this.boundingBox.minY + n2,
                     this.boundingBox.minZ - 1,
                     this.coordBaseMode,
                     this.getComponentType(),
                     flag
                  );
               case SOUTH:
                  return this.generateAndAddPiece(
                     start,
                     list,
                     random,
                     this.boundingBox.minX + n,
                     this.boundingBox.minY + n2,
                     this.boundingBox.maxZ + 1,
                     this.coordBaseMode,
                     this.getComponentType(),
                     flag
                  );
               case WEST:
                  return this.generateAndAddPiece(
                     start,
                     list,
                     random,
                     this.boundingBox.minX - 1,
                     this.boundingBox.minY + n2,
                     this.boundingBox.minZ + n,
                     this.coordBaseMode,
                     this.getComponentType(),
                     flag
                  );
               case EAST:
                  return this.generateAndAddPiece(
                     start,
                     list,
                     random,
                     this.boundingBox.maxX + 1,
                     this.boundingBox.minY + n2,
                     this.boundingBox.minZ + n,
                     this.coordBaseMode,
                     this.getComponentType(),
                     flag
                  );
            }
         }

         return null;
      }

      @Override
      public void readStructureFromNBT(NBTTagCompound nbtTagCompound) {
      }

      private StructureNetherBridgePieces.Piece generatePiece(
         StructureNetherBridgePieces.Start start,
         List<StructureNetherBridgePieces.PieceWeight> list,
         List<StructureComponent> list2,
         Random random,
         int n,
         int n2,
         int n3,
         EnumFacing enumFacing,
         int n4
      ) {
         int n5 = this.getTotalWeight(list);
         boolean flag = n5 > 0 && n4 <= 30;
         int n6 = 0;

         while (n6 < 5 && flag) {
            n6++;
            int n7 = random.nextInt(n5);

            for (StructureNetherBridgePieces.PieceWeight pieceWeight : list) {
               n7 -= pieceWeight.pieceWeight;
               if (n7 < 0) {
                  if (!pieceWeight.canSpawnMoreStructuresOfType(n4) || pieceWeight == start.theNetherBridgePieceWeight && !pieceWeight.allowInRow) {
                     break;
                  }

                  StructureNetherBridgePieces.Piece piece = StructureNetherBridgePieces.createPiece(pieceWeight, list2, random, n, n2, n3, enumFacing, n4);
                  if (piece != null) {
                     pieceWeight.instancesSpawned++;
                     start.theNetherBridgePieceWeight = pieceWeight;
                     if (!pieceWeight.canSpawnMoreStructures()) {
                        list.remove(pieceWeight);
                     }

                     return piece;
                  }
               }
            }
         }

         return StructureNetherBridgePieces.End.createPiece(list2, random, n, n2, n3, enumFacing, n4);
      }

      public Piece(int componentType) {
         super(componentType);
      }

      public StructureComponent getNextComponentX(
         StructureNetherBridgePieces.Start start, List<StructureComponent> list, Random random, int n, int n2, boolean flag
      ) {
         if (this.coordBaseMode != null) {
            switch (this.coordBaseMode) {
               case NORTH:
                  return this.generateAndAddPiece(
                     start,
                     list,
                     random,
                     this.boundingBox.minX - 1,
                     this.boundingBox.minY + n,
                     this.boundingBox.minZ + n2,
                     EnumFacing.WEST,
                     this.getComponentType(),
                     flag
                  );
               case SOUTH:
                  return this.generateAndAddPiece(
                     start,
                     list,
                     random,
                     this.boundingBox.minX - 1,
                     this.boundingBox.minY + n,
                     this.boundingBox.minZ + n2,
                     EnumFacing.WEST,
                     this.getComponentType(),
                     flag
                  );
               case WEST:
                  return this.generateAndAddPiece(
                     start,
                     list,
                     random,
                     this.boundingBox.minX + n2,
                     this.boundingBox.minY + n,
                     this.boundingBox.minZ - 1,
                     EnumFacing.NORTH,
                     this.getComponentType(),
                     flag
                  );
               case EAST:
                  return this.generateAndAddPiece(
                     start,
                     list,
                     random,
                     this.boundingBox.minX + n2,
                     this.boundingBox.minY + n,
                     this.boundingBox.minZ - 1,
                     EnumFacing.NORTH,
                     this.getComponentType(),
                     flag
                  );
            }
         }

         return null;
      }

      public static boolean isAboveGround(StructureBoundingBox structureBoundingBox) {
         return structureBoundingBox != null && structureBoundingBox.minY > 10;
      }

      public StructureComponent getNextComponentZ(
         StructureNetherBridgePieces.Start start, List<StructureComponent> list, Random random, int n, int n2, boolean flag
      ) {
         if (this.coordBaseMode != null) {
            switch (this.coordBaseMode) {
               case NORTH:
                  return this.generateAndAddPiece(
                     start,
                     list,
                     random,
                     this.boundingBox.maxX + 1,
                     this.boundingBox.minY + n,
                     this.boundingBox.minZ + n2,
                     EnumFacing.EAST,
                     this.getComponentType(),
                     flag
                  );
               case SOUTH:
                  return this.generateAndAddPiece(
                     start,
                     list,
                     random,
                     this.boundingBox.maxX + 1,
                     this.boundingBox.minY + n,
                     this.boundingBox.minZ + n2,
                     EnumFacing.EAST,
                     this.getComponentType(),
                     flag
                  );
               case WEST:
                  return this.generateAndAddPiece(
                     start,
                     list,
                     random,
                     this.boundingBox.minX + n2,
                     this.boundingBox.minY + n,
                     this.boundingBox.maxZ + 1,
                     EnumFacing.SOUTH,
                     this.getComponentType(),
                     flag
                  );
               case EAST:
                  return this.generateAndAddPiece(
                     start,
                     list,
                     random,
                     this.boundingBox.minX + n2,
                     this.boundingBox.minY + n,
                     this.boundingBox.maxZ + 1,
                     EnumFacing.SOUTH,
                     this.getComponentType(),
                     flag
                  );
            }
         }

         return null;
      }

      @Override
      public void writeStructureToNBT(NBTTagCompound nbtTagCompound) {
      }

      private StructureComponent generateAndAddPiece(
         StructureNetherBridgePieces.Start start,
         List<StructureComponent> list,
         Random random,
         int n,
         int n2,
         int n3,
         EnumFacing enumFacing,
         int n4,
         boolean flag
      ) {
         if (Math.abs(n - start.getBoundingBox().minX) <= 112 && Math.abs(n3 - start.getBoundingBox().minZ) <= 112) {
            List list2 = start.primaryWeights;
            if (flag) {
               list2 = start.secondaryWeights;
            }

            StructureNetherBridgePieces.Piece piece = this.generatePiece(start, list2, list, random, n, n2, n3, enumFacing, n4 + 1);
            if (piece != null) {
               list.add(piece);
               start.pendingChildren.add(piece);
            }

            return piece;
         } else {
            return StructureNetherBridgePieces.End.createPiece(list, random, n, n2, n3, enumFacing, n4);
         }
      }

      public Piece() {
      }

      private int getTotalWeight(List<StructureNetherBridgePieces.PieceWeight> list) {
         boolean flag = false;
         int n = 0;

         for (StructureNetherBridgePieces.PieceWeight pieceWeight : list) {
            if (pieceWeight.instancesLimit > 0 && pieceWeight.instancesSpawned < pieceWeight.instancesLimit) {
               flag = true;
            }

            n += pieceWeight.pieceWeight;
         }

         return flag ? n : -1;
      }
   }

   public static class PieceWeight {
      public boolean allowInRow;
      public Class<? extends StructureNetherBridgePieces.Piece> weightClass;
      public final int pieceWeight;
      public int instancesSpawned;
      public int instancesLimit;

      public boolean canSpawnMoreStructuresOfType(int n) {
         return this.instancesLimit == 0 || this.instancesSpawned < this.instancesLimit;
      }

      public boolean canSpawnMoreStructures() {
         return this.instancesLimit == 0 || this.instancesSpawned < this.instancesLimit;
      }

      public PieceWeight(Class<? extends StructureNetherBridgePieces.Piece> weightClass, int pieceWeight, int instancesLimit, boolean allowInRow) {
         this.weightClass = weightClass;
         this.pieceWeight = pieceWeight;
         this.instancesLimit = instancesLimit;
         this.allowInRow = allowInRow;
      }

      public PieceWeight(Class<? extends StructureNetherBridgePieces.Piece> weightClass, int pieceWeight, int instancesLimit) {
         this(weightClass, pieceWeight, instancesLimit, false);
      }
   }

   public static class Stairs extends StructureNetherBridgePieces.Piece {
      @Override
      public boolean addComponentParts(World world, Random random, StructureBoundingBox structureBoundingBox) {
         this.fillWithBlocks(world, structureBoundingBox, 0, 0, 0, 6, 1, 6, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 0, 2, 0, 6, 10, 6, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 0, 2, 0, 1, 8, 0, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 5, 2, 0, 6, 8, 0, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 0, 2, 1, 0, 8, 6, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 6, 2, 1, 6, 8, 6, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 1, 2, 6, 5, 8, 6, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 0, 3, 2, 0, 5, 4, Blocks.nether_brick_fence.getDefaultState(), Blocks.nether_brick_fence.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 6, 3, 2, 6, 5, 2, Blocks.nether_brick_fence.getDefaultState(), Blocks.nether_brick_fence.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 6, 3, 4, 6, 5, 4, Blocks.nether_brick_fence.getDefaultState(), Blocks.nether_brick_fence.getDefaultState(), false);
         this.setBlockState(world, Blocks.nether_brick.getDefaultState(), 5, 2, 5, structureBoundingBox);
         this.fillWithBlocks(world, structureBoundingBox, 4, 2, 5, 4, 3, 5, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 3, 2, 5, 3, 4, 5, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 2, 2, 5, 2, 5, 5, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 1, 2, 5, 1, 6, 5, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 1, 7, 1, 5, 7, 4, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 6, 8, 2, 6, 8, 4, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 2, 6, 0, 4, 8, 0, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 2, 5, 0, 4, 5, 0, Blocks.nether_brick_fence.getDefaultState(), Blocks.nether_brick_fence.getDefaultState(), false);

         for (int i = 0; i <= 6; i++) {
            for (int j = 0; j <= 6; j++) {
               this.replaceAirAndLiquidDownwards(world, Blocks.nether_brick.getDefaultState(), i, -1, j, structureBoundingBox);
            }
         }

         return true;
      }

      @Override
      public void buildComponent(StructureComponent structureComponent, List<StructureComponent> list, Random random) {
         this.getNextComponentZ((StructureNetherBridgePieces.Start)structureComponent, list, random, 6, 2, false);
      }

      public Stairs(int componentType, Random random, StructureBoundingBox boundingBox, EnumFacing coordBaseMode) {
         super(componentType);
         this.coordBaseMode = coordBaseMode;
         this.boundingBox = boundingBox;
      }

      public Stairs() {
      }

      public static StructureNetherBridgePieces.Stairs createPiece(
         List<StructureComponent> list, Random random, int n, int n2, int n3, int n4, EnumFacing enumFacing
      ) {
         StructureBoundingBox structureBoundingBox = StructureBoundingBox.getComponentToAddBoundingBox(n, n2, n3, -2, 0, 0, 7, 11, 7, enumFacing);
         return StructureNetherBridgePieces.Piece.isAboveGround(structureBoundingBox) && StructureComponent.findIntersecting(list, structureBoundingBox) == null
            ? new StructureNetherBridgePieces.Stairs(n4, random, structureBoundingBox, enumFacing)
            : null;
      }
   }

   public static class Start extends StructureNetherBridgePieces.Crossing3 {
      public List<StructureNetherBridgePieces.PieceWeight> secondaryWeights;
      public StructureNetherBridgePieces.PieceWeight theNetherBridgePieceWeight;
      public List<StructureNetherBridgePieces.PieceWeight> primaryWeights;
      public List<StructureComponent> pendingChildren = Lists.<StructureComponent>newArrayList();

      @Override
      public void readStructureFromNBT(NBTTagCompound nbtTagCompound) {
         super.readStructureFromNBT(nbtTagCompound);
      }

      public Start() {
      }

      @Override
      public void writeStructureToNBT(NBTTagCompound nbtTagCompound) {
         super.writeStructureToNBT(nbtTagCompound);
      }

      public Start(Random random, int n, int n2) {
         super(random, n, n2);
         this.primaryWeights = Lists.<StructureNetherBridgePieces.PieceWeight>newArrayList();

         for (StructureNetherBridgePieces.PieceWeight pieceWeight : StructureNetherBridgePieces.getPrimaryComponents()) {
            pieceWeight.instancesSpawned = 0;
            this.primaryWeights.add(pieceWeight);
         }

         this.secondaryWeights = Lists.<StructureNetherBridgePieces.PieceWeight>newArrayList();

         for (StructureNetherBridgePieces.PieceWeight pieceWeight2 : StructureNetherBridgePieces.getSecondaryComponents()) {
            pieceWeight2.instancesSpawned = 0;
            this.secondaryWeights.add(pieceWeight2);
         }
      }
   }

   public static class Throne extends StructureNetherBridgePieces.Piece {
      private boolean hasSpawner;

      @Override
      public void writeStructureToNBT(NBTTagCompound nbtTagCompound) {
         super.writeStructureToNBT(nbtTagCompound);
         nbtTagCompound.setBoolean("Mob", this.hasSpawner);
      }

      @Override
      public void readStructureFromNBT(NBTTagCompound nbtTagCompound) {
         super.readStructureFromNBT(nbtTagCompound);
         this.hasSpawner = nbtTagCompound.getBoolean("Mob");
      }

      public static StructureNetherBridgePieces.Throne createPiece(
         List<StructureComponent> list, Random random, int n, int n2, int n3, int n4, EnumFacing enumFacing
      ) {
         StructureBoundingBox structureBoundingBox = StructureBoundingBox.getComponentToAddBoundingBox(n, n2, n3, -2, 0, 0, 7, 8, 9, enumFacing);
         return StructureNetherBridgePieces.Piece.isAboveGround(structureBoundingBox) && StructureComponent.findIntersecting(list, structureBoundingBox) == null
            ? new StructureNetherBridgePieces.Throne(n4, random, structureBoundingBox, enumFacing)
            : null;
      }

      public Throne() {
      }

      public Throne(int componentType, Random random, StructureBoundingBox boundingBox, EnumFacing coordBaseMode) {
         super(componentType);
         this.coordBaseMode = coordBaseMode;
         this.boundingBox = boundingBox;
      }

      @Override
      public boolean addComponentParts(World world, Random random, StructureBoundingBox structureBoundingBox) {
         this.fillWithBlocks(world, structureBoundingBox, 0, 2, 0, 6, 7, 7, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 1, 0, 0, 5, 1, 7, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 1, 2, 1, 5, 2, 7, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 1, 3, 2, 5, 3, 7, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 1, 4, 3, 5, 4, 7, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 1, 2, 0, 1, 4, 2, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 5, 2, 0, 5, 4, 2, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 1, 5, 2, 1, 5, 3, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 5, 5, 2, 5, 5, 3, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 0, 5, 3, 0, 5, 8, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 6, 5, 3, 6, 5, 8, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 1, 5, 8, 5, 5, 8, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
         this.setBlockState(world, Blocks.nether_brick_fence.getDefaultState(), 1, 6, 3, structureBoundingBox);
         this.setBlockState(world, Blocks.nether_brick_fence.getDefaultState(), 5, 6, 3, structureBoundingBox);
         this.fillWithBlocks(world, structureBoundingBox, 0, 6, 3, 0, 6, 8, Blocks.nether_brick_fence.getDefaultState(), Blocks.nether_brick_fence.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 6, 6, 3, 6, 6, 8, Blocks.nether_brick_fence.getDefaultState(), Blocks.nether_brick_fence.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 1, 6, 8, 5, 7, 8, Blocks.nether_brick_fence.getDefaultState(), Blocks.nether_brick_fence.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 2, 8, 8, 4, 8, 8, Blocks.nether_brick_fence.getDefaultState(), Blocks.nether_brick_fence.getDefaultState(), false);
         if (!this.hasSpawner) {
            BlockPos blockPos = new BlockPos(this.getXWithOffset(3, 5), this.getYWithOffset(5), this.getZWithOffset(3, 5));
            if (structureBoundingBox.isVecInside(blockPos)) {
               this.hasSpawner = true;
               world.setBlockState(blockPos, Blocks.mob_spawner.getDefaultState(), 2);
               TileEntity tileEntity = world.getTileEntity(blockPos);
               if (tileEntity instanceof TileEntityMobSpawner) {
                  ((TileEntityMobSpawner)tileEntity).getSpawnerBaseLogic().setEntityName("Blaze");
               }
            }
         }

         for (int i = 0; i <= 6; i++) {
            for (int j = 0; j <= 6; j++) {
               this.replaceAirAndLiquidDownwards(world, Blocks.nether_brick.getDefaultState(), i, -1, j, structureBoundingBox);
            }
         }

         return true;
      }
   }
}
