package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.StructureOceanMonumentPieces$Piece;
import net.minecraft.world.gen.structure.StructureOceanMonumentPieces$RoomDefinition;

public class StructureOceanMonumentPiecesDoubleYZRoom extends StructureOceanMonumentPieces$Piece {
   @Override
   public boolean addComponentParts(World world, Random random, StructureBoundingBox structureBoundingBox) {
      StructureOceanMonumentPieces$RoomDefinition structureOceanMonumentPieces$RoomDefinition = this.roomDefinition.adjacentRooms[EnumFacing.NORTH.getIndex()];
      StructureOceanMonumentPieces$RoomDefinition structureOceanMonumentPieces$RoomDefinition2 = this.roomDefinition;
      StructureOceanMonumentPieces$RoomDefinition structureOceanMonumentPieces$RoomDefinition3 = structureOceanMonumentPieces$RoomDefinition.adjacentRooms[EnumFacing.UP.getIndex()];
      StructureOceanMonumentPieces$RoomDefinition structureOceanMonumentPieces$RoomDefinition4 = structureOceanMonumentPieces$RoomDefinition2.adjacentRooms[EnumFacing.UP.getIndex()];
      if (this.roomDefinition.index / 25 > 0) {
         this.generateDefaultFloor(world, structureBoundingBox, 0, 8, structureOceanMonumentPieces$RoomDefinition.connections[EnumFacing.DOWN.getIndex()]);
         this.generateDefaultFloor(world, structureBoundingBox, 0, 0, structureOceanMonumentPieces$RoomDefinition2.connections[EnumFacing.DOWN.getIndex()]);
      }

      if (structureOceanMonumentPieces$RoomDefinition4.adjacentRooms[EnumFacing.UP.getIndex()] == null) {
         this.fillIfWater(world, structureBoundingBox, 1, 8, 1, 6, 8, 7, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE);
      }

      if (structureOceanMonumentPieces$RoomDefinition3.adjacentRooms[EnumFacing.UP.getIndex()] == null) {
         this.fillIfWater(world, structureBoundingBox, 1, 8, 8, 6, 8, 14, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE);
      }

      for (int i = 1; i <= 7; i++) {
         IBlockState iBlockState = StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE;
         if (i == 2 || i == 6) {
            iBlockState = StructureOceanMonumentPieces$Piece.BASE_PRISMARINE;
         }

         this.fillWithBlocks(world, structureBoundingBox, 0, i, 0, 0, i, 15, iBlockState, iBlockState, false);
         this.fillWithBlocks(world, structureBoundingBox, 7, i, 0, 7, i, 15, iBlockState, iBlockState, false);
         this.fillWithBlocks(world, structureBoundingBox, 1, i, 0, 6, i, 0, iBlockState, iBlockState, false);
         this.fillWithBlocks(world, structureBoundingBox, 1, i, 15, 6, i, 15, iBlockState, iBlockState, false);
      }

      for (int j = 1; j <= 7; j++) {
         IBlockState iBlockState2 = StructureOceanMonumentPieces$Piece.DARK_PRISMARINE;
         if (j == 2 || j == 6) {
            iBlockState2 = StructureOceanMonumentPieces$Piece.SEA_LANTERN;
         }

         this.fillWithBlocks(world, structureBoundingBox, 3, j, 7, 4, j, 8, iBlockState2, iBlockState2, false);
      }

      if (structureOceanMonumentPieces$RoomDefinition2.connections[EnumFacing.SOUTH.getIndex()]) {
         this.generateWaterBox(world, structureBoundingBox, 3, 1, 0, 4, 2, 0, false);
      }

      if (structureOceanMonumentPieces$RoomDefinition2.connections[EnumFacing.EAST.getIndex()]) {
         this.generateWaterBox(world, structureBoundingBox, 7, 1, 3, 7, 2, 4, false);
      }

      if (structureOceanMonumentPieces$RoomDefinition2.connections[EnumFacing.WEST.getIndex()]) {
         this.generateWaterBox(world, structureBoundingBox, 0, 1, 3, 0, 2, 4, false);
      }

      if (structureOceanMonumentPieces$RoomDefinition.connections[EnumFacing.NORTH.getIndex()]) {
         this.generateWaterBox(world, structureBoundingBox, 3, 1, 15, 4, 2, 15, false);
      }

      if (structureOceanMonumentPieces$RoomDefinition.connections[EnumFacing.WEST.getIndex()]) {
         this.generateWaterBox(world, structureBoundingBox, 0, 1, 11, 0, 2, 12, false);
      }

      if (structureOceanMonumentPieces$RoomDefinition.connections[EnumFacing.EAST.getIndex()]) {
         this.generateWaterBox(world, structureBoundingBox, 7, 1, 11, 7, 2, 12, false);
      }

      if (structureOceanMonumentPieces$RoomDefinition4.connections[EnumFacing.SOUTH.getIndex()]) {
         this.generateWaterBox(world, structureBoundingBox, 3, 5, 0, 4, 6, 0, false);
      }

      if (structureOceanMonumentPieces$RoomDefinition4.connections[EnumFacing.EAST.getIndex()]) {
         this.generateWaterBox(world, structureBoundingBox, 7, 5, 3, 7, 6, 4, false);
         this.fillWithBlocks(
            world, structureBoundingBox, 5, 4, 2, 6, 4, 5, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
         );
         this.fillWithBlocks(
            world, structureBoundingBox, 6, 1, 2, 6, 3, 2, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
         );
         this.fillWithBlocks(
            world, structureBoundingBox, 6, 1, 5, 6, 3, 5, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
         );
      }

      if (structureOceanMonumentPieces$RoomDefinition4.connections[EnumFacing.WEST.getIndex()]) {
         this.generateWaterBox(world, structureBoundingBox, 0, 5, 3, 0, 6, 4, false);
         this.fillWithBlocks(
            world, structureBoundingBox, 1, 4, 2, 2, 4, 5, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
         );
         this.fillWithBlocks(
            world, structureBoundingBox, 1, 1, 2, 1, 3, 2, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
         );
         this.fillWithBlocks(
            world, structureBoundingBox, 1, 1, 5, 1, 3, 5, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
         );
      }

      if (structureOceanMonumentPieces$RoomDefinition3.connections[EnumFacing.NORTH.getIndex()]) {
         this.generateWaterBox(world, structureBoundingBox, 3, 5, 15, 4, 6, 15, false);
      }

      if (structureOceanMonumentPieces$RoomDefinition3.connections[EnumFacing.WEST.getIndex()]) {
         this.generateWaterBox(world, structureBoundingBox, 0, 5, 11, 0, 6, 12, false);
         this.fillWithBlocks(
            world, structureBoundingBox, 1, 4, 10, 2, 4, 13, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
         );
         this.fillWithBlocks(
            world, structureBoundingBox, 1, 1, 10, 1, 3, 10, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
         );
         this.fillWithBlocks(
            world, structureBoundingBox, 1, 1, 13, 1, 3, 13, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
         );
      }

      if (structureOceanMonumentPieces$RoomDefinition3.connections[EnumFacing.EAST.getIndex()]) {
         this.generateWaterBox(world, structureBoundingBox, 7, 5, 11, 7, 6, 12, false);
         this.fillWithBlocks(
            world, structureBoundingBox, 5, 4, 10, 6, 4, 13, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
         );
         this.fillWithBlocks(
            world, structureBoundingBox, 6, 1, 10, 6, 3, 10, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
         );
         this.fillWithBlocks(
            world, structureBoundingBox, 6, 1, 13, 6, 3, 13, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
         );
      }

      return true;
   }

   public StructureOceanMonumentPiecesDoubleYZRoom(EnumFacing enumFacing, StructureOceanMonumentPieces$RoomDefinition structureOceanMonumentPieces$RoomDefinition, Random random) {
      super(1, enumFacing, structureOceanMonumentPieces$RoomDefinition, 1, 2, 2);
   }

   public StructureOceanMonumentPiecesDoubleYZRoom() {
   }
}
