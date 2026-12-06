package wtf.novoline.module;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;
import wtf.novoline.module.Module;
import wtf.novoline.module.setting.ModuleSetting;

public final class ModuleSettings {
   private static final List<ModuleSetting> SETTINGS = new CopyOnWriteArrayList();

   public static List<ModuleSetting> of(Module module) {
      return (List<ModuleSetting>)SETTINGS.stream().filter(moduleSetting -> moduleSetting.getModule().equals(module)).collect(Collectors.toCollection(CopyOnWriteArrayList::new));
   }

   public static void register(ModuleSetting moduleSetting) {
      SETTINGS.add(moduleSetting);
   }

   public static List<ModuleSetting> all() {
      return SETTINGS;
   }
}
