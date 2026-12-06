package net.minecraft.world.gen.structure;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.minecraft.block.BlockLever;
import net.minecraft.block.BlockStoneBrick;
import net.minecraft.block.BlockTripWire;
import net.minecraft.block.BlockTripWireHook;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.world.World;

public class ComponentScatteredFeaturePieces$JunglePyramid extends ComponentScatteredFeaturePieces$Feature {
   private static final List<WeightedRandomChestContent> junglePyramidMainChestLoot = Lists.<WeightedRandomChestContent>newArrayList(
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
   private static final List<WeightedRandomChestContent> junglePyramidArrowLoot = Lists.<WeightedRandomChestContent>newArrayList(
      new WeightedRandomChestContent(Items.arrow, 0, 2, 7, 30)
   );
   private static ComponentScatteredFeaturePiecesJunglePyramidStones junglePyramidsRandomScatteredStones = new ComponentScatteredFeaturePiecesJunglePyramidStones();
   private boolean placedTrap1;
   private boolean placedTrap2;
   private boolean placedMainChest;
   private boolean placedHiddenChest;

   @Override
   public void readStructureFromNBT(NBTTagCompound nbtTagCompound) {
      super.readStructureFromNBT(nbtTagCompound);
      this.placedMainChest = nbtTagCompound.getBoolean("placedMainChest");
      this.placedHiddenChest = nbtTagCompound.getBoolean("placedHiddenChest");
      this.placedTrap1 = nbtTagCompound.getBoolean("placedTrap1");
      this.placedTrap2 = nbtTagCompound.getBoolean("placedTrap2");
   }

   @Override
   public void writeStructureToNBT(NBTTagCompound nbtTagCompound) {
      super.writeStructureToNBT(nbtTagCompound);
      nbtTagCompound.setBoolean("placedMainChest", this.placedMainChest);
      nbtTagCompound.setBoolean("placedHiddenChest", this.placedHiddenChest);
      nbtTagCompound.setBoolean("placedTrap1", this.placedTrap1);
      nbtTagCompound.setBoolean("placedTrap2", this.placedTrap2);
   }

   public ComponentScatteredFeaturePieces$JunglePyramid(Random random, int n, int n2) {
      super(random, n, 64, n2, 12, 10, 15);
   }

   public ComponentScatteredFeaturePieces$JunglePyramid() {
   }

   @Override
   public boolean addComponentParts(World world, Random random, StructureBoundingBox structureBoundingBox) {
      if (!this.updateAverageGroundLevel(world, structureBoundingBox, 0)) {
         return false;
      } else {
         int n = this.getMetadataWithOffset(Blocks.stone_stairs, 3);
         int n2 = this.getMetadataWithOffset(Blocks.stone_stairs, 2);
         int n3 = this.getMetadataWithOffset(Blocks.stone_stairs, 0);
         int n4 = this.getMetadataWithOffset(Blocks.stone_stairs, 1);
         this.fillWithRandomizedBlocks(
            world, structureBoundingBox, 0, -4, 0, this.scatteredFeatureSizeX - 1, 0, this.scatteredFeatureSizeZ - 1, false, random, junglePyramidsRandomScatteredStones
         );
         this.fillWithRandomizedBlocks(world, structureBoundingBox, 2, 1, 2, 9, 2, 2, false, random, junglePyramidsRandomScatteredStones);
         this.fillWithRandomizedBlocks(world, structureBoundingBox, 2, 1, 12, 9, 2, 12, false, random, junglePyramidsRandomScatteredStones);
         this.fillWithRandomizedBlocks(world, structureBoundingBox, 2, 1, 3, 2, 2, 11, false, random, junglePyramidsRandomScatteredStones);
         this.fillWithRandomizedBlocks(world, structureBoundingBox, 9, 1, 3, 9, 2, 11, false, random, junglePyramidsRandomScatteredStones);
         this.fillWithRandomizedBlocks(world, structureBoundingBox, 1, 3, 1, 10, 6, 1, false, random, junglePyramidsRandomScatteredStones);
         this.fillWithRandomizedBlocks(world, structureBoundingBox, 1, 3, 13, 10, 6, 13, false, random, junglePyramidsRandomScatteredStones);
         this.fillWithRandomizedBlocks(world, structureBoundingBox, 1, 3, 2, 1, 6, 12, false, random, junglePyramidsRandomScatteredStones);
         this.fillWithRandomizedBlocks(world, structureBoundingBox, 10, 3, 2, 10, 6, 12, false, random, junglePyramidsRandomScatteredStones);
         this.fillWithRandomizedBlocks(world, structureBoundingBox, 2, 3, 2, 9, 3, 12, false, random, junglePyramidsRandomScatteredStones);
         this.fillWithRandomizedBlocks(world, structureBoundingBox, 2, 6, 2, 9, 6, 12, false, random, junglePyramidsRandomScatteredStones);
         this.fillWithRandomizedBlocks(world, structureBoundingBox, 3, 7, 3, 8, 7, 11, false, random, junglePyramidsRandomScatteredStones);
         this.fillWithRandomizedBlocks(world, structureBoundingBox, 4, 8, 4, 7, 8, 10, false, random, junglePyramidsRandomScatteredStones);
         this.fillWithAir(world, structureBoundingBox, 3, 1, 3, 8, 2, 11);
         this.fillWithAir(world, structureBoundingBox, 4, 3, 6, 7, 3, 9);
         this.fillWithAir(world, structureBoundingBox, 2, 4, 2, 9, 5, 12);
         this.fillWithAir(world, structureBoundingBox, 4, 6, 5, 7, 6, 9);
         this.fillWithAir(world, structureBoundingBox, 5, 7, 6, 6, 7, 8);
         this.fillWithAir(world, structureBoundingBox, 5, 1, 2, 6, 2, 2);
         this.fillWithAir(world, structureBoundingBox, 5, 2, 12, 6, 2, 12);
         this.fillWithAir(world, structureBoundingBox, 5, 5, 1, 6, 5, 1);
         this.fillWithAir(world, structureBoundingBox, 5, 5, 13, 6, 5, 13);
         this.setBlockState(world, Blocks.air.getDefaultState(), 1, 5, 5, structureBoundingBox);
         this.setBlockState(world, Blocks.air.getDefaultState(), 10, 5, 5, structureBoundingBox);
         this.setBlockState(world, Blocks.air.getDefaultState(), 1, 5, 9, structureBoundingBox);
         this.setBlockState(world, Blocks.air.getDefaultState(), 10, 5, 9, structureBoundingBox);

         for (int i = 0; i <= 14; i += 14) {
            this.fillWithRandomizedBlocks(world, structureBoundingBox, 2, 4, i, 2, 5, i, false, random, junglePyramidsRandomScatteredStones);
            this.fillWithRandomizedBlocks(world, structureBoundingBox, 4, 4, i, 4, 5, i, false, random, junglePyramidsRandomScatteredStones);
            this.fillWithRandomizedBlocks(world, structureBoundingBox, 7, 4, i, 7, 5, i, false, random, junglePyramidsRandomScatteredStones);
            this.fillWithRandomizedBlocks(world, structureBoundingBox, 9, 4, i, 9, 5, i, false, random, junglePyramidsRandomScatteredStones);
         }

         this.fillWithRandomizedBlocks(world, structureBoundingBox, 5, 6, 0, 6, 6, 0, false, random, junglePyramidsRandomScatteredStones);

         for (int j = 0; j <= 11; j += 11) {
            for (int k = 2; k <= 12; k += 2) {
               this.fillWithRandomizedBlocks(world, structureBoundingBox, j, 4, k, j, 5, k, false, random, junglePyramidsRandomScatteredStones);
            }

            this.fillWithRandomizedBlocks(world, structureBoundingBox, j, 6, 5, j, 6, 5, false, random, junglePyramidsRandomScatteredStones);
            this.fillWithRandomizedBlocks(world, structureBoundingBox, j, 6, 9, j, 6, 9, false, random, junglePyramidsRandomScatteredStones);
         }

         this.fillWithRandomizedBlocks(world, structureBoundingBox, 2, 7, 2, 2, 9, 2, false, random, junglePyramidsRandomScatteredStones);
         this.fillWithRandomizedBlocks(world, structureBoundingBox, 9, 7, 2, 9, 9, 2, false, random, junglePyramidsRandomScatteredStones);
         this.fillWithRandomizedBlocks(world, structureBoundingBox, 2, 7, 12, 2, 9, 12, false, random, junglePyramidsRandomScatteredStones);
         this.fillWithRandomizedBlocks(world, structureBoundingBox, 9, 7, 12, 9, 9, 12, false, random, junglePyramidsRandomScatteredStones);
         this.fillWithRandomizedBlocks(world, structureBoundingBox, 4, 9, 4, 4, 9, 4, false, random, junglePyramidsRandomScatteredStones);
         this.fillWithRandomizedBlocks(world, structureBoundingBox, 7, 9, 4, 7, 9, 4, false, random, junglePyramidsRandomScatteredStones);
         this.fillWithRandomizedBlocks(world, structureBoundingBox, 4, 9, 10, 4, 9, 10, false, random, junglePyramidsRandomScatteredStones);
         this.fillWithRandomizedBlocks(world, structureBoundingBox, 7, 9, 10, 7, 9, 10, false, random, junglePyramidsRandomScatteredStones);
         this.fillWithRandomizedBlocks(world, structureBoundingBox, 5, 9, 7, 6, 9, 7, false, random, junglePyramidsRandomScatteredStones);
         this.setBlockState(world, Blocks.stone_stairs.getStateFromMeta(n), 5, 9, 6, structureBoundingBox);
         this.setBlockState(world, Blocks.stone_stairs.getStateFromMeta(n), 6, 9, 6, structureBoundingBox);
         this.setBlockState(world, Blocks.stone_stairs.getStateFromMeta(n2), 5, 9, 8, structureBoundingBox);
         this.setBlockState(world, Blocks.stone_stairs.getStateFromMeta(n2), 6, 9, 8, structureBoundingBox);
         this.setBlockState(world, Blocks.stone_stairs.getStateFromMeta(n), 4, 0, 0, structureBoundingBox);
         this.setBlockState(world, Blocks.stone_stairs.getStateFromMeta(n), 5, 0, 0, structureBoundingBox);
         this.setBlockState(world, Blocks.stone_stairs.getStateFromMeta(n), 6, 0, 0, structureBoundingBox);
         this.setBlockState(world, Blocks.stone_stairs.getStateFromMeta(n), 7, 0, 0, structureBoundingBox);
         this.setBlockState(world, Blocks.stone_stairs.getStateFromMeta(n), 4, 1, 8, structureBoundingBox);
         this.setBlockState(world, Blocks.stone_stairs.getStateFromMeta(n), 4, 2, 9, structureBoundingBox);
         this.setBlockState(world, Blocks.stone_stairs.getStateFromMeta(n), 4, 3, 10, structureBoundingBox);
         this.setBlockState(world, Blocks.stone_stairs.getStateFromMeta(n), 7, 1, 8, structureBoundingBox);
         this.setBlockState(world, Blocks.stone_stairs.getStateFromMeta(n), 7, 2, 9, structureBoundingBox);
         this.setBlockState(world, Blocks.stone_stairs.getStateFromMeta(n), 7, 3, 10, structureBoundingBox);
         this.fillWithRandomizedBlocks(world, structureBoundingBox, 4, 1, 9, 4, 1, 9, false, random, junglePyramidsRandomScatteredStones);
         this.fillWithRandomizedBlocks(world, structureBoundingBox, 7, 1, 9, 7, 1, 9, false, random, junglePyramidsRandomScatteredStones);
         this.fillWithRandomizedBlocks(world, structureBoundingBox, 4, 1, 10, 7, 2, 10, false, random, junglePyramidsRandomScatteredStones);
         this.fillWithRandomizedBlocks(world, structureBoundingBox, 5, 4, 5, 6, 4, 5, false, random, junglePyramidsRandomScatteredStones);
         this.setBlockState(world, Blocks.stone_stairs.getStateFromMeta(n3), 4, 4, 5, structureBoundingBox);
         this.setBlockState(world, Blocks.stone_stairs.getStateFromMeta(n4), 7, 4, 5, structureBoundingBox);

         for (int l = 0; l < 4; l++) {
            this.setBlockState(world, Blocks.stone_stairs.getStateFromMeta(n2), 5, 0 - l, 6 + l, structureBoundingBox);
            this.setBlockState(world, Blocks.stone_stairs.getStateFromMeta(n2), 6, 0 - l, 6 + l, structureBoundingBox);
            this.fillWithAir(world, structureBoundingBox, 5, 0 - l, 7 + l, 6, 0 - l, 9 + l);
         }

         this.fillWithAir(world, structureBoundingBox, 1, -3, 12, 10, -1, 13);
         this.fillWithAir(world, structureBoundingBox, 1, -3, 1, 3, -1, 13);
         this.fillWithAir(world, structureBoundingBox, 1, -3, 1, 9, -1, 5);

         for (int m = 1; m <= 13; m += 2) {
            this.fillWithRandomizedBlocks(world, structureBoundingBox, 1, -3, m, 1, -2, m, false, random, junglePyramidsRandomScatteredStones);
         }

         for (int index = 2; index <= 12; index += 2) {
            this.fillWithRandomizedBlocks(world, structureBoundingBox, 1, -1, index, 3, -1, index, false, random, junglePyramidsRandomScatteredStones);
         }

         this.fillWithRandomizedBlocks(world, structureBoundingBox, 2, -2, 1, 5, -2, 1, false, random, junglePyramidsRandomScatteredStones);
         this.fillWithRandomizedBlocks(world, structureBoundingBox, 7, -2, 1, 9, -2, 1, false, random, junglePyramidsRandomScatteredStones);
         this.fillWithRandomizedBlocks(world, structureBoundingBox, 6, -3, 1, 6, -3, 1, false, random, junglePyramidsRandomScatteredStones);
         this.fillWithRandomizedBlocks(world, structureBoundingBox, 6, -1, 1, 6, -1, 1, false, random, junglePyramidsRandomScatteredStones);
         this.setBlockState(
            world,
            Blocks.tripwire_hook
               .getStateFromMeta(this.getMetadataWithOffset(Blocks.tripwire_hook, EnumFacing.EAST.getHorizontalIndex()))
               .withProperty(BlockTripWireHook.ATTACHED, Boolean.TRUE),
            1,
            -3,
            8,
            structureBoundingBox
         );
         this.setBlockState(
            world,
            Blocks.tripwire_hook
               .getStateFromMeta(this.getMetadataWithOffset(Blocks.tripwire_hook, EnumFacing.WEST.getHorizontalIndex()))
               .withProperty(BlockTripWireHook.ATTACHED, Boolean.TRUE),
            4,
            -3,
            8,
            structureBoundingBox
         );
         this.setBlockState(world, Blocks.tripwire.getDefaultState().withProperty(BlockTripWire.ATTACHED, Boolean.TRUE), 2, -3, 8, structureBoundingBox);
         this.setBlockState(world, Blocks.tripwire.getDefaultState().withProperty(BlockTripWire.ATTACHED, Boolean.TRUE), 3, -3, 8, structureBoundingBox);
         this.setBlockState(world, Blocks.redstone_wire.getDefaultState(), 5, -3, 7, structureBoundingBox);
         this.setBlockState(world, Blocks.redstone_wire.getDefaultState(), 5, -3, 6, structureBoundingBox);
         this.setBlockState(world, Blocks.redstone_wire.getDefaultState(), 5, -3, 5, structureBoundingBox);
         this.setBlockState(world, Blocks.redstone_wire.getDefaultState(), 5, -3, 4, structureBoundingBox);
         this.setBlockState(world, Blocks.redstone_wire.getDefaultState(), 5, -3, 3, structureBoundingBox);
         this.setBlockState(world, Blocks.redstone_wire.getDefaultState(), 5, -3, 2, structureBoundingBox);
         this.setBlockState(world, Blocks.redstone_wire.getDefaultState(), 5, -3, 1, structureBoundingBox);
         this.setBlockState(world, Blocks.redstone_wire.getDefaultState(), 4, -3, 1, structureBoundingBox);
         this.setBlockState(world, Blocks.mossy_cobblestone.getDefaultState(), 3, -3, 1, structureBoundingBox);
         if (!this.placedTrap1) {
            this.placedTrap1 = this.generateDispenserContents(world, structureBoundingBox, random, 3, -2, 1, EnumFacing.NORTH.getIndex(), junglePyramidArrowLoot, 2);
         }

         this.setBlockState(world, Blocks.vine.getStateFromMeta(15), 3, -2, 2, structureBoundingBox);
         this.setBlockState(
            world,
            Blocks.tripwire_hook
               .getStateFromMeta(this.getMetadataWithOffset(Blocks.tripwire_hook, EnumFacing.NORTH.getHorizontalIndex()))
               .withProperty(BlockTripWireHook.ATTACHED, Boolean.TRUE),
            7,
            -3,
            1,
            structureBoundingBox
         );
         this.setBlockState(
            world,
            Blocks.tripwire_hook
               .getStateFromMeta(this.getMetadataWithOffset(Blocks.tripwire_hook, EnumFacing.SOUTH.getHorizontalIndex()))
               .withProperty(BlockTripWireHook.ATTACHED, Boolean.TRUE),
            7,
            -3,
            5,
            structureBoundingBox
         );
         this.setBlockState(world, Blocks.tripwire.getDefaultState().withProperty(BlockTripWire.ATTACHED, Boolean.TRUE), 7, -3, 2, structureBoundingBox);
         this.setBlockState(world, Blocks.tripwire.getDefaultState().withProperty(BlockTripWire.ATTACHED, Boolean.TRUE), 7, -3, 3, structureBoundingBox);
         this.setBlockState(world, Blocks.tripwire.getDefaultState().withProperty(BlockTripWire.ATTACHED, Boolean.TRUE), 7, -3, 4, structureBoundingBox);
         this.setBlockState(world, Blocks.redstone_wire.getDefaultState(), 8, -3, 6, structureBoundingBox);
         this.setBlockState(world, Blocks.redstone_wire.getDefaultState(), 9, -3, 6, structureBoundingBox);
         this.setBlockState(world, Blocks.redstone_wire.getDefaultState(), 9, -3, 5, structureBoundingBox);
         this.setBlockState(world, Blocks.mossy_cobblestone.getDefaultState(), 9, -3, 4, structureBoundingBox);
         this.setBlockState(world, Blocks.redstone_wire.getDefaultState(), 9, -2, 4, structureBoundingBox);
         if (!this.placedTrap2) {
            this.placedTrap2 = this.generateDispenserContents(world, structureBoundingBox, random, 9, -2, 3, EnumFacing.WEST.getIndex(), junglePyramidArrowLoot, 2);
         }

         this.setBlockState(world, Blocks.vine.getStateFromMeta(15), 8, -1, 3, structureBoundingBox);
         this.setBlockState(world, Blocks.vine.getStateFromMeta(15), 8, -2, 3, structureBoundingBox);
         if (!this.placedMainChest) {
            this.placedMainChest = this.generateChestContents(
               world,
               structureBoundingBox,
               random,
               8,
               -3,
               3,
               WeightedRandomChestContent.copyWithAddition(junglePyramidMainChestLoot, Items.enchanted_book.getRandom(random)),
               2 + random.nextInt(5)
            );
         }

         this.setBlockState(world, Blocks.mossy_cobblestone.getDefaultState(), 9, -3, 2, structureBoundingBox);
         this.setBlockState(world, Blocks.mossy_cobblestone.getDefaultState(), 8, -3, 1, structureBoundingBox);
         this.setBlockState(world, Blocks.mossy_cobblestone.getDefaultState(), 4, -3, 5, structureBoundingBox);
         this.setBlockState(world, Blocks.mossy_cobblestone.getDefaultState(), 5, -2, 5, structureBoundingBox);
         this.setBlockState(world, Blocks.mossy_cobblestone.getDefaultState(), 5, -1, 5, structureBoundingBox);
         this.setBlockState(world, Blocks.mossy_cobblestone.getDefaultState(), 6, -3, 5, structureBoundingBox);
         this.setBlockState(world, Blocks.mossy_cobblestone.getDefaultState(), 7, -2, 5, structureBoundingBox);
         this.setBlockState(world, Blocks.mossy_cobblestone.getDefaultState(), 7, -1, 5, structureBoundingBox);
         this.setBlockState(world, Blocks.mossy_cobblestone.getDefaultState(), 8, -3, 5, structureBoundingBox);
         this.fillWithRandomizedBlocks(world, structureBoundingBox, 9, -1, 1, 9, -1, 5, false, random, junglePyramidsRandomScatteredStones);
         this.fillWithAir(world, structureBoundingBox, 8, -3, 8, 10, -1, 10);
         this.setBlockState(world, Blocks.stonebrick.getStateFromMeta(BlockStoneBrick.CHISELED_META), 8, -2, 11, structureBoundingBox);
         this.setBlockState(world, Blocks.stonebrick.getStateFromMeta(BlockStoneBrick.CHISELED_META), 9, -2, 11, structureBoundingBox);
         this.setBlockState(world, Blocks.stonebrick.getStateFromMeta(BlockStoneBrick.CHISELED_META), 10, -2, 11, structureBoundingBox);
         this.setBlockState(
            world,
            Blocks.lever
               .getStateFromMeta(BlockLever.getMetadataForFacing(EnumFacing.getFront(this.getMetadataWithOffset(Blocks.lever, EnumFacing.NORTH.getIndex())))),
            8,
            -2,
            12,
            structureBoundingBox
         );
         this.setBlockState(
            world,
            Blocks.lever
               .getStateFromMeta(BlockLever.getMetadataForFacing(EnumFacing.getFront(this.getMetadataWithOffset(Blocks.lever, EnumFacing.NORTH.getIndex())))),
            9,
            -2,
            12,
            structureBoundingBox
         );
         this.setBlockState(
            world,
            Blocks.lever
               .getStateFromMeta(BlockLever.getMetadataForFacing(EnumFacing.getFront(this.getMetadataWithOffset(Blocks.lever, EnumFacing.NORTH.getIndex())))),
            10,
            -2,
            12,
            structureBoundingBox
         );
         this.fillWithRandomizedBlocks(world, structureBoundingBox, 8, -3, 8, 8, -3, 10, false, random, junglePyramidsRandomScatteredStones);
         this.fillWithRandomizedBlocks(world, structureBoundingBox, 10, -3, 8, 10, -3, 10, false, random, junglePyramidsRandomScatteredStones);
         this.setBlockState(world, Blocks.mossy_cobblestone.getDefaultState(), 10, -2, 9, structureBoundingBox);
         this.setBlockState(world, Blocks.redstone_wire.getDefaultState(), 8, -2, 9, structureBoundingBox);
         this.setBlockState(world, Blocks.redstone_wire.getDefaultState(), 8, -2, 10, structureBoundingBox);
         this.setBlockState(world, Blocks.redstone_wire.getDefaultState(), 10, -1, 9, structureBoundingBox);
         this.setBlockState(world, Blocks.sticky_piston.getStateFromMeta(EnumFacing.UP.getIndex()), 9, -2, 8, structureBoundingBox);
         this.setBlockState(
            world, Blocks.sticky_piston.getStateFromMeta(this.getMetadataWithOffset(Blocks.sticky_piston, EnumFacing.WEST.getIndex())), 10, -2, 8, structureBoundingBox
         );
         this.setBlockState(
            world, Blocks.sticky_piston.getStateFromMeta(this.getMetadataWithOffset(Blocks.sticky_piston, EnumFacing.WEST.getIndex())), 10, -1, 8, structureBoundingBox
         );
         this.setBlockState(
            world,
            Blocks.unpowered_repeater.getStateFromMeta(this.getMetadataWithOffset(Blocks.unpowered_repeater, EnumFacing.NORTH.getHorizontalIndex())),
            10,
            -2,
            10,
            structureBoundingBox
         );
         if (!this.placedHiddenChest) {
            this.placedHiddenChest = this.generateChestContents(
               world,
               structureBoundingBox,
               random,
               9,
               -3,
               10,
               WeightedRandomChestContent.copyWithAddition(junglePyramidMainChestLoot, Items.enchanted_book.getRandom(random)),
               2 + random.nextInt(5)
            );
         }

         return true;
      }
   }
}
