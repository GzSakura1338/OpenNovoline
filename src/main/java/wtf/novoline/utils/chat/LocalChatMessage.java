package wtf.novoline.utils.chat;

import net.minecraft.client.Minecraft;
import net.minecraft.util.ChatComponentText;
import org.checkerframework.checker.nullness.qual.NonNull;
import cc.novoline.synthetic.LocalChatMessageAccess;

public final class LocalChatMessage {
   private final ChatComponentText chatComponentText;

   public void print() {
      Minecraft.getMinecraft().thePlayer.addChatMessage(this.chatComponentText);
   }

   public static @NonNull String createText(@NonNull String string, String string2) {
      return string.replaceAll("(?i)" + string2 + "([0-9a-fklmnor])", "§$1");
   }

   public static ChatComponentText createChatComponentText(LocalChatMessage localChatMessage) {
      return localChatMessage.getChatComponentText();
   }

   public LocalChatMessage(ChatComponentText chatComponentText, LocalChatMessageAccess localChatMessageAccess) {
      this(chatComponentText);
   }

   private ChatComponentText getChatComponentText() {
      return this.chatComponentText;
   }

   private LocalChatMessage(ChatComponentText chatComponentText) {
      this.chatComponentText = chatComponentText;
   }
}
