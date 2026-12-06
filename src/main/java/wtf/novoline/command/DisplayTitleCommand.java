package wtf.novoline.command;

import wtf.novoline.Novoline;
import java.io.IOException;
import net.minecraft.command.CommandException;
import org.jetbrains.annotations.NotNull;

public class DisplayTitleCommand extends Command {
   @Override
   public void execute(char c, long l, String[] stringArray) throws CommandException, IOException {
      StringBuilder stringBuilder = new StringBuilder();
      int n = 1;

      for (boolean flag = true; n < stringArray.length; n++) {
         stringBuilder.append(stringArray[n]).append(" ");
      }
   }

   public DisplayTitleCommand(@NotNull Novoline novoline, String text3, String text2, String string) {
      super(novoline, text3, text2, string);
   }
}
