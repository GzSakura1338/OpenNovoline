package wtf.novoline.command;

import wtf.novoline.utils.chat.DetailLine;
import wtf.novoline.Novoline;
import wtf.novoline.utils.hypixel.ServerUtils;
import java.io.IOException;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.command.CommandException;
import net.minecraft.network.play.client.C01PacketChatMessage;
import org.jetbrains.annotations.NotNull;
import wtf.novoline.utils.notification.NotificationType;

public class CommandCommand2 extends Command {
   public CommandCommand2(@NotNull Novoline novoline, String text3, List<String> list) {
      super(novoline, text3, list);
   }

   @Override
   public void execute(char c, long l, String[] stringArray) throws CommandException, IOException {
      if (ServerUtils.isOnHypixel() && !Minecraft.getMinecraft().isSingleplayer()) {
         if (stringArray.length < 1) {
            this.printUsage("Command help", ".report (.wdr)", DetailLine.createDetailLine("(name)", "report player by all online users"));
            this.clearMessage();
         } else {
            String string = "/report " + stringArray[0] + " killaura fly speed";
            this.getLazy().get().getNetHandler().addToSendQueueUnregistered(new C01PacketChatMessage(string));
         }
      } else {
         this.novoline.getNotificationManager().show("Report command works only on Hypixel", 4000, NotificationType.WARNING);
      }
   }
}
