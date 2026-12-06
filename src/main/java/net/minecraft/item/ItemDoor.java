package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class ItemDoor extends Item {
   private Block block;

   public ItemDoor(Block block) {
      this.block = block;
      this.setCreativeTab(CreativeTabs.tabRedstone);
   }

   @Override
   public boolean onItemUse(ItemStack itemStack, EntityPlayer entityPlayer, World world, BlockPos blockPos, EnumFacing enumFacing, float f, float f2, float f3) {
      if (enumFacing != EnumFacing.UP) {
         return false;
      } else {
         IBlockState iBlockState = world.getBlockState(blockPos);
         Block block = iBlockState.getBlock();
         if (!block.isReplaceable(world, blockPos)) {
            blockPos = blockPos.offset(enumFacing);
         }

         if (!entityPlayer.canPlayerEdit(blockPos, enumFacing, itemStack)) {
            return false;
         } else if (!this.block.canPlaceBlockAt(world, blockPos)) {
            return false;
         } else {
            placeDoor(world, blockPos, EnumFacing.getHorizontal(MathHelper.floor_double(entityPlayer.rotationYaw / 90.0 + 0.5) & 3), this.block);
            itemStack.stackSize--;
            return true;
         }
      }
   }

   public static void placeDoor(World world, BlockPos blockPos, EnumFacing enumFacing, Block block) {
      BlockPos blockPos2 = blockPos.offset(enumFacing.rotateY());
      BlockPos blockPos3 = blockPos.offset(enumFacing.rotateYCCW());
      int n = (world.getBlockState(blockPos3).getBlock().isNormalCube() ? 1 : 0) + (world.getBlockState(blockPos3.up()).getBlock().isNormalCube() ? 1 : 0);
      int n2 = (world.getBlockState(blockPos2).getBlock().isNormalCube() ? 1 : 0) + (world.getBlockState(blockPos2.up()).getBlock().isNormalCube() ? 1 : 0);
      boolean flag = world.getBlockState(blockPos3).getBlock() == block || world.getBlockState(blockPos3.up()).getBlock() == block;
      boolean flag2 = world.getBlockState(blockPos2).getBlock() == block || world.getBlockState(blockPos2.up()).getBlock() == block;
      boolean flag3 = false;
      if (flag && !flag2 || n2 > n) {
         flag3 = true;
      }

      BlockPos blockPos4 = blockPos.up();
      IBlockState iBlockState = block.getDefaultState()
         .withProperty(BlockDoor.FACING, enumFacing)
         .withProperty(BlockDoor.HINGE, flag3 ? BlockDoor.EnumHingePosition.RIGHT : BlockDoor.EnumHingePosition.LEFT);
      world.setBlockState(blockPos, iBlockState.withProperty(BlockDoor.HALF, BlockDoor.EnumDoorHalf.LOWER), 2);
      world.setBlockState(blockPos4, iBlockState.withProperty(BlockDoor.HALF, BlockDoor.EnumDoorHalf.UPPER), 2);
      world.notifyNeighborsOfStateChange(blockPos, block);
      world.notifyNeighborsOfStateChange(blockPos4, block);
   }
}
