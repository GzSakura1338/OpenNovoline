package net.minecraft.enchantment;

import net.minecraft.util.ResourceLocation;

public class EnchantmentFireAspect extends Enchantment {
   @Override
   public int getMinEnchantability(int n) {
      return 10 + 20 * (n - 1);
   }

   @Override
   public int getMaxLevel() {
      return 2;
   }

   @Override
   public int getMaxEnchantability(int n) {
      return super.getMinEnchantability(n) + 50;
   }

   public EnchantmentFireAspect(int n, ResourceLocation resourceLocation, int weight) {
      super(n, resourceLocation, weight, EnumEnchantmentType.WEAPON);
      this.setName("fire");
   }
}
