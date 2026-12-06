package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.StructureComponent;
import net.minecraft.world.gen.structure.StructureNetherBridgePieces;

public class StructureNetherBridgePiecesCorridor3 extends StructureNetherBridgePieces.Piece {
   public static StructureNetherBridgePiecesCorridor3 createPiece(List<StructureComponent> list, Random random, int n, int n2, int n3, EnumFacing enumFacing, int n4) {
      StructureBoundingBox structureBoundingBox = StructureBoundingBox.getComponentToAddBoundingBox(n, n2, n3, -1, -7, 0, 5, 14, 10, enumFacing);
      return StructureNetherBridgePieces.Piece.isAboveGround(structureBoundingBox) && StructureComponent.findIntersecting(list, structureBoundingBox) == null
         ? new StructureNetherBridgePiecesCorridor3(n4, random, structureBoundingBox, enumFacing)
         : null;
   }

   public StructureNetherBridgePiecesCorridor3(int componentType, Random random, StructureBoundingBox boundingBox, EnumFacing coordBaseMode) {
      super(componentType);
      this.coordBaseMode = coordBaseMode;
      this.boundingBox = boundingBox;
   }

   @Override
   public boolean addComponentParts(World world, Random random, StructureBoundingBox structureBoundingBox) {
      int n = this.getMetadataWithOffset(Blocks.nether_brick_stairs, 2);

      for (int i = 0; i <= 9; i++) {
         int n2 = Math.max(1, 7 - i);
         int n3 = Math.min(Math.max(n2 + 5, 14 - i), 13);
         int n4 = i;
         this.fillWithBlocks(world, structureBoundingBox, 0, 0, i, 4, n2, i, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 1, n2 + 1, i, 3, n3 - 1, i, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
         if (i <= 6) {
            this.setBlockState(world, Blocks.nether_brick_stairs.getStateFromMeta(n), 1, n2 + 1, i, structureBoundingBox);
            this.setBlockState(world, Blocks.nether_brick_stairs.getStateFromMeta(n), 2, n2 + 1, i, structureBoundingBox);
            this.setBlockState(world, Blocks.nether_brick_stairs.getStateFromMeta(n), 3, n2 + 1, i, structureBoundingBox);
         }

         this.fillWithBlocks(world, structureBoundingBox, 0, n3, i, 4, n3, i, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
         this.fillWithBlocks(
            world, structureBoundingBox, 0, n2 + 1, i, 0, n3 - 1, i, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false
         );
         this.fillWithBlocks(
            world, structureBoundingBox, 4, n2 + 1, i, 4, n3 - 1, i, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false
         );
         if ((i & 1) == 0) {
            this.fillWithBlocks(
               world,
               structureBoundingBox,
               0,
               n2 + 2,
               i,
               0,
               n2 + 3,
               i,
               Blocks.nether_brick_fence.getDefaultState(),
               Blocks.nether_brick_fence.getDefaultState(),
               false
            );
            this.fillWithBlocks(
               world,
               structureBoundingBox,
               4,
               n2 + 2,
               i,
               4,
               n2 + 3,
               i,
               Blocks.nether_brick_fence.getDefaultState(),
               Blocks.nether_brick_fence.getDefaultState(),
               false
            );
         }

         for (int j = 0; j <= 4; j++) {
            this.replaceAirAndLiquidDownwards(world, Blocks.nether_brick.getDefaultState(), j, -1, n4, structureBoundingBox);
         }
      }

      return true;
   }

   @Override
   public void buildComponent(StructureComponent structureComponent, List<StructureComponent> list, Random random) {
      this.getNextComponentNormal((StructureNetherBridgePieces.Start)structureComponent, list, random, 1, 0, true);
   }

   public StructureNetherBridgePiecesCorridor3() {
   }
}
