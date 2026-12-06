package wtf.novoline.command;

import wtf.novoline.Novoline;
import wtf.novoline.utils.chat.ColorCodes;
import java.io.IOException;
import java.util.List;
import net.minecraft.command.CommandException;
import org.jetbrains.annotations.NotNull;

public class RegisterCommand extends Command {
   public RegisterCommand(@NotNull Novoline novoline, String text3, List<String> list) {
      super(novoline, text3, list);
   }

   @Override
   public void execute(char c, long l, String[] stringArray) throws CommandException, IOException {
      String string = (String)ColorCodes.createList("", 1, 8).get(0);
      this.lazy.get().thePlayer.handleChatInput("/reg " + string + " " + string);
   }
}
