package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.StructureOceanMonumentPieces$Piece;
import net.minecraft.world.gen.structure.StructureOceanMonumentPieces$RoomDefinition;

public class StructureOceanMonumentPiecesDoubleZRoom extends StructureOceanMonumentPieces$Piece {
   public StructureOceanMonumentPiecesDoubleZRoom(EnumFacing enumFacing, StructureOceanMonumentPieces$RoomDefinition structureOceanMonumentPieces$RoomDefinition, Random random) {
      super(1, enumFacing, structureOceanMonumentPieces$RoomDefinition, 2, 2, 1);
   }

   @Override
   public boolean addComponentParts(World world, Random random, StructureBoundingBox structureBoundingBox) {
      StructureOceanMonumentPieces$RoomDefinition structureOceanMonumentPieces$RoomDefinition = this.roomDefinition.adjacentRooms[EnumFacing.EAST.getIndex()];
      StructureOceanMonumentPieces$RoomDefinition structureOceanMonumentPieces$RoomDefinition2 = this.roomDefinition;
      StructureOceanMonumentPieces$RoomDefinition structureOceanMonumentPieces$RoomDefinition3 = structureOceanMonumentPieces$RoomDefinition2.adjacentRooms[EnumFacing.UP.getIndex()];
      StructureOceanMonumentPieces$RoomDefinition structureOceanMonumentPieces$RoomDefinition4 = structureOceanMonumentPieces$RoomDefinition.adjacentRooms[EnumFacing.UP.getIndex()];
      if (this.roomDefinition.index / 25 > 0) {
         this.generateDefaultFloor(world, structureBoundingBox, 8, 0, structureOceanMonumentPieces$RoomDefinition.connections[EnumFacing.DOWN.getIndex()]);
         this.generateDefaultFloor(world, structureBoundingBox, 0, 0, structureOceanMonumentPieces$RoomDefinition2.connections[EnumFacing.DOWN.getIndex()]);
      }

      if (structureOceanMonumentPieces$RoomDefinition3.adjacentRooms[EnumFacing.UP.getIndex()] == null) {
         this.fillIfWater(world, structureBoundingBox, 1, 8, 1, 7, 8, 6, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE);
      }

      if (structureOceanMonumentPieces$RoomDefinition4.adjacentRooms[EnumFacing.UP.getIndex()] == null) {
         this.fillIfWater(world, structureBoundingBox, 8, 8, 1, 14, 8, 6, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE);
      }

      for (int i = 1; i <= 7; i++) {
         IBlockState iBlockState = StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE;
         if (i == 2 || i == 6) {
            iBlockState = StructureOceanMonumentPieces$Piece.BASE_PRISMARINE;
         }

         this.fillWithBlocks(world, structureBoundingBox, 0, i, 0, 0, i, 7, iBlockState, iBlockState, false);
         this.fillWithBlocks(world, structureBoundingBox, 15, i, 0, 15, i, 7, iBlockState, iBlockState, false);
         this.fillWithBlocks(world, structureBoundingBox, 1, i, 0, 15, i, 0, iBlockState, iBlockState, false);
         this.fillWithBlocks(world, structureBoundingBox, 1, i, 7, 14, i, 7, iBlockState, iBlockState, false);
      }

      this.fillWithBlocks(
         world, structureBoundingBox, 2, 1, 3, 2, 7, 4, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 3, 1, 2, 4, 7, 2, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 3, 1, 5, 4, 7, 5, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 13, 1, 3, 13, 7, 4, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 11, 1, 2, 12, 7, 2, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 11, 1, 5, 12, 7, 5, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 5, 1, 3, 5, 3, 4, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 10, 1, 3, 10, 3, 4, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 5, 7, 2, 10, 7, 5, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 5, 5, 2, 5, 7, 2, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 10, 5, 2, 10, 7, 2, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 5, 5, 5, 5, 7, 5, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 10, 5, 5, 10, 7, 5, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.setBlockState(world, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, 6, 6, 2, structureBoundingBox);
      this.setBlockState(world, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, 9, 6, 2, structureBoundingBox);
      this.setBlockState(world, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, 6, 6, 5, structureBoundingBox);
      this.setBlockState(world, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, 9, 6, 5, structureBoundingBox);
      this.fillWithBlocks(
         world, structureBoundingBox, 5, 4, 3, 6, 4, 4, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 9, 4, 3, 10, 4, 4, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.setBlockState(world, StructureOceanMonumentPieces$Piece.SEA_LANTERN, 5, 4, 2, structureBoundingBox);
      this.setBlockState(world, StructureOceanMonumentPieces$Piece.SEA_LANTERN, 5, 4, 5, structureBoundingBox);
      this.setBlockState(world, StructureOceanMonumentPieces$Piece.SEA_LANTERN, 10, 4, 2, structureBoundingBox);
      this.setBlockState(world, StructureOceanMonumentPieces$Piece.SEA_LANTERN, 10, 4, 5, structureBoundingBox);
      if (structureOceanMonumentPieces$RoomDefinition2.connections[EnumFacing.SOUTH.getIndex()]) {
         this.generateWaterBox(world, structureBoundingBox, 3, 1, 0, 4, 2, 0, false);
      }

      if (structureOceanMonumentPieces$RoomDefinition2.connections[EnumFacing.NORTH.getIndex()]) {
         this.generateWaterBox(world, structureBoundingBox, 3, 1, 7, 4, 2, 7, false);
      }

      if (structureOceanMonumentPieces$RoomDefinition2.connections[EnumFacing.WEST.getIndex()]) {
         this.generateWaterBox(world, structureBoundingBox, 0, 1, 3, 0, 2, 4, false);
      }

      if (structureOceanMonumentPieces$RoomDefinition.connections[EnumFacing.SOUTH.getIndex()]) {
         this.generateWaterBox(world, structureBoundingBox, 11, 1, 0, 12, 2, 0, false);
      }

      if (structureOceanMonumentPieces$RoomDefinition.connections[EnumFacing.NORTH.getIndex()]) {
         this.generateWaterBox(world, structureBoundingBox, 11, 1, 7, 12, 2, 7, false);
      }

      if (structureOceanMonumentPieces$RoomDefinition.connections[EnumFacing.EAST.getIndex()]) {
         this.generateWaterBox(world, structureBoundingBox, 15, 1, 3, 15, 2, 4, false);
      }

      if (structureOceanMonumentPieces$RoomDefinition3.connections[EnumFacing.SOUTH.getIndex()]) {
         this.generateWaterBox(world, structureBoundingBox, 3, 5, 0, 4, 6, 0, false);
      }

      if (structureOceanMonumentPieces$RoomDefinition3.connections[EnumFacing.NORTH.getIndex()]) {
         this.generateWaterBox(world, structureBoundingBox, 3, 5, 7, 4, 6, 7, false);
      }

      if (structureOceanMonumentPieces$RoomDefinition3.connections[EnumFacing.WEST.getIndex()]) {
         this.generateWaterBox(world, structureBoundingBox, 0, 5, 3, 0, 6, 4, false);
      }

      if (structureOceanMonumentPieces$RoomDefinition4.connections[EnumFacing.SOUTH.getIndex()]) {
         this.generateWaterBox(world, structureBoundingBox, 11, 5, 0, 12, 6, 0, false);
      }

      if (structureOceanMonumentPieces$RoomDefinition4.connections[EnumFacing.NORTH.getIndex()]) {
         this.generateWaterBox(world, structureBoundingBox, 11, 5, 7, 12, 6, 7, false);
      }

      if (structureOceanMonumentPieces$RoomDefinition4.connections[EnumFacing.EAST.getIndex()]) {
         this.generateWaterBox(world, structureBoundingBox, 15, 5, 3, 15, 6, 4, false);
      }

      return true;
   }

   public StructureOceanMonumentPiecesDoubleZRoom() {
   }
}
