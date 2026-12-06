package wtf.novoline.utils.chat;

import net.minecraft.util.EnumChatFormatting;
import org.jetbrains.annotations.NotNull;

public class IrcMessage extends ClientMessage {
   private static final String TEXT = EnumChatFormatting.LIGHT_PURPLE + "IRC" + EnumChatFormatting.GRAY + " » " + EnumChatFormatting.RESET;

   public static EnumChatFormatting createEnumChatFormatting2(String string) {
      return createEnumChatFormatting(string);
   }

   public IrcMessage(@NotNull String string) {
      super(TEXT);
      this.computeClientMessage(" Broadcast: ", EnumChatFormatting.RED);
      this.computeClientMessage(string, EnumChatFormatting.WHITE);
   }

   @NotNull
   public static IrcMessage createIrcMessage(@NotNull String string) {
      return new IrcMessage(string);
   }

   public static String createText() {
      return TEXT;
   }

   private static EnumChatFormatting createEnumChatFormatting(String string) {
      switch (string) {
         case "MOD":
            return EnumChatFormatting.DARK_PURPLE;
         case "ADMIN":
            return EnumChatFormatting.RED;
         default:
            return EnumChatFormatting.GRAY;
      }
   }
}
