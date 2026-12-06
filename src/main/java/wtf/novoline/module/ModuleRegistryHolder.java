package wtf.novoline.module;

import wtf.novoline.module.ModuleRegistry;

public enum ModuleRegistryHolder {
   INSTANCE;

   private final ModuleRegistry moduleRegistry = new ModuleRegistry();

   public static ModuleRegistry get(ModuleRegistryHolder moduleRegistryHolder) {
      return moduleRegistryHolder.moduleRegistry;
   }
}
