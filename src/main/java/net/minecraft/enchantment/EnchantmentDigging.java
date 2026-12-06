package net.minecraft.enchantment;

import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

public class EnchantmentDigging extends Enchantment {
   @Override
   public int getMinEnchantability(int n) {
      return 1 + 10 * (n - 1);
   }

   @Override
   public int getMaxLevel() {
      return 5;
   }

   @Override
   public boolean canApply(ItemStack itemStack) {
      return itemStack.getItem() == Items.shears || super.canApply(itemStack);
   }

   @Override
   public int getMaxEnchantability(int n) {
      return super.getMinEnchantability(n) + 50;
   }

   public EnchantmentDigging(int n, ResourceLocation resourceLocation, int weight) {
      super(n, resourceLocation, weight, EnumEnchantmentType.DIGGER);
      this.setName("digging");
   }
}
