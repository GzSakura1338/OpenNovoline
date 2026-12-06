package cc.novoline.synthetic;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;
import wtf.novoline.utils.BlockUtils;

public class PlaceBlockCall {
   public static boolean placeBlock(
      ItemBlock itemBlock, ItemStack itemStack, EntityPlayer entityPlayer, World world, BlockPos blockPos, EnumFacing enumFacing, float f, float f2, float f3
   ) {
      return BlockUtils.placeBlock(itemBlock, itemStack, entityPlayer, world, blockPos, enumFacing, f, f2, f3);
   }

   public static int createNumber() {
      return 41;
   }
}
