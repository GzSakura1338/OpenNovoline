package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class ItemSeedFood extends ItemFood {
   private Block crops;
   private Block soilId;

   @Override
   public boolean onItemUse(ItemStack itemStack, EntityPlayer entityPlayer, World world, BlockPos blockPos, EnumFacing enumFacing, float f, float f2, float f3) {
      if (enumFacing != EnumFacing.UP) {
         return false;
      } else if (!entityPlayer.canPlayerEdit(blockPos.offset(enumFacing), enumFacing, itemStack)) {
         return false;
      } else if (world.getBlockState(blockPos).getBlock() == this.soilId && world.isAirBlock(blockPos.up())) {
         world.setBlockState(blockPos.up(), this.crops.getDefaultState());
         itemStack.stackSize--;
         return true;
      } else {
         return false;
      }
   }

   public ItemSeedFood(int healAmount, float saturationModifier, Block crops, Block soilId) {
      super(healAmount, saturationModifier, false);
      this.crops = crops;
      this.soilId = soilId;
   }
}
