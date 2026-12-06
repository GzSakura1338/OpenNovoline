package wtf.novoline.utils.chat;

import net.minecraft.util.EnumChatFormatting;
import org.jetbrains.annotations.NotNull;

public final class IrcChatMessage extends ClientMessage {
   @NotNull
   public static IrcChatMessage createIrcChatMessage(@NotNull net.skidunion.ChatEntity chatEntity) {
      return new IrcChatMessage(chatEntity);
   }

   private IrcChatMessage(@NotNull net.skidunion.ChatEntity chatEntity) {
      super(IrcMessage.createText());
      this.computeClientMessage(chatEntity.getFrom2().getUsername(), IrcMessage.createEnumChatFormatting2(chatEntity.getFrom2().getRankEntity2().getName()));
      this.computeClientMessage(" " + chatEntity.getMessage(), EnumChatFormatting.WHITE);
   }
}
