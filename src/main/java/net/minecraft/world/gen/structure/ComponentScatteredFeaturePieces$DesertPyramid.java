package net.minecraft.world.gen.structure;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.minecraft.block.BlockSandStone;
import net.minecraft.block.BlockStoneSlab;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.world.World;

public class ComponentScatteredFeaturePieces$DesertPyramid extends ComponentScatteredFeaturePieces$Feature {
   private static final List<WeightedRandomChestContent> itemsToGenerateInTemple = Lists.<WeightedRandomChestContent>newArrayList(
      new WeightedRandomChestContent(Items.diamond, 0, 1, 3, 3),
      new WeightedRandomChestContent(Items.iron_ingot, 0, 1, 5, 10),
      new WeightedRandomChestContent(Items.gold_ingot, 0, 2, 7, 15),
      new WeightedRandomChestContent(Items.emerald, 0, 1, 3, 2),
      new WeightedRandomChestContent(Items.bone, 0, 4, 6, 20),
      new WeightedRandomChestContent(Items.rotten_flesh, 0, 3, 7, 16),
      new WeightedRandomChestContent(Items.saddle, 0, 1, 1, 3),
      new WeightedRandomChestContent(Items.iron_horse_armor, 0, 1, 1, 1),
      new WeightedRandomChestContent(Items.golden_horse_armor, 0, 1, 1, 1),
      new WeightedRandomChestContent(Items.diamond_horse_armor, 0, 1, 1, 1)
   );
   private boolean[] hasPlacedChest = new boolean[4];

   @Override
   public void writeStructureToNBT(NBTTagCompound nbtTagCompound) {
      super.writeStructureToNBT(nbtTagCompound);
      nbtTagCompound.setBoolean("hasPlacedChest0", this.hasPlacedChest[0]);
      nbtTagCompound.setBoolean("hasPlacedChest1", this.hasPlacedChest[1]);
      nbtTagCompound.setBoolean("hasPlacedChest2", this.hasPlacedChest[2]);
      nbtTagCompound.setBoolean("hasPlacedChest3", this.hasPlacedChest[3]);
   }

   @Override
   public void readStructureFromNBT(NBTTagCompound nbtTagCompound) {
      super.readStructureFromNBT(nbtTagCompound);
      this.hasPlacedChest[0] = nbtTagCompound.getBoolean("hasPlacedChest0");
      this.hasPlacedChest[1] = nbtTagCompound.getBoolean("hasPlacedChest1");
      this.hasPlacedChest[2] = nbtTagCompound.getBoolean("hasPlacedChest2");
      this.hasPlacedChest[3] = nbtTagCompound.getBoolean("hasPlacedChest3");
   }

   public ComponentScatteredFeaturePieces$DesertPyramid(Random random, int n, int n2) {
      super(random, n, 64, n2, 21, 15, 21);
   }

   public ComponentScatteredFeaturePieces$DesertPyramid() {
   }

   @Override
   public boolean addComponentParts(World world, Random random, StructureBoundingBox structureBoundingBox) {
      this.fillWithBlocks(
         world,
         structureBoundingBox,
         0,
         -4,
         0,
         this.scatteredFeatureSizeX - 1,
         0,
         this.scatteredFeatureSizeZ - 1,
         Blocks.sandstone.getDefaultState(),
         Blocks.sandstone.getDefaultState(),
         false
      );

      for (int i = 1; i <= 9; i++) {
         this.fillWithBlocks(
            world,
            structureBoundingBox,
            i,
            i,
            i,
            this.scatteredFeatureSizeX - 1 - i,
            i,
            this.scatteredFeatureSizeZ - 1 - i,
            Blocks.sandstone.getDefaultState(),
            Blocks.sandstone.getDefaultState(),
            false
         );
         this.fillWithBlocks(
            world,
            structureBoundingBox,
            i + 1,
            i,
            i + 1,
            this.scatteredFeatureSizeX - 2 - i,
            i,
            this.scatteredFeatureSizeZ - 2 - i,
            Blocks.air.getDefaultState(),
            Blocks.air.getDefaultState(),
            false
         );
      }

      for (int j = 0; j < this.scatteredFeatureSizeX; j++) {
         for (int k = 0; k < this.scatteredFeatureSizeZ; k++) {
            int n = -5;
            this.replaceAirAndLiquidDownwards(world, Blocks.sandstone.getDefaultState(), j, n, k, structureBoundingBox);
         }
      }

      int n2 = this.getMetadataWithOffset(Blocks.sandstone_stairs, 3);
      int n3 = this.getMetadataWithOffset(Blocks.sandstone_stairs, 2);
      int n4 = this.getMetadataWithOffset(Blocks.sandstone_stairs, 0);
      int n5 = this.getMetadataWithOffset(Blocks.sandstone_stairs, 1);
      int n6 = ~EnumDyeColor.ORANGE.getDyeDamage() & 15;
      int n7 = ~EnumDyeColor.BLUE.getDyeDamage() & 15;
      this.fillWithBlocks(world, structureBoundingBox, 0, 0, 0, 4, 9, 4, Blocks.sandstone.getDefaultState(), Blocks.air.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 1, 10, 1, 3, 10, 3, Blocks.sandstone.getDefaultState(), Blocks.sandstone.getDefaultState(), false);
      this.setBlockState(world, Blocks.sandstone_stairs.getStateFromMeta(n2), 2, 10, 0, structureBoundingBox);
      this.setBlockState(world, Blocks.sandstone_stairs.getStateFromMeta(n3), 2, 10, 4, structureBoundingBox);
      this.setBlockState(world, Blocks.sandstone_stairs.getStateFromMeta(n4), 0, 10, 2, structureBoundingBox);
      this.setBlockState(world, Blocks.sandstone_stairs.getStateFromMeta(n5), 4, 10, 2, structureBoundingBox);
      this.fillWithBlocks(
         world,
         structureBoundingBox,
         this.scatteredFeatureSizeX - 5,
         0,
         0,
         this.scatteredFeatureSizeX - 1,
         9,
         4,
         Blocks.sandstone.getDefaultState(),
         Blocks.air.getDefaultState(),
         false
      );
      this.fillWithBlocks(
         world,
         structureBoundingBox,
         this.scatteredFeatureSizeX - 4,
         10,
         1,
         this.scatteredFeatureSizeX - 2,
         10,
         3,
         Blocks.sandstone.getDefaultState(),
         Blocks.sandstone.getDefaultState(),
         false
      );
      this.setBlockState(world, Blocks.sandstone_stairs.getStateFromMeta(n2), this.scatteredFeatureSizeX - 3, 10, 0, structureBoundingBox);
      this.setBlockState(world, Blocks.sandstone_stairs.getStateFromMeta(n3), this.scatteredFeatureSizeX - 3, 10, 4, structureBoundingBox);
      this.setBlockState(world, Blocks.sandstone_stairs.getStateFromMeta(n4), this.scatteredFeatureSizeX - 5, 10, 2, structureBoundingBox);
      this.setBlockState(world, Blocks.sandstone_stairs.getStateFromMeta(n5), this.scatteredFeatureSizeX - 1, 10, 2, structureBoundingBox);
      this.fillWithBlocks(world, structureBoundingBox, 8, 0, 0, 12, 4, 4, Blocks.sandstone.getDefaultState(), Blocks.air.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 9, 1, 0, 11, 3, 4, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
      this.setBlockState(world, Blocks.sandstone.getStateFromMeta(BlockSandStone.EnumType.SMOOTH.getMetadata()), 9, 1, 1, structureBoundingBox);
      this.setBlockState(world, Blocks.sandstone.getStateFromMeta(BlockSandStone.EnumType.SMOOTH.getMetadata()), 9, 2, 1, structureBoundingBox);
      this.setBlockState(world, Blocks.sandstone.getStateFromMeta(BlockSandStone.EnumType.SMOOTH.getMetadata()), 9, 3, 1, structureBoundingBox);
      this.setBlockState(world, Blocks.sandstone.getStateFromMeta(BlockSandStone.EnumType.SMOOTH.getMetadata()), 10, 3, 1, structureBoundingBox);
      this.setBlockState(world, Blocks.sandstone.getStateFromMeta(BlockSandStone.EnumType.SMOOTH.getMetadata()), 11, 3, 1, structureBoundingBox);
      this.setBlockState(world, Blocks.sandstone.getStateFromMeta(BlockSandStone.EnumType.SMOOTH.getMetadata()), 11, 2, 1, structureBoundingBox);
      this.setBlockState(world, Blocks.sandstone.getStateFromMeta(BlockSandStone.EnumType.SMOOTH.getMetadata()), 11, 1, 1, structureBoundingBox);
      this.fillWithBlocks(world, structureBoundingBox, 4, 1, 1, 8, 3, 3, Blocks.sandstone.getDefaultState(), Blocks.air.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 4, 1, 2, 8, 2, 2, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 12, 1, 1, 16, 3, 3, Blocks.sandstone.getDefaultState(), Blocks.air.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 12, 1, 2, 16, 2, 2, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
      this.fillWithBlocks(
         world,
         structureBoundingBox,
         5,
         4,
         5,
         this.scatteredFeatureSizeX - 6,
         4,
         this.scatteredFeatureSizeZ - 6,
         Blocks.sandstone.getDefaultState(),
         Blocks.sandstone.getDefaultState(),
         false
      );
      this.fillWithBlocks(world, structureBoundingBox, 9, 4, 9, 11, 4, 11, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
      this.fillWithBlocks(
         world,
         structureBoundingBox,
         8,
         1,
         8,
         8,
         3,
         8,
         Blocks.sandstone.getStateFromMeta(BlockSandStone.EnumType.SMOOTH.getMetadata()),
         Blocks.sandstone.getStateFromMeta(BlockSandStone.EnumType.SMOOTH.getMetadata()),
         false
      );
      this.fillWithBlocks(
         world,
         structureBoundingBox,
         12,
         1,
         8,
         12,
         3,
         8,
         Blocks.sandstone.getStateFromMeta(BlockSandStone.EnumType.SMOOTH.getMetadata()),
         Blocks.sandstone.getStateFromMeta(BlockSandStone.EnumType.SMOOTH.getMetadata()),
         false
      );
      this.fillWithBlocks(
         world,
         structureBoundingBox,
         8,
         1,
         12,
         8,
         3,
         12,
         Blocks.sandstone.getStateFromMeta(BlockSandStone.EnumType.SMOOTH.getMetadata()),
         Blocks.sandstone.getStateFromMeta(BlockSandStone.EnumType.SMOOTH.getMetadata()),
         false
      );
      this.fillWithBlocks(
         world,
         structureBoundingBox,
         12,
         1,
         12,
         12,
         3,
         12,
         Blocks.sandstone.getStateFromMeta(BlockSandStone.EnumType.SMOOTH.getMetadata()),
         Blocks.sandstone.getStateFromMeta(BlockSandStone.EnumType.SMOOTH.getMetadata()),
         false
      );
      this.fillWithBlocks(world, structureBoundingBox, 1, 1, 5, 4, 4, 11, Blocks.sandstone.getDefaultState(), Blocks.sandstone.getDefaultState(), false);
      this.fillWithBlocks(
         world,
         structureBoundingBox,
         this.scatteredFeatureSizeX - 5,
         1,
         5,
         this.scatteredFeatureSizeX - 2,
         4,
         11,
         Blocks.sandstone.getDefaultState(),
         Blocks.sandstone.getDefaultState(),
         false
      );
      this.fillWithBlocks(world, structureBoundingBox, 6, 7, 9, 6, 7, 11, Blocks.sandstone.getDefaultState(), Blocks.sandstone.getDefaultState(), false);
      this.fillWithBlocks(
         world,
         structureBoundingBox,
         this.scatteredFeatureSizeX - 7,
         7,
         9,
         this.scatteredFeatureSizeX - 7,
         7,
         11,
         Blocks.sandstone.getDefaultState(),
         Blocks.sandstone.getDefaultState(),
         false
      );
      this.fillWithBlocks(
         world,
         structureBoundingBox,
         5,
         5,
         9,
         5,
         7,
         11,
         Blocks.sandstone.getStateFromMeta(BlockSandStone.EnumType.SMOOTH.getMetadata()),
         Blocks.sandstone.getStateFromMeta(BlockSandStone.EnumType.SMOOTH.getMetadata()),
         false
      );
      this.fillWithBlocks(
         world,
         structureBoundingBox,
         this.scatteredFeatureSizeX - 6,
         5,
         9,
         this.scatteredFeatureSizeX - 6,
         7,
         11,
         Blocks.sandstone.getStateFromMeta(BlockSandStone.EnumType.SMOOTH.getMetadata()),
         Blocks.sandstone.getStateFromMeta(BlockSandStone.EnumType.SMOOTH.getMetadata()),
         false
      );
      this.setBlockState(world, Blocks.air.getDefaultState(), 5, 5, 10, structureBoundingBox);
      this.setBlockState(world, Blocks.air.getDefaultState(), 5, 6, 10, structureBoundingBox);
      this.setBlockState(world, Blocks.air.getDefaultState(), 6, 6, 10, structureBoundingBox);
      this.setBlockState(world, Blocks.air.getDefaultState(), this.scatteredFeatureSizeX - 6, 5, 10, structureBoundingBox);
      this.setBlockState(world, Blocks.air.getDefaultState(), this.scatteredFeatureSizeX - 6, 6, 10, structureBoundingBox);
      this.setBlockState(world, Blocks.air.getDefaultState(), this.scatteredFeatureSizeX - 7, 6, 10, structureBoundingBox);
      this.fillWithBlocks(world, structureBoundingBox, 2, 4, 4, 2, 6, 4, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
      this.fillWithBlocks(
         world,
         structureBoundingBox,
         this.scatteredFeatureSizeX - 3,
         4,
         4,
         this.scatteredFeatureSizeX - 3,
         6,
         4,
         Blocks.air.getDefaultState(),
         Blocks.air.getDefaultState(),
         false
      );
      this.setBlockState(world, Blocks.sandstone_stairs.getStateFromMeta(n2), 2, 4, 5, structureBoundingBox);
      this.setBlockState(world, Blocks.sandstone_stairs.getStateFromMeta(n2), 2, 3, 4, structureBoundingBox);
      this.setBlockState(world, Blocks.sandstone_stairs.getStateFromMeta(n2), this.scatteredFeatureSizeX - 3, 4, 5, structureBoundingBox);
      this.setBlockState(world, Blocks.sandstone_stairs.getStateFromMeta(n2), this.scatteredFeatureSizeX - 3, 3, 4, structureBoundingBox);
      this.fillWithBlocks(world, structureBoundingBox, 1, 1, 3, 2, 2, 3, Blocks.sandstone.getDefaultState(), Blocks.sandstone.getDefaultState(), false);
      this.fillWithBlocks(
         world,
         structureBoundingBox,
         this.scatteredFeatureSizeX - 3,
         1,
         3,
         this.scatteredFeatureSizeX - 2,
         2,
         3,
         Blocks.sandstone.getDefaultState(),
         Blocks.sandstone.getDefaultState(),
         false
      );
      this.setBlockState(world, Blocks.sandstone_stairs.getDefaultState(), 1, 1, 2, structureBoundingBox);
      this.setBlockState(world, Blocks.sandstone_stairs.getDefaultState(), this.scatteredFeatureSizeX - 2, 1, 2, structureBoundingBox);
      this.setBlockState(world, Blocks.stone_slab.getStateFromMeta(BlockStoneSlab.EnumType.SAND.getMetadata()), 1, 2, 2, structureBoundingBox);
      this.setBlockState(world, Blocks.stone_slab.getStateFromMeta(BlockStoneSlab.EnumType.SAND.getMetadata()), this.scatteredFeatureSizeX - 2, 2, 2, structureBoundingBox);
      this.setBlockState(world, Blocks.sandstone_stairs.getStateFromMeta(n5), 2, 1, 2, structureBoundingBox);
      this.setBlockState(world, Blocks.sandstone_stairs.getStateFromMeta(n4), this.scatteredFeatureSizeX - 3, 1, 2, structureBoundingBox);
      this.fillWithBlocks(world, structureBoundingBox, 4, 3, 5, 4, 3, 18, Blocks.sandstone.getDefaultState(), Blocks.sandstone.getDefaultState(), false);
      this.fillWithBlocks(
         world,
         structureBoundingBox,
         this.scatteredFeatureSizeX - 5,
         3,
         5,
         this.scatteredFeatureSizeX - 5,
         3,
         17,
         Blocks.sandstone.getDefaultState(),
         Blocks.sandstone.getDefaultState(),
         false
      );
      this.fillWithBlocks(world, structureBoundingBox, 3, 1, 5, 4, 2, 16, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
      this.fillWithBlocks(
         world,
         structureBoundingBox,
         this.scatteredFeatureSizeX - 6,
         1,
         5,
         this.scatteredFeatureSizeX - 5,
         2,
         16,
         Blocks.air.getDefaultState(),
         Blocks.air.getDefaultState(),
         false
      );

      for (int l = 5; l <= 17; l += 2) {
         this.setBlockState(world, Blocks.sandstone.getStateFromMeta(BlockSandStone.EnumType.SMOOTH.getMetadata()), 4, 1, l, structureBoundingBox);
         this.setBlockState(world, Blocks.sandstone.getStateFromMeta(BlockSandStone.EnumType.CHISELED.getMetadata()), 4, 2, l, structureBoundingBox);
         this.setBlockState(
            world, Blocks.sandstone.getStateFromMeta(BlockSandStone.EnumType.SMOOTH.getMetadata()), this.scatteredFeatureSizeX - 5, 1, l, structureBoundingBox
         );
         this.setBlockState(
            world, Blocks.sandstone.getStateFromMeta(BlockSandStone.EnumType.CHISELED.getMetadata()), this.scatteredFeatureSizeX - 5, 2, l, structureBoundingBox
         );
      }

      this.setBlockState(world, Blocks.stained_hardened_clay.getStateFromMeta(n6), 10, 0, 7, structureBoundingBox);
      this.setBlockState(world, Blocks.stained_hardened_clay.getStateFromMeta(n6), 10, 0, 8, structureBoundingBox);
      this.setBlockState(world, Blocks.stained_hardened_clay.getStateFromMeta(n6), 9, 0, 9, structureBoundingBox);
      this.setBlockState(world, Blocks.stained_hardened_clay.getStateFromMeta(n6), 11, 0, 9, structureBoundingBox);
      this.setBlockState(world, Blocks.stained_hardened_clay.getStateFromMeta(n6), 8, 0, 10, structureBoundingBox);
      this.setBlockState(world, Blocks.stained_hardened_clay.getStateFromMeta(n6), 12, 0, 10, structureBoundingBox);
      this.setBlockState(world, Blocks.stained_hardened_clay.getStateFromMeta(n6), 7, 0, 10, structureBoundingBox);
      this.setBlockState(world, Blocks.stained_hardened_clay.getStateFromMeta(n6), 13, 0, 10, structureBoundingBox);
      this.setBlockState(world, Blocks.stained_hardened_clay.getStateFromMeta(n6), 9, 0, 11, structureBoundingBox);
      this.setBlockState(world, Blocks.stained_hardened_clay.getStateFromMeta(n6), 11, 0, 11, structureBoundingBox);
      this.setBlockState(world, Blocks.stained_hardened_clay.getStateFromMeta(n6), 10, 0, 12, structureBoundingBox);
      this.setBlockState(world, Blocks.stained_hardened_clay.getStateFromMeta(n6), 10, 0, 13, structureBoundingBox);
      this.setBlockState(world, Blocks.stained_hardened_clay.getStateFromMeta(n7), 10, 0, 10, structureBoundingBox);

      for (int m = 0; m <= this.scatteredFeatureSizeX - 1; m += this.scatteredFeatureSizeX - 1) {
         this.setBlockState(world, Blocks.sandstone.getStateFromMeta(BlockSandStone.EnumType.SMOOTH.getMetadata()), m, 2, 1, structureBoundingBox);
         this.setBlockState(world, Blocks.stained_hardened_clay.getStateFromMeta(n6), m, 2, 2, structureBoundingBox);
         this.setBlockState(world, Blocks.sandstone.getStateFromMeta(BlockSandStone.EnumType.SMOOTH.getMetadata()), m, 2, 3, structureBoundingBox);
         this.setBlockState(world, Blocks.sandstone.getStateFromMeta(BlockSandStone.EnumType.SMOOTH.getMetadata()), m, 3, 1, structureBoundingBox);
         this.setBlockState(world, Blocks.stained_hardened_clay.getStateFromMeta(n6), m, 3, 2, structureBoundingBox);
         this.setBlockState(world, Blocks.sandstone.getStateFromMeta(BlockSandStone.EnumType.SMOOTH.getMetadata()), m, 3, 3, structureBoundingBox);
         this.setBlockState(world, Blocks.stained_hardened_clay.getStateFromMeta(n6), m, 4, 1, structureBoundingBox);
         this.setBlockState(world, Blocks.sandstone.getStateFromMeta(BlockSandStone.EnumType.CHISELED.getMetadata()), m, 4, 2, structureBoundingBox);
         this.setBlockState(world, Blocks.stained_hardened_clay.getStateFromMeta(n6), m, 4, 3, structureBoundingBox);
         this.setBlockState(world, Blocks.sandstone.getStateFromMeta(BlockSandStone.EnumType.SMOOTH.getMetadata()), m, 5, 1, structureBoundingBox);
         this.setBlockState(world, Blocks.stained_hardened_clay.getStateFromMeta(n6), m, 5, 2, structureBoundingBox);
         this.setBlockState(world, Blocks.sandstone.getStateFromMeta(BlockSandStone.EnumType.SMOOTH.getMetadata()), m, 5, 3, structureBoundingBox);
         this.setBlockState(world, Blocks.stained_hardened_clay.getStateFromMeta(n6), m, 6, 1, structureBoundingBox);
         this.setBlockState(world, Blocks.sandstone.getStateFromMeta(BlockSandStone.EnumType.CHISELED.getMetadata()), m, 6, 2, structureBoundingBox);
         this.setBlockState(world, Blocks.stained_hardened_clay.getStateFromMeta(n6), m, 6, 3, structureBoundingBox);
         this.setBlockState(world, Blocks.stained_hardened_clay.getStateFromMeta(n6), m, 7, 1, structureBoundingBox);
         this.setBlockState(world, Blocks.stained_hardened_clay.getStateFromMeta(n6), m, 7, 2, structureBoundingBox);
         this.setBlockState(world, Blocks.stained_hardened_clay.getStateFromMeta(n6), m, 7, 3, structureBoundingBox);
         this.setBlockState(world, Blocks.sandstone.getStateFromMeta(BlockSandStone.EnumType.SMOOTH.getMetadata()), m, 8, 1, structureBoundingBox);
         this.setBlockState(world, Blocks.sandstone.getStateFromMeta(BlockSandStone.EnumType.SMOOTH.getMetadata()), m, 8, 2, structureBoundingBox);
         this.setBlockState(world, Blocks.sandstone.getStateFromMeta(BlockSandStone.EnumType.SMOOTH.getMetadata()), m, 8, 3, structureBoundingBox);
      }

      for (int index = 2; index <= this.scatteredFeatureSizeX - 3; index += this.scatteredFeatureSizeX - 3 - 2) {
         this.setBlockState(world, Blocks.sandstone.getStateFromMeta(BlockSandStone.EnumType.SMOOTH.getMetadata()), index - 1, 2, 0, structureBoundingBox);
         this.setBlockState(world, Blocks.stained_hardened_clay.getStateFromMeta(n6), index, 2, 0, structureBoundingBox);
         this.setBlockState(world, Blocks.sandstone.getStateFromMeta(BlockSandStone.EnumType.SMOOTH.getMetadata()), index + 1, 2, 0, structureBoundingBox);
         this.setBlockState(world, Blocks.sandstone.getStateFromMeta(BlockSandStone.EnumType.SMOOTH.getMetadata()), index - 1, 3, 0, structureBoundingBox);
         this.setBlockState(world, Blocks.stained_hardened_clay.getStateFromMeta(n6), index, 3, 0, structureBoundingBox);
         this.setBlockState(world, Blocks.sandstone.getStateFromMeta(BlockSandStone.EnumType.SMOOTH.getMetadata()), index + 1, 3, 0, structureBoundingBox);
         this.setBlockState(world, Blocks.stained_hardened_clay.getStateFromMeta(n6), index - 1, 4, 0, structureBoundingBox);
         this.setBlockState(world, Blocks.sandstone.getStateFromMeta(BlockSandStone.EnumType.CHISELED.getMetadata()), index, 4, 0, structureBoundingBox);
         this.setBlockState(world, Blocks.stained_hardened_clay.getStateFromMeta(n6), index + 1, 4, 0, structureBoundingBox);
         this.setBlockState(world, Blocks.sandstone.getStateFromMeta(BlockSandStone.EnumType.SMOOTH.getMetadata()), index - 1, 5, 0, structureBoundingBox);
         this.setBlockState(world, Blocks.stained_hardened_clay.getStateFromMeta(n6), index, 5, 0, structureBoundingBox);
         this.setBlockState(world, Blocks.sandstone.getStateFromMeta(BlockSandStone.EnumType.SMOOTH.getMetadata()), index + 1, 5, 0, structureBoundingBox);
         this.setBlockState(world, Blocks.stained_hardened_clay.getStateFromMeta(n6), index - 1, 6, 0, structureBoundingBox);
         this.setBlockState(world, Blocks.sandstone.getStateFromMeta(BlockSandStone.EnumType.CHISELED.getMetadata()), index, 6, 0, structureBoundingBox);
         this.setBlockState(world, Blocks.stained_hardened_clay.getStateFromMeta(n6), index + 1, 6, 0, structureBoundingBox);
         this.setBlockState(world, Blocks.stained_hardened_clay.getStateFromMeta(n6), index - 1, 7, 0, structureBoundingBox);
         this.setBlockState(world, Blocks.stained_hardened_clay.getStateFromMeta(n6), index, 7, 0, structureBoundingBox);
         this.setBlockState(world, Blocks.stained_hardened_clay.getStateFromMeta(n6), index + 1, 7, 0, structureBoundingBox);
         this.setBlockState(world, Blocks.sandstone.getStateFromMeta(BlockSandStone.EnumType.SMOOTH.getMetadata()), index - 1, 8, 0, structureBoundingBox);
         this.setBlockState(world, Blocks.sandstone.getStateFromMeta(BlockSandStone.EnumType.SMOOTH.getMetadata()), index, 8, 0, structureBoundingBox);
         this.setBlockState(world, Blocks.sandstone.getStateFromMeta(BlockSandStone.EnumType.SMOOTH.getMetadata()), index + 1, 8, 0, structureBoundingBox);
      }

      this.fillWithBlocks(
         world,
         structureBoundingBox,
         8,
         4,
         0,
         12,
         6,
         0,
         Blocks.sandstone.getStateFromMeta(BlockSandStone.EnumType.SMOOTH.getMetadata()),
         Blocks.sandstone.getStateFromMeta(BlockSandStone.EnumType.SMOOTH.getMetadata()),
         false
      );
      this.setBlockState(world, Blocks.air.getDefaultState(), 8, 6, 0, structureBoundingBox);
      this.setBlockState(world, Blocks.air.getDefaultState(), 12, 6, 0, structureBoundingBox);
      this.setBlockState(world, Blocks.stained_hardened_clay.getStateFromMeta(n6), 9, 5, 0, structureBoundingBox);
      this.setBlockState(world, Blocks.sandstone.getStateFromMeta(BlockSandStone.EnumType.CHISELED.getMetadata()), 10, 5, 0, structureBoundingBox);
      this.setBlockState(world, Blocks.stained_hardened_clay.getStateFromMeta(n6), 11, 5, 0, structureBoundingBox);
      this.fillWithBlocks(
         world,
         structureBoundingBox,
         8,
         -14,
         8,
         12,
         -11,
         12,
         Blocks.sandstone.getStateFromMeta(BlockSandStone.EnumType.SMOOTH.getMetadata()),
         Blocks.sandstone.getStateFromMeta(BlockSandStone.EnumType.SMOOTH.getMetadata()),
         false
      );
      this.fillWithBlocks(
         world,
         structureBoundingBox,
         8,
         -10,
         8,
         12,
         -10,
         12,
         Blocks.sandstone.getStateFromMeta(BlockSandStone.EnumType.CHISELED.getMetadata()),
         Blocks.sandstone.getStateFromMeta(BlockSandStone.EnumType.CHISELED.getMetadata()),
         false
      );
      this.fillWithBlocks(
         world,
         structureBoundingBox,
         8,
         -9,
         8,
         12,
         -9,
         12,
         Blocks.sandstone.getStateFromMeta(BlockSandStone.EnumType.SMOOTH.getMetadata()),
         Blocks.sandstone.getStateFromMeta(BlockSandStone.EnumType.SMOOTH.getMetadata()),
         false
      );
      this.fillWithBlocks(world, structureBoundingBox, 8, -8, 8, 12, -1, 12, Blocks.sandstone.getDefaultState(), Blocks.sandstone.getDefaultState(), false);
      this.fillWithBlocks(world, structureBoundingBox, 9, -11, 9, 11, -1, 11, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
      this.setBlockState(world, Blocks.stone_pressure_plate.getDefaultState(), 10, -11, 10, structureBoundingBox);
      this.fillWithBlocks(world, structureBoundingBox, 9, -13, 9, 11, -13, 11, Blocks.tnt.getDefaultState(), Blocks.air.getDefaultState(), false);
      this.setBlockState(world, Blocks.air.getDefaultState(), 8, -11, 10, structureBoundingBox);
      this.setBlockState(world, Blocks.air.getDefaultState(), 8, -10, 10, structureBoundingBox);
      this.setBlockState(world, Blocks.sandstone.getStateFromMeta(BlockSandStone.EnumType.CHISELED.getMetadata()), 7, -10, 10, structureBoundingBox);
      this.setBlockState(world, Blocks.sandstone.getStateFromMeta(BlockSandStone.EnumType.SMOOTH.getMetadata()), 7, -11, 10, structureBoundingBox);
      this.setBlockState(world, Blocks.air.getDefaultState(), 12, -11, 10, structureBoundingBox);
      this.setBlockState(world, Blocks.air.getDefaultState(), 12, -10, 10, structureBoundingBox);
      this.setBlockState(world, Blocks.sandstone.getStateFromMeta(BlockSandStone.EnumType.CHISELED.getMetadata()), 13, -10, 10, structureBoundingBox);
      this.setBlockState(world, Blocks.sandstone.getStateFromMeta(BlockSandStone.EnumType.SMOOTH.getMetadata()), 13, -11, 10, structureBoundingBox);
      this.setBlockState(world, Blocks.air.getDefaultState(), 10, -11, 8, structureBoundingBox);
      this.setBlockState(world, Blocks.air.getDefaultState(), 10, -10, 8, structureBoundingBox);
      this.setBlockState(world, Blocks.sandstone.getStateFromMeta(BlockSandStone.EnumType.CHISELED.getMetadata()), 10, -10, 7, structureBoundingBox);
      this.setBlockState(world, Blocks.sandstone.getStateFromMeta(BlockSandStone.EnumType.SMOOTH.getMetadata()), 10, -11, 7, structureBoundingBox);
      this.setBlockState(world, Blocks.air.getDefaultState(), 10, -11, 12, structureBoundingBox);
      this.setBlockState(world, Blocks.air.getDefaultState(), 10, -10, 12, structureBoundingBox);
      this.setBlockState(world, Blocks.sandstone.getStateFromMeta(BlockSandStone.EnumType.CHISELED.getMetadata()), 10, -10, 13, structureBoundingBox);
      this.setBlockState(world, Blocks.sandstone.getStateFromMeta(BlockSandStone.EnumType.SMOOTH.getMetadata()), 10, -11, 13, structureBoundingBox);

      for (Object object : EnumFacing.Plane.HORIZONTAL) {
         EnumFacing enumFacing = (EnumFacing)object;
         if (!this.hasPlacedChest[enumFacing.getHorizontalIndex()]) {
            int n8 = enumFacing.getFrontOffsetX() * 2;
            int n9 = enumFacing.getFrontOffsetZ() * 2;
            this.hasPlacedChest[enumFacing.getHorizontalIndex()] = this.generateChestContents(
               world,
               structureBoundingBox,
               random,
               10 + n8,
               -11,
               10 + n9,
               WeightedRandomChestContent.copyWithAddition(itemsToGenerateInTemple, Items.enchanted_book.getRandom(random)),
               2 + random.nextInt(5)
            );
         }
      }

      return true;
   }
}
