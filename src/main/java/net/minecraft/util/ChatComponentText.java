package net.minecraft.util;

public class ChatComponentText extends ChatComponentStyle {
   private String text;

   @Override
   public String toString() {
      return "TextComponent{text='" + this.text + '\'' + ", siblings=" + this.siblings + ", style=" + this.getChatStyle() + '}';
   }

   public ChatComponentText createCopy() {
      ChatComponentText chatComponentText = new ChatComponentText(this.text);
      chatComponentText.setChatStyle(this.getChatStyle().createShallowCopy());

      for (IChatComponent iChatComponent : this.getSiblings()) {
         chatComponentText.appendSibling(iChatComponent.createCopy());
      }

      return chatComponentText;
   }

   public void setText(String string) {
      this.text = string;
   }

   public String getText2() {
      return this.text;
   }

   public ChatComponentText(String text) {
      this.text = text;
   }

   @Override
   public String getUnformattedTextForChat() {
      return this.text;
   }

   public String getText() {
      return this.text;
   }

   @Override
   public boolean equals(Object object) {
      if (this == object) {
         return true;
      } else if (!(object instanceof ChatComponentText)) {
         return false;
      } else {
         ChatComponentText chatComponentText = (ChatComponentText)object;
         return this.text.equals(chatComponentText.getText2()) && super.equals(object);
      }
   }
}
