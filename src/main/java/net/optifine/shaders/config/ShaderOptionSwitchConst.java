package net.optifine.shaders.config;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.optifine.util.StrUtils;

public class ShaderOptionSwitchConst extends ShaderOptionSwitch {
   private static final Pattern PATTERN_CONST = Pattern.compile("^\\s*const\\s*bool\\s*([A-Za-z0-9_]+)\\s*=\\s*(true|false)\\s*;\\s*(//.*)?$");

   public static ShaderOption parseOption2(String string, String string2) {
      Matcher matcher = PATTERN_CONST.matcher(string);
      boolean flag = false;
      if (!matcher.matches()) {
         return null;
      } else {
         String string3 = matcher.group(1);
         String string4 = matcher.group(2);
         String string5 = matcher.group(3);
         if (string3 != null && !string3.isEmpty()) {
            string2 = StrUtils.removePrefix(string2, "/shaders/");
            ShaderOptionSwitchConst shaderOptionSwitchConst = new ShaderOptionSwitchConst(string3, string5, string4, string2);
            shaderOptionSwitchConst.setVisible(false);
            return shaderOptionSwitchConst;
         } else {
            return null;
         }
      }
   }

   @Override
   public boolean checkUsed() {
      return false;
   }

   public ShaderOptionSwitchConst(String name, String description, String valueDefault, String string) {
      super(name, description, valueDefault, string);
   }

   @Override
   public String getSourceLine() {
      return "const bool " + this.getName() + " = " + this.getValue() + "; // Shader option " + this.getValue();
   }

   @Override
   public boolean matchesLine(String string) {
      Matcher matcher = PATTERN_CONST.matcher(string);
      boolean flag = true;
      if (!matcher.matches()) {
         return false;
      } else {
         String string2 = matcher.group(1);
         return string2.matches(this.getName());
      }
   }
}
