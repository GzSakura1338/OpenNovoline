package net.minecraft.entity.ai.attributes;

import net.minecraft.util.MathHelper;

public class RangedAttribute extends BaseAttribute {
   private final double maximumValue;
   private String description;
   private final double minimumValue;

   public String getDescription() {
      return this.description;
   }

   @Override
   public double clampValue(double d) {
      return MathHelper.clamp_double(d, this.minimumValue, this.maximumValue);
   }

   public RangedAttribute(IAttribute parentAttribute, String string, double defaultValue, double d2, double d) {
      super(parentAttribute, string, defaultValue);
      this.minimumValue = d2;
      this.maximumValue = d;
      if (d2 > d) {
         throw new IllegalArgumentException("Minimum value cannot be bigger than maximum value!");
      } else if (defaultValue < d2) {
         throw new IllegalArgumentException("Default value cannot be lower than minimum value!");
      } else if (defaultValue > d) {
         throw new IllegalArgumentException("Default value cannot be bigger than maximum value!");
      }
   }

   public RangedAttribute setDescription(String string) {
      this.description = string;
      return this;
   }
}
