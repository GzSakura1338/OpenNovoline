package net.optifine.shaders.config;

import net.minecraft.client.resources.I18n;

public class PropertyDefaultTrueFalse extends Property {
   public static final String[] PROPERTY_VALUES = new String[]{"default", "true", "false"};
   public static final String[] USER_VALUES = new String[]{"Default", "ON", "OFF"};

   public PropertyDefaultTrueFalse(String propertyName, String userName, int n) {
      super(propertyName, PROPERTY_VALUES, userName, USER_VALUES, n);
   }

   public boolean isDefault() {
      return this.getValue() == 0;
   }

   public boolean isFalse() {
      return this.getValue() == 2;
   }

   @Override
   public String getUserValue() {
      return this.isDefault()
         ? I18n.format("generator.default")
         : (this.isTrue() ? I18n.format("options.on") : (this.isFalse() ? I18n.format("options.off") : super.getUserValue()));
   }

   public boolean isTrue() {
      return this.getValue() == 1;
   }
}
