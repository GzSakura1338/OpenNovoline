package wtf.novoline.utils.chat;

import net.minecraft.util.ChatStyle;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ClientMessage extends AbstractChatComponent {
   private static final ChatStyle CHAT_STYLE = new ChatStyle().setColor(EnumChatFormatting.RESET);
   private static String text;
   private final StringBuilder stringBuilder;

   static {
      handleText(null);
   }

   public ClientMessage computeClientMessage2(IChatComponent iChatComponent) {
      this.appendSibling(iChatComponent);
      return this;
   }

   public ClientMessage computeClientMessage(@Nullable ClientMessage clientMessage) {
      return clientMessage != null ? clientMessage.createCopy().appendSibling(this) : this;
   }

   @Override
   public String getUnformattedTextForChat() {
      return this.stringBuilder.toString();
   }

   public ClientMessage computeClientMessage(@Nullable IChatComponent iChatComponent) {
      if (iChatComponent != null) {
         this.siblings.add(iChatComponent);
      }

      return this;
   }

   public ClientMessage computeClientMessage(@Nullable String string, @Nullable EnumChatFormatting enumChatFormatting) {
      this.appendSibling(createClientMessage(string, enumChatFormatting));
      return this;
   }

   public ClientMessage(@Nullable String string, @Nullable EnumChatFormatting enumChatFormatting) {
      this.stringBuilder = string != null ? new StringBuilder(string) : new StringBuilder();
      this.setChatStyle(enumChatFormatting != null ? new ChatStyle().setColor(enumChatFormatting) : CHAT_STYLE);
   }

   @NotNull
   public static ClientMessage createClientMessage(@Nullable String string, @Nullable EnumChatFormatting enumChatFormatting) {
      return new ClientMessage(string, enumChatFormatting);
   }

   public ClientMessage computeClientMessage(@Nullable String string) {
      this.appendText(string);
      return this;
   }

   @NotNull
   public static ClientMessage createClientMessage(@Nullable String string) {
      return new ClientMessage(string);
   }

   public ClientMessage appendSibling(IChatComponent iChatComponent) {
      super.appendSibling(iChatComponent);
      return this;
   }

   public ClientMessage getClientMessage() {
      this.computeClientMessage("\n");
      return this;
   }

   public static void handleText(String string) {
      text = string;
   }

   public ClientMessage(@Nullable String string) {
      this(string, null);
   }

   public ClientMessage createCopy() {
      ClientMessage clientMessage = createClientMessage(this.stringBuilder.toString());
      clientMessage.setChatStyle(this.getChatStyle().createShallowCopy());

      for (IChatComponent iChatComponent : this.getSiblings()) {
         clientMessage.appendSibling(iChatComponent.createCopy());
      }

      return clientMessage;
   }

   public ClientMessage appendText(@Nullable String string) {
      this.computeClientMessage(string, EnumChatFormatting.RESET);
      return this;
   }
}
