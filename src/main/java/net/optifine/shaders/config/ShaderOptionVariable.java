package net.optifine.shaders.config;

import java.util.Arrays;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.src.Config;
import net.optifine.util.StrUtils;

public class ShaderOptionVariable extends ShaderOption {
   private static final Pattern PATTERN_VARIABLE = Pattern.compile("^\\s*#define\\s+(\\w+)\\s+(-?[0-9\\.Ff]+|\\w+)\\s*(//.*)?$");

   @Override
   public String getSourceLine() {
      return "#define " + this.getName() + " " + this.getValue() + " // Shader option " + this.getValue();
   }

   public static ShaderOption parseOption(String string, String string2) {
      Matcher matcher = PATTERN_VARIABLE.matcher(string);
      boolean flag = false;
      if (!matcher.matches()) {
         return null;
      } else {
         String string3 = matcher.group(1);
         String string4 = matcher.group(2);
         String string5 = matcher.group(3);
         String string6 = StrUtils.getSegment(string5, "[", "]");
         if (string6 != null && !string6.isEmpty()) {
            string5 = string5.replace(string6, "").trim();
         }

         String[] stringArray = parseValues(string4, string6);
         if (string3 != null && !string3.isEmpty()) {
            string2 = StrUtils.removePrefix(string2, "/shaders/");
            return new ShaderOptionVariable(string3, string5, string4, stringArray, string2);
         } else {
            return null;
         }
      }
   }

   public static String[] parseValues(String string, String string2) {
      String[] stringArray = new String[]{string};
      if (string2 == null) {
         return stringArray;
      } else {
         string2 = string2.trim();
         string2 = StrUtils.removePrefix(string2, "[");
         string2 = StrUtils.removeSuffix(string2, "]");
         string2 = string2.trim();
         if (string2.length() <= 0) {
            return stringArray;
         } else {
            String[] stringArray2 = Config.tokenize(string2, " ");
            if (stringArray2.length <= 0) {
               return stringArray;
            } else {
               if (!Arrays.asList(stringArray2).contains(string)) {
                  stringArray2 = (String[])Config.addObjectToArray(stringArray2, string, 0);
               }

               return stringArray2;
            }
         }
      }
   }

   @Override
   public boolean matchesLine(String string) {
      Matcher matcher = PATTERN_VARIABLE.matcher(string);
      boolean flag = true;
      if (!matcher.matches()) {
         return false;
      } else {
         String string2 = matcher.group(1);
         return string2.matches(this.getName());
      }
   }

   public ShaderOptionVariable(String name, String description, String valueDefault, String[] values, String string) {
      super(name, description, valueDefault, values, valueDefault, string);
      boolean flag = false;
      this.setVisible(this.getValues().length > 1);
   }

   @Override
   public String getValueColor(String string) {
      return "§a";
   }
}
