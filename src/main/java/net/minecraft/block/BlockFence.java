package net.minecraft.block;

import java.util.List;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemLead;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockFence extends Block {
   public static final PropertyBool NORTH = PropertyBool.create("north");
   public static final PropertyBool EAST = PropertyBool.create("east");
   public static final PropertyBool SOUTH = PropertyBool.create("south");
   public static final PropertyBool WEST = PropertyBool.create("west");

   @Override
   public int getMetaFromState(IBlockState iBlockState) {
      return 0;
   }

   @Override
   public boolean isFullCube() {
      return false;
   }

   @Override
   public boolean isOpaqueCube() {
      return false;
   }

   public BlockFence(Material material, MapColor blockMapColor) {
      super(material, blockMapColor);
      this.setDefaultState(
         this.blockState
            .getBaseState()
            .withProperty(NORTH, Boolean.FALSE)
            .withProperty(EAST, Boolean.FALSE)
            .withProperty(SOUTH, Boolean.FALSE)
            .withProperty(WEST, Boolean.FALSE)
      );
      this.setCreativeTab(CreativeTabs.tabDecorations);
   }

   public boolean canConnectTo(IBlockAccess iBlockAccess, BlockPos blockPos) {
      Block block = iBlockAccess.getBlockState(blockPos).getBlock();
      return block != Blocks.barrier
         && (
            block instanceof BlockFence && block.blockMaterial == this.blockMaterial
               || block instanceof BlockFenceGate
               || block.blockMaterial.isOpaque() && block.isFullCube() && block.blockMaterial != Material.gourd
         );
   }

   public BlockFence(Material material) {
      this(material, material.getMaterialMapColor());
   }

   @Override
   public boolean onBlockActivated(World world, BlockPos blockPos, IBlockState iBlockState, EntityPlayer entityPlayer, EnumFacing enumFacing, float f, float f2, float f3) {
      return world.isRemote || ItemLead.attachToFence(entityPlayer, world, blockPos);
   }

   @Override
   public boolean isPassable(IBlockAccess iBlockAccess, BlockPos blockPos) {
      return false;
   }

   @Override
   public IBlockState getActualState(IBlockState iBlockState, IBlockAccess iBlockAccess, BlockPos blockPos) {
      return iBlockState.withProperty(NORTH, this.canConnectTo(iBlockAccess, blockPos.north()))
         .withProperty(EAST, this.canConnectTo(iBlockAccess, blockPos.east()))
         .withProperty(SOUTH, this.canConnectTo(iBlockAccess, blockPos.south()))
         .withProperty(WEST, this.canConnectTo(iBlockAccess, blockPos.west()));
   }

   @Override
   public void addCollisionBoxesToList(World world, BlockPos blockPos, IBlockState iBlockState, AxisAlignedBB axisAlignedBB, List<AxisAlignedBB> list, Entity entity) {
      boolean flag = this.canConnectTo(world, blockPos.north());
      boolean flag2 = this.canConnectTo(world, blockPos.south());
      boolean flag3 = this.canConnectTo(world, blockPos.west());
      boolean flag4 = this.canConnectTo(world, blockPos.east());
      float f = 0.375F;
      float f2 = 0.625F;
      float f3 = 0.375F;
      float f4 = 0.625F;
      if (flag) {
         f3 = 0.0F;
      }

      if (flag2) {
         f4 = 1.0F;
      }

      if (flag || flag2) {
         this.setBlockBounds(f, 0.0F, f3, f2, 1.5F, f4);
         super.addCollisionBoxesToList(world, blockPos, iBlockState, axisAlignedBB, list, entity);
      }

      f3 = 0.375F;
      f4 = 0.625F;
      if (flag3) {
         f = 0.0F;
      }

      if (flag4) {
         f2 = 1.0F;
      }

      if (flag3 || flag4 || !flag && !flag2) {
         this.setBlockBounds(f, 0.0F, f3, f2, 1.5F, f4);
         super.addCollisionBoxesToList(world, blockPos, iBlockState, axisAlignedBB, list, entity);
      }

      if (flag) {
         f3 = 0.0F;
      }

      if (flag2) {
         f4 = 1.0F;
      }

      this.setBlockBounds(f, 0.0F, f3, f2, 1.0F, f4);
   }

   @Override
   public BlockState createBlockState() {
      return new BlockState(this, NORTH, EAST, WEST, SOUTH);
   }

   @Override
   public boolean shouldSideBeRendered2(IBlockAccess iBlockAccess, BlockPos blockPos, EnumFacing enumFacing) {
      return true;
   }

   @Override
   public void setBlockBoundsBasedOnState(IBlockAccess iBlockAccess, BlockPos blockPos) {
      boolean flag = this.canConnectTo(iBlockAccess, blockPos.north());
      boolean flag2 = this.canConnectTo(iBlockAccess, blockPos.south());
      boolean flag3 = this.canConnectTo(iBlockAccess, blockPos.west());
      boolean flag4 = this.canConnectTo(iBlockAccess, blockPos.east());
      float f = 0.375F;
      float f2 = 0.625F;
      float f3 = 0.375F;
      float f4 = 0.625F;
      if (flag) {
         f3 = 0.0F;
      }

      if (flag2) {
         f4 = 1.0F;
      }

      if (flag3) {
         f = 0.0F;
      }

      if (flag4) {
         f2 = 1.0F;
      }

      this.setBlockBounds(f, 0.0F, f3, f2, 1.0F, f4);
   }
}
