package net.minecraft.item;

import java.util.List;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;

public class ItemAppleGold extends ItemFood {
   @Override
   public void onFoodEaten(ItemStack itemStack, World world, EntityPlayer entityPlayer) {
      if (!world.isRemote) {
         entityPlayer.addPotionEffect(new PotionEffect(Potion.absorption.getId(), 2400, 0));
      }

      if (itemStack.getMetadata() > 0) {
         if (!world.isRemote) {
            entityPlayer.addPotionEffect(new PotionEffect(Potion.regeneration.getId(), 600, 4));
            entityPlayer.addPotionEffect(new PotionEffect(Potion.resistance.getId(), 6000, 0));
            entityPlayer.addPotionEffect(new PotionEffect(Potion.fireResistance.getId(), 6000, 0));
         }
      } else {
         super.onFoodEaten(itemStack, world, entityPlayer);
      }
   }

   public ItemAppleGold(int healAmount, float saturationModifier, boolean isWolfsFavoriteMeat) {
      super(healAmount, saturationModifier, isWolfsFavoriteMeat);
      this.setHasSubtypes(true);
   }

   @Override
   public void getSubItems(Item item, CreativeTabs creativeTabs, List<ItemStack> list) {
      list.add(new ItemStack(item, 1, 0));
      list.add(new ItemStack(item, 1, 1));
   }

   @Override
   public boolean hasEffect(ItemStack itemStack) {
      return itemStack.getMetadata() > 0;
   }

   @Override
   public EnumRarity getRarity(ItemStack itemStack) {
      return itemStack.getMetadata() == 0 ? EnumRarity.RARE : EnumRarity.EPIC;
   }
}
