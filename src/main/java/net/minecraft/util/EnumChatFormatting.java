package net.minecraft.util;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Map;
import java.util.regex.Pattern;

public enum EnumChatFormatting {
   BLACK("BLACK", '0', 0),
   DARK_BLUE("DARK_BLUE", '1', 1),
   DARK_GREEN("DARK_GREEN", '2', 2),
   DARK_AQUA("DARK_AQUA", '3', 3),
   DARK_RED("DARK_RED", '4', 4),
   DARK_PURPLE("DARK_PURPLE", '5', 5),
   GOLD("GOLD", '6', 6),
   GRAY("GRAY", '7', 7),
   DARK_GRAY("DARK_GRAY", '8', 8),
   BLUE("BLUE", '9', 9),
   GREEN("GREEN", 'a', 10),
   AQUA("AQUA", 'b', 11),
   RED("RED", 'c', 12),
   LIGHT_PURPLE("LIGHT_PURPLE", 'd', 13),
   YELLOW("YELLOW", 'e', 14),
   WHITE("WHITE", 'f', 15),
   OBFUSCATED("OBFUSCATED", 'k', true),
   BOLD("BOLD", 'l', true),
   STRIKETHROUGH("STRIKETHROUGH", 'm', true),
   UNDERLINE("UNDERLINE", 'n', true),
   ITALIC("ITALIC", 'o', true),
   RESET("RESET", 'r', -1);

   private static final Map<String, EnumChatFormatting> nameMapping = Maps.<String, EnumChatFormatting>newHashMap();
   private static final Pattern formattingCodePattern = Pattern.compile("(?i)§[0-9A-FK-OR]");
   private final String controlString;
   private final char formattingCode;
   private final boolean fancyStyling;
   private final int colorIndex;
   private final String name2;

   private EnumChatFormatting(String name2, char c, int colorIndex) {
      this(name2, c, false, colorIndex);
   }

   public static String getTextWithoutFormattingCodes(String string) {
      return string == null ? null : formattingCodePattern.matcher(string).replaceAll("");
   }

   public int getColorIndex() {
      return this.colorIndex;
   }

   public static EnumChatFormatting getValueByName(String string) {
      return string == null ? null : (EnumChatFormatting)nameMapping.get(string.toLowerCase().replaceAll("[^a-z]", ""));
   }

   public String getFriendlyName() {
      return this.name().toLowerCase();
   }

   private EnumChatFormatting(String name2, char c, boolean fancyStyling, int colorIndex) {
      this.name2 = name2;
      this.formattingCode = c;
      this.fancyStyling = fancyStyling;
      this.colorIndex = colorIndex;
      this.controlString = "§" + c;
   }

   public boolean isColor() {
      return !this.fancyStyling && this != RESET;
   }

   private EnumChatFormatting(String name2, char c, boolean fancyStyling) {
      this(name2, c, fancyStyling, -1);
   }

   public static Collection<String> getValidValues(boolean flag, boolean flag2) {
      ArrayList arrayList = Lists.newArrayList();

      for (EnumChatFormatting enumChatFormatting : values()) {
         if ((!enumChatFormatting.isColor() || flag) && (!enumChatFormatting.isFancyStyling() || flag2)) {
            arrayList.add(enumChatFormatting.getFriendlyName());
         }
      }

      return arrayList;
   }

   public String toString() {
      return this.controlString;
   }

   public boolean isFancyStyling() {
      return this.fancyStyling;
   }

   public static EnumChatFormatting getByColorIndex(int n) {
      if (n < 0) {
         return RESET;
      } else {
         for (EnumChatFormatting enumChatFormatting : values()) {
            if (enumChatFormatting.getColorIndex() == n) {
               return enumChatFormatting;
            }
         }

         return null;
      }
   }

   static {
      for (EnumChatFormatting enumChatFormatting : values()) {
         nameMapping.put(enumChatFormatting.name2.toLowerCase().replaceAll("[^a-z]", ""), enumChatFormatting);
      }
   }
}
