package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.block.BlockSnow;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class ItemReed extends Item {
   private Block block;

   @Override
   public boolean onItemUse(ItemStack itemStack, EntityPlayer entityPlayer, World world, BlockPos blockPos, EnumFacing enumFacing, float f, float f2, float f3) {
      IBlockState iBlockState = world.getBlockState(blockPos);
      Block block = iBlockState.getBlock();
      if (block == Blocks.snow_layer && (Integer)iBlockState.getValue(BlockSnow.LAYERS) < 1) {
         enumFacing = EnumFacing.UP;
      } else if (!block.isReplaceable(world, blockPos)) {
         blockPos = blockPos.offset(enumFacing);
      }

      if (!entityPlayer.canPlayerEdit(blockPos, enumFacing, itemStack)) {
         return false;
      } else if (itemStack.stackSize == 0) {
         return false;
      } else {
         if (world.canBlockBePlaced(this.block, blockPos, false, enumFacing, (Entity)null, itemStack)) {
            IBlockState iBlockState2 = this.block.onBlockPlaced(world, blockPos, enumFacing, f, f2, f3, 0, entityPlayer);
            if (world.setBlockState(blockPos, iBlockState2, 3)) {
               iBlockState2 = world.getBlockState(blockPos);
               if (iBlockState2.getBlock() == this.block) {
                  ItemBlock.setTileEntityNBT(world, entityPlayer, blockPos, itemStack);
                  iBlockState2.getBlock().onBlockPlacedBy(world, blockPos, iBlockState2, entityPlayer, itemStack);
               }

               world.playSoundEffect(
                  blockPos.getX() + 0.5F,
                  blockPos.getY() + 0.5F,
                  blockPos.getZ() + 0.5F,
                  this.block.stepSound.getPlaceSound(),
                  (this.block.stepSound.getVolume() + 1.0F) / 2.0F,
                  this.block.stepSound.getFrequency() * 0.8F
               );
               itemStack.stackSize--;
               return true;
            }
         }

         return false;
      }
   }

   public ItemReed(Block block) {
      this.block = block;
   }
}
