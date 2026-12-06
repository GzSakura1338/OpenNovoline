package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class StructureOceanMonumentPieces$WingRoom extends StructureOceanMonumentPieces$Piece {
   private int wingType;

   public StructureOceanMonumentPieces$WingRoom(EnumFacing coordBaseMode, StructureBoundingBox boundingBox, int n) {
      super(coordBaseMode, boundingBox);
      this.wingType = n & 1;
   }

   public StructureOceanMonumentPieces$WingRoom() {
   }

   @Override
   public boolean addComponentParts(World world, Random random, StructureBoundingBox structureBoundingBox) {
      if (this.wingType == 0) {
         for (int i = 0; i < 4; i++) {
            this.fillWithBlocks(
               world,
               structureBoundingBox,
               10 - i,
               3 - i,
               20 - i,
               12 + i,
               3 - i,
               20,
               StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE,
               StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE,
               false
            );
         }

         this.fillWithBlocks(
            world, structureBoundingBox, 7, 0, 6, 15, 0, 16, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
         );
         this.fillWithBlocks(
            world, structureBoundingBox, 6, 0, 6, 6, 3, 20, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
         );
         this.fillWithBlocks(
            world, structureBoundingBox, 16, 0, 6, 16, 3, 20, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
         );
         this.fillWithBlocks(
            world, structureBoundingBox, 7, 1, 7, 7, 1, 20, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
         );
         this.fillWithBlocks(
            world, structureBoundingBox, 15, 1, 7, 15, 1, 20, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
         );
         this.fillWithBlocks(
            world, structureBoundingBox, 7, 1, 6, 9, 3, 6, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
         );
         this.fillWithBlocks(
            world, structureBoundingBox, 13, 1, 6, 15, 3, 6, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
         );
         this.fillWithBlocks(
            world, structureBoundingBox, 8, 1, 7, 9, 1, 7, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
         );
         this.fillWithBlocks(
            world, structureBoundingBox, 13, 1, 7, 14, 1, 7, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
         );
         this.fillWithBlocks(
            world, structureBoundingBox, 9, 0, 5, 13, 0, 5, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
         );
         this.fillWithBlocks(
            world, structureBoundingBox, 10, 0, 7, 12, 0, 7, StructureOceanMonumentPieces$Piece.DARK_PRISMARINE, StructureOceanMonumentPieces$Piece.DARK_PRISMARINE, false
         );
         this.fillWithBlocks(
            world, structureBoundingBox, 8, 0, 10, 8, 0, 12, StructureOceanMonumentPieces$Piece.DARK_PRISMARINE, StructureOceanMonumentPieces$Piece.DARK_PRISMARINE, false
         );
         this.fillWithBlocks(
            world, structureBoundingBox, 14, 0, 10, 14, 0, 12, StructureOceanMonumentPieces$Piece.DARK_PRISMARINE, StructureOceanMonumentPieces$Piece.DARK_PRISMARINE, false
         );

         for (int j = 18; j >= 7; j -= 3) {
            this.setBlockState(world, StructureOceanMonumentPieces$Piece.SEA_LANTERN, 6, 3, j, structureBoundingBox);
            this.setBlockState(world, StructureOceanMonumentPieces$Piece.SEA_LANTERN, 16, 3, j, structureBoundingBox);
         }

         this.setBlockState(world, StructureOceanMonumentPieces$Piece.SEA_LANTERN, 10, 0, 10, structureBoundingBox);
         this.setBlockState(world, StructureOceanMonumentPieces$Piece.SEA_LANTERN, 12, 0, 10, structureBoundingBox);
         this.setBlockState(world, StructureOceanMonumentPieces$Piece.SEA_LANTERN, 10, 0, 12, structureBoundingBox);
         this.setBlockState(world, StructureOceanMonumentPieces$Piece.SEA_LANTERN, 12, 0, 12, structureBoundingBox);
         this.setBlockState(world, StructureOceanMonumentPieces$Piece.SEA_LANTERN, 8, 3, 6, structureBoundingBox);
         this.setBlockState(world, StructureOceanMonumentPieces$Piece.SEA_LANTERN, 14, 3, 6, structureBoundingBox);
         this.setBlockState(world, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, 4, 2, 4, structureBoundingBox);
         this.setBlockState(world, StructureOceanMonumentPieces$Piece.SEA_LANTERN, 4, 1, 4, structureBoundingBox);
         this.setBlockState(world, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, 4, 0, 4, structureBoundingBox);
         this.setBlockState(world, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, 18, 2, 4, structureBoundingBox);
         this.setBlockState(world, StructureOceanMonumentPieces$Piece.SEA_LANTERN, 18, 1, 4, structureBoundingBox);
         this.setBlockState(world, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, 18, 0, 4, structureBoundingBox);
         this.setBlockState(world, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, 4, 2, 18, structureBoundingBox);
         this.setBlockState(world, StructureOceanMonumentPieces$Piece.SEA_LANTERN, 4, 1, 18, structureBoundingBox);
         this.setBlockState(world, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, 4, 0, 18, structureBoundingBox);
         this.setBlockState(world, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, 18, 2, 18, structureBoundingBox);
         this.setBlockState(world, StructureOceanMonumentPieces$Piece.SEA_LANTERN, 18, 1, 18, structureBoundingBox);
         this.setBlockState(world, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, 18, 0, 18, structureBoundingBox);
         this.setBlockState(world, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, 9, 7, 20, structureBoundingBox);
         this.setBlockState(world, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, 13, 7, 20, structureBoundingBox);
         this.fillWithBlocks(
            world, structureBoundingBox, 6, 0, 21, 7, 4, 21, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
         );
         this.fillWithBlocks(
            world, structureBoundingBox, 15, 0, 21, 16, 4, 21, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
         );
         this.spawnElderGuardian(world, structureBoundingBox, 11, 2, 16);
      } else if (this.wingType == 1) {
         this.fillWithBlocks(
            world, structureBoundingBox, 9, 3, 18, 13, 3, 20, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
         );
         this.fillWithBlocks(
            world, structureBoundingBox, 9, 0, 18, 9, 2, 18, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
         );
         this.fillWithBlocks(
            world, structureBoundingBox, 13, 0, 18, 13, 2, 18, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
         );
         int n = 9;
         int n2 = 20;
         int n3 = 5;

         for (int k = 0; k < 2; k++) {
            this.setBlockState(world, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, n, n3 + 1, n2, structureBoundingBox);
            this.setBlockState(world, StructureOceanMonumentPieces$Piece.SEA_LANTERN, n, n3, n2, structureBoundingBox);
            this.setBlockState(world, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, n, n3 - 1, n2, structureBoundingBox);
            n = 13;
         }

         this.fillWithBlocks(
            world, structureBoundingBox, 7, 3, 7, 15, 3, 14, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
         );
         n = 10;

         for (int l = 0; l < 2; l++) {
            this.fillWithBlocks(
               world,
               structureBoundingBox,
               n,
               0,
               10,
               n,
               6,
               10,
               StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE,
               StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE,
               false
            );
            this.fillWithBlocks(
               world,
               structureBoundingBox,
               n,
               0,
               12,
               n,
               6,
               12,
               StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE,
               StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE,
               false
            );
            this.setBlockState(world, StructureOceanMonumentPieces$Piece.SEA_LANTERN, n, 0, 10, structureBoundingBox);
            this.setBlockState(world, StructureOceanMonumentPieces$Piece.SEA_LANTERN, n, 0, 12, structureBoundingBox);
            this.setBlockState(world, StructureOceanMonumentPieces$Piece.SEA_LANTERN, n, 4, 10, structureBoundingBox);
            this.setBlockState(world, StructureOceanMonumentPieces$Piece.SEA_LANTERN, n, 4, 12, structureBoundingBox);
            n = 12;
         }

         n = 8;

         for (int m = 0; m < 2; m++) {
            this.fillWithBlocks(
               world,
               structureBoundingBox,
               n,
               0,
               7,
               n,
               2,
               7,
               StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE,
               StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE,
               false
            );
            this.fillWithBlocks(
               world,
               structureBoundingBox,
               n,
               0,
               14,
               n,
               2,
               14,
               StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE,
               StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE,
               false
            );
            n = 14;
         }

         this.fillWithBlocks(
            world, structureBoundingBox, 8, 3, 8, 8, 3, 13, StructureOceanMonumentPieces$Piece.DARK_PRISMARINE, StructureOceanMonumentPieces$Piece.DARK_PRISMARINE, false
         );
         this.fillWithBlocks(
            world, structureBoundingBox, 14, 3, 8, 14, 3, 13, StructureOceanMonumentPieces$Piece.DARK_PRISMARINE, StructureOceanMonumentPieces$Piece.DARK_PRISMARINE, false
         );
         this.spawnElderGuardian(world, structureBoundingBox, 11, 5, 13);
      }

      return true;
   }
}
