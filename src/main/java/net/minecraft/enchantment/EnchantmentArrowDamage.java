package net.minecraft.enchantment;

import net.minecraft.util.ResourceLocation;

public class EnchantmentArrowDamage extends Enchantment {
   public EnchantmentArrowDamage(int n, ResourceLocation resourceLocation, int weight) {
      super(n, resourceLocation, weight, EnumEnchantmentType.BOW);
      this.setName("arrowDamage");
   }

   @Override
   public int getMaxEnchantability(int n) {
      return this.getMinEnchantability(n) + 15;
   }

   @Override
   public int getMaxLevel() {
      return 5;
   }

   @Override
   public int getMinEnchantability(int n) {
      return 1 + (n - 1) * 10;
   }
}
