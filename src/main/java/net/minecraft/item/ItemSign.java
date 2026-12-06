package net.minecraft.item;

import net.minecraft.block.BlockStandingSign;
import net.minecraft.block.BlockWallSign;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class ItemSign extends Item {
   public ItemSign() {
      this.maxStackSize = 16;
      this.setCreativeTab(CreativeTabs.tabDecorations);
   }

   @Override
   public boolean onItemUse(ItemStack itemStack, EntityPlayer entityPlayer, World world, BlockPos blockPos, EnumFacing enumFacing, float f, float f2, float f3) {
      if (enumFacing == EnumFacing.DOWN) {
         return false;
      } else if (!world.getBlockState(blockPos).getBlock().getMaterial().isSolid()) {
         return false;
      } else {
         blockPos = blockPos.offset(enumFacing);
         if (!entityPlayer.canPlayerEdit(blockPos, enumFacing, itemStack)) {
            return false;
         } else if (!Blocks.standing_sign.canPlaceBlockAt(world, blockPos)) {
            return false;
         } else if (world.isRemote) {
            return true;
         } else {
            if (enumFacing == EnumFacing.UP) {
               int n = MathHelper.floor_double((entityPlayer.rotationYaw + 180.0F) * 16.0F / 360.0F + 0.5) & 15;
               world.setBlockState(blockPos, Blocks.standing_sign.getDefaultState().withProperty(BlockStandingSign.ROTATION, n), 3);
            } else {
               world.setBlockState(blockPos, Blocks.wall_sign.getDefaultState().withProperty(BlockWallSign.FACING, enumFacing), 3);
            }

            itemStack.stackSize--;
            TileEntity tileEntity = world.getTileEntity(blockPos);
            if (tileEntity instanceof TileEntitySign && !ItemBlock.setTileEntityNBT(world, entityPlayer, blockPos, itemStack)) {
               entityPlayer.openEditSign((TileEntitySign)tileEntity);
            }

            return true;
         }
      }
   }
}
