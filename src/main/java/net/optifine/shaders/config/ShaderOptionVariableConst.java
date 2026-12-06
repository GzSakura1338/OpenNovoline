package net.optifine.shaders.config;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.optifine.util.StrUtils;

public class ShaderOptionVariableConst extends ShaderOptionVariable {
   private static final Pattern PATTERN_CONST = Pattern.compile("^\\s*const\\s*(float|int)\\s*([A-Za-z0-9_]+)\\s*=\\s*(-?[0-9\\.]+f?F?)\\s*;\\s*(//.*)?$");
   private String type = null;

   public static ShaderOption parseOption2(String string, String string2) {
      Matcher matcher = PATTERN_CONST.matcher(string);
      boolean flag = false;
      if (!matcher.matches()) {
         return null;
      } else {
         String string3 = matcher.group(1);
         String string4 = matcher.group(2);
         String string5 = matcher.group(3);
         String string6 = matcher.group(4);
         String string7 = StrUtils.getSegment(string6, "[", "]");
         if (string7 != null && !string7.isEmpty()) {
            string6 = string6.replace(string7, "").trim();
         }

         String[] stringArray = ShaderOptionVariable.parseValues(string5, string7);
         if (string4 != null && !string4.isEmpty()) {
            string2 = StrUtils.removePrefix(string2, "/shaders/");
            return new ShaderOptionVariableConst(string4, string3, string6, string5, stringArray, string2);
         } else {
            return null;
         }
      }
   }

   @Override
   public boolean matchesLine(String string) {
      Matcher matcher = PATTERN_CONST.matcher(string);
      boolean flag = true;
      if (!matcher.matches()) {
         return false;
      } else {
         String string2 = matcher.group(2);
         return string2.matches(this.getName());
      }
   }

   @Override
   public String getSourceLine() {
      return "const " + this.type + " " + this.getName() + " = " + this.getValue() + "; // Shader option " + this.getValue();
   }

   public ShaderOptionVariableConst(String name, String type, String description, String valueDefault, String[] values, String string) {
      super(name, description, valueDefault, values, string);
      this.type = type;
   }
}
