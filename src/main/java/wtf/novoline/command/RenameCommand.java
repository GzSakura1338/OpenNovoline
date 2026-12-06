package wtf.novoline.command;

import wtf.novoline.utils.chat.DetailLine;
import wtf.novoline.Novoline;
import wtf.novoline.module.Modules;
import java.util.List;
import org.checkerframework.checker.nullness.qual.NonNull;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.visuals.HUD;

public final class RenameCommand extends Command {
   @Override
   public void execute(char c, long l, String[] stringArray) {
      if (stringArray.length == 1 && stringArray[0].equalsIgnoreCase("reset")) {
         for (ModuleCategory moduleCategory : ModuleCategory.values()) {
            for (Module module : this.novoline.getModuleManager().getModules().getByCategory(moduleCategory)) {
               module.setCustomName(module.getDisplayName2());
               this.notifyInfo("all module names reseted");
            }
         }

         HUD hud = Modules.HUD.getModule();
         hud.refreshArrayList();
      } else if (stringArray.length == 2 && this.novoline.getModuleManager().getModule(stringArray[0]) != null) {
         Module module2 = this.novoline.getModuleManager().getModule(stringArray[0]);
         if (stringArray[1].equalsIgnoreCase("reset")) {
            module2.setCustomName(module2.getDisplayName2());
            this.notifyInfo(stringArray[0] + " name reseted");
         } else {
            String string = stringArray[1].replace("_", " ").replace("&", "§");
            module2.setCustomName(string);
            this.notifyInfo(stringArray[0] + " renamed to " + string);
         }

         HUD hud2 = Modules.HUD.getModule();
         hud2.refreshArrayList();
      } else {
         this.printUsage(
            "Rename help:",
            ".rename",
            DetailLine.createDetailLine("(module name) (new name)", "rename module"),
            DetailLine.createDetailLine("(module name) reset", "resets module name"),
            DetailLine.createDetailLine("reset", "resets names for all modules")
         );
      }
   }

   public RenameCommand(@NonNull Novoline novoline, String text3, String text2, List<String> list) {
      super(novoline, text3, text2, list);
   }
}
