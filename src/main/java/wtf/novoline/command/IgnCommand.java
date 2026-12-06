package wtf.novoline.command;

import wtf.novoline.Novoline;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.command.CommandException;
import org.jetbrains.annotations.NotNull;

public class IgnCommand extends Command {
   public IgnCommand(@NotNull Novoline novoline, String text3) {
      super(novoline, text3);
   }

   @Override
   public void execute(char c, long l, String[] stringArray) throws CommandException, IOException {
      if (stringArray.length != 0) {
         this.printUsage("Usage", ".ign", new wtf.novoline.utils.chat.DetailLine[0]);
      } else {
         StringSelection stringSelection = new StringSelection(Minecraft.getMinecraft().thePlayer.getName());
         Toolkit.getDefaultToolkit().getSystemClipboard().setContents(stringSelection, stringSelection);
         this.printChat("Copied ign to your clipboard!");
      }
   }
}
