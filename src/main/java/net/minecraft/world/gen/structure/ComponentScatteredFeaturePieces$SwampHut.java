package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.block.BlockFlowerPot;
import net.minecraft.block.BlockPlanks;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.monster.EntityWitch;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class ComponentScatteredFeaturePieces$SwampHut extends ComponentScatteredFeaturePieces$Feature {
   private boolean hasWitch;

   @Override
   public boolean addComponentParts(World world, Random random, StructureBoundingBox structureBoundingBox) {
      if (!this.updateAverageGroundLevel(world, structureBoundingBox, 0)) {
         return false;
      } else {
         this.fillWithBlocks(
            world,
            structureBoundingBox,
            1,
            1,
            1,
            5,
            1,
            7,
            Blocks.planks.getStateFromMeta(BlockPlanks.EnumType.SPRUCE.getMetadata()),
            Blocks.planks.getStateFromMeta(BlockPlanks.EnumType.SPRUCE.getMetadata()),
            false
         );
         this.fillWithBlocks(
            world,
            structureBoundingBox,
            1,
            4,
            2,
            5,
            4,
            7,
            Blocks.planks.getStateFromMeta(BlockPlanks.EnumType.SPRUCE.getMetadata()),
            Blocks.planks.getStateFromMeta(BlockPlanks.EnumType.SPRUCE.getMetadata()),
            false
         );
         this.fillWithBlocks(
            world,
            structureBoundingBox,
            2,
            1,
            0,
            4,
            1,
            0,
            Blocks.planks.getStateFromMeta(BlockPlanks.EnumType.SPRUCE.getMetadata()),
            Blocks.planks.getStateFromMeta(BlockPlanks.EnumType.SPRUCE.getMetadata()),
            false
         );
         this.fillWithBlocks(
            world,
            structureBoundingBox,
            2,
            2,
            2,
            3,
            3,
            2,
            Blocks.planks.getStateFromMeta(BlockPlanks.EnumType.SPRUCE.getMetadata()),
            Blocks.planks.getStateFromMeta(BlockPlanks.EnumType.SPRUCE.getMetadata()),
            false
         );
         this.fillWithBlocks(
            world,
            structureBoundingBox,
            1,
            2,
            3,
            1,
            3,
            6,
            Blocks.planks.getStateFromMeta(BlockPlanks.EnumType.SPRUCE.getMetadata()),
            Blocks.planks.getStateFromMeta(BlockPlanks.EnumType.SPRUCE.getMetadata()),
            false
         );
         this.fillWithBlocks(
            world,
            structureBoundingBox,
            5,
            2,
            3,
            5,
            3,
            6,
            Blocks.planks.getStateFromMeta(BlockPlanks.EnumType.SPRUCE.getMetadata()),
            Blocks.planks.getStateFromMeta(BlockPlanks.EnumType.SPRUCE.getMetadata()),
            false
         );
         this.fillWithBlocks(
            world,
            structureBoundingBox,
            2,
            2,
            7,
            4,
            3,
            7,
            Blocks.planks.getStateFromMeta(BlockPlanks.EnumType.SPRUCE.getMetadata()),
            Blocks.planks.getStateFromMeta(BlockPlanks.EnumType.SPRUCE.getMetadata()),
            false
         );
         this.fillWithBlocks(world, structureBoundingBox, 1, 0, 2, 1, 3, 2, Blocks.log.getDefaultState(), Blocks.log.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 5, 0, 2, 5, 3, 2, Blocks.log.getDefaultState(), Blocks.log.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 1, 0, 7, 1, 3, 7, Blocks.log.getDefaultState(), Blocks.log.getDefaultState(), false);
         this.fillWithBlocks(world, structureBoundingBox, 5, 0, 7, 5, 3, 7, Blocks.log.getDefaultState(), Blocks.log.getDefaultState(), false);
         this.setBlockState(world, Blocks.oak_fence.getDefaultState(), 2, 3, 2, structureBoundingBox);
         this.setBlockState(world, Blocks.oak_fence.getDefaultState(), 3, 3, 7, structureBoundingBox);
         this.setBlockState(world, Blocks.air.getDefaultState(), 1, 3, 4, structureBoundingBox);
         this.setBlockState(world, Blocks.air.getDefaultState(), 5, 3, 4, structureBoundingBox);
         this.setBlockState(world, Blocks.air.getDefaultState(), 5, 3, 5, structureBoundingBox);
         this.setBlockState(
            world, Blocks.flower_pot.getDefaultState().withProperty(BlockFlowerPot.CONTENTS, BlockFlowerPot.EnumFlowerType.MUSHROOM_RED), 1, 3, 5, structureBoundingBox
         );
         this.setBlockState(world, Blocks.crafting_table.getDefaultState(), 3, 2, 6, structureBoundingBox);
         this.setBlockState(world, Blocks.cauldron.getDefaultState(), 4, 2, 6, structureBoundingBox);
         this.setBlockState(world, Blocks.oak_fence.getDefaultState(), 1, 2, 1, structureBoundingBox);
         this.setBlockState(world, Blocks.oak_fence.getDefaultState(), 5, 2, 1, structureBoundingBox);
         int n = this.getMetadataWithOffset(Blocks.oak_stairs, 3);
         int n2 = this.getMetadataWithOffset(Blocks.oak_stairs, 1);
         int n3 = this.getMetadataWithOffset(Blocks.oak_stairs, 0);
         int n4 = this.getMetadataWithOffset(Blocks.oak_stairs, 2);
         this.fillWithBlocks(world, structureBoundingBox, 0, 4, 1, 6, 4, 1, Blocks.spruce_stairs.getStateFromMeta(n), Blocks.spruce_stairs.getStateFromMeta(n), false);
         this.fillWithBlocks(world, structureBoundingBox, 0, 4, 2, 0, 4, 7, Blocks.spruce_stairs.getStateFromMeta(n3), Blocks.spruce_stairs.getStateFromMeta(n3), false);
         this.fillWithBlocks(world, structureBoundingBox, 6, 4, 2, 6, 4, 7, Blocks.spruce_stairs.getStateFromMeta(n2), Blocks.spruce_stairs.getStateFromMeta(n2), false);
         this.fillWithBlocks(world, structureBoundingBox, 0, 4, 8, 6, 4, 8, Blocks.spruce_stairs.getStateFromMeta(n4), Blocks.spruce_stairs.getStateFromMeta(n4), false);

         for (int i = 2; i <= 7; i += 5) {
            for (int j = 1; j <= 5; j += 4) {
               this.replaceAirAndLiquidDownwards(world, Blocks.log.getDefaultState(), j, -1, i, structureBoundingBox);
            }
         }

         if (!this.hasWitch) {
            int n5 = this.getXWithOffset(2, 5);
            int n6 = this.getYWithOffset(2);
            int n7 = this.getZWithOffset(2, 5);
            if (structureBoundingBox.isVecInside(new BlockPos(n5, n6, n7))) {
               this.hasWitch = true;
               EntityWitch entityWitch = new EntityWitch(world);
               entityWitch.setLocationAndAngles(n5 + 0.5, n6, n7 + 0.5, 0.0F, 0.0F);
               entityWitch.onInitialSpawn(world.getDifficultyForLocation(new BlockPos(n5, n6, n7)), (IEntityLivingData)null);
               world.spawnEntityInWorld(entityWitch);
            }
         }

         return true;
      }
   }

   @Override
   public void readStructureFromNBT(NBTTagCompound nbtTagCompound) {
      super.readStructureFromNBT(nbtTagCompound);
      this.hasWitch = nbtTagCompound.getBoolean("Witch");
   }

   @Override
   public void writeStructureToNBT(NBTTagCompound nbtTagCompound) {
      super.writeStructureToNBT(nbtTagCompound);
      nbtTagCompound.setBoolean("Witch", this.hasWitch);
   }

   public ComponentScatteredFeaturePieces$SwampHut(Random random, int n, int n2) {
      super(random, n, 64, n2, 7, 7, 9);
   }

   public ComponentScatteredFeaturePieces$SwampHut() {
   }
}
