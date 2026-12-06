package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class StructureOceanMonumentPieces$EntryRoom extends StructureOceanMonumentPieces$Piece {
   public StructureOceanMonumentPieces$EntryRoom() {
   }

   @Override
   public boolean addComponentParts(World world, Random random, StructureBoundingBox structureBoundingBox) {
      this.fillWithBlocks(
         world, structureBoundingBox, 0, 3, 0, 2, 3, 7, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 5, 3, 0, 7, 3, 7, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 0, 2, 0, 1, 2, 7, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 6, 2, 0, 7, 2, 7, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 0, 1, 0, 0, 1, 7, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 7, 1, 0, 7, 1, 7, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 0, 1, 7, 7, 3, 7, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 1, 1, 0, 2, 3, 0, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 5, 1, 0, 6, 3, 0, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      if (this.roomDefinition.connections[EnumFacing.NORTH.getIndex()]) {
         this.generateWaterBox(world, structureBoundingBox, 3, 1, 7, 4, 2, 7, false);
      }

      if (this.roomDefinition.connections[EnumFacing.WEST.getIndex()]) {
         this.generateWaterBox(world, structureBoundingBox, 0, 1, 3, 1, 2, 4, false);
      }

      if (this.roomDefinition.connections[EnumFacing.EAST.getIndex()]) {
         this.generateWaterBox(world, structureBoundingBox, 6, 1, 3, 7, 2, 4, false);
      }

      return true;
   }

   public StructureOceanMonumentPieces$EntryRoom(EnumFacing enumFacing, StructureOceanMonumentPieces$RoomDefinition structureOceanMonumentPieces$RoomDefinition) {
      super(1, enumFacing, structureOceanMonumentPieces$RoomDefinition, 1, 1, 1);
   }
}
