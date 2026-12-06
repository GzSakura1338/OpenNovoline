package net.optifine.shaders.config;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import net.minecraft.src.Config;
import net.optifine.shaders.Shaders;
import net.optifine.util.StrUtils;

public abstract class ShaderOption {
   private String[] values;
   private String name = null;
   private boolean enabled;
   private boolean visible;
   private String description = null;
   private String[] paths;
   private String value = null;
   private String valueDefault;

   public String getName() {
      return this.name;
   }

   public String[] getPaths() {
      return this.paths;
   }

   public String[] getValues() {
      return (String[])this.values.clone();
   }

   public String getValue() {
      return this.value;
   }

   public void addPaths(String[] stringArray) {
      List list = Arrays.asList(this.paths);
      String[] stringArray2 = stringArray;
      int n = stringArray.length;
      boolean flag = false;

      for (int i = 0; i < n; i++) {
         String string = stringArray2[i];
         if (!list.contains(string)) {
            this.paths = (String[])Config.addObjectToArray(this.paths, string);
         }
      }
   }

   public String getDescription() {
      return this.description;
   }

   public boolean isValidValue(String string) {
      return getIndex(string, this.values) >= 0;
   }

   public boolean setValue(String string) {
      int n = getIndex(string, this.values);
      boolean flag = true;
      if (n < 0) {
         return false;
      } else {
         this.value = string;
         return true;
      }
   }

   public String getValueColor(String string) {
      return "";
   }

   public void setDescription(String string) {
      this.description = string;
   }

   public String getNameText() {
      return Shaders.translate("option." + this.name, this.name);
   }

   public void resetValue() {
      this.value = this.valueDefault;
   }

   public String getDescriptionText() {
      String string = Config.normalize(this.description);
      string = StrUtils.removePrefix(string, "//");
      return Shaders.translate("option." + this.getName() + ".comment", string);
   }

   public boolean isVisible() {
      return this.visible;
   }

   private static int getIndex(String string, String[] stringArray) {
      int n = 0;

      for (boolean flag = false; n < stringArray.length; n++) {
         String string2 = stringArray[n];
         if (string2.equals(string)) {
            return n;
         }
      }

      return -1;
   }

   public void setEnabled(boolean flag) {
      this.enabled = flag;
   }

   public boolean matchesLine(String string) {
      return false;
   }

   public void setVisible(boolean flag) {
      this.visible = flag;
   }

   public String toString() {
      return "" + this.name + ", value: " + this.value + ", valueDefault: " + this.valueDefault + ", paths: " + Config.arrayToString(this.paths);
   }

   public void nextValue() {
      int n = getIndex(this.value, this.values);
      boolean flag = true;
      if (n >= 0) {
         n = (n + 1) % this.values.length;
         this.value = this.values[n];
      }
   }

   public String getValueText(String string) {
      return Shaders.translate("value." + this.name + "." + string, string);
   }

   public String getSourceLine() {
      return null;
   }

   public void prevValue() {
      int n = getIndex(this.value, this.values);
      boolean flag = false;
      if (n >= 0) {
         n = (n - 1 + this.values.length) % this.values.length;
         this.value = this.values[n];
      }
   }

   public boolean isEnabled() {
      return this.enabled;
   }

   public ShaderOption(String name, String description, String value, String[] values, String valueDefault, String string) {
      this.values = null;
      boolean flag = true;
      this.valueDefault = null;
      this.paths = null;
      this.enabled = true;
      this.visible = true;
      this.name = name;
      this.description = description;
      this.value = value;
      this.values = values;
      this.valueDefault = valueDefault;
      if (string != null) {
         this.paths = new String[]{string};
      }
   }

   public boolean checkUsed() {
      return false;
   }

   public boolean isChanged() {
      return !Objects.equals(this.value, this.valueDefault);
   }

   public boolean isUsedInLine(String string) {
      return false;
   }

   public String getValueDefault() {
      return this.valueDefault;
   }
}
