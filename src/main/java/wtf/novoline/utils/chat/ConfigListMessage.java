package wtf.novoline.utils.chat;

import java.util.List;
import java.util.StringJoiner;
import net.minecraft.util.EnumChatFormatting;
import net.skidunion.ConfigEntity;
import org.jetbrains.annotations.NotNull;

public final class ConfigListMessage extends ClientMessage {
   @NotNull
   public static ConfigListMessage createConfigListMessage(@NotNull List<ConfigEntity> list, boolean flag) {
      return new ConfigListMessage(list, flag);
   }

   private ConfigListMessage(@NotNull List<ConfigEntity> list, boolean flag) {
      super(IrcMessage.createText());
      StringJoiner stringJoiner = new StringJoiner(", ");
      if (flag) {
         this.computeClientMessage("Your configs: \n");
      } else {
         this.computeClientMessage("Config list: ")
            .computeClientMessage("(", EnumChatFormatting.GRAY)
            .computeClientMessage("green", EnumChatFormatting.GREEN)
            .computeClientMessage(" - verified)", EnumChatFormatting.GRAY)
            .computeClientMessage("\n");
      }

      list.forEach(configEntity -> {
         if (!configEntity.getOwner().getRankEntity2().getName().equals("ADMIN") && !configEntity.getOwner().getRankEntity2().getName().equals("MOD")) {
            stringJoiner.add(EnumChatFormatting.GRAY + configEntity.getName());
         } else {
            stringJoiner.add(EnumChatFormatting.GREEN + configEntity.getName());
         }
      });
      this.computeClientMessage(stringJoiner.toString());
   }
}
