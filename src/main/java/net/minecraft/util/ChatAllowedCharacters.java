package net.minecraft.util;

public class ChatAllowedCharacters {
   public static final char[] allowedCharactersArray = new char[]{'/', '\n', '\r', '\t', '\u0000', '\f', '`', '?', '*', '\\', '<', '>', '|', '"', ':'};

   public static boolean isAllowedCharacter(char c) {
      return c != 167 && c >= ' ' && c != 127;
   }

   public static String filterAllowedCharacters(String string) {
      StringBuilder stringBuilder = new StringBuilder();

      for (char c : string.toCharArray()) {
         if (isAllowedCharacter(c)) {
            stringBuilder.append(c);
         }
      }

      return stringBuilder.toString();
   }
}
