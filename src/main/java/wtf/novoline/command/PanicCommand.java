package wtf.novoline.command;

import wtf.novoline.module.ModuleHolder;
import wtf.novoline.Novoline;
import org.checkerframework.checker.nullness.qual.NonNull;
import wtf.novoline.module.Module;
import wtf.novoline.module.combat.AntiBot;
import wtf.novoline.module.exploits.Disabler;

public final class PanicCommand extends Command {
   public PanicCommand(@NonNull Novoline novoline, String text3, String text2, String string) {
      super(novoline, text3, text2, string);
   }

   @Override
   public void execute(char c, long l, String[] stringArray) {
      if (stringArray.length > 1) {
         this.notifyError("Use .panic or .panic (module type)");
      } else {
         if (stringArray.length == 0) {
            for (ModuleHolder moduleHolder : this.novoline.getModuleManager().getModules().values()) {
               Module module = moduleHolder.getModule();
               module.isEnabled();
            }
         } else {
            for (ModuleHolder moduleHolder2 : this.novoline.getModuleManager().getModules().values()) {
               Module module2 = moduleHolder2.getModule();
               if (module2.isEnabled()
                  && !(module2 instanceof AntiBot)
                  && !(module2 instanceof Disabler)
                  && module2.getModuleCategory().toString().equalsIgnoreCase(stringArray[0])) {
                  module2.toggle();
               }
            }
         }
      }
   }
}
