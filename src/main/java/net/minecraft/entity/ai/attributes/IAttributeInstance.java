package net.minecraft.entity.ai.attributes;

import java.util.Collection;
import java.util.UUID;

public interface IAttributeInstance {
   double getAttributeValue();

   void setBaseValue(double d);

   double getBaseValue();

   AttributeModifier getModifier(UUID uuid);

   Collection<AttributeModifier> getModifiers();

   boolean hasModifier(AttributeModifier attributeModifier);

   void removeModifier(AttributeModifier attributeModifier);

   Collection<AttributeModifier> getModifiersByOperation(int n);

   void removeAllModifiers();

   IAttribute getAttribute();

   void applyModifier(AttributeModifier attributeModifier);
}
