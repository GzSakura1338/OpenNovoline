package wtf.novoline.module.visuals;

import org.checkerframework.checker.nullness.qual.NonNull;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;

public final class ItemPhysic extends Module {
   public static boolean flag;

   public ItemPhysic(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String name, String displayName) {
      super(moduleManager, moduleCategory, name, displayName);
   }

   @Override
   public void onEnable() {
      flag = true;
   }

   @Override
   public void onDisable() {
      flag = false;
   }
}
