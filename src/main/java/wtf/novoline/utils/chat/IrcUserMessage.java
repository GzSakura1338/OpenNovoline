package wtf.novoline.utils.chat;

import net.minecraft.util.EnumChatFormatting;
import net.skidunion.UserEntity;
import org.jetbrains.annotations.NotNull;

public final class IrcUserMessage extends ClientMessage {
   public static IrcUserMessage createIrcUserMessage2(@NotNull UserEntity userEntity, @NotNull String string) {
      return new IrcUserMessage(userEntity, string, true);
   }

   public static IrcUserMessage createIrcUserMessage(@NotNull UserEntity userEntity, @NotNull String string) {
      return new IrcUserMessage(userEntity, string, false);
   }

   private IrcUserMessage(@NotNull UserEntity userEntity, @NotNull String string, boolean flag) {
      super(IrcMessage.createText());
      this.computeClientMessage("(", EnumChatFormatting.GRAY);
      if (flag) {
         this.computeClientMessage("Me", EnumChatFormatting.WHITE);
         this.computeClientMessage(" -> ", EnumChatFormatting.GRAY);
         this.computeClientMessage(userEntity.getUsername(), IrcMessage.createEnumChatFormatting2(userEntity.getRankEntity2().getName()));
      } else {
         this.computeClientMessage(userEntity.getUsername(), IrcMessage.createEnumChatFormatting2(userEntity.getRankEntity2().getName()));
         this.computeClientMessage(" -> ", EnumChatFormatting.GRAY);
         this.computeClientMessage("Me", EnumChatFormatting.WHITE);
      }

      this.computeClientMessage(") ", EnumChatFormatting.GRAY);
      this.computeClientMessage(string, EnumChatFormatting.WHITE);
   }
}
