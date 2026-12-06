package wtf.novoline.command;

import wtf.novoline.Novoline;
import java.io.IOException;
import java.util.List;
import net.minecraft.command.CommandException;
import org.jetbrains.annotations.NotNull;

public class OnlineCommand extends Command {
   public OnlineCommand(@NotNull Novoline novoline, String text3, List<String> list) {
      super(novoline, text3, list);
   }

   @Override
   public void execute(char c, long l, String[] stringArray) throws CommandException, IOException {
   }
}
