package wtf.novoline.command;

import wtf.novoline.Novoline;
import java.io.IOException;
import net.minecraft.command.CommandException;
import net.skidunion.UserInfo;
import org.jetbrains.annotations.NotNull;

public class KickCommand extends Command {
   public KickCommand(@NotNull Novoline novoline, String text3, String text2, String string) {
      super(novoline, text3, text2, string);
   }

   @Override
   public void execute(char c, long l, String[] stringArray) throws CommandException, IOException {
      if (Integer.parseInt(UserInfo.rank) <= 2 && stringArray.length != 1) {
         this.printDetail("kick", "еблан никнейм не забудь");
      }
   }
}
