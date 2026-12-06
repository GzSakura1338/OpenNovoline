package net.optifine.shaders.config;

import java.util.Objects;

public class PropertyDefaultFastFancyOff extends Property {
   public static final String[] PROPERTY_VALUES = new String[]{"default", "fast", "fancy", "off"};
   public static final String[] USER_VALUES = new String[]{"Default", "Fast", "Fancy", "OFF"};

   public PropertyDefaultFastFancyOff(String propertyName, String userName, int n) {
      super(propertyName, PROPERTY_VALUES, userName, USER_VALUES, n);
   }

   public boolean isFancy() {
      return this.getValue() == 2;
   }

   public boolean isFast() {
      return this.getValue() == 1;
   }

   @Override
   public boolean setPropertyValue(String string) {
      if (Objects.equals(string, "none")) {
         string = "off";
      }

      return super.setPropertyValue(string);
   }

   public boolean isOff() {
      return this.getValue() == 3;
   }

   public boolean isDefault() {
      return this.getValue() == 0;
   }
}
