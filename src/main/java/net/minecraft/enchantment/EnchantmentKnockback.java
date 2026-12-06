package net.minecraft.enchantment;

import net.minecraft.util.ResourceLocation;

public class EnchantmentKnockback extends Enchantment {
   public EnchantmentKnockback(int n, ResourceLocation resourceLocation, int weight) {
      super(n, resourceLocation, weight, EnumEnchantmentType.WEAPON);
      this.setName("knockback");
   }

   @Override
   public int getMaxEnchantability(int n) {
      return super.getMinEnchantability(n) + 50;
   }

   @Override
   public int getMaxLevel() {
      return 2;
   }

   @Override
   public int getMinEnchantability(int n) {
      return 5 + 20 * (n - 1);
   }
}
