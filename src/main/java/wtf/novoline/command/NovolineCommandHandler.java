package wtf.novoline.command;

import net.minecraft.command.CommandHandler;
import org.jetbrains.annotations.NotNull;
import wtf.novoline.Novoline;

public class NovolineCommandHandler extends CommandHandler {
   public NovolineCommandHandler(@NotNull Novoline novoline) {
      super(".");
   }
}
