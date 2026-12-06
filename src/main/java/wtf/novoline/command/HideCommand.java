package wtf.novoline.command;

import wtf.novoline.Novoline;
import wtf.novoline.module.Modules;
import java.util.List;
import org.checkerframework.checker.nullness.qual.NonNull;
import wtf.novoline.module.Module;
import wtf.novoline.module.visuals.HUD;

public final class HideCommand extends Command {
   public HideCommand(@NonNull Novoline novoline, String text3, String text2, List<String> list) {
      super(novoline, text3, text2, list);
   }

   @Override
   public void execute(char c, long l, String[] stringArray) {
      if (stringArray.length == 1) {
         String string = stringArray[0];
         Module module = this.novoline.getModuleManager().getModule(string);
         if (module == null) {
            this.notifyError("Module " + string + " was not found!");
            return;
         }

         HUD hud = Modules.HUD.getModule();
         module.setHidden(!module.isHidden());
         hud.refreshArrayList();
         this.notifyInfo((module.isHidden() ? "Hidden" : "Shown") + " " + module.getName());
      } else {
         this.notifyError("Use .hide <module> to hide a module!");
      }
   }
}
