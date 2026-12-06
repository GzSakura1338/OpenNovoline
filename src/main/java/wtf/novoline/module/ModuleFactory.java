package wtf.novoline.module;

import org.jetbrains.annotations.NotNull;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleManager;

public interface ModuleFactory<ModuleT extends Module> {
   @NotNull
   ModuleT create(@NotNull ModuleManager moduleManager);
}
