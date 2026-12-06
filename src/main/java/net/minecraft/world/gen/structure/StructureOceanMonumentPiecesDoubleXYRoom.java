package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.StructureOceanMonumentPieces$Piece;
import net.minecraft.world.gen.structure.StructureOceanMonumentPieces$RoomDefinition;

public class StructureOceanMonumentPiecesDoubleXYRoom extends StructureOceanMonumentPieces$Piece {
   public StructureOceanMonumentPiecesDoubleXYRoom() {
   }

   @Override
   public boolean addComponentParts(World world, Random random, StructureBoundingBox structureBoundingBox) {
      StructureOceanMonumentPieces$RoomDefinition structureOceanMonumentPieces$RoomDefinition = this.roomDefinition.adjacentRooms[EnumFacing.NORTH.getIndex()];
      StructureOceanMonumentPieces$RoomDefinition structureOceanMonumentPieces$RoomDefinition2 = this.roomDefinition;
      if (this.roomDefinition.index / 25 > 0) {
         this.generateDefaultFloor(world, structureBoundingBox, 0, 8, structureOceanMonumentPieces$RoomDefinition.connections[EnumFacing.DOWN.getIndex()]);
         this.generateDefaultFloor(world, structureBoundingBox, 0, 0, structureOceanMonumentPieces$RoomDefinition2.connections[EnumFacing.DOWN.getIndex()]);
      }

      if (structureOceanMonumentPieces$RoomDefinition2.adjacentRooms[EnumFacing.UP.getIndex()] == null) {
         this.fillIfWater(world, structureBoundingBox, 1, 4, 1, 6, 4, 7, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE);
      }

      if (structureOceanMonumentPieces$RoomDefinition.adjacentRooms[EnumFacing.UP.getIndex()] == null) {
         this.fillIfWater(world, structureBoundingBox, 1, 4, 8, 6, 4, 14, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE);
      }

      this.fillWithBlocks(
         world, structureBoundingBox, 0, 3, 0, 0, 3, 15, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 7, 3, 0, 7, 3, 15, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 1, 3, 0, 7, 3, 0, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 1, 3, 15, 6, 3, 15, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 0, 2, 0, 0, 2, 15, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 7, 2, 0, 7, 2, 15, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 1, 2, 0, 7, 2, 0, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 1, 2, 15, 6, 2, 15, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 0, 1, 0, 0, 1, 15, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 7, 1, 0, 7, 1, 15, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 1, 1, 0, 7, 1, 0, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 1, 1, 15, 6, 1, 15, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 1, 1, 1, 1, 1, 2, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 6, 1, 1, 6, 1, 2, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 1, 3, 1, 1, 3, 2, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 6, 3, 1, 6, 3, 2, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 1, 1, 13, 1, 1, 14, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 6, 1, 13, 6, 1, 14, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 1, 3, 13, 1, 3, 14, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 6, 3, 13, 6, 3, 14, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 2, 1, 6, 2, 3, 6, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 5, 1, 6, 5, 3, 6, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 2, 1, 9, 2, 3, 9, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 5, 1, 9, 5, 3, 9, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 3, 2, 6, 4, 2, 6, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 3, 2, 9, 4, 2, 9, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 2, 2, 7, 2, 2, 8, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 5, 2, 7, 5, 2, 8, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.setBlockState(world, StructureOceanMonumentPieces$Piece.SEA_LANTERN, 2, 2, 5, structureBoundingBox);
      this.setBlockState(world, StructureOceanMonumentPieces$Piece.SEA_LANTERN, 5, 2, 5, structureBoundingBox);
      this.setBlockState(world, StructureOceanMonumentPieces$Piece.SEA_LANTERN, 2, 2, 10, structureBoundingBox);
      this.setBlockState(world, StructureOceanMonumentPieces$Piece.SEA_LANTERN, 5, 2, 10, structureBoundingBox);
      this.setBlockState(world, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, 2, 3, 5, structureBoundingBox);
      this.setBlockState(world, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, 5, 3, 5, structureBoundingBox);
      this.setBlockState(world, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, 2, 3, 10, structureBoundingBox);
      this.setBlockState(world, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, 5, 3, 10, structureBoundingBox);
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

      return true;
   }

   public StructureOceanMonumentPiecesDoubleXYRoom(EnumFacing enumFacing, StructureOceanMonumentPieces$RoomDefinition structureOceanMonumentPieces$RoomDefinition, Random random) {
      super(1, enumFacing, structureOceanMonumentPieces$RoomDefinition, 1, 1, 2);
   }
}
