package net.minecraft.enchantment;

import java.util.Random;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

public class EnchantmentDurability extends Enchantment {
   public static boolean negateDamage(ItemStack itemStack, int n, Random random) {
      return (!(itemStack.getItem() instanceof ItemArmor) || !(random.nextFloat() < 0.6F)) && random.nextInt(n + 1) > 0;
   }

   public EnchantmentDurability(int n, ResourceLocation resourceLocation, int weight) {
      super(n, resourceLocation, weight, EnumEnchantmentType.BREAKABLE);
      this.setName("durability");
   }

   @Override
   public int getMinEnchantability(int n) {
      return 5 + (n - 1) * 8;
   }

   @Override
   public int getMaxEnchantability(int n) {
      return super.getMinEnchantability(n) + 50;
   }

   @Override
   public boolean canApply(ItemStack itemStack) {
      return itemStack.isItemStackDamageable() || super.canApply(itemStack);
   }

   @Override
   public int getMaxLevel() {
      return 3;
   }
}
