package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemBanner;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatList;
import net.minecraft.tileentity.TileEntityBanner;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class BlockCauldron extends Block {
   public static final PropertyInteger LEVEL = PropertyInteger.create("level", 0, 3);

   @Override
   public int getComparatorInputOverride(World world, BlockPos blockPos) {
      return (Integer)world.getBlockState(blockPos).getValue(LEVEL);
   }

   @Override
   public void addCollisionBoxesToList(World world, BlockPos blockPos, IBlockState iBlockState, AxisAlignedBB axisAlignedBB, List<AxisAlignedBB> list, Entity entity) {
      this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 0.3125F, 1.0F);
      super.addCollisionBoxesToList(world, blockPos, iBlockState, axisAlignedBB, list, entity);
      this.setBlockBounds(0.0F, 0.0F, 0.0F, 0.125F, 1.0F, 1.0F);
      super.addCollisionBoxesToList(world, blockPos, iBlockState, axisAlignedBB, list, entity);
      this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 0.125F);
      super.addCollisionBoxesToList(world, blockPos, iBlockState, axisAlignedBB, list, entity);
      this.setBlockBounds(0.875F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
      super.addCollisionBoxesToList(world, blockPos, iBlockState, axisAlignedBB, list, entity);
      this.setBlockBounds(0.0F, 0.0F, 0.875F, 1.0F, 1.0F, 1.0F);
      super.addCollisionBoxesToList(world, blockPos, iBlockState, axisAlignedBB, list, entity);
      this.setBlockBoundsForItemRender();
   }

   @Override
   public Item getItem(World world, BlockPos blockPos) {
      return Items.cauldron;
   }

   @Override
   public boolean isFullCube() {
      return false;
   }

   @Override
   public void onEntityCollidedWithBlock(World world, BlockPos blockPos, IBlockState iBlockState, Entity entity) {
      int n = (Integer)iBlockState.getValue(LEVEL);
      float f = blockPos.getY() + (6.0F + 3 * n) / 16.0F;
      if (!world.isRemote && entity.isBurning() && n > 0 && entity.getEntityBoundingBox().minY <= f) {
         entity.extinguish();
         this.setWaterLevel(world, blockPos, iBlockState, n - 1);
      }
   }

   public void setWaterLevel(World world, BlockPos blockPos, IBlockState iBlockState, int n) {
      world.setBlockState(blockPos, iBlockState.withProperty(LEVEL, MathHelper.clamp_int(n, 0, 3)), 2);
      world.updateComparatorOutputLevel(blockPos, this);
   }

   @Override
   public boolean isOpaqueCube() {
      return false;
   }

   @Override
   public void setBlockBoundsForItemRender() {
      this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
   }

   @Override
   public int getMetaFromState(IBlockState iBlockState) {
      return (Integer)iBlockState.getValue(LEVEL);
   }

   @Override
   public void fillWithRain(World world, BlockPos blockPos) {
      if (world.rand.nextInt(20) == 1) {
         IBlockState iBlockState = world.getBlockState(blockPos);
         if ((Integer)iBlockState.getValue(LEVEL) < 3) {
            world.setBlockState(blockPos, iBlockState.cycleProperty(LEVEL), 2);
         }
      }
   }

   @Override
   public BlockState createBlockState() {
      return new BlockState(this, LEVEL);
   }

   @Override
   public Item getItemDropped(IBlockState iBlockState, Random random, int n) {
      return Items.cauldron;
   }

   @Override
   public boolean hasComparatorInputOverride() {
      return true;
   }

   public BlockCauldron() {
      super(Material.iron, MapColor.stoneColor);
      this.setDefaultState(this.blockState.getBaseState().withProperty(LEVEL, 0));
   }

   @Override
   public IBlockState getStateFromMeta(int n) {
      return this.getDefaultState().withProperty(LEVEL, n);
   }

   @Override
   public boolean onBlockActivated(World world, BlockPos blockPos, IBlockState iBlockState, EntityPlayer entityPlayer, EnumFacing enumFacing, float f, float f2, float f3) {
      if (world.isRemote) {
         return true;
      } else {
         ItemStack currentItem = entityPlayer.inventory.getCurrentItem();
         if (currentItem == null) {
            return true;
         } else {
            int n = (Integer)iBlockState.getValue(LEVEL);
            Item item = currentItem.getItem();
            if (item == Items.water_bucket) {
               if (n < 3) {
                  if (!entityPlayer.capabilities.isCreativeMode()) {
                     entityPlayer.inventory.setInventorySlotContents(entityPlayer.inventory.currentItem, new ItemStack(Items.bucket));
                  }

                  entityPlayer.triggerAchievement(StatList.cauldronFilledStat);
                  this.setWaterLevel(world, blockPos, iBlockState, 3);
               }

               return true;
            } else if (item == Items.glass_bottle) {
               if (n > 0) {
                  if (!entityPlayer.capabilities.isCreativeMode()) {
                     ItemStack itemStack = new ItemStack(Items.potionitem, 1, 0);
                     if (!entityPlayer.inventory.addItemStackToInventory(itemStack)) {
                        world.spawnEntityInWorld(new EntityItem(world, blockPos.getX() + 0.5, blockPos.getY() + 1.5, blockPos.getZ() + 0.5, itemStack));
                     } else if (entityPlayer instanceof EntityPlayerMP) {
                        ((EntityPlayerMP)entityPlayer).sendContainerToPlayer(entityPlayer.inventoryContainer);
                     }

                     entityPlayer.triggerAchievement(StatList.cauldronUsedStat);
                     currentItem.stackSize--;
                     if (currentItem.stackSize <= 0) {
                        entityPlayer.inventory.setInventorySlotContents(entityPlayer.inventory.currentItem, null);
                     }
                  }

                  this.setWaterLevel(world, blockPos, iBlockState, n - 1);
               }

               return true;
            } else {
               if (n > 0 && item instanceof ItemArmor) {
                  ItemArmor itemArmor = (ItemArmor)item;
                  if (itemArmor.getArmorMaterial() == ItemArmor.ArmorMaterial.LEATHER && itemArmor.hasColor(currentItem)) {
                     itemArmor.removeColor(currentItem);
                     this.setWaterLevel(world, blockPos, iBlockState, n - 1);
                     entityPlayer.triggerAchievement(StatList.armorCleanedStat);
                     return true;
                  }
               }

               if (n > 0 && item instanceof ItemBanner && TileEntityBanner.getPatterns(currentItem) > 0) {
                  ItemStack itemStack3 = currentItem.copy();
                  itemStack3.stackSize = 1;
                  TileEntityBanner.removeBannerData(itemStack3);
                  if (currentItem.stackSize <= 1 && !entityPlayer.capabilities.isCreativeMode()) {
                     entityPlayer.inventory.setInventorySlotContents(entityPlayer.inventory.currentItem, itemStack3);
                  } else {
                     if (!entityPlayer.inventory.addItemStackToInventory(itemStack3)) {
                        world.spawnEntityInWorld(new EntityItem(world, blockPos.getX() + 0.5, blockPos.getY() + 1.5, blockPos.getZ() + 0.5, itemStack3));
                     } else if (entityPlayer instanceof EntityPlayerMP) {
                        ((EntityPlayerMP)entityPlayer).sendContainerToPlayer(entityPlayer.inventoryContainer);
                     }

                     entityPlayer.triggerAchievement(StatList.bannerCleanedStat);
                     if (!entityPlayer.capabilities.isCreativeMode()) {
                        currentItem.stackSize--;
                     }
                  }

                  if (!entityPlayer.capabilities.isCreativeMode()) {
                     this.setWaterLevel(world, blockPos, iBlockState, n - 1);
                  }

                  return true;
               } else {
                  return false;
               }
            }
         }
      }
   }
}
