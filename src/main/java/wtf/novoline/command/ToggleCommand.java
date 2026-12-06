package wtf.novoline.command;

import wtf.novoline.module.ModuleHolder;
import wtf.novoline.Novoline;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.List;
import java.util.stream.Collectors;
import org.checkerframework.checker.nullness.qual.NonNull;
import wtf.novoline.module.Module;

public final class ToggleCommand extends Command {
   public ToggleCommand(@NonNull Novoline novoline, String text3, String text2, String string) {
      super(novoline, text3, text2, string);
   }

   @Override
   public void execute(char c, long l, String[] stringArray) {
      if (stringArray.length < 1) {
         this.notifyError("Use .toggle (module)");
      } else {
         for (String string : stringArray) {
            if (string != null) {
               Module module = Novoline.getInstance().getModuleManager().getModule(string);
               if (module == null) {
                  this.notifyError("Module " + string + " was not found!");
               } else {
                  this.notifyInfo((module.toggle() ? "Enabled" : "Disabled") + " " + module.getName());
               }
            }
         }
      }
   }

   @Override
   public @NonNull List<String> tabComplete(@NonNull String[] stringArray) {
      String string = stringArray[stringArray.length - 1].toLowerCase();
      return (List<String>)this.novoline
         .getModuleManager()
         .getModules()
         .values()
         .stream()
         .map(ModuleHolder::getModule)
         .map(Module::getName)
         .map(String::toLowerCase)
         .filter(string2 -> string2.startsWith(string))
         .collect(Collectors.toCollection(ObjectArrayList::new));
   }
}
