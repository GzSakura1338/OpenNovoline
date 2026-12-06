package wtf.novoline.utils.chat;

import java.text.SimpleDateFormat;
import java.util.Date;
import net.skidunion.ConfigEntity;
import org.jetbrains.annotations.NotNull;

public final class ConfigInfoMessage extends ClientMessage {
   private static final SimpleDateFormat SIMPLE_DATE_FORMAT = new SimpleDateFormat("yyyy.MM.dd HH:mm:ss");

   @NotNull
   public static ConfigInfoMessage createConfigInfoMessage(@NotNull ConfigEntity configEntity) {
      return new ConfigInfoMessage(configEntity);
   }

   private ConfigInfoMessage(@NotNull ConfigEntity configEntity) {
      super(IrcMessage.createText());
      this.computeClientMessage("Config info: " + configEntity.getName()).computeClientMessage("\n");
      this.computeClientMessage(IrcMessage.createText()).computeClientMessage("Author: " + configEntity.getOwner().getUsername()).computeClientMessage("\n");
      this.computeClientMessage(IrcMessage.createText())
         .computeClientMessage("Uploaded: " + SIMPLE_DATE_FORMAT.format(new Date(configEntity.getCreationDate().getValue())))
         .computeClientMessage("\n");
      this.computeClientMessage(IrcMessage.createText()).computeClientMessage("Updated: " + SIMPLE_DATE_FORMAT.format(new Date(configEntity.getUpdateDate().getValue())));
   }
}
