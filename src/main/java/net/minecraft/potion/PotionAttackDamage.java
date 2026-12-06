package net.minecraft.potion;

import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.util.ResourceLocation;

public class PotionAttackDamage extends Potion {
   public PotionAttackDamage(int n, ResourceLocation resourceLocation, boolean flag, int liquidColor) {
      super(n, resourceLocation, flag, liquidColor);
   }

   @Override
   public double getAttributeModifierAmount(int n, AttributeModifier attributeModifier) {
      return this.getId() == Potion.weakness.getId() ? -0.5F * (n + 1) : 1.3 * (n + 1);
   }
}
