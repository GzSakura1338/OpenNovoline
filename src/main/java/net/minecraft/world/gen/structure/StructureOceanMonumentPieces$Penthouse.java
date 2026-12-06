package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class StructureOceanMonumentPieces$Penthouse extends StructureOceanMonumentPieces$Piece {
   public StructureOceanMonumentPieces$Penthouse() {
   }

   @Override
   public boolean addComponentParts(World world, Random random, StructureBoundingBox structureBoundingBox) {
      this.fillWithBlocks(
         world, structureBoundingBox, 2, -1, 2, 11, -1, 11, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 0, -1, 0, 1, -1, 11, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 12, -1, 0, 13, -1, 11, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 2, -1, 0, 11, -1, 1, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 2, -1, 12, 11, -1, 13, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 0, 0, 0, 0, 0, 13, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 13, 0, 0, 13, 0, 13, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 1, 0, 0, 12, 0, 0, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 1, 0, 13, 12, 0, 13, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );

      for (int i = 2; i <= 11; i += 3) {
         this.setBlockState(world, StructureOceanMonumentPieces$Piece.SEA_LANTERN, 0, 0, i, structureBoundingBox);
         this.setBlockState(world, StructureOceanMonumentPieces$Piece.SEA_LANTERN, 13, 0, i, structureBoundingBox);
         this.setBlockState(world, StructureOceanMonumentPieces$Piece.SEA_LANTERN, i, 0, 0, structureBoundingBox);
      }

      this.fillWithBlocks(
         world, structureBoundingBox, 2, 0, 3, 4, 0, 9, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 9, 0, 3, 11, 0, 9, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 4, 0, 9, 9, 0, 11, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.setBlockState(world, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, 5, 0, 8, structureBoundingBox);
      this.setBlockState(world, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, 8, 0, 8, structureBoundingBox);
      this.setBlockState(world, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, 10, 0, 10, structureBoundingBox);
      this.setBlockState(world, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, 3, 0, 10, structureBoundingBox);
      this.fillWithBlocks(
         world, structureBoundingBox, 3, 0, 3, 3, 0, 7, StructureOceanMonumentPieces$Piece.DARK_PRISMARINE, StructureOceanMonumentPieces$Piece.DARK_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 10, 0, 3, 10, 0, 7, StructureOceanMonumentPieces$Piece.DARK_PRISMARINE, StructureOceanMonumentPieces$Piece.DARK_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 6, 0, 10, 7, 0, 10, StructureOceanMonumentPieces$Piece.DARK_PRISMARINE, StructureOceanMonumentPieces$Piece.DARK_PRISMARINE, false
      );
      int n = 3;

      for (int j = 0; j < 2; j++) {
         for (int k = 2; k <= 8; k += 3) {
            this.fillWithBlocks(
               world,
               structureBoundingBox,
               n,
               0,
               k,
               n,
               2,
               k,
               StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE,
               StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE,
               false
            );
         }

         n = 10;
      }

      this.fillWithBlocks(
         world, structureBoundingBox, 5, 0, 10, 5, 2, 10, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 8, 0, 10, 8, 2, 10, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
      );
      this.fillWithBlocks(
         world, structureBoundingBox, 6, -1, 7, 7, -1, 8, StructureOceanMonumentPieces$Piece.DARK_PRISMARINE, StructureOceanMonumentPieces$Piece.DARK_PRISMARINE, false
      );
      this.generateWaterBox(world, structureBoundingBox, 6, -1, 3, 7, -1, 4, false);
      this.spawnElderGuardian(world, structureBoundingBox, 6, 1, 6);
      return true;
   }

   public StructureOceanMonumentPieces$Penthouse(EnumFacing coordBaseMode, StructureBoundingBox boundingBox) {
      super(coordBaseMode, boundingBox);
   }
}
