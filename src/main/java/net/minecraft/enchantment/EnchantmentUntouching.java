package net.minecraft.enchantment;

import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

public class EnchantmentUntouching extends Enchantment {
   public EnchantmentUntouching(int n, ResourceLocation resourceLocation, int weight) {
      super(n, resourceLocation, weight, EnumEnchantmentType.DIGGER);
      this.setName("untouching");
   }

   @Override
   public boolean canApplyTogether(Enchantment enchantment) {
      return super.canApplyTogether(enchantment) && enchantment.effectId != Enchantment.fortune.effectId;
   }

   @Override
   public int getMinEnchantability(int n) {
      return 15;
   }

   @Override
   public int getMaxLevel() {
      return 1;
   }

   @Override
   public int getMaxEnchantability(int n) {
      return super.getMinEnchantability(n) + 50;
   }

   @Override
   public boolean canApply(ItemStack itemStack) {
      return itemStack.getItem() == Items.shears || super.canApply(itemStack);
   }
}
