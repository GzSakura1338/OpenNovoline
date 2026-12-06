package net.minecraft.item;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityFishHook;
import net.minecraft.stats.StatList;
import net.minecraft.world.World;

public class ItemFishingRod extends Item {
   @Override
   public ItemStack onItemRightClick(ItemStack itemStack, World world, EntityPlayer entityPlayer) {
      if (entityPlayer.fishEntity != null) {
         int n = entityPlayer.fishEntity.handleHookRetraction();
         itemStack.damageItem(n, entityPlayer);
         entityPlayer.swingItem();
      } else {
         world.playSoundAtEntity(entityPlayer, "random.bow", 0.5F, 0.4F / (Item.itemRand.nextFloat() * 0.4F + 0.8F));
         if (!world.isRemote) {
            world.spawnEntityInWorld(new EntityFishHook(world, entityPlayer));
         }

         entityPlayer.swingItem();
         entityPlayer.triggerAchievement(StatList.objectUseStats[Item.getIdFromItem(this)]);
      }

      return itemStack;
   }

   @Override
   public boolean isItemTool(ItemStack itemStack) {
      return super.isItemTool(itemStack);
   }

   @Override
   public boolean isFull3D() {
      return true;
   }

   public ItemFishingRod() {
      this.setMaxDamage(64);
      this.setMaxStackSize(1);
      this.setCreativeTab(CreativeTabs.tabTools);
   }

   @Override
   public int getItemEnchantability() {
      return 1;
   }

   @Override
   public boolean shouldRotateAroundWhenRendering() {
      return true;
   }
}
