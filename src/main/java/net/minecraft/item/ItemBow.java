package net.minecraft.item;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Items;
import net.minecraft.stats.StatList;
import net.minecraft.world.World;

public class ItemBow extends Item {
   public static final String[] bowPullIconNameArray = new String[]{"pulling_0", "pulling_1", "pulling_2"};

   @Override
   public ItemStack onItemUseFinish(ItemStack itemStack, World world, EntityPlayer entityPlayer) {
      return itemStack;
   }

   @Override
   public int getItemEnchantability() {
      return 1;
   }

   @Override
   public int getMaxItemUseDuration(ItemStack itemStack) {
      return 72000;
   }

   @Override
   public void onPlayerStoppedUsing(ItemStack itemStack, World world, EntityPlayer entityPlayer, int n) {
      boolean flag = entityPlayer.capabilities.isCreativeMode() || EnchantmentHelper.getEnchantmentLevel(Enchantment.infinity.effectId, itemStack) > 0;
      if (flag || entityPlayer.inventory.hasItem(Items.arrow)) {
         int n2 = this.getMaxItemUseDuration(itemStack) - n;
         float f = n2 / 20.0F;
         f = (f * f + f * 2.0F) / 3.0F;
         if (f < 0.1) {
            return;
         }

         if (f > 1.0F) {
            f = 1.0F;
         }

         EntityArrow entityArrow = new EntityArrow(world, entityPlayer, f * 2.0F);
         if (f == 1.0F) {
            entityArrow.setIsCritical(true);
         }

         int n3 = EnchantmentHelper.getEnchantmentLevel(Enchantment.power.effectId, itemStack);
         if (n3 > 0) {
            entityArrow.setDamage(entityArrow.getDamage() + n3 * 0.5 + 0.5);
         }

         int n4 = EnchantmentHelper.getEnchantmentLevel(Enchantment.punch.effectId, itemStack);
         if (n4 > 0) {
            entityArrow.setKnockbackStrength(n4);
         }

         if (EnchantmentHelper.getEnchantmentLevel(Enchantment.flame.effectId, itemStack) > 0) {
            entityArrow.setFire(100);
         }

         itemStack.damageItem(1, entityPlayer);
         world.playSoundAtEntity(entityPlayer, "random.bow", 1.0F, 1.0F / (Item.itemRand.nextFloat() * 0.4F + 1.2F) + f * 0.5F);
         if (flag) {
            entityArrow.canBePickedUp = 2;
         } else {
            entityPlayer.inventory.setItem(Items.arrow);
         }

         entityPlayer.triggerAchievement(StatList.objectUseStats[Item.getIdFromItem(this)]);
         if (!world.isRemote) {
            world.spawnEntityInWorld(entityArrow);
         }
      }
   }

   public ItemBow() {
      this.maxStackSize = 1;
      this.setMaxDamage(384);
      this.setCreativeTab(CreativeTabs.tabCombat);
   }

   @Override
   public EnumAction getItemUseAction(ItemStack itemStack) {
      return EnumAction.BOW;
   }

   @Override
   public ItemStack onItemRightClick(ItemStack itemStack, World world, EntityPlayer entityPlayer) {
      if (entityPlayer.capabilities.isCreativeMode() || entityPlayer.inventory.hasItem(Items.arrow)) {
         entityPlayer.setItemInUse(itemStack, this.getMaxItemUseDuration(itemStack));
      }

      return itemStack;
   }
}
