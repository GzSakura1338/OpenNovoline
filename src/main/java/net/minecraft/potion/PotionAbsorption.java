package net.minecraft.potion;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.attributes.BaseAttributeMap;
import net.minecraft.util.ResourceLocation;

public class PotionAbsorption extends Potion {
   @Override
   public void applyAttributesModifiersToEntity(EntityLivingBase entityLivingBase, BaseAttributeMap baseAttributeMap, int n) {
      entityLivingBase.setAbsorptionAmount(entityLivingBase.getAbsorptionAmount() + 4 * (n + 1));
      super.applyAttributesModifiersToEntity(entityLivingBase, baseAttributeMap, n);
   }

   @Override
   public void removeAttributesModifiersFromEntity(EntityLivingBase entityLivingBase, BaseAttributeMap baseAttributeMap, int n) {
      entityLivingBase.setAbsorptionAmount(entityLivingBase.getAbsorptionAmount() - 4 * (n + 1));
      super.removeAttributesModifiersFromEntity(entityLivingBase, baseAttributeMap, n);
   }

   public PotionAbsorption(int n, ResourceLocation resourceLocation, boolean flag, int liquidColor) {
      super(n, resourceLocation, flag, liquidColor);
   }
}
