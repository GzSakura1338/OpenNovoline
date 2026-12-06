package net.minecraft.block;

import com.google.common.base.Predicates;
import java.util.List;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.IStringSerializable;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public abstract class BlockSlab extends Block {
   public static final PropertyEnum<BlockSlab.EnumBlockHalf> HALF = PropertyEnum.create("half", BlockSlab.EnumBlockHalf.class, Predicates.alwaysTrue());

   public abstract String getUnlocalizedName(int n);

   @Override
   public boolean isOpaqueCube() {
      return this.isDouble();
   }

   @Override
   public boolean shouldSideBeRendered2(IBlockAccess iBlockAccess, BlockPos blockPos, EnumFacing enumFacing) {
      if (this.isDouble()) {
         return super.shouldSideBeRendered2(iBlockAccess, blockPos, enumFacing);
      } else if (enumFacing != EnumFacing.UP && enumFacing != EnumFacing.DOWN && !super.shouldSideBeRendered2(iBlockAccess, blockPos, enumFacing)) {
         return false;
      } else {
         BlockPos blockPos2 = blockPos.offset(enumFacing.getOpposite());
         IBlockState iBlockState = iBlockAccess.getBlockState(blockPos);
         IBlockState iBlockState2 = iBlockAccess.getBlockState(blockPos2);
         boolean flag = isSlab(iBlockState.getBlock()) && iBlockState.getValue(HALF) == BlockSlab.EnumBlockHalf.TOP;
         boolean flag2 = isSlab(iBlockState2.getBlock()) && iBlockState2.getValue(HALF) == BlockSlab.EnumBlockHalf.TOP;
         return flag2
            ? enumFacing == EnumFacing.DOWN || enumFacing == EnumFacing.UP && super.shouldSideBeRendered2(iBlockAccess, blockPos, enumFacing) || !isSlab(iBlockState.getBlock()) || !flag
            : enumFacing == EnumFacing.UP || enumFacing == EnumFacing.DOWN && super.shouldSideBeRendered2(iBlockAccess, blockPos, enumFacing) || !isSlab(iBlockState.getBlock()) || flag;
      }
   }

   public abstract boolean isDouble();

   @Override
   public void addCollisionBoxesToList(World world, BlockPos blockPos, IBlockState iBlockState, AxisAlignedBB axisAlignedBB, List<AxisAlignedBB> list, Entity entity) {
      this.setBlockBoundsBasedOnState(world, blockPos);
      super.addCollisionBoxesToList(world, blockPos, iBlockState, axisAlignedBB, list, entity);
   }

   @Override
   public boolean isFullCube() {
      return this.isDouble();
   }

   public BlockSlab(Material material) {
      super(material);
      if (this.isDouble()) {
         this.fullBlock = true;
      } else {
         this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 0.5F, 1.0F);
      }

      this.setLightOpacity(255);
   }

   @Override
   public IBlockState onBlockPlaced(World world, BlockPos blockPos, EnumFacing enumFacing, float f, float f2, float f3, int n, EntityLivingBase entityLivingBase) {
      IBlockState iBlockState = super.onBlockPlaced(world, blockPos, enumFacing, f, f2, f3, n, entityLivingBase).withProperty(HALF, BlockSlab.EnumBlockHalf.BOTTOM);
      return this.isDouble()
         ? iBlockState
         : (enumFacing == EnumFacing.DOWN || enumFacing != EnumFacing.UP && !(f2 <= 0.5) ? iBlockState.withProperty(HALF, BlockSlab.EnumBlockHalf.TOP) : iBlockState);
   }

   @Override
   public void setBlockBoundsBasedOnState(IBlockAccess iBlockAccess, BlockPos blockPos) {
      if (this.isDouble()) {
         this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
      } else {
         IBlockState iBlockState = iBlockAccess.getBlockState(blockPos);
         if (iBlockState.getBlock() == this) {
            if (iBlockState.getValue(HALF) == BlockSlab.EnumBlockHalf.TOP) {
               this.setBlockBounds(0.0F, 0.5F, 0.0F, 1.0F, 1.0F, 1.0F);
            } else {
               this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 0.5F, 1.0F);
            }
         }
      }
   }

   @Override
   public boolean canSilkHarvest() {
      return false;
   }

   @Override
   public int quantityDropped(Random random) {
      return this.isDouble() ? 2 : 1;
   }

   @Override
   public void setBlockBoundsForItemRender() {
      if (this.isDouble()) {
         this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
      } else {
         this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 0.5F, 1.0F);
      }
   }

   public static boolean isSlab(Block block) {
      return block == Blocks.stone_slab || block == Blocks.wooden_slab || block == Blocks.stone_slab2;
   }

   public abstract IProperty<?> getVariantProperty();

   @Override
   public int getDamageValue(World world, BlockPos blockPos) {
      return super.getDamageValue(world, blockPos) & 7;
   }

   public abstract Object getVariant(ItemStack itemStack);

   public static enum EnumBlockHalf implements IStringSerializable {
      TOP("top"),
      BOTTOM("bottom");

      private final String name2;

      private EnumBlockHalf(String name2) {
         this.name2 = name2;
      }

      @Override
      public String getName() {
         return this.name2;
      }

      public String toString() {
         return this.name2;
      }
   }
}
