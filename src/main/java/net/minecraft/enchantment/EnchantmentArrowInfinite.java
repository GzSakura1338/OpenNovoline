package net.minecraft.enchantment;

import net.minecraft.util.ResourceLocation;

public class EnchantmentArrowInfinite extends Enchantment {
   public EnchantmentArrowInfinite(int n, ResourceLocation resourceLocation, int weight) {
      super(n, resourceLocation, weight, EnumEnchantmentType.BOW);
      this.setName("arrowInfinite");
   }

   @Override
   public int getMinEnchantability(int n) {
      return 20;
   }

   @Override
   public int getMaxEnchantability(int n) {
      return 50;
   }

   @Override
   public int getMaxLevel() {
      return 1;
   }
}
