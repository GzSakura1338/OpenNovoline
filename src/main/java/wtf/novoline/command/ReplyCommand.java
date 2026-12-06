package wtf.novoline.command;

import wtf.novoline.Novoline;
import net.minecraft.command.CommandException;
import org.jetbrains.annotations.NotNull;

public final class ReplyCommand extends Command {
   public ReplyCommand(@NotNull Novoline novoline) {
      super(novoline, "reply", "Replies to the last messaged user", "r");
   }

   @Override
   public void execute(char c, long l, String[] stringArray) throws CommandException {
   }
}
