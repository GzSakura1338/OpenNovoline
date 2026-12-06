package wtf.novoline.utils.chat;

import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.EnumChatFormatting;

public class ChatBuilder {
   private static final EnumChatFormatting ENUM_CHAT_FORMATTING = EnumChatFormatting.WHITE;
   private boolean flag;
   private ChatComponentText chatComponentText;
   private ChatStyle chatStyle;
   private final ChatComponentText chatComponentText2 = new ChatComponentText("");

   public ChatBuilder computeChatBuilder(String string) {
      this.run();
      this.chatComponentText = new ChatComponentText(string);
      int n = 80;
      this.chatStyle = new ChatStyle();
      if (this.flag) {
         this.computeChatBuilder(ENUM_CHAT_FORMATTING);
      }

      return this;
   }

   public ChatBuilder getChatBuilder3() {
      this.chatStyle.setItalic(true);
      return this;
   }

   public ChatBuilder getChatBuilder4() {
      this.chatStyle.setUnderlined(true);
      return this;
   }

   public ChatBuilder getChatBuilder5() {
      this.chatStyle.setBold(true);
      return this;
   }

   private void run() {
      this.chatComponentText2.appendSibling(this.chatComponentText.setChatStyle(this.chatStyle));
   }

   public ChatBuilder() {
      this.flag = false;
      this.chatStyle = new ChatStyle();
      this.chatComponentText = new ChatComponentText("");
   }

   public ChatBuilder computeChatBuilder(EnumChatFormatting enumChatFormatting) {
      this.chatStyle.setColor(enumChatFormatting);
      return this;
   }

   public ChatBuilder getChatBuilder() {
      this.chatStyle.setStrikethrough(true);
      return this;
   }

   public ChatBuilder(boolean flag2, boolean flag) {
      this.flag = false;
      this.chatStyle = new ChatStyle();
      this.chatComponentText = new ChatComponentText("");
      if (flag2) {
         this.chatComponentText2
            .appendSibling(
               LocalChatMessage.createChatComponentText(
                  new ChatBuilder(false, false)
                     .computeChatBuilder(EnumChatFormatting.AQUA + "Stella ")
                     .computeChatBuilder(EnumChatFormatting.RED)
                     .getLocalChatMessage()
               )
            );
      }

      this.flag = flag;
   }

   public LocalChatMessage getLocalChatMessage() {
      this.run();
      return new LocalChatMessage(this.chatComponentText2, null);
   }
}
