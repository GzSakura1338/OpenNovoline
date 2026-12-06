package net.minecraft.enchantment;

import net.minecraft.util.ResourceLocation;

public class EnchantmentLootBonus extends Enchantment {
   public EnchantmentLootBonus(int n, ResourceLocation resourceLocation, int weight, EnumEnchantmentType type) {
      super(n, resourceLocation, weight, type);
      if (type == EnumEnchantmentType.DIGGER) {
         this.setName("lootBonusDigger");
      } else if (type == EnumEnchantmentType.FISHING_ROD) {
         this.setName("lootBonusFishing");
      } else {
         this.setName("lootBonus");
      }
   }

   @Override
   public boolean canApplyTogether(Enchantment enchantment) {
      return super.canApplyTogether(enchantment) && enchantment.effectId != Enchantment.silkTouch.effectId;
   }

   @Override
   public int getMinEnchantability(int n) {
      return 15 + (n - 1) * 9;
   }

   @Override
   public int getMaxEnchantability(int n) {
      return super.getMinEnchantability(n) + 50;
   }

   @Override
   public int getMaxLevel() {
      return 3;
   }
}
