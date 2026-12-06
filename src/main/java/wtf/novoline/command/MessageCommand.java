package wtf.novoline.command;

import wtf.novoline.utils.chat.DetailLine;
import wtf.novoline.Novoline;
import java.util.List;
import net.minecraft.command.CommandException;
import org.jetbrains.annotations.NotNull;

public class MessageCommand extends Command {
   @Override
   public void execute(char c, long l, String[] stringArray) throws CommandException {
      if (stringArray.length < 2) {
         this.printUsage("Message help:", ".message / .dm / .msg / .m", DetailLine.createDetailLine("(username) (message)", "directly message a user"));
      }
   }

   public MessageCommand(@NotNull Novoline novoline, String text3, String text2, List<String> list) {
      super(novoline, text3, text2, list);
   }
}
