package net.minecraft.enchantment;

import net.minecraft.util.ResourceLocation;

public class EnchantmentFishingSpeed extends Enchantment {
   @Override
   public int getMinEnchantability(int n) {
      return 15 + (n - 1) * 9;
   }

   @Override
   public int getMaxEnchantability(int n) {
      return super.getMinEnchantability(n) + 50;
   }

   public EnchantmentFishingSpeed(int n, ResourceLocation resourceLocation, int weight, EnumEnchantmentType type) {
      super(n, resourceLocation, weight, type);
      this.setName("fishingSpeed");
   }

   @Override
   public int getMaxLevel() {
      return 3;
   }
}
