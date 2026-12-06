package wtf.novoline.command;

import wtf.novoline.utils.chat.DetailLine;
import wtf.novoline.Novoline;
import wtf.novoline.module.Modules;
import java.io.IOException;
import net.minecraft.command.CommandException;
import org.jetbrains.annotations.NotNull;
import wtf.novoline.module.visuals.HUD;

public class FontCommand extends Command {
   public FontCommand(@NotNull Novoline novoline, String text3) {
      super(novoline, text3);
   }

   @Override
   public void execute(char c, long l, String[] stringArray) throws CommandException, IOException {
      if (stringArray.length == 1) {
         HUD module = Modules.HUD.getModule();
         module.loadCustomFont(stringArray[0]);
         module.refreshArrayList();
      } else {
         this.printUsage("Usage", ".font", DetailLine.createDetailLine("", "<font name> (path to file)"));
      }
   }
}
