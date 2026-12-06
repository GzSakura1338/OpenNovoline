package net.optifine.shaders.config;

import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.resources.I18n;
import net.optifine.util.StrUtils;

public class ShaderOptionSwitch extends ShaderOption {
   private static final Pattern PATTERN_DEFINE = Pattern.compile("^\\s*(//)?\\s*#define\\s+([A-Za-z0-9_]+)\\s*(//.*)?$");
   private static final Pattern PATTERN_IFDEF = Pattern.compile("^\\s*#if(n)?def\\s+([A-Za-z0-9_]+)(\\s*)?$");

   @Override
   public String getSourceLine() {
      return Boolean.valueOf(this.getValue()) ? "#define " + this.getName() + " // Shader option ON" : "//#define " + this.getName() + " // Shader option OFF";
   }

   public ShaderOptionSwitch(String name, String description, String valueDefault, String string) {
      super(name, description, valueDefault, new String[]{"true", "false"}, valueDefault, string);
   }

   @Override
   public String getValueText(String string) {
      return Boolean.valueOf(string) ? I18n.format("options.on") : I18n.format("options.off");
   }

   public static ShaderOption parseOption(String string, String string2) {
      Matcher matcher = PATTERN_DEFINE.matcher(string);
      boolean flag = true;
      if (!matcher.matches()) {
         return null;
      } else {
         String string3 = matcher.group(1);
         String string4 = matcher.group(2);
         String string5 = matcher.group(3);
         if (string4 != null && !string4.isEmpty()) {
            boolean flag2 = Objects.equals(string3, "//");
            boolean flag3 = !flag2;
            string2 = StrUtils.removePrefix(string2, "/shaders/");
            return new ShaderOptionSwitch(string4, string5, String.valueOf(flag3), string2);
         } else {
            return null;
         }
      }
   }

   @Override
   public boolean checkUsed() {
      return true;
   }

   @Override
   public String getValueColor(String string) {
      return Boolean.valueOf(string) ? "§a" : "§c";
   }

   @Override
   public boolean matchesLine(String string) {
      Matcher matcher = PATTERN_DEFINE.matcher(string);
      boolean flag = true;
      if (!matcher.matches()) {
         return false;
      } else {
         String string2 = matcher.group(2);
         return string2.matches(this.getName());
      }
   }

   @Override
   public boolean isUsedInLine(String string) {
      Matcher matcher = PATTERN_IFDEF.matcher(string);
      boolean flag = true;
      if (matcher.matches()) {
         String string2 = matcher.group(2);
         return string2.equals(this.getName());
      } else {
         return false;
      }
   }
}
