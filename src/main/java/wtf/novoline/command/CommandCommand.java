package wtf.novoline.command;

import wtf.novoline.utils.chat.DetailLine;
import wtf.novoline.irc.IrcSendMessagePacket;
import wtf.novoline.Novoline;
import java.util.List;
import net.minecraft.command.CommandException;
import org.checkerframework.checker.nullness.qual.NonNull;

public class CommandCommand extends Command {
   public CommandCommand(@NonNull Novoline novoline, String text3, String text2, List<String> list) {
      super(novoline, text3, text2, list);
   }

   @Override
   public void execute(char c, long l, String[] stringArray) throws CommandException {
      if (stringArray.length < 1) {
         this.printUsage("Command help", ".chat (.c)", DetailLine.createDetailLine("(message)", this.text2));
         this.clearMessage();
      } else {
         if (this.novoline.getIrcClient() != null) {
            this.novoline.getIrcClient().sendPacket(new IrcSendMessagePacket(String.join(" ", stringArray)));
         }
      }
   }
}
