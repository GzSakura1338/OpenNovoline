package net.optifine.shaders;

import java.util.Objects;
import net.optifine.shaders.config.ShaderOption;
import net.optifine.shaders.config.ShaderProfile;

public class ShaderUtils {
   public static ShaderProfile detectProfile(ShaderProfile[] shaderProfileArray, ShaderOption[] shaderOptionArray, boolean flag) {
      if (shaderProfileArray != null) {
         for (ShaderProfile shaderProfile : shaderProfileArray) {
            if (matchProfile(shaderProfile, shaderOptionArray, flag)) {
               return shaderProfile;
            }
         }
      }

      return null;
   }

   public static ShaderOption getShaderOption(String string, ShaderOption[] shaderOptionArray) {
      if (shaderOptionArray != null) {
         for (ShaderOption shaderOption : shaderOptionArray) {
            if (shaderOption.getName().equals(string)) {
               return shaderOption;
            }
         }
      }

      return null;
   }

   public static boolean matchProfile(ShaderProfile shaderProfile, ShaderOption[] shaderOptionArray, boolean flag) {
      if (shaderProfile == null) {
         return false;
      } else if (shaderOptionArray == null) {
         return false;
      } else {
         String[] options = shaderProfile.getOptions();

         for (String string : options) {
            ShaderOption shaderOption = getShaderOption(string, shaderOptionArray);
            if (shaderOption != null) {
               String string2 = flag ? shaderOption.getValueDefault() : shaderOption.getValue();
               String string3 = shaderProfile.getValue(string);
               if (!Objects.equals(string2, string3)) {
                  return false;
               }
            }
         }

         return true;
      }
   }
}
