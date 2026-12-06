package net.minecraft.potion;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.attributes.BaseAttributeMap;
import net.minecraft.util.ResourceLocation;

public class PotionHealthBoost extends Potion {
   public PotionHealthBoost(int n, ResourceLocation resourceLocation, boolean flag, int liquidColor) {
      super(n, resourceLocation, flag, liquidColor);
   }

   @Override
   public void removeAttributesModifiersFromEntity(EntityLivingBase entityLivingBase, BaseAttributeMap baseAttributeMap, int n) {
      super.removeAttributesModifiersFromEntity(entityLivingBase, baseAttributeMap, n);
      if (entityLivingBase.getHealth() > entityLivingBase.getMaxHealth()) {
         entityLivingBase.setHealth(entityLivingBase.getMaxHealth());
      }
   }
}
