package net.minecraft.enchantment;

import net.minecraft.util.ResourceLocation;

public class EnchantmentWaterWalker extends Enchantment {
   @Override
   public int getMinEnchantability(int n) {
      return n * 10;
   }

   @Override
   public int getMaxLevel() {
      return 3;
   }

   @Override
   public int getMaxEnchantability(int n) {
      return this.getMinEnchantability(n) + 15;
   }

   public EnchantmentWaterWalker(int n, ResourceLocation resourceLocation, int weight) {
      super(n, resourceLocation, weight, EnumEnchantmentType.ARMOR_FEET);
      this.setName("waterWalker");
   }
}
