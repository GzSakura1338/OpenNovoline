package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.BlockTorch;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.StructureComponent;
import net.minecraft.world.gen.structure.StructureVillagePieces;

public class StructureVillagePiecesHall extends StructureVillagePieces.Village {
   public static StructureVillagePiecesHall createComponent(
      StructureVillagePieces.Start start, List<StructureComponent> list, Random random, int n, int n2, int n3, EnumFacing enumFacing, int n4
   ) {
      StructureBoundingBox structureBoundingBox = StructureBoundingBox.getComponentToAddBoundingBox(n, n2, n3, 0, 0, 0, 9, 7, 11, enumFacing);
      return StructureVillagePieces.Village.canVillageGoDeeper(structureBoundingBox) && StructureComponent.findIntersecting(list, structureBoundingBox) == null
         ? new StructureVillagePiecesHall(start, n4, random, structureBoundingBox, enumFacing)
         : null;
   }

   public StructureVillagePiecesHall(StructureVillagePieces.Start start, int componentType, Random random, StructureBoundingBox boundingBox, EnumFacing coordBaseMode) {
      super(start, componentType);
      this.coordBaseMode = coordBaseMode;
      this.boundingBox = boundingBox;
   }

   @Override
   public boolean addComponentParts(World world, Random random, StructureBoundingBox structureBoundingBox) {
      if (this.averageGroundLevel < 0) {
         this.averageGroundLevel = this.getAverageGroundLevel(world, structureBoundingBox);
         if (this.averageGroundLevel < 0) {
            return true;
         }

         this.boundingBox.offset(0, this.averageGroundLevel - this.boundingBox.maxY + 7 - 1, 0);
      }

      this.fillWithBlocks(world, structureBoundingBox, 1, 1, 1, 7, 4, 4, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 2, 1, 6, 8, 4, 10, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 2, 0, 6, 8, 0, 10, Blocks.dirt.getDefaultState(), Blocks.dirt.getDefaultState(), false);
      this.setBlockState(world, Blocks.cobblestone.getDefaultState(), 6, 0, 6, structureBoundingBox);
      this.fillWithBlocks(world, structureBoundingBox, 2, 1, 6, 2, 1, 10, Blocks.oak_fence.getDefaultState(), Blocks.oak_fence.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 8, 1, 6, 8, 1, 10, Blocks.oak_fence.getDefaultState(), Blocks.oak_fence.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 3, 1, 10, 7, 1, 10, Blocks.oak_fence.getDefaultState(), Blocks.oak_fence.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 1, 0, 1, 7, 0, 4, Blocks.planks.getDefaultState(), Blocks.planks.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 0, 0, 0, 0, 3, 5, Blocks.cobblestone.getDefaultState(), Blocks.cobblestone.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 8, 0, 0, 8, 3, 5, Blocks.cobblestone.getDefaultState(), Blocks.cobblestone.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 1, 0, 0, 7, 1, 0, Blocks.cobblestone.getDefaultState(), Blocks.cobblestone.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 1, 0, 5, 7, 1, 5, Blocks.cobblestone.getDefaultState(), Blocks.cobblestone.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 1, 2, 0, 7, 3, 0, Blocks.planks.getDefaultState(), Blocks.planks.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 1, 2, 5, 7, 3, 5, Blocks.planks.getDefaultState(), Blocks.planks.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 0, 4, 1, 8, 4, 1, Blocks.planks.getDefaultState(), Blocks.planks.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 0, 4, 4, 8, 4, 4, Blocks.planks.getDefaultState(), Blocks.planks.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 0, 5, 2, 8, 5, 3, Blocks.planks.getDefaultState(), Blocks.planks.getDefaultState(), false);
      this.setBlockState(world, Blocks.planks.getDefaultState(), 0, 4, 2, structureBoundingBox);
      this.setBlockState(world, Blocks.planks.getDefaultState(), 0, 4, 3, structureBoundingBox);
      this.setBlockState(world, Blocks.planks.getDefaultState(), 8, 4, 2, structureBoundingBox);
      this.setBlockState(world, Blocks.planks.getDefaultState(), 8, 4, 3, structureBoundingBox);
      int n = this.getMetadataWithOffset(Blocks.oak_stairs, 3);
      int n2 = this.getMetadataWithOffset(Blocks.oak_stairs, 2);

      for (int i = -1; i <= 2; i++) {
         for (int j = 0; j <= 8; j++) {
            this.setBlockState(world, Blocks.oak_stairs.getStateFromMeta(n), j, 4 + i, i, structureBoundingBox);
            this.setBlockState(world, Blocks.oak_stairs.getStateFromMeta(n2), j, 4 + i, 5 - i, structureBoundingBox);
         }
      }

      this.setBlockState(world, Blocks.log.getDefaultState(), 0, 2, 1, structureBoundingBox);
      this.setBlockState(world, Blocks.log.getDefaultState(), 0, 2, 4, structureBoundingBox);
      this.setBlockState(world, Blocks.log.getDefaultState(), 8, 2, 1, structureBoundingBox);
      this.setBlockState(world, Blocks.log.getDefaultState(), 8, 2, 4, structureBoundingBox);
      this.setBlockState(world, Blocks.glass_pane.getDefaultState(), 0, 2, 2, structureBoundingBox);
      this.setBlockState(world, Blocks.glass_pane.getDefaultState(), 0, 2, 3, structureBoundingBox);
      this.setBlockState(world, Blocks.glass_pane.getDefaultState(), 8, 2, 2, structureBoundingBox);
      this.setBlockState(world, Blocks.glass_pane.getDefaultState(), 8, 2, 3, structureBoundingBox);
      this.setBlockState(world, Blocks.glass_pane.getDefaultState(), 2, 2, 5, structureBoundingBox);
      this.setBlockState(world, Blocks.glass_pane.getDefaultState(), 3, 2, 5, structureBoundingBox);
      this.setBlockState(world, Blocks.glass_pane.getDefaultState(), 5, 2, 0, structureBoundingBox);
      this.setBlockState(world, Blocks.glass_pane.getDefaultState(), 6, 2, 5, structureBoundingBox);
      this.setBlockState(world, Blocks.oak_fence.getDefaultState(), 2, 1, 3, structureBoundingBox);
      this.setBlockState(world, Blocks.wooden_pressure_plate.getDefaultState(), 2, 2, 3, structureBoundingBox);
      this.setBlockState(world, Blocks.planks.getDefaultState(), 1, 1, 4, structureBoundingBox);
      this.setBlockState(world, Blocks.oak_stairs.getStateFromMeta(this.getMetadataWithOffset(Blocks.oak_stairs, 3)), 2, 1, 4, structureBoundingBox);
      this.setBlockState(world, Blocks.oak_stairs.getStateFromMeta(this.getMetadataWithOffset(Blocks.oak_stairs, 1)), 1, 1, 3, structureBoundingBox);
      this.fillWithBlocks(world, structureBoundingBox, 5, 0, 1, 7, 0, 3, Blocks.double_stone_slab.getDefaultState(), Blocks.double_stone_slab.getDefaultState(), false);
      this.setBlockState(world, Blocks.double_stone_slab.getDefaultState(), 6, 1, 1, structureBoundingBox);
      this.setBlockState(world, Blocks.double_stone_slab.getDefaultState(), 6, 1, 2, structureBoundingBox);
      this.setBlockState(world, Blocks.air.getDefaultState(), 2, 1, 0, structureBoundingBox);
      this.setBlockState(world, Blocks.air.getDefaultState(), 2, 2, 0, structureBoundingBox);
      this.setBlockState(world, Blocks.torch.getDefaultState().withProperty(BlockTorch.FACING, this.coordBaseMode), 2, 3, 1, structureBoundingBox);
      this.placeDoorCurrentPosition(world, structureBoundingBox, random, 2, 1, 0, EnumFacing.getHorizontal(this.getMetadataWithOffset(Blocks.oak_door, 1)));
      if (this.getBlockStateFromPos(world, 2, 0, -1, structureBoundingBox).getBlock().getMaterial() == Material.air
         && this.getBlockStateFromPos(world, 2, -1, -1, structureBoundingBox).getBlock().getMaterial() != Material.air) {
         this.setBlockState(world, Blocks.stone_stairs.getStateFromMeta(this.getMetadataWithOffset(Blocks.stone_stairs, 3)), 2, 0, -1, structureBoundingBox);
      }

      this.setBlockState(world, Blocks.air.getDefaultState(), 6, 1, 5, structureBoundingBox);
      this.setBlockState(world, Blocks.air.getDefaultState(), 6, 2, 5, structureBoundingBox);
      this.setBlockState(world, Blocks.torch.getDefaultState().withProperty(BlockTorch.FACING, this.coordBaseMode.getOpposite()), 6, 3, 4, structureBoundingBox);
      this.placeDoorCurrentPosition(world, structureBoundingBox, random, 6, 1, 5, EnumFacing.getHorizontal(this.getMetadataWithOffset(Blocks.oak_door, 1)));

      for (int k = 0; k < 5; k++) {
         for (int l = 0; l < 9; l++) {
            this.clearCurrentPositionBlocksUpwards(world, l, 7, k, structureBoundingBox);
            this.replaceAirAndLiquidDownwards(world, Blocks.cobblestone.getDefaultState(), l, -1, k, structureBoundingBox);
         }
      }

      this.spawnVillagers(world, structureBoundingBox, 4, 1, 2, 2);
      return true;
   }

   public StructureVillagePiecesHall() {
   }

   @Override
   public int getVillagerType(int n, int n2) {
      return n == 0 ? 4 : super.getVillagerType(n, n2);
   }
}
