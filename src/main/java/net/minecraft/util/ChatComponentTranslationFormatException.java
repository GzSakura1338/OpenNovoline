package net.minecraft.util;

public class ChatComponentTranslationFormatException extends IllegalArgumentException {
   public ChatComponentTranslationFormatException(ChatComponentTranslation chatComponentTranslation, int n) {
      super(String.format("Invalid index %d requested for %s", n, chatComponentTranslation));
   }

   public ChatComponentTranslationFormatException(ChatComponentTranslation chatComponentTranslation, String string) {
      super(String.format("Error parsing: %s: %s", chatComponentTranslation, string));
   }

   public ChatComponentTranslationFormatException(ChatComponentTranslation chatComponentTranslation, Throwable arg1) {
      super(String.format("Error while parsing: %s", chatComponentTranslation), arg1);
   }
}
