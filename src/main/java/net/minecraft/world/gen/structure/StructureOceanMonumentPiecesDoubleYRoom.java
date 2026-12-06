package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.StructureOceanMonumentPieces$Piece;
import net.minecraft.world.gen.structure.StructureOceanMonumentPieces$RoomDefinition;

public class StructureOceanMonumentPiecesDoubleYRoom extends StructureOceanMonumentPieces$Piece {
   public StructureOceanMonumentPiecesDoubleYRoom() {
   }

   @Override
   public boolean addComponentParts(World world, Random random, StructureBoundingBox structureBoundingBox) {
      if (this.roomDefinition.index / 25 > 0) {
         this.generateDefaultFloor(world, structureBoundingBox, 0, 0, this.roomDefinition.connections[EnumFacing.DOWN.getIndex()]);
      }

      StructureOceanMonumentPieces$RoomDefinition structureOceanMonumentPieces$RoomDefinition = this.roomDefinition.adjacentRooms[EnumFacing.UP.getIndex()];
      if (structureOceanMonumentPieces$RoomDefinition.adjacentRooms[EnumFacing.UP.getIndex()] == null) {
         this.fillIfWater(world, structureBoundingBox, 1, 8, 1, 6, 8, 6, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE);
      }

      this.fillWithBlocks(
         world, structureBoundingBox, 0, 4, 0, 0, 4, 7, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 7, 4, 0, 7, 4, 7, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 1, 4, 0, 6, 4, 0, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 1, 4, 7, 6, 4, 7, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 2, 4, 1, 2, 4, 2, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 1, 4, 2, 1, 4, 2, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 5, 4, 1, 5, 4, 2, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 6, 4, 2, 6, 4, 2, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 2, 4, 5, 2, 4, 6, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 1, 4, 5, 1, 4, 5, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 5, 4, 5, 5, 4, 6, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 6, 4, 5, 6, 4, 5, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      StructureOceanMonumentPieces$RoomDefinition structureOceanMonumentPieces$RoomDefinition2 = this.roomDefinition;

      for (int i = 1; i <= 5; i += 4) {
         int n = 0;
         if (structureOceanMonumentPieces$RoomDefinition2.connections[EnumFacing.SOUTH.getIndex()]) {
            this.fillWithBlocks(
               world,
               structureBoundingBox,
               2,
               i,
               n,
               2,
               i + 2,
               n,
               StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE,
               StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE,
               false
            );
            this.fillWithBlocks(
               world,
               structureBoundingBox,
               5,
               i,
               n,
               5,
               i + 2,
               n,
               StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE,
               StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE,
               false
            );
            this.fillWithBlocks(
               world,
               structureBoundingBox,
               3,
               i + 2,
               n,
               4,
               i + 2,
               n,
               StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE,
               StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE,
               false
            );
         } else {
            this.fillWithBlocks(
               world,
               structureBoundingBox,
               0,
               i,
               n,
               7,
               i + 2,
               n,
               StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE,
               StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE,
               false
            );
            this.fillWithBlocks(
               world,
               structureBoundingBox,
               0,
               i + 1,
               n,
               7,
               i + 1,
               n,
               StructureOceanMonumentPieces$Piece.BASE_PRISMARINE,
               StructureOceanMonumentPieces$Piece.BASE_PRISMARINE,
               false
            );
         }

         n = 7;
         if (structureOceanMonumentPieces$RoomDefinition2.connections[EnumFacing.NORTH.getIndex()]) {
            this.fillWithBlocks(
               world,
               structureBoundingBox,
               2,
               i,
               n,
               2,
               i + 2,
               n,
               StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE,
               StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE,
               false
            );
            this.fillWithBlocks(
               world,
               structureBoundingBox,
               5,
               i,
               n,
               5,
               i + 2,
               n,
               StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE,
               StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE,
               false
            );
            this.fillWithBlocks(
               world,
               structureBoundingBox,
               3,
               i + 2,
               n,
               4,
               i + 2,
               n,
               StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE,
               StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE,
               false
            );
         } else {
            this.fillWithBlocks(
               world,
               structureBoundingBox,
               0,
               i,
               n,
               7,
               i + 2,
               n,
               StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE,
               StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE,
               false
            );
            this.fillWithBlocks(
               world,
               structureBoundingBox,
               0,
               i + 1,
               n,
               7,
               i + 1,
               n,
               StructureOceanMonumentPieces$Piece.BASE_PRISMARINE,
               StructureOceanMonumentPieces$Piece.BASE_PRISMARINE,
               false
            );
         }

         int n2 = 0;
         if (structureOceanMonumentPieces$RoomDefinition2.connections[EnumFacing.WEST.getIndex()]) {
            this.fillWithBlocks(
               world,
               structureBoundingBox,
               n2,
               i,
               2,
               n2,
               i + 2,
               2,
               StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE,
               StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE,
               false
            );
            this.fillWithBlocks(
               world,
               structureBoundingBox,
               n2,
               i,
               5,
               n2,
               i + 2,
               5,
               StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE,
               StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE,
               false
            );
            this.fillWithBlocks(
               world,
               structureBoundingBox,
               n2,
               i + 2,
               3,
               n2,
               i + 2,
               4,
               StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE,
               StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE,
               false
            );
         } else {
            this.fillWithBlocks(
               world,
               structureBoundingBox,
               n2,
               i,
               0,
               n2,
               i + 2,
               7,
               StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE,
               StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE,
               false
            );
            this.fillWithBlocks(
               world,
               structureBoundingBox,
               n2,
               i + 1,
               0,
               n2,
               i + 1,
               7,
               StructureOceanMonumentPieces$Piece.BASE_PRISMARINE,
               StructureOceanMonumentPieces$Piece.BASE_PRISMARINE,
               false
            );
         }

         n2 = 7;
         if (structureOceanMonumentPieces$RoomDefinition2.connections[EnumFacing.EAST.getIndex()]) {
            this.fillWithBlocks(
               world,
               structureBoundingBox,
               n2,
               i,
               2,
               n2,
               i + 2,
               2,
               StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE,
               StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE,
               false
            );
            this.fillWithBlocks(
               world,
               structureBoundingBox,
               n2,
               i,
               5,
               n2,
               i + 2,
               5,
               StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE,
               StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE,
               false
            );
            this.fillWithBlocks(
               world,
               structureBoundingBox,
               n2,
               i + 2,
               3,
               n2,
               i + 2,
               4,
               StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE,
               StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE,
               false
            );
         } else {
            this.fillWithBlocks(
               world,
               structureBoundingBox,
               n2,
               i,
               0,
               n2,
               i + 2,
               7,
               StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE,
               StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE,
               false
            );
            this.fillWithBlocks(
               world,
               structureBoundingBox,
               n2,
               i + 1,
               0,
               n2,
               i + 1,
               7,
               StructureOceanMonumentPieces$Piece.BASE_PRISMARINE,
               StructureOceanMonumentPieces$Piece.BASE_PRISMARINE,
               false
            );
         }

         structureOceanMonumentPieces$RoomDefinition2 = structureOceanMonumentPieces$RoomDefinition;
      }

      return true;
   }

   public StructureOceanMonumentPiecesDoubleYRoom(EnumFacing enumFacing, StructureOceanMonumentPieces$RoomDefinition structureOceanMonumentPieces$RoomDefinition, Random random) {
      super(1, enumFacing, structureOceanMonumentPieces$RoomDefinition, 1, 2, 1);
   }
}
