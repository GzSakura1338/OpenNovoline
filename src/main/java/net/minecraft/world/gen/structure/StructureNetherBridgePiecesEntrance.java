package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.StructureComponent;
import net.minecraft.world.gen.structure.StructureNetherBridgePieces;

public class StructureNetherBridgePiecesEntrance extends StructureNetherBridgePieces.Piece {
   public StructureNetherBridgePiecesEntrance(int componentType, Random random, StructureBoundingBox boundingBox, EnumFacing coordBaseMode) {
      super(componentType);
      this.coordBaseMode = coordBaseMode;
      this.boundingBox = boundingBox;
   }

   public static StructureNetherBridgePiecesEntrance createPiece(List<StructureComponent> list, Random random, int n, int n2, int n3, EnumFacing enumFacing, int n4) {
      StructureBoundingBox structureBoundingBox = StructureBoundingBox.getComponentToAddBoundingBox(n, n2, n3, -5, -3, 0, 13, 14, 13, enumFacing);
      return StructureNetherBridgePieces.Piece.isAboveGround(structureBoundingBox) && StructureComponent.findIntersecting(list, structureBoundingBox) == null
         ? new StructureNetherBridgePiecesEntrance(n4, random, structureBoundingBox, enumFacing)
         : null;
   }

   public StructureNetherBridgePiecesEntrance() {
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
      this.fillWithBlocks(world, structureBoundingBox, 5, 8, 0, 7, 8, 0, Blocks.nether_brick_fence.getDefaultState(), Blocks.nether_brick_fence.getDefaultState(), false);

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

      this.fillWithBlocks(world, structureBoundingBox, 4, 2, 0, 8, 2, 12, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 0, 2, 4, 12, 2, 8, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 4, 0, 0, 8, 1, 3, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 4, 0, 9, 8, 1, 12, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 0, 0, 4, 3, 1, 8, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 9, 0, 4, 12, 1, 8, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);

      for (int k = 4; k <= 8; k++) {
         for (int l = 0; l <= 2; l++) {
            this.replaceAirAndLiquidDownwards(world, Blocks.nether_brick.getDefaultState(), k, -1, l, structureBoundingBox);
            this.replaceAirAndLiquidDownwards(world, Blocks.nether_brick.getDefaultState(), k, -1, 12 - l, structureBoundingBox);
         }
      }

      for (int m = 0; m <= 2; m++) {
         for (int index = 4; index <= 8; index++) {
            this.replaceAirAndLiquidDownwards(world, Blocks.nether_brick.getDefaultState(), m, -1, index, structureBoundingBox);
            this.replaceAirAndLiquidDownwards(world, Blocks.nether_brick.getDefaultState(), 12 - m, -1, index, structureBoundingBox);
         }
      }

      this.fillWithBlocks(world, structureBoundingBox, 5, 5, 5, 7, 5, 7, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 6, 1, 6, 6, 4, 6, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
      this.setBlockState(world, Blocks.nether_brick.getDefaultState(), 6, 0, 6, structureBoundingBox);
      this.setBlockState(world, Blocks.flowing_lava.getDefaultState(), 6, 5, 6, structureBoundingBox);
      BlockPos blockPos = new BlockPos(this.getXWithOffset(6, 6), this.getYWithOffset(5), this.getZWithOffset(6, 6));
      if (structureBoundingBox.isVecInside(blockPos)) {
         world.forceBlockUpdateTick(Blocks.flowing_lava, blockPos, random);
      }

      return true;
   }

   @Override
   public void buildComponent(StructureComponent structureComponent, List<StructureComponent> list, Random random) {
      this.getNextComponentNormal((StructureNetherBridgePieces.Start)structureComponent, list, random, 5, 3, true);
   }
}
