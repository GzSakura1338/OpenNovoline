package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.StructureOceanMonumentPieces$Piece;
import net.minecraft.world.gen.structure.StructureOceanMonumentPieces$RoomDefinition;

public class StructureOceanMonumentPiecesDoubleXRoom extends StructureOceanMonumentPieces$Piece {
   public StructureOceanMonumentPiecesDoubleXRoom() {
   }

   @Override
   public boolean addComponentParts(World world, Random random, StructureBoundingBox structureBoundingBox) {
      StructureOceanMonumentPieces$RoomDefinition structureOceanMonumentPieces$RoomDefinition = this.roomDefinition.adjacentRooms[EnumFacing.EAST.getIndex()];
      StructureOceanMonumentPieces$RoomDefinition structureOceanMonumentPieces$RoomDefinition2 = this.roomDefinition;
      if (this.roomDefinition.index / 25 > 0) {
         this.generateDefaultFloor(world, structureBoundingBox, 8, 0, structureOceanMonumentPieces$RoomDefinition.connections[EnumFacing.DOWN.getIndex()]);
         this.generateDefaultFloor(world, structureBoundingBox, 0, 0, structureOceanMonumentPieces$RoomDefinition2.connections[EnumFacing.DOWN.getIndex()]);
      }

      if (structureOceanMonumentPieces$RoomDefinition2.adjacentRooms[EnumFacing.UP.getIndex()] == null) {
         this.fillIfWater(world, structureBoundingBox, 1, 4, 1, 7, 4, 6, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE);
      }

      if (structureOceanMonumentPieces$RoomDefinition.adjacentRooms[EnumFacing.UP.getIndex()] == null) {
         this.fillIfWater(world, structureBoundingBox, 8, 4, 1, 14, 4, 6, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE);
      }

      this.fillWithBlocks(
         world, structureBoundingBox, 0, 3, 0, 0, 3, 7, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 15, 3, 0, 15, 3, 7, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 1, 3, 0, 15, 3, 0, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 1, 3, 7, 14, 3, 7, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 0, 2, 0, 0, 2, 7, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 15, 2, 0, 15, 2, 7, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 1, 2, 0, 15, 2, 0, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 1, 2, 7, 14, 2, 7, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 0, 1, 0, 0, 1, 7, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 15, 1, 0, 15, 1, 7, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 1, 1, 0, 15, 1, 0, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 1, 1, 7, 14, 1, 7, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 5, 1, 0, 10, 1, 4, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 6, 2, 0, 9, 2, 3, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 5, 3, 0, 10, 3, 4, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.setBlockState(world, StructureOceanMonumentPieces$Piece.SEA_LANTERN, 6, 2, 3, structureBoundingBox);
      this.setBlockState(world, StructureOceanMonumentPieces$Piece.SEA_LANTERN, 9, 2, 3, structureBoundingBox);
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

      return true;
   }

   public StructureOceanMonumentPiecesDoubleXRoom(EnumFacing enumFacing, StructureOceanMonumentPieces$RoomDefinition structureOceanMonumentPieces$RoomDefinition, Random random) {
      super(1, enumFacing, structureOceanMonumentPieces$RoomDefinition, 2, 1, 1);
   }
}
