package net.minecraft.enchantment;

import net.minecraft.util.ResourceLocation;

public class EnchantmentOxygen extends Enchantment {
   @Override
   public int getMaxLevel() {
      return 3;
   }

   public EnchantmentOxygen(int n, ResourceLocation resourceLocation, int weight) {
      super(n, resourceLocation, weight, EnumEnchantmentType.ARMOR_HEAD);
      this.setName("oxygen");
   }

   @Override
   public int getMinEnchantability(int n) {
      return 10 * n;
   }

   @Override
   public int getMaxEnchantability(int n) {
      return this.getMinEnchantability(n) + 30;
   }
}
