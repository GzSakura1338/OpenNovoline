package net.minecraft.enchantment;

import net.minecraft.util.ResourceLocation;

public class EnchantmentArrowKnockback extends Enchantment {
   @Override
   public int getMaxEnchantability(int n) {
      return this.getMinEnchantability(n) + 25;
   }

   @Override
   public int getMinEnchantability(int n) {
      return 12 + (n - 1) * 20;
   }

   @Override
   public int getMaxLevel() {
      return 2;
   }

   public EnchantmentArrowKnockback(int n, ResourceLocation resourceLocation, int weight) {
      super(n, resourceLocation, weight, EnumEnchantmentType.BOW);
      this.setName("arrowKnockback");
   }
}
