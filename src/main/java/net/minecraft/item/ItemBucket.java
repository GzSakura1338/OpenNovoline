package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.stats.StatList;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

public class ItemBucket extends Item {
   private Block isFull;

   private ItemStack fillBucket(ItemStack itemStack, EntityPlayer entityPlayer, Item item) {
      if (entityPlayer.capabilities.isCreativeMode()) {
         return itemStack;
      } else if (--itemStack.stackSize <= 0) {
         return new ItemStack(item);
      } else {
         if (!entityPlayer.inventory.addItemStackToInventory(new ItemStack(item))) {
            entityPlayer.dropPlayerItemWithRandomChoice(new ItemStack(item, 1, 0), false);
         }

         return itemStack;
      }
   }

   public ItemBucket(Block isFull) {
      this.maxStackSize = 1;
      this.isFull = isFull;
      this.setCreativeTab(CreativeTabs.tabMisc);
   }

   public boolean tryPlaceContainedLiquid(World world, BlockPos blockPos) {
      if (this.isFull == Blocks.air) {
         return false;
      } else {
         Material material = world.getBlockState(blockPos).getBlock().getMaterial();
         boolean flag = !material.isSolid();
         if (!world.isAirBlock(blockPos) && !flag) {
            return false;
         } else {
            if (world.provider.doesWaterVaporize() && this.isFull == Blocks.flowing_water) {
               int n = blockPos.getX();
               int n2 = blockPos.getY();
               int n3 = blockPos.getZ();
               world.playSoundEffect(n + 0.5F, n2 + 0.5F, n3 + 0.5F, "random.fizz", 0.5F, 2.6F + (world.rand.nextFloat() - world.rand.nextFloat()) * 0.8F);

               for (int i = 0; i < 8; i++) {
                  world.spawnParticle(EnumParticleTypes.SMOKE_LARGE, n + Math.random(), n2 + Math.random(), n3 + Math.random(), 0.0, 0.0, 0.0);
               }
            } else {
               if (!world.isRemote && flag && !material.isLiquid()) {
                  world.destroyBlock(blockPos, true);
               }

               world.setBlockState(blockPos, this.isFull.getDefaultState(), 3);
            }

            return true;
         }
      }
   }

   @Override
   public ItemStack onItemRightClick(ItemStack itemStack, World world, EntityPlayer entityPlayer) {
      boolean flag = this.isFull == Blocks.air;
      MovingObjectPosition movingObjectPosition = this.getMovingObjectPositionFromPlayer(world, entityPlayer, flag);
      if (movingObjectPosition != null && movingObjectPosition.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) {
         BlockPos blockPos = movingObjectPosition.getBlockPos();
         if (!world.isBlockModifiable(entityPlayer, blockPos)) {
            return itemStack;
         }

         if (flag) {
            if (!entityPlayer.canPlayerEdit(blockPos.offset(movingObjectPosition.sideHit), movingObjectPosition.sideHit, itemStack)) {
               return itemStack;
            }

            IBlockState iBlockState = world.getBlockState(blockPos);
            Material material = iBlockState.getBlock().getMaterial();
            if (material == Material.water && (Integer)iBlockState.getValue(BlockLiquid.LEVEL) == 0) {
               world.setBlockToAir(blockPos);
               entityPlayer.triggerAchievement(StatList.objectUseStats[Item.getIdFromItem(this)]);
               return this.fillBucket(itemStack, entityPlayer, Items.water_bucket);
            }

            if (material == Material.lava && (Integer)iBlockState.getValue(BlockLiquid.LEVEL) == 0) {
               world.setBlockToAir(blockPos);
               entityPlayer.triggerAchievement(StatList.objectUseStats[Item.getIdFromItem(this)]);
               return this.fillBucket(itemStack, entityPlayer, Items.lava_bucket);
            }
         } else {
            if (this.isFull == Blocks.air) {
               return new ItemStack(Items.bucket);
            }

            BlockPos blockPos2 = blockPos.offset(movingObjectPosition.sideHit);
            if (!entityPlayer.canPlayerEdit(blockPos2, movingObjectPosition.sideHit, itemStack)) {
               return itemStack;
            }

            if (this.tryPlaceContainedLiquid(world, blockPos2) && !entityPlayer.capabilities.isCreativeMode()) {
               entityPlayer.triggerAchievement(StatList.objectUseStats[Item.getIdFromItem(this)]);
               return new ItemStack(Items.bucket);
            }
         }
      }

      return itemStack;
   }
}
