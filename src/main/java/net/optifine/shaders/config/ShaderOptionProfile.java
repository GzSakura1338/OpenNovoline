package net.optifine.shaders.config;

import java.util.ArrayList;
import net.minecraft.client.resources.I18n;
import net.optifine.Lang;
import net.optifine.shaders.ShaderUtils;
import net.optifine.shaders.Shaders;

public class ShaderOptionProfile extends ShaderOption {
   private ShaderProfile[] profiles = null;
   private ShaderOption[] options = null;

   @Override
   public String getValueText(String string) {
      return string.equals("<custom>") ? Lang.get("of.general.custom", "<custom>") : Shaders.translate("profile." + string, string);
   }

   public ShaderOptionProfile(ShaderProfile[] shaderProfileArray, ShaderOption[] shaderOptionArray) {
      super("<profile>", "", detectProfileName(shaderProfileArray, shaderOptionArray), getProfileNames(shaderProfileArray), detectProfileName(shaderProfileArray, shaderOptionArray, true), (String)null);
      this.profiles = shaderProfileArray;
      this.options = shaderOptionArray;
   }

   private void applyProfileOptions() {
      ShaderProfile shaderProfile = this.getProfile(this.getValue());
      boolean flag = false;
      if (shaderProfile != null) {
         String[] options = shaderProfile.getOptions();

         for (String string : options) {
            ShaderOption shaderOption = this.getOption(string);
            if (shaderOption != null) {
               String string2 = shaderProfile.getValue(string);
               shaderOption.setValue(string2);
            }
         }
      }
   }

   private static String detectProfileName(ShaderProfile[] shaderProfileArray, ShaderOption[] shaderOptionArray, boolean flag) {
      ShaderProfile shaderProfile = ShaderUtils.detectProfile(shaderProfileArray, shaderOptionArray, flag);
      return shaderProfile == null ? "<custom>" : shaderProfile.getName();
   }

   private ShaderProfile getProfile(String string) {
      ShaderProfile[] shaderProfileArray = this.profiles;
      boolean flag = true;

      for (ShaderProfile shaderProfile : shaderProfileArray) {
         if (shaderProfile.getName().equals(string)) {
            return shaderProfile;
         }
      }

      return null;
   }

   private static String detectProfileName(ShaderProfile[] shaderProfileArray, ShaderOption[] shaderOptionArray) {
      return detectProfileName(shaderProfileArray, shaderOptionArray, false);
   }

   private static String[] getProfileNames(ShaderProfile[] shaderProfileArray) {
      ArrayList arrayList = new ArrayList();
      boolean flag = false;

      for (ShaderProfile shaderProfile : shaderProfileArray) {
         arrayList.add(shaderProfile.getName());
      }

      arrayList.add("<custom>");
      return (String[])arrayList.toArray(new String[arrayList.size()]);
   }

   private ShaderOption getOption(String string) {
      ShaderOption[] shaderOptionArray = this.options;
      boolean flag = true;

      for (ShaderOption shaderOption : shaderOptionArray) {
         if (shaderOption.getName().equals(string)) {
            return shaderOption;
         }
      }

      return null;
   }

   public void updateProfile() {
      ShaderProfile shaderProfile = this.getProfile(this.getValue());
      if (!ShaderUtils.matchProfile(shaderProfile, this.options, false)) {
         String string = detectProfileName(this.profiles, this.options);
         this.setValue(string);
      }
   }

   @Override
   public void nextValue() {
      super.nextValue();
      boolean flag = true;
      if (this.getValue().equals("<custom>")) {
         super.nextValue();
      }

      this.applyProfileOptions();
   }

   @Override
   public String getNameText() {
      return I18n.format("of.shaders.profile");
   }

   @Override
   public String getValueColor(String string) {
      return string.equals("<custom>") ? "§c" : "§a";
   }
}
