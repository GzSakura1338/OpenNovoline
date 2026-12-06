package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.StructureOceanMonumentPieces$Piece;
import net.minecraft.world.gen.structure.StructureOceanMonumentPieces$RoomDefinition;

public class StructureOceanMonumentPiecesSimpleTopRoom extends StructureOceanMonumentPieces$Piece {
   public StructureOceanMonumentPiecesSimpleTopRoom(EnumFacing enumFacing, StructureOceanMonumentPieces$RoomDefinition structureOceanMonumentPieces$RoomDefinition, Random random) {
      super(1, enumFacing, structureOceanMonumentPieces$RoomDefinition, 1, 1, 1);
   }

   @Override
   public boolean addComponentParts(World world, Random random, StructureBoundingBox structureBoundingBox) {
      if (this.roomDefinition.index / 25 > 0) {
         this.generateDefaultFloor(world, structureBoundingBox, 0, 0, this.roomDefinition.connections[EnumFacing.DOWN.getIndex()]);
      }

      if (this.roomDefinition.adjacentRooms[EnumFacing.UP.getIndex()] == null) {
         this.fillIfWater(world, structureBoundingBox, 1, 4, 1, 6, 4, 6, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE);
      }

      for (int i = 1; i <= 6; i++) {
         for (int j = 1; j <= 6; j++) {
            if (random.nextInt(3) != 0) {
               int n = 2 + (random.nextInt(4) == 0 ? 0 : 1);
               this.fillWithBlocks(world, structureBoundingBox, i, n, j, i, 3, j, Blocks.sponge.getStateFromMeta(1), Blocks.sponge.getStateFromMeta(1), false);
            }
         }
      }

      this.fillWithBlocks(
         world, structureBoundingBox, 0, 1, 0, 0, 1, 7, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 7, 1, 0, 7, 1, 7, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 1, 1, 0, 6, 1, 0, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 1, 1, 7, 6, 1, 7, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 0, 2, 0, 0, 2, 7, StructureOceanMonumentPieces$Piece.DARK_PRISMARINE, StructureOceanMonumentPieces$Piece.DARK_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 7, 2, 0, 7, 2, 7, StructureOceanMonumentPieces$Piece.DARK_PRISMARINE, StructureOceanMonumentPieces$Piece.DARK_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 1, 2, 0, 6, 2, 0, StructureOceanMonumentPieces$Piece.DARK_PRISMARINE, StructureOceanMonumentPieces$Piece.DARK_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 1, 2, 7, 6, 2, 7, StructureOceanMonumentPieces$Piece.DARK_PRISMARINE, StructureOceanMonumentPieces$Piece.DARK_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 0, 3, 0, 0, 3, 7, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 7, 3, 0, 7, 3, 7, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 1, 3, 0, 6, 3, 0, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 1, 3, 7, 6, 3, 7, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 0, 1, 3, 0, 2, 4, StructureOceanMonumentPieces$Piece.DARK_PRISMARINE, StructureOceanMonumentPieces$Piece.DARK_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 7, 1, 3, 7, 2, 4, StructureOceanMonumentPieces$Piece.DARK_PRISMARINE, StructureOceanMonumentPieces$Piece.DARK_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 3, 1, 0, 4, 2, 0, StructureOceanMonumentPieces$Piece.DARK_PRISMARINE, StructureOceanMonumentPieces$Piece.DARK_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 3, 1, 7, 4, 2, 7, StructureOceanMonumentPieces$Piece.DARK_PRISMARINE, StructureOceanMonumentPieces$Piece.DARK_PRISMARINE, false
      );
      if (this.roomDefinition.connections[EnumFacing.SOUTH.getIndex()]) {
         this.generateWaterBox(world, structureBoundingBox, 3, 1, 0, 4, 2, 0, false);
      }

      return true;
   }

   public StructureOceanMonumentPiecesSimpleTopRoom() {
   }
}
