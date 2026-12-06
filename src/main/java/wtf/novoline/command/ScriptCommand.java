package wtf.novoline.command;

import wtf.novoline.Novoline;
import wtf.novoline.script.Script;
import java.io.IOException;
import java.util.List;
import net.minecraft.command.CommandException;
import org.jetbrains.annotations.NotNull;

public class ScriptCommand extends Command {
   public ScriptCommand(@NotNull Novoline novoline, String text3, String text2, List<String> list) {
      super(novoline, text3, text2, list);
   }

   @Override
   public void execute(char c, long l, String[] stringArray) throws CommandException, IOException {
      if (stringArray.length == 1) {
         if (stringArray[0].equalsIgnoreCase("refresh")) {
            this.novoline.getScriptManager().setNovoline(this.novoline);
            this.printChat("Refreshed the scripts successfully");
         } else {
            this.printDetail("Script", ".script refresh - refreshes all scripts");
         }
      } else if (stringArray.length == 2) {
         String string = stringArray[0];
         String string2 = stringArray[1];
         switch (string) {
            case "load":
               this.novoline.getScriptManager().enableScript(string2);
               this.printChat("Successfully unloaded script " + string2);
               break;
            case "unload":
               for (Script script : this.novoline.getScriptManager().getScripts()) {
                  if (script.getName().equalsIgnoreCase(string2)) {
                     if (script.isEnabled()) {
                        script.setState(false);
                        this.printChat("Successfully unloaded script " + string2);
                     } else {
                        this.printChat("This script is not loaded!");
                     }
                  }
               }
               break;
            case "delete":
               this.novoline.getScriptManager().deleteScriptFile(string2);
               this.printChat("Removed script " + string2 + " successfuly");
         }
      } else {
         this.printDetail("Script", "Usage: load/unload/delete <name>, refresh (all)");
      }
   }
}
