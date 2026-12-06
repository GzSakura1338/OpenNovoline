package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class StructureOceanMonumentPieces$MonumentCoreRoom extends StructureOceanMonumentPieces$Piece {
   public StructureOceanMonumentPieces$MonumentCoreRoom(EnumFacing enumFacing, StructureOceanMonumentPieces$RoomDefinition structureOceanMonumentPieces$RoomDefinition, Random random) {
      super(1, enumFacing, structureOceanMonumentPieces$RoomDefinition, 2, 2, 2);
   }

   public StructureOceanMonumentPieces$MonumentCoreRoom() {
   }

   @Override
   public boolean addComponentParts(World world, Random random, StructureBoundingBox structureBoundingBox) {
      this.fillIfWater(world, structureBoundingBox, 1, 8, 0, 14, 8, 14, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE);
      int n = 7;
      IBlockState iBlockState = StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE;
      this.fillWithBlocks(world, structureBoundingBox, 0, n, 0, 0, n, 15, iBlockState, iBlockState, false);
      this.fillWithBlocks(world, structureBoundingBox, 15, n, 0, 15, n, 15, iBlockState, iBlockState, false);
      this.fillWithBlocks(world, structureBoundingBox, 1, n, 0, 15, n, 0, iBlockState, iBlockState, false);
      this.fillWithBlocks(world, structureBoundingBox, 1, n, 15, 14, n, 15, iBlockState, iBlockState, false);

      for (int i = 1; i <= 6; i++) {
         iBlockState = StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE;
         if (i == 2 || i == 6) {
            iBlockState = StructureOceanMonumentPieces$Piece.BASE_PRISMARINE;
         }

         for (int j = 0; j <= 15; j += 15) {
            this.fillWithBlocks(world, structureBoundingBox, j, i, 0, j, i, 1, iBlockState, iBlockState, false);
            this.fillWithBlocks(world, structureBoundingBox, j, i, 6, j, i, 9, iBlockState, iBlockState, false);
            this.fillWithBlocks(world, structureBoundingBox, j, i, 14, j, i, 15, iBlockState, iBlockState, false);
         }

         this.fillWithBlocks(world, structureBoundingBox, 1, i, 0, 1, i, 0, iBlockState, iBlockState, false);
         this.fillWithBlocks(world, structureBoundingBox, 6, i, 0, 9, i, 0, iBlockState, iBlockState, false);
         this.fillWithBlocks(world, structureBoundingBox, 14, i, 0, 14, i, 0, iBlockState, iBlockState, false);
         this.fillWithBlocks(world, structureBoundingBox, 1, i, 15, 14, i, 15, iBlockState, iBlockState, false);
      }

      this.fillWithBlocks(
         world, structureBoundingBox, 6, 3, 6, 9, 6, 9, StructureOceanMonumentPieces$Piece.DARK_PRISMARINE, StructureOceanMonumentPieces$Piece.DARK_PRISMARINE, false
      );
      this.fillWithBlocks(world, structureBoundingBox, 7, 4, 7, 8, 5, 8, Blocks.gold_block.getDefaultState(), Blocks.gold_block.getDefaultState(), false);

      for (int k = 3; k <= 6; k += 3) {
         for (int l = 6; l <= 9; l += 3) {
            this.setBlockState(world, StructureOceanMonumentPieces$Piece.SEA_LANTERN, l, k, 6, structureBoundingBox);
            this.setBlockState(world, StructureOceanMonumentPieces$Piece.SEA_LANTERN, l, k, 9, structureBoundingBox);
         }
      }

      this.fillWithBlocks(
         world, structureBoundingBox, 5, 1, 6, 5, 2, 6, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 5, 1, 9, 5, 2, 9, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 10, 1, 6, 10, 2, 6, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 10, 1, 9, 10, 2, 9, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 6, 1, 5, 6, 2, 5, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 9, 1, 5, 9, 2, 5, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 6, 1, 10, 6, 2, 10, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 9, 1, 10, 9, 2, 10, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 5, 2, 5, 5, 6, 5, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 5, 2, 10, 5, 6, 10, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 10, 2, 5, 10, 6, 5, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 10, 2, 10, 10, 6, 10, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 5, 7, 1, 5, 7, 6, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 10, 7, 1, 10, 7, 6, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 5, 7, 9, 5, 7, 14, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 10, 7, 9, 10, 7, 14, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 1, 7, 5, 6, 7, 5, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 1, 7, 10, 6, 7, 10, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 9, 7, 5, 14, 7, 5, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 9, 7, 10, 14, 7, 10, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 2, 1, 2, 2, 1, 3, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 3, 1, 2, 3, 1, 2, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 13, 1, 2, 13, 1, 3, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 12, 1, 2, 12, 1, 2, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 2, 1, 12, 2, 1, 13, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 3, 1, 13, 3, 1, 13, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 13, 1, 12, 13, 1, 13, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 12, 1, 13, 12, 1, 13, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      return true;
   }
}
