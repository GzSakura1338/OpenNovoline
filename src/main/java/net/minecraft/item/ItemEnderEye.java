package net.minecraft.item;

import net.minecraft.block.BlockEndPortalFrame;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.item.EntityEnderEye;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.stats.StatList;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

public class ItemEnderEye extends Item {
   public ItemEnderEye() {
      this.setCreativeTab(CreativeTabs.tabMisc);
   }

   @Override
   public ItemStack onItemRightClick(ItemStack itemStack, World world, EntityPlayer entityPlayer) {
      MovingObjectPosition movingObjectPosition = this.getMovingObjectPositionFromPlayer(world, entityPlayer, false);
      if ((
            movingObjectPosition == null
               || movingObjectPosition.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK
               || world.getBlockState(movingObjectPosition.getBlockPos()).getBlock() != Blocks.end_portal_frame
         )
         && !world.isRemote) {
         BlockPos blockPos = world.getStrongholdPos("Stronghold", new BlockPos(entityPlayer));
         if (blockPos != null) {
            EntityEnderEye entityEnderEye = new EntityEnderEye(world, entityPlayer.posX, entityPlayer.posY, entityPlayer.posZ);
            entityEnderEye.moveTowards(blockPos);
            world.spawnEntityInWorld(entityEnderEye);
            world.playSoundAtEntity(entityPlayer, "random.bow", 0.5F, 0.4F / (Item.itemRand.nextFloat() * 0.4F + 0.8F));
            world.playAuxSFXAtEntity(null, 1002, new BlockPos(entityPlayer), 0);
            if (!entityPlayer.capabilities.isCreativeMode()) {
               itemStack.stackSize--;
            }

            entityPlayer.triggerAchievement(StatList.objectUseStats[Item.getIdFromItem(this)]);
         }
      }

      return itemStack;
   }

   @Override
   public boolean onItemUse(ItemStack itemStack, EntityPlayer entityPlayer, World world, BlockPos blockPos, EnumFacing enumFacing, float f, float f2, float f3) {
      IBlockState iBlockState = world.getBlockState(blockPos);
      if (entityPlayer.canPlayerEdit(blockPos.offset(enumFacing), enumFacing, itemStack) && iBlockState.getBlock() == Blocks.end_portal_frame && !(Boolean)iBlockState.getValue(BlockEndPortalFrame.EYE)) {
         if (!world.isRemote) {
            world.setBlockState(blockPos, iBlockState.withProperty(BlockEndPortalFrame.EYE, Boolean.TRUE), 2);
            world.updateComparatorOutputLevel(blockPos, Blocks.end_portal_frame);
            itemStack.stackSize--;

            for (int i = 0; i < 16; i++) {
               double d = blockPos.getX() + (5.0F + Item.itemRand.nextFloat() * 6.0F) / 16.0F;
               double d2 = blockPos.getY() + 0.8125F;
               double d3 = blockPos.getZ() + (5.0F + Item.itemRand.nextFloat() * 6.0F) / 16.0F;
               double d4 = 0.0;
               double d5 = 0.0;
               double d6 = 0.0;
               world.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, d, d2, d3, d4, d5, d6);
            }

            EnumFacing enumFacing2 = iBlockState.getValue(BlockEndPortalFrame.FACING);
            int n = 0;
            int n2 = 0;
            boolean flag = false;
            boolean flag2 = true;
            EnumFacing enumFacing3 = enumFacing2.rotateY();

            for (int j = -2; j <= 2; j++) {
               BlockPos blockPos2 = blockPos.offset(enumFacing3, j);
               IBlockState iBlockState2 = world.getBlockState(blockPos2);
               if (iBlockState2.getBlock() == Blocks.end_portal_frame) {
                  if (!(Boolean)iBlockState2.getValue(BlockEndPortalFrame.EYE)) {
                     flag2 = false;
                     break;
                  }

                  n2 = j;
                  if (!flag) {
                     n = j;
                     flag = true;
                  }
               }
            }

            if (flag2 && n2 == n + 2) {
               BlockPos blockPos3 = blockPos.offset(enumFacing2, 4);

               for (int k = n; k <= n2; k++) {
                  BlockPos blockPos4 = blockPos3.offset(enumFacing3, k);
                  IBlockState iBlockState3 = world.getBlockState(blockPos4);
                  if (iBlockState3.getBlock() != Blocks.end_portal_frame || !(Boolean)iBlockState3.getValue(BlockEndPortalFrame.EYE)) {
                     flag2 = false;
                     break;
                  }
               }

               for (int l = n - 1; l <= n2 + 1; l += 4) {
                  blockPos3 = blockPos.offset(enumFacing3, l);

                  for (int m = 1; m <= 3; m++) {
                     BlockPos blockPos5 = blockPos3.offset(enumFacing2, m);
                     IBlockState iBlockState4 = world.getBlockState(blockPos5);
                     if (iBlockState4.getBlock() != Blocks.end_portal_frame || !(Boolean)iBlockState4.getValue(BlockEndPortalFrame.EYE)) {
                        flag2 = false;
                        break;
                     }
                  }
               }

               if (flag2) {
                  for (int index = n; index <= n2; index++) {
                     blockPos3 = blockPos.offset(enumFacing3, index);

                     for (int index2 = 1; index2 <= 3; index2++) {
                        BlockPos blockPos6 = blockPos3.offset(enumFacing2, index2);
                        world.setBlockState(blockPos6, Blocks.end_portal.getDefaultState(), 2);
                     }
                  }
               }
            }
         }

         return true;
      } else {
         return false;
      }
   }
}
