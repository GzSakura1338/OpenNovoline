package net.minecraft.item;

import java.util.List;
import net.minecraft.block.BlockFence;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.stats.StatList;
import net.minecraft.tileentity.MobSpawnerBaseLogic;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityMobSpawner;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

public class ItemMonsterPlacer extends Item {
   @Override
   public ItemStack onItemRightClick(ItemStack itemStack, World world, EntityPlayer entityPlayer) {
      if (world.isRemote) {
         return itemStack;
      } else {
         MovingObjectPosition movingObjectPosition = this.getMovingObjectPositionFromPlayer(world, entityPlayer, true);
         if (movingObjectPosition != null && movingObjectPosition.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) {
            BlockPos blockPos = movingObjectPosition.getBlockPos();
            if (!world.isBlockModifiable(entityPlayer, blockPos)) {
               return itemStack;
            }

            if (!entityPlayer.canPlayerEdit(blockPos, movingObjectPosition.sideHit, itemStack)) {
               return itemStack;
            }

            if (world.getBlockState(blockPos).getBlock() instanceof BlockLiquid) {
               Entity entity = spawnCreature(world, itemStack.getMetadata(), blockPos.getX() + 0.5, blockPos.getY() + 0.5, blockPos.getZ() + 0.5);
               if (entity != null) {
                  if (entity instanceof EntityLivingBase && itemStack.hasDisplayName()) {
                     entity.setCustomNameTag(itemStack.getDisplayName());
                  }

                  if (!entityPlayer.capabilities.isCreativeMode()) {
                     itemStack.stackSize--;
                  }

                  entityPlayer.triggerAchievement(StatList.objectUseStats[Item.getIdFromItem(this)]);
               }
            }
         }

         return itemStack;
      }
   }

   @Override
   public String getItemStackDisplayName(ItemStack itemStack) {
      String string = ("" + StatCollector.translateToLocal(this.getUnlocalizedName() + ".name")).trim();
      String string2 = EntityList.getStringFromID(itemStack.getMetadata());
      if (string2 != null) {
         string = string + " " + StatCollector.translateToLocal("entity." + string2 + ".name");
      }

      return string;
   }

   @Override
   public int getColorFromItemStack(ItemStack itemStack, int n) {
      EntityList.EntityEggInfo entityEggInfo = (EntityList.EntityEggInfo)EntityList.entityEggs.get(itemStack.getMetadata());
      return entityEggInfo != null ? (n == 0 ? entityEggInfo.primaryColor : entityEggInfo.secondaryColor) : 16777215;
   }

   public static Entity spawnCreature(World world, int n, double d, double d2, double d3) {
      if (!EntityList.entityEggs.containsKey(n)) {
         return null;
      } else {
         Entity entity = null;

         for (int i = 0; i < 1; i++) {
            entity = EntityList.createEntityByID(n, world);
            if (entity instanceof EntityLivingBase) {
               EntityLiving entityLiving = (EntityLiving)entity;
               entity.setLocationAndAngles(d, d2, d3, MathHelper.wrapAngleTo180_float(world.rand.nextFloat() * 360.0F), 0.0F);
               entityLiving.rotationYawHead = entityLiving.rotationYaw;
               entityLiving.renderYawOffset = entityLiving.rotationYaw;
               entityLiving.onInitialSpawn(world.getDifficultyForLocation(new BlockPos(entityLiving)), null);
               world.spawnEntityInWorld(entity);
               entityLiving.playLivingSound();
            }
         }

         return entity;
      }
   }

   public ItemMonsterPlacer() {
      this.setHasSubtypes(true);
      this.setCreativeTab(CreativeTabs.tabMisc);
   }

   @Override
   public boolean onItemUse(ItemStack itemStack, EntityPlayer entityPlayer, World world, BlockPos blockPos, EnumFacing enumFacing, float f, float f2, float f3) {
      if (world.isRemote) {
         return true;
      } else if (!entityPlayer.canPlayerEdit(blockPos.offset(enumFacing), enumFacing, itemStack)) {
         return false;
      } else {
         IBlockState iBlockState = world.getBlockState(blockPos);
         if (iBlockState.getBlock() == Blocks.mob_spawner) {
            TileEntity tileEntity = world.getTileEntity(blockPos);
            if (tileEntity instanceof TileEntityMobSpawner) {
               MobSpawnerBaseLogic spawnerBaseLogic = ((TileEntityMobSpawner)tileEntity).getSpawnerBaseLogic();
               spawnerBaseLogic.setEntityName(EntityList.getStringFromID(itemStack.getMetadata()));
               tileEntity.markDirty();
               world.markBlockForUpdate(blockPos);
               if (!entityPlayer.capabilities.isCreativeMode()) {
                  itemStack.stackSize--;
               }

               return true;
            }
         }

         blockPos = blockPos.offset(enumFacing);
         double d = 0.0;
         if (enumFacing == EnumFacing.UP && iBlockState instanceof BlockFence) {
            d = 0.5;
         }

         Entity entity = spawnCreature(world, itemStack.getMetadata(), blockPos.getX() + 0.5, blockPos.getY() + d, blockPos.getZ() + 0.5);
         if (entity != null) {
            if (entity instanceof EntityLivingBase && itemStack.hasDisplayName()) {
               entity.setCustomNameTag(itemStack.getDisplayName());
            }

            if (!entityPlayer.capabilities.isCreativeMode()) {
               itemStack.stackSize--;
            }
         }

         return true;
      }
   }

   @Override
   public void getSubItems(Item item, CreativeTabs creativeTabs, List<ItemStack> list) {
      for (EntityList.EntityEggInfo entityEggInfo : EntityList.entityEggs.values()) {
         list.add(new ItemStack(item, 1, entityEggInfo.spawnedID));
      }
   }
}
