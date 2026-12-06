package net.minecraft.item;

import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockPlanks;
import net.minecraft.block.IGrowable;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.world.World;

public class ItemDye extends Item {
   public static final int[] dyeColors = new int[]{
      1973019, 11743532, 3887386, 5320730, 2437522, 8073150, 2651799, 11250603, 4408131, 14188952, 4312372, 14602026, 6719955, 12801229, 15435844, 15790320
   };

   public ItemDye() {
      this.setHasSubtypes(true);
      this.setMaxDamage(0);
      this.setCreativeTab(CreativeTabs.tabMaterials);
   }

   public static void spawnBonemealParticles(World world, BlockPos blockPos, int n) {
      if (n == 0) {
         n = 15;
      }

      Block block = world.getBlockState(blockPos).getBlock();
      if (block.getMaterial() != Material.air) {
         block.setBlockBoundsBasedOnState(world, blockPos);

         for (int i = 0; i < n; i++) {
            double d = Item.itemRand.nextGaussian() * 0.02;
            double d2 = Item.itemRand.nextGaussian() * 0.02;
            double d3 = Item.itemRand.nextGaussian() * 0.02;
            world.spawnParticle(
               EnumParticleTypes.VILLAGER_HAPPY,
               blockPos.getX() + Item.itemRand.nextFloat(),
               blockPos.getY() + Item.itemRand.nextFloat() * block.getBlockBoundsMaxY(),
               blockPos.getZ() + Item.itemRand.nextFloat(),
               d,
               d2,
               d3
            );
         }
      }
   }

   @Override
   public void getSubItems(Item item, CreativeTabs creativeTabs, List<ItemStack> list) {
      for (int i = 0; i < 16; i++) {
         list.add(new ItemStack(item, 1, i));
      }
   }

   @Override
   public boolean onItemUse(ItemStack itemStack, EntityPlayer entityPlayer, World world, BlockPos blockPos, EnumFacing enumFacing, float f, float f2, float f3) {
      if (!entityPlayer.canPlayerEdit(blockPos.offset(enumFacing), enumFacing, itemStack)) {
         return false;
      } else {
         EnumDyeColor enumDyeColor = EnumDyeColor.byDyeDamage(itemStack.getMetadata());
         if (enumDyeColor == EnumDyeColor.WHITE) {
            if (applyBonemeal(itemStack, world, blockPos)) {
               if (!world.isRemote) {
                  world.playAuxSFX(2005, blockPos, 0);
               }

               return true;
            }
         } else if (enumDyeColor == EnumDyeColor.BROWN) {
            IBlockState iBlockState = world.getBlockState(blockPos);
            Block block = iBlockState.getBlock();
            if (block == Blocks.log && iBlockState.getValue(BlockPlanks.VARIANT) == BlockPlanks.EnumType.JUNGLE) {
               if (enumFacing == EnumFacing.DOWN) {
                  return false;
               }

               if (enumFacing == EnumFacing.UP) {
                  return false;
               }

               blockPos = blockPos.offset(enumFacing);
               if (world.isAirBlock(blockPos)) {
                  IBlockState iBlockState2 = Blocks.cocoa.onBlockPlaced(world, blockPos, enumFacing, f, f2, f3, 0, entityPlayer);
                  world.setBlockState(blockPos, iBlockState2, 2);
                  if (!entityPlayer.capabilities.isCreativeMode()) {
                     itemStack.stackSize--;
                  }
               }

               return true;
            }
         }

         return false;
      }
   }

   public static boolean applyBonemeal(ItemStack itemStack, World world, BlockPos blockPos) {
      IBlockState iBlockState = world.getBlockState(blockPos);
      if (iBlockState.getBlock() instanceof IGrowable) {
         IGrowable iGrowable = (IGrowable)iBlockState.getBlock();
         if (iGrowable.canGrow(world, blockPos, iBlockState, world.isRemote)) {
            if (!world.isRemote) {
               if (iGrowable.canUseBonemeal(world, world.rand, blockPos, iBlockState)) {
                  iGrowable.grow(world, world.rand, blockPos, iBlockState);
               }

               itemStack.stackSize--;
            }

            return true;
         }
      }

      return false;
   }

   @Override
   public boolean itemInteractionForEntity(ItemStack itemStack, EntityPlayer entityPlayer, EntityLivingBase entityLivingBase) {
      if (entityLivingBase instanceof EntitySheep) {
         EntitySheep entitySheep = (EntitySheep)entityLivingBase;
         EnumDyeColor enumDyeColor = EnumDyeColor.byDyeDamage(itemStack.getMetadata());
         if (!entitySheep.getSheared() && entitySheep.getFleeceColor() != enumDyeColor) {
            entitySheep.setFleeceColor(enumDyeColor);
            itemStack.stackSize--;
         }

         return true;
      } else {
         return false;
      }
   }

   @Override
   public String getUnlocalizedName(ItemStack itemStack) {
      int metadata = itemStack.getMetadata();
      return super.getUnlocalizedName() + "." + EnumDyeColor.byDyeDamage(metadata).getUnlocalizedName();
   }
}
