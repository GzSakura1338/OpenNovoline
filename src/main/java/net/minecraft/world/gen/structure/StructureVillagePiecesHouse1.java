package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.StructureComponent;
import net.minecraft.world.gen.structure.StructureVillagePieces;

public class StructureVillagePiecesHouse1 extends StructureVillagePieces.Village {
   @Override
   public int getVillagerType(int n, int n2) {
      return 1;
   }

   public StructureVillagePiecesHouse1() {
   }

   public static StructureVillagePiecesHouse1 createComponent(
      StructureVillagePieces.Start start, List<StructureComponent> list, Random random, int n, int n2, int n3, EnumFacing enumFacing, int n4
   ) {
      StructureBoundingBox structureBoundingBox = StructureBoundingBox.getComponentToAddBoundingBox(n, n2, n3, 0, 0, 0, 9, 9, 6, enumFacing);
      return StructureVillagePieces.Village.canVillageGoDeeper(structureBoundingBox) && StructureComponent.findIntersecting(list, structureBoundingBox) == null
         ? new StructureVillagePiecesHouse1(start, n4, random, structureBoundingBox, enumFacing)
         : null;
   }

   @Override
   public boolean addComponentParts(World world, Random random, StructureBoundingBox structureBoundingBox) {
      if (this.averageGroundLevel < 0) {
         this.averageGroundLevel = this.getAverageGroundLevel(world, structureBoundingBox);
         if (this.averageGroundLevel < 0) {
            return true;
         }

         this.boundingBox.offset(0, this.averageGroundLevel - this.boundingBox.maxY + 9 - 1, 0);
      }

      this.fillWithBlocks(world, structureBoundingBox, 1, 1, 1, 7, 5, 4, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 0, 0, 0, 8, 0, 5, Blocks.cobblestone.getDefaultState(), Blocks.cobblestone.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 0, 5, 0, 8, 5, 5, Blocks.cobblestone.getDefaultState(), Blocks.cobblestone.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 0, 6, 1, 8, 6, 4, Blocks.cobblestone.getDefaultState(), Blocks.cobblestone.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 0, 7, 2, 8, 7, 3, Blocks.cobblestone.getDefaultState(), Blocks.cobblestone.getDefaultState(), false);
      int n = this.getMetadataWithOffset(Blocks.oak_stairs, 3);
      int n2 = this.getMetadataWithOffset(Blocks.oak_stairs, 2);

      for (int i = -1; i <= 2; i++) {
         for (int j = 0; j <= 8; j++) {
            this.setBlockState(world, Blocks.oak_stairs.getStateFromMeta(n), j, 6 + i, i, structureBoundingBox);
            this.setBlockState(world, Blocks.oak_stairs.getStateFromMeta(n2), j, 6 + i, 5 - i, structureBoundingBox);
         }
      }

      this.fillWithBlocks(world, structureBoundingBox, 0, 1, 0, 0, 1, 5, Blocks.cobblestone.getDefaultState(), Blocks.cobblestone.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 1, 1, 5, 8, 1, 5, Blocks.cobblestone.getDefaultState(), Blocks.cobblestone.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 8, 1, 0, 8, 1, 4, Blocks.cobblestone.getDefaultState(), Blocks.cobblestone.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 2, 1, 0, 7, 1, 0, Blocks.cobblestone.getDefaultState(), Blocks.cobblestone.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 0, 2, 0, 0, 4, 0, Blocks.cobblestone.getDefaultState(), Blocks.cobblestone.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 0, 2, 5, 0, 4, 5, Blocks.cobblestone.getDefaultState(), Blocks.cobblestone.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 8, 2, 5, 8, 4, 5, Blocks.cobblestone.getDefaultState(), Blocks.cobblestone.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 8, 2, 0, 8, 4, 0, Blocks.cobblestone.getDefaultState(), Blocks.cobblestone.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 0, 2, 1, 0, 4, 4, Blocks.planks.getDefaultState(), Blocks.planks.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 1, 2, 5, 7, 4, 5, Blocks.planks.getDefaultState(), Blocks.planks.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 8, 2, 1, 8, 4, 4, Blocks.planks.getDefaultState(), Blocks.planks.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 1, 2, 0, 7, 4, 0, Blocks.planks.getDefaultState(), Blocks.planks.getDefaultState(), false);
      this.setBlockState(world, Blocks.glass_pane.getDefaultState(), 4, 2, 0, structureBoundingBox);
      this.setBlockState(world, Blocks.glass_pane.getDefaultState(), 5, 2, 0, structureBoundingBox);
      this.setBlockState(world, Blocks.glass_pane.getDefaultState(), 6, 2, 0, structureBoundingBox);
      this.setBlockState(world, Blocks.glass_pane.getDefaultState(), 4, 3, 0, structureBoundingBox);
      this.setBlockState(world, Blocks.glass_pane.getDefaultState(), 5, 3, 0, structureBoundingBox);
      this.setBlockState(world, Blocks.glass_pane.getDefaultState(), 6, 3, 0, structureBoundingBox);
      this.setBlockState(world, Blocks.glass_pane.getDefaultState(), 0, 2, 2, structureBoundingBox);
      this.setBlockState(world, Blocks.glass_pane.getDefaultState(), 0, 2, 3, structureBoundingBox);
      this.setBlockState(world, Blocks.glass_pane.getDefaultState(), 0, 3, 2, structureBoundingBox);
      this.setBlockState(world, Blocks.glass_pane.getDefaultState(), 0, 3, 3, structureBoundingBox);
      this.setBlockState(world, Blocks.glass_pane.getDefaultState(), 8, 2, 2, structureBoundingBox);
      this.setBlockState(world, Blocks.glass_pane.getDefaultState(), 8, 2, 3, structureBoundingBox);
      this.setBlockState(world, Blocks.glass_pane.getDefaultState(), 8, 3, 2, structureBoundingBox);
      this.setBlockState(world, Blocks.glass_pane.getDefaultState(), 8, 3, 3, structureBoundingBox);
      this.setBlockState(world, Blocks.glass_pane.getDefaultState(), 2, 2, 5, structureBoundingBox);
      this.setBlockState(world, Blocks.glass_pane.getDefaultState(), 3, 2, 5, structureBoundingBox);
      this.setBlockState(world, Blocks.glass_pane.getDefaultState(), 5, 2, 5, structureBoundingBox);
      this.setBlockState(world, Blocks.glass_pane.getDefaultState(), 6, 2, 5, structureBoundingBox);
      this.fillWithBlocks(world, structureBoundingBox, 1, 4, 1, 7, 4, 1, Blocks.planks.getDefaultState(), Blocks.planks.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 1, 4, 4, 7, 4, 4, Blocks.planks.getDefaultState(), Blocks.planks.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 1, 3, 4, 7, 3, 4, Blocks.bookshelf.getDefaultState(), Blocks.bookshelf.getDefaultState(), false);
      this.setBlockState(world, Blocks.planks.getDefaultState(), 7, 1, 4, structureBoundingBox);
      this.setBlockState(world, Blocks.oak_stairs.getStateFromMeta(this.getMetadataWithOffset(Blocks.oak_stairs, 0)), 7, 1, 3, structureBoundingBox);
      int n3 = this.getMetadataWithOffset(Blocks.oak_stairs, 3);
      this.setBlockState(world, Blocks.oak_stairs.getStateFromMeta(n3), 6, 1, 4, structureBoundingBox);
      this.setBlockState(world, Blocks.oak_stairs.getStateFromMeta(n3), 5, 1, 4, structureBoundingBox);
      this.setBlockState(world, Blocks.oak_stairs.getStateFromMeta(n3), 4, 1, 4, structureBoundingBox);
      this.setBlockState(world, Blocks.oak_stairs.getStateFromMeta(n3), 3, 1, 4, structureBoundingBox);
      this.setBlockState(world, Blocks.oak_fence.getDefaultState(), 6, 1, 3, structureBoundingBox);
      this.setBlockState(world, Blocks.wooden_pressure_plate.getDefaultState(), 6, 2, 3, structureBoundingBox);
      this.setBlockState(world, Blocks.oak_fence.getDefaultState(), 4, 1, 3, structureBoundingBox);
      this.setBlockState(world, Blocks.wooden_pressure_plate.getDefaultState(), 4, 2, 3, structureBoundingBox);
      this.setBlockState(world, Blocks.crafting_table.getDefaultState(), 7, 1, 1, structureBoundingBox);
      this.setBlockState(world, Blocks.air.getDefaultState(), 1, 1, 0, structureBoundingBox);
      this.setBlockState(world, Blocks.air.getDefaultState(), 1, 2, 0, structureBoundingBox);
      this.placeDoorCurrentPosition(world, structureBoundingBox, random, 1, 1, 0, EnumFacing.getHorizontal(this.getMetadataWithOffset(Blocks.oak_door, 1)));
      if (this.getBlockStateFromPos(world, 1, 0, -1, structureBoundingBox).getBlock().getMaterial() == Material.air
         && this.getBlockStateFromPos(world, 1, -1, -1, structureBoundingBox).getBlock().getMaterial() != Material.air) {
         this.setBlockState(world, Blocks.stone_stairs.getStateFromMeta(this.getMetadataWithOffset(Blocks.stone_stairs, 3)), 1, 0, -1, structureBoundingBox);
      }

      for (int k = 0; k < 6; k++) {
         for (int l = 0; l < 9; l++) {
            this.clearCurrentPositionBlocksUpwards(world, l, 9, k, structureBoundingBox);
            this.replaceAirAndLiquidDownwards(world, Blocks.cobblestone.getDefaultState(), l, -1, k, structureBoundingBox);
         }
      }

      this.spawnVillagers(world, structureBoundingBox, 2, 1, 2, 1);
      return true;
   }

   public StructureVillagePiecesHouse1(StructureVillagePieces.Start start, int componentType, Random random, StructureBoundingBox boundingBox, EnumFacing coordBaseMode) {
      super(start, componentType);
      this.coordBaseMode = coordBaseMode;
      this.boundingBox = boundingBox;
   }
}
