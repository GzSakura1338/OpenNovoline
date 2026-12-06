package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockPane extends Block {
   public static final PropertyBool NORTH = PropertyBool.create("north");
   public static final PropertyBool EAST = PropertyBool.create("east");
   public static final PropertyBool SOUTH = PropertyBool.create("south");
   public static final PropertyBool WEST = PropertyBool.create("west");
   private final boolean canDrop;

   @Override
   public boolean isFullCube() {
      return false;
   }

   @Override
   public boolean isOpaqueCube() {
      return false;
   }

   public final boolean canPaneConnectToBlock(Block block) {
      return block.isFullBlock()
         || block == this
         || block == Blocks.glass
         || block == Blocks.stained_glass
         || block == Blocks.stained_glass_pane
         || block instanceof BlockPane;
   }

   @Override
   public void addCollisionBoxesToList(World world, BlockPos blockPos, IBlockState iBlockState, AxisAlignedBB axisAlignedBB, List<AxisAlignedBB> list, Entity entity) {
      boolean flag = this.canPaneConnectToBlock(world.getBlockState(blockPos.north()).getBlock());
      boolean flag2 = this.canPaneConnectToBlock(world.getBlockState(blockPos.south()).getBlock());
      boolean flag3 = this.canPaneConnectToBlock(world.getBlockState(blockPos.west()).getBlock());
      boolean flag4 = this.canPaneConnectToBlock(world.getBlockState(blockPos.east()).getBlock());
      if ((!flag3 || !flag4) && (flag3 || flag4 || flag || flag2)) {
         if (flag3) {
            this.setBlockBounds(0.0F, 0.0F, 0.4375F, 0.5F, 1.0F, 0.5625F);
            super.addCollisionBoxesToList(world, blockPos, iBlockState, axisAlignedBB, list, entity);
         } else if (flag4) {
            this.setBlockBounds(0.5F, 0.0F, 0.4375F, 1.0F, 1.0F, 0.5625F);
            super.addCollisionBoxesToList(world, blockPos, iBlockState, axisAlignedBB, list, entity);
         }
      } else {
         this.setBlockBounds(0.0F, 0.0F, 0.4375F, 1.0F, 1.0F, 0.5625F);
         super.addCollisionBoxesToList(world, blockPos, iBlockState, axisAlignedBB, list, entity);
      }

      if ((!flag || !flag2) && (flag3 || flag4 || flag || flag2)) {
         if (flag) {
            this.setBlockBounds(0.4375F, 0.0F, 0.0F, 0.5625F, 1.0F, 0.5F);
            super.addCollisionBoxesToList(world, blockPos, iBlockState, axisAlignedBB, list, entity);
         } else if (flag2) {
            this.setBlockBounds(0.4375F, 0.0F, 0.5F, 0.5625F, 1.0F, 1.0F);
            super.addCollisionBoxesToList(world, blockPos, iBlockState, axisAlignedBB, list, entity);
         }
      } else {
         this.setBlockBounds(0.4375F, 0.0F, 0.0F, 0.5625F, 1.0F, 1.0F);
         super.addCollisionBoxesToList(world, blockPos, iBlockState, axisAlignedBB, list, entity);
      }
   }

   @Override
   public boolean shouldSideBeRendered2(IBlockAccess iBlockAccess, BlockPos blockPos, EnumFacing enumFacing) {
      return iBlockAccess.getBlockState(blockPos).getBlock() != this && super.shouldSideBeRendered2(iBlockAccess, blockPos, enumFacing);
   }

   public BlockPane(Material material, boolean canDrop) {
      super(material);
      this.setDefaultState(
         this.blockState
            .getBaseState()
            .withProperty(NORTH, Boolean.FALSE)
            .withProperty(EAST, Boolean.FALSE)
            .withProperty(SOUTH, Boolean.FALSE)
            .withProperty(WEST, Boolean.FALSE)
      );
      this.canDrop = canDrop;
      this.setCreativeTab(CreativeTabs.tabDecorations);
   }

   @Override
   public BlockState createBlockState() {
      return new BlockState(this, NORTH, EAST, WEST, SOUTH);
   }

   @Override
   public boolean canSilkHarvest() {
      return true;
   }

   @Override
   public void setBlockBoundsForItemRender() {
      this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
   }

   @Override
   public EnumWorldBlockLayer getBlockLayer() {
      return EnumWorldBlockLayer.CUTOUT_MIPPED;
   }

   @Override
   public IBlockState getActualState(IBlockState iBlockState, IBlockAccess iBlockAccess, BlockPos blockPos) {
      return iBlockState.withProperty(NORTH, this.canPaneConnectToBlock(iBlockAccess.getBlockState(blockPos.north()).getBlock()))
         .withProperty(SOUTH, this.canPaneConnectToBlock(iBlockAccess.getBlockState(blockPos.south()).getBlock()))
         .withProperty(WEST, this.canPaneConnectToBlock(iBlockAccess.getBlockState(blockPos.west()).getBlock()))
         .withProperty(EAST, this.canPaneConnectToBlock(iBlockAccess.getBlockState(blockPos.east()).getBlock()));
   }

   @Override
   public void setBlockBoundsBasedOnState(IBlockAccess iBlockAccess, BlockPos blockPos) {
      float f = 0.4375F;
      float f2 = 0.5625F;
      float f3 = 0.4375F;
      float f4 = 0.5625F;
      boolean flag = this.canPaneConnectToBlock(iBlockAccess.getBlockState(blockPos.north()).getBlock());
      boolean flag2 = this.canPaneConnectToBlock(iBlockAccess.getBlockState(blockPos.south()).getBlock());
      boolean flag3 = this.canPaneConnectToBlock(iBlockAccess.getBlockState(blockPos.west()).getBlock());
      boolean flag4 = this.canPaneConnectToBlock(iBlockAccess.getBlockState(blockPos.east()).getBlock());
      if ((!flag3 || !flag4) && (flag3 || flag4 || flag || flag2)) {
         if (flag3) {
            f = 0.0F;
         } else if (flag4) {
            f2 = 1.0F;
         }
      } else {
         f = 0.0F;
         f2 = 1.0F;
      }

      if ((!flag || !flag2) && (flag3 || flag4 || flag || flag2)) {
         if (flag) {
            f3 = 0.0F;
         } else if (flag2) {
            f4 = 1.0F;
         }
      } else {
         f3 = 0.0F;
         f4 = 1.0F;
      }

      this.setBlockBounds(f, 0.0F, f3, f2, 1.0F, f4);
   }

   @Override
   public Item getItemDropped(IBlockState iBlockState, Random random, int n) {
      return !this.canDrop ? null : super.getItemDropped(iBlockState, random, n);
   }

   @Override
   public int getMetaFromState(IBlockState iBlockState) {
      return 0;
   }
}
