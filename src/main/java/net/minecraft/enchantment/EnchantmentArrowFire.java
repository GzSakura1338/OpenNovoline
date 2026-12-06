package net.minecraft.enchantment;

import net.minecraft.util.ResourceLocation;

public class EnchantmentArrowFire extends Enchantment {
   @Override
   public int getMinEnchantability(int n) {
      return 20;
   }

   @Override
   public int getMaxLevel() {
      return 1;
   }

   public EnchantmentArrowFire(int n, ResourceLocation resourceLocation, int weight) {
      super(n, resourceLocation, weight, EnumEnchantmentType.BOW);
      this.setName("arrowFire");
   }

   @Override
   public int getMaxEnchantability(int n) {
      return 50;
   }
}
