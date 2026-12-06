package net.optifine.shaders.config;

import java.util.Properties;
import net.minecraft.src.Config;
import org.apache.commons.lang3.ArrayUtils;

public class Property {
   private int[] intValueArray = null;
   private String[] propertyValues;
   private String propertyName;
   private int defaultValue = 0;
   private String userName;
   private int value;
   private String[] userValues;

   public int getValue() {
      return this.value;
   }

   public void setValue(int n) {
      this.value = n;
      boolean flag = true;
      if (this.value < 0 || this.value >= this.propertyValues.length) {
         this.value = this.defaultValue;
      }
   }

   public String getUserName() {
      return this.userName;
   }

   public String getPropertyValue() {
      return this.propertyValues[this.value];
   }

   public String getUserValue() {
      return this.userValues[this.value];
   }

   public void run() {
      this.value++;
      boolean flag = true;
      if (this.value < 0 || this.value >= this.propertyValues.length) {
         this.value = 0;
      }
   }

   public boolean loadFrom(Properties properties) {
      this.resetValue();
      boolean flag = false;
      if (properties == null) {
         return false;
      } else {
         String string = properties.getProperty(this.propertyName);
         return string != null && this.setPropertyValue(string);
      }
   }

   public void resetValue() {
      this.value = this.defaultValue;
   }

   public void saveTo(Properties properties) {
      if (properties != null) {
         properties.setProperty(this.getPropertyName(), this.getPropertyValue());
      }
   }

   public boolean setPropertyValue(String string) {
      if (string == null) {
         this.value = this.defaultValue;
         return false;
      } else {
         this.value = ArrayUtils.indexOf(this.propertyValues, string);
         if (this.value >= 0 && this.value < this.propertyValues.length) {
            return true;
         } else {
            this.value = this.defaultValue;
            return false;
         }
      }
   }

   public String toString() {
      return "" + this.propertyName + "=" + this.getPropertyValue() + " [" + Config.arrayToString(this.propertyValues) + "], value: " + this.value;
   }

   public Property(String propertyName, String[] stringArray, String userName, String[] stringArray2, int n) {
      this.propertyName = null;
      this.propertyValues = null;
      this.userName = null;
      this.userValues = null;
      this.value = 0;
      this.propertyName = propertyName;
      this.propertyValues = stringArray;
      this.userName = userName;
      this.userValues = stringArray2;
      this.defaultValue = n;
      if (stringArray.length != stringArray2.length) {
         throw new IllegalArgumentException("Property and user values have different lengths: " + stringArray.length + " != " + stringArray2.length);
      } else if (n >= 0 && n < stringArray.length) {
         this.value = n;
      } else {
         throw new IllegalArgumentException("Invalid default value: " + n);
      }
   }

   public String getPropertyName() {
      return this.propertyName;
   }
}
