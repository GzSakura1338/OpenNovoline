package wtf.novoline.command;

import wtf.novoline.Novoline;
import java.io.IOException;
import java.util.List;
import net.minecraft.command.CommandException;
import org.checkerframework.checker.nullness.qual.NonNull;

public class KillsultsCommand extends Command {
   public KillsultsCommand(@NonNull Novoline novoline, String text3, List<String> list) {
      super(novoline, text3, list);
   }

   @Override
   public void execute(char c, long l, String[] stringArray) throws CommandException, IOException {
   }
}
