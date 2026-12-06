package net.minecraft.entity.ai.attributes;

public interface IAttribute {
   boolean getShouldWatch();

   IAttribute getParentAttribute();

   double clampValue(double d);

   String getAttributeUnlocalizedName();

   double getDefaultValue();
}
