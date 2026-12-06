package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.block.BlockSlab;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class ItemSlab extends ItemBlock {
   private final BlockSlab doubleSlab;
   private final BlockSlab singleSlab;

   @Override
   public boolean canPlaceBlockOnSide(World world, BlockPos blockPos, EnumFacing enumFacing, EntityPlayer entityPlayer, ItemStack itemStack) {
      IProperty variantProperty = this.singleSlab.getVariantProperty();
      Object object = this.singleSlab.getVariant(itemStack);
      IBlockState iBlockState = world.getBlockState(blockPos);
      if (iBlockState.getBlock() == this.singleSlab) {
         boolean flag = iBlockState.getValue(BlockSlab.HALF) == BlockSlab.EnumBlockHalf.TOP;
         if ((enumFacing == EnumFacing.UP && !flag || enumFacing == EnumFacing.DOWN && flag) && object == iBlockState.getValue(variantProperty)) {
            return true;
         }
      }

      BlockPos blockPos2 = blockPos.offset(enumFacing);
      IBlockState iBlockState2 = world.getBlockState(blockPos2);
      return iBlockState2.getBlock() == this.singleSlab && object == iBlockState2.getValue(variantProperty) || super.canPlaceBlockOnSide(world, blockPos, enumFacing, entityPlayer, itemStack);
   }

   public ItemSlab(Block block, BlockSlab singleSlab, BlockSlab doubleSlab) {
      super(block);
      this.singleSlab = singleSlab;
      this.doubleSlab = doubleSlab;
      this.setMaxDamage(0);
      this.setHasSubtypes(true);
   }

   @Override
   public int getMetadata(int n) {
      return n;
   }

   @Override
   public boolean onItemUse(ItemStack itemStack, EntityPlayer entityPlayer, World world, BlockPos blockPos, EnumFacing enumFacing, float f, float f2, float f3) {
      if (itemStack.stackSize == 0) {
         return false;
      } else if (!entityPlayer.canPlayerEdit(blockPos.offset(enumFacing), enumFacing, itemStack)) {
         return false;
      } else {
         Object object = this.singleSlab.getVariant(itemStack);
         IBlockState iBlockState = world.getBlockState(blockPos);
         if (iBlockState.getBlock() == this.singleSlab) {
            IProperty variantProperty = this.singleSlab.getVariantProperty();
            Comparable comparable = iBlockState.getValue(variantProperty);
            BlockSlab.EnumBlockHalf enumBlockHalf = iBlockState.getValue(BlockSlab.HALF);
            if ((enumFacing == EnumFacing.UP && enumBlockHalf == BlockSlab.EnumBlockHalf.BOTTOM || enumFacing == EnumFacing.DOWN && enumBlockHalf == BlockSlab.EnumBlockHalf.TOP)
               && comparable == object) {
               IBlockState iBlockState2 = this.doubleSlab.getDefaultState().withProperty(variantProperty, comparable);
               if (world.checkNoEntityCollision(this.doubleSlab.getCollisionBoundingBox(world, blockPos, iBlockState2)) && world.setBlockState(blockPos, iBlockState2, 3)) {
                  world.playSoundEffect(
                     blockPos.getX() + 0.5F,
                     blockPos.getY() + 0.5F,
                     blockPos.getZ() + 0.5F,
                     this.doubleSlab.stepSound.getPlaceSound(),
                     (this.doubleSlab.stepSound.getVolume() + 1.0F) / 2.0F,
                     this.doubleSlab.stepSound.getFrequency() * 0.8F
                  );
                  itemStack.stackSize--;
               }

               return true;
            }
         }

         return this.tryPlace(itemStack, world, blockPos.offset(enumFacing), object) || super.onItemUse(itemStack, entityPlayer, world, blockPos, enumFacing, f, f2, f3);
      }
   }

   @Override
   public String getUnlocalizedName(ItemStack itemStack) {
      return this.singleSlab.getUnlocalizedName(itemStack.getMetadata());
   }

   private boolean tryPlace(ItemStack itemStack, World world, BlockPos blockPos, Object object) {
      IBlockState iBlockState = world.getBlockState(blockPos);
      if (iBlockState.getBlock() == this.singleSlab) {
         Comparable comparable = (Comparable)iBlockState.getValue((IProperty)this.singleSlab.getVariantProperty());
         if (comparable == object) {
            IBlockState iBlockState2 = this.doubleSlab.getDefaultState().withProperty((IProperty)this.singleSlab.getVariantProperty(), comparable);
            if (world.checkNoEntityCollision(this.doubleSlab.getCollisionBoundingBox(world, blockPos, iBlockState2)) && world.setBlockState(blockPos, iBlockState2, 3)) {
               world.playSoundEffect(
                  blockPos.getX() + 0.5F,
                  blockPos.getY() + 0.5F,
                  blockPos.getZ() + 0.5F,
                  this.doubleSlab.stepSound.getPlaceSound(),
                  (this.doubleSlab.stepSound.getVolume() + 1.0F) / 2.0F,
                  this.doubleSlab.stepSound.getFrequency() * 0.8F
               );
               itemStack.stackSize--;
            }

            return true;
         }
      }

      return false;
   }
}
