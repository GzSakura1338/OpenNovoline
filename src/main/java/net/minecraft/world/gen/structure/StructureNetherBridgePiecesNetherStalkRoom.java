package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.StructureComponent;
import net.minecraft.world.gen.structure.StructureNetherBridgePieces;

public class StructureNetherBridgePiecesNetherStalkRoom extends StructureNetherBridgePieces.Piece {
   public StructureNetherBridgePiecesNetherStalkRoom(int componentType, Random random, StructureBoundingBox boundingBox, EnumFacing coordBaseMode) {
      super(componentType);
      this.coordBaseMode = coordBaseMode;
      this.boundingBox = boundingBox;
   }

   @Override
   public void buildComponent(StructureComponent structureComponent, List<StructureComponent> list, Random random) {
      this.getNextComponentNormal((StructureNetherBridgePieces.Start)structureComponent, list, random, 5, 3, true);
      this.getNextComponentNormal((StructureNetherBridgePieces.Start)structureComponent, list, random, 5, 11, true);
   }

   public static StructureNetherBridgePiecesNetherStalkRoom createPiece(List<StructureComponent> list, Random random, int n, int n2, int n3, EnumFacing enumFacing, int n4) {
      StructureBoundingBox structureBoundingBox = StructureBoundingBox.getComponentToAddBoundingBox(n, n2, n3, -5, -3, 0, 13, 14, 13, enumFacing);
      return StructureNetherBridgePieces.Piece.isAboveGround(structureBoundingBox) && StructureComponent.findIntersecting(list, structureBoundingBox) == null
         ? new StructureNetherBridgePiecesNetherStalkRoom(n4, random, structureBoundingBox, enumFacing)
         : null;
   }

   public StructureNetherBridgePiecesNetherStalkRoom() {
   }

   @Override
   public boolean addComponentParts(World world, Random random, StructureBoundingBox structureBoundingBox) {
      this.fillWithBlocks(world, structureBoundingBox, 0, 3, 0, 12, 4, 12, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 0, 5, 0, 12, 13, 12, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 0, 5, 0, 1, 12, 12, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 11, 5, 0, 12, 12, 12, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 2, 5, 11, 4, 12, 12, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 8, 5, 11, 10, 12, 12, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 5, 9, 11, 7, 12, 12, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 2, 5, 0, 4, 12, 1, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 8, 5, 0, 10, 12, 1, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 5, 9, 0, 7, 12, 1, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 2, 11, 2, 10, 12, 10, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);

      for (int i = 1; i <= 11; i += 2) {
         this.fillWithBlocks(
            world, structureBoundingBox, i, 10, 0, i, 11, 0, Blocks.nether_brick_fence.getDefaultState(), Blocks.nether_brick_fence.getDefaultState(), false
         );
         this.fillWithBlocks(
            world, structureBoundingBox, i, 10, 12, i, 11, 12, Blocks.nether_brick_fence.getDefaultState(), Blocks.nether_brick_fence.getDefaultState(), false
         );
         this.fillWithBlocks(
            world, structureBoundingBox, 0, 10, i, 0, 11, i, Blocks.nether_brick_fence.getDefaultState(), Blocks.nether_brick_fence.getDefaultState(), false
         );
         this.fillWithBlocks(
            world, structureBoundingBox, 12, 10, i, 12, 11, i, Blocks.nether_brick_fence.getDefaultState(), Blocks.nether_brick_fence.getDefaultState(), false
         );
         this.setBlockState(world, Blocks.nether_brick.getDefaultState(), i, 13, 0, structureBoundingBox);
         this.setBlockState(world, Blocks.nether_brick.getDefaultState(), i, 13, 12, structureBoundingBox);
         this.setBlockState(world, Blocks.nether_brick.getDefaultState(), 0, 13, i, structureBoundingBox);
         this.setBlockState(world, Blocks.nether_brick.getDefaultState(), 12, 13, i, structureBoundingBox);
         this.setBlockState(world, Blocks.nether_brick_fence.getDefaultState(), i + 1, 13, 0, structureBoundingBox);
         this.setBlockState(world, Blocks.nether_brick_fence.getDefaultState(), i + 1, 13, 12, structureBoundingBox);
         this.setBlockState(world, Blocks.nether_brick_fence.getDefaultState(), 0, 13, i + 1, structureBoundingBox);
         this.setBlockState(world, Blocks.nether_brick_fence.getDefaultState(), 12, 13, i + 1, structureBoundingBox);
      }

      this.setBlockState(world, Blocks.nether_brick_fence.getDefaultState(), 0, 13, 0, structureBoundingBox);
      this.setBlockState(world, Blocks.nether_brick_fence.getDefaultState(), 0, 13, 12, structureBoundingBox);
      this.setBlockState(world, Blocks.nether_brick_fence.getDefaultState(), 0, 13, 0, structureBoundingBox);
      this.setBlockState(world, Blocks.nether_brick_fence.getDefaultState(), 12, 13, 0, structureBoundingBox);

      for (int j = 3; j <= 9; j += 2) {
         this.fillWithBlocks(
            world, structureBoundingBox, 1, 7, j, 1, 8, j, Blocks.nether_brick_fence.getDefaultState(), Blocks.nether_brick_fence.getDefaultState(), false
         );
         this.fillWithBlocks(
            world, structureBoundingBox, 11, 7, j, 11, 8, j, Blocks.nether_brick_fence.getDefaultState(), Blocks.nether_brick_fence.getDefaultState(), false
         );
      }

      int n = this.getMetadataWithOffset(Blocks.nether_brick_stairs, 3);

      for (int k = 0; k <= 6; k++) {
         int n2 = k + 4;

         for (int l = 5; l <= 7; l++) {
            this.setBlockState(world, Blocks.nether_brick_stairs.getStateFromMeta(n), l, 5 + k, n2, structureBoundingBox);
         }

         if (n2 >= 5 && n2 <= 8) {
            this.fillWithBlocks(world, structureBoundingBox, 5, 5, n2, 7, k + 4, n2, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
         } else if (n2 >= 9 && n2 <= 10) {
            this.fillWithBlocks(world, structureBoundingBox, 5, 8, n2, 7, k + 4, n2, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
         }

         if (k >= 1) {
            this.fillWithBlocks(world, structureBoundingBox, 5, 6 + k, n2, 7, 9 + k, n2, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
         }
      }

      for (int m = 5; m <= 7; m++) {
         this.setBlockState(world, Blocks.nether_brick_stairs.getStateFromMeta(n), m, 12, 11, structureBoundingBox);
      }

      this.fillWithBlocks(world, structureBoundingBox, 5, 6, 7, 5, 7, 7, Blocks.nether_brick_fence.getDefaultState(), Blocks.nether_brick_fence.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 7, 6, 7, 7, 7, 7, Blocks.nether_brick_fence.getDefaultState(), Blocks.nether_brick_fence.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 5, 13, 12, 7, 13, 12, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 2, 5, 2, 3, 5, 3, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 2, 5, 9, 3, 5, 10, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 2, 5, 4, 2, 5, 8, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 9, 5, 2, 10, 5, 3, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 9, 5, 9, 10, 5, 10, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 10, 5, 4, 10, 5, 8, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
      int n3 = this.getMetadataWithOffset(Blocks.nether_brick_stairs, 0);
      int n4 = this.getMetadataWithOffset(Blocks.nether_brick_stairs, 1);
      this.setBlockState(world, Blocks.nether_brick_stairs.getStateFromMeta(n4), 4, 5, 2, structureBoundingBox);
      this.setBlockState(world, Blocks.nether_brick_stairs.getStateFromMeta(n4), 4, 5, 3, structureBoundingBox);
      this.setBlockState(world, Blocks.nether_brick_stairs.getStateFromMeta(n4), 4, 5, 9, structureBoundingBox);
      this.setBlockState(world, Blocks.nether_brick_stairs.getStateFromMeta(n4), 4, 5, 10, structureBoundingBox);
      this.setBlockState(world, Blocks.nether_brick_stairs.getStateFromMeta(n3), 8, 5, 2, structureBoundingBox);
      this.setBlockState(world, Blocks.nether_brick_stairs.getStateFromMeta(n3), 8, 5, 3, structureBoundingBox);
      this.setBlockState(world, Blocks.nether_brick_stairs.getStateFromMeta(n3), 8, 5, 9, structureBoundingBox);
      this.setBlockState(world, Blocks.nether_brick_stairs.getStateFromMeta(n3), 8, 5, 10, structureBoundingBox);
      this.fillWithBlocks(world, structureBoundingBox, 3, 4, 4, 4, 4, 8, Blocks.soul_sand.getDefaultState(), Blocks.soul_sand.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 8, 4, 4, 9, 4, 8, Blocks.soul_sand.getDefaultState(), Blocks.soul_sand.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 3, 5, 4, 4, 5, 8, Blocks.nether_wart.getDefaultState(), Blocks.nether_wart.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 8, 5, 4, 9, 5, 8, Blocks.nether_wart.getDefaultState(), Blocks.nether_wart.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 4, 2, 0, 8, 2, 12, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 0, 2, 4, 12, 2, 8, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 4, 0, 0, 8, 1, 3, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 4, 0, 9, 8, 1, 12, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 0, 0, 4, 3, 1, 8, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 9, 0, 4, 12, 1, 8, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);

      for (int index = 4; index <= 8; index++) {
         for (int index2 = 0; index2 <= 2; index2++) {
            this.replaceAirAndLiquidDownwards(world, Blocks.nether_brick.getDefaultState(), index, -1, index2, structureBoundingBox);
            this.replaceAirAndLiquidDownwards(world, Blocks.nether_brick.getDefaultState(), index, -1, 12 - index2, structureBoundingBox);
         }
      }

      for (int index3 = 0; index3 <= 2; index3++) {
         for (int index4 = 4; index4 <= 8; index4++) {
            this.replaceAirAndLiquidDownwards(world, Blocks.nether_brick.getDefaultState(), index3, -1, index4, structureBoundingBox);
            this.replaceAirAndLiquidDownwards(world, Blocks.nether_brick.getDefaultState(), 12 - index3, -1, index4, structureBoundingBox);
         }
      }

      return true;
   }
}
