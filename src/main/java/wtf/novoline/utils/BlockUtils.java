package wtf.novoline.utils;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;
import wtf.novoline.platform.ViaMCP;

public class BlockUtils {
   private static final Minecraft MINECRAFT = Minecraft.getMinecraft();

   public static boolean destroyBlock(World world, BlockPos blockPos, boolean flag) {
      IBlockState iBlockState = world.getBlockState(blockPos);
      Block block = iBlockState.getBlock();
      world.playAuxSFX(2001, blockPos, Block.getStateId(iBlockState));
      if (block.getMaterial() == Material.air) {
         return false;
      } else {
         if (flag) {
            block.dropBlockAsItem(world, blockPos, iBlockState, 0);
         }

         return world.setBlockState(blockPos, Blocks.air.getDefaultState(), 3);
      }
   }

   public static boolean placeBlock(
      ItemBlock itemBlock, ItemStack itemStack, EntityPlayer entityPlayer, World world, BlockPos blockPos, EnumFacing enumFacing, float f, float f2, float f3
   ) {
      IBlockState iBlockState = world.getBlockState(blockPos);
      Block block = iBlockState.getBlock();
      if (!block.isReplaceable(world, blockPos)) {
         blockPos = blockPos.offset(enumFacing);
      }

      if (itemStack.stackSize == 0) {
         return false;
      } else if (!entityPlayer.canPlayerEdit(blockPos, enumFacing, itemStack)) {
         return false;
      } else if (world.canBlockBePlaced(itemBlock.getBlock(), blockPos, false, enumFacing, null, itemStack)) {
         int n = itemBlock.getMetadata(itemStack.getMetadata());
         IBlockState iBlockState2 = itemBlock.getBlock().onBlockPlaced(world, blockPos, enumFacing, f, f2, f3, n, entityPlayer);
         if (world.setBlockState(blockPos, iBlockState2, 3)) {
            iBlockState2 = world.getBlockState(blockPos);
            if (iBlockState2.getBlock() == itemBlock.getBlock()) {
               ItemBlock.setTileEntityNBT(world, entityPlayer, blockPos, itemStack);
               itemBlock.getBlock().onBlockPlacedBy(world, blockPos, iBlockState2, entityPlayer, itemStack);
            }

            if (ViaMCP.getViaMCP().getVersion() != 47) {
               MINECRAFT.theWorld
                  .playSoundAtPos(
                     blockPos.add(0.5, 0.5, 0.5),
                     itemBlock.getBlock().stepSound.getPlaceSound(),
                     (itemBlock.getBlock().stepSound.getVolume() + 1.0F) / 2.0F,
                     itemBlock.getBlock().stepSound.getFrequency() * 0.8F,
                     false
                  );
            } else {
               world.playSoundEffect(
                  blockPos.getX() + 0.5F,
                  blockPos.getY() + 0.5F,
                  blockPos.getZ() + 0.5F,
                  itemBlock.getBlock().stepSound.getPlaceSound(),
                  (itemBlock.getBlock().stepSound.getVolume() + 1.0F) / 2.0F,
                  itemBlock.getBlock().stepSound.getFrequency() * 0.8F
               );
            }

            itemStack.stackSize--;
         }

         return true;
      } else {
         return false;
      }
   }
}
