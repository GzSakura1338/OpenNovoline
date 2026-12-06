package net.minecraft.enchantment;

import net.minecraft.util.ResourceLocation;

public class EnchantmentWaterWorker extends Enchantment {
   @Override
   public int getMinEnchantability(int n) {
      return 1;
   }

   public EnchantmentWaterWorker(int n, ResourceLocation resourceLocation, int weight) {
      super(n, resourceLocation, weight, EnumEnchantmentType.ARMOR_HEAD);
      this.setName("waterWorker");
   }

   @Override
   public int getMaxEnchantability(int n) {
      return this.getMinEnchantability(n) + 40;
   }

   @Override
   public int getMaxLevel() {
      return 1;
   }
}
