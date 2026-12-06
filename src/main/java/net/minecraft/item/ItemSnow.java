package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.block.BlockSnow;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class ItemSnow extends ItemBlock {
   public ItemSnow(Block block) {
      super(block);
      this.setMaxDamage(0);
      this.setHasSubtypes(true);
   }

   @Override
   public boolean onItemUse(ItemStack itemStack, EntityPlayer entityPlayer, World world, BlockPos blockPos, EnumFacing enumFacing, float f, float f2, float f3) {
      if (itemStack.stackSize == 0) {
         return false;
      } else if (!entityPlayer.canPlayerEdit(blockPos, enumFacing, itemStack)) {
         return false;
      } else {
         IBlockState iBlockState = world.getBlockState(blockPos);
         Block block = iBlockState.getBlock();
         BlockPos blockPos2 = blockPos;
         if ((enumFacing != EnumFacing.UP || block != this.block) && !block.isReplaceable(world, blockPos)) {
            blockPos2 = blockPos.offset(enumFacing);
            iBlockState = world.getBlockState(blockPos2);
            block = iBlockState.getBlock();
         }

         if (block == this.block) {
            int n = (Integer)iBlockState.getValue(BlockSnow.LAYERS);
            if (n <= 7) {
               IBlockState iBlockState2 = iBlockState.withProperty(BlockSnow.LAYERS, n + 1);
               AxisAlignedBB axisAlignedBB = this.block.getCollisionBoundingBox(world, blockPos2, iBlockState2);
               if (axisAlignedBB != null && world.checkNoEntityCollision(axisAlignedBB) && world.setBlockState(blockPos2, iBlockState2, 2)) {
                  world.playSoundEffect(
                     blockPos2.getX() + 0.5F,
                     blockPos2.getY() + 0.5F,
                     blockPos2.getZ() + 0.5F,
                     this.block.stepSound.getPlaceSound(),
                     (this.block.stepSound.getVolume() + 1.0F) / 2.0F,
                     this.block.stepSound.getFrequency() * 0.8F
                  );
                  itemStack.stackSize--;
                  return true;
               }
            }
         }

         return super.onItemUse(itemStack, entityPlayer, world, blockPos2, enumFacing, f, f2, f3);
      }
   }

   @Override
   public int getMetadata(int n) {
      return n;
   }
}
