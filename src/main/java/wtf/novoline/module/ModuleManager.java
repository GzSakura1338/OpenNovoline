package wtf.novoline.module;

import wtf.novoline.Novoline;
import wtf.novoline.config.ConfigManager;
import wtf.novoline.config.BindManager;
import wtf.novoline.utils.NovolineException;
import wtf.novoline.utils.Checks;
import java.util.Arrays;
import java.util.List;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ModuleManager {
   private final BindManager bindManager;
   private final ModuleMap modules = new ModuleMap();
   private final Novoline novoline;
   private final ConfigManager configManager;

   public boolean isRegistered(@NotNull Class<? extends Module> clazz) {
      try {
         this.modules.get(clazz);
         return true;
      } catch (NovolineException novolineException) {
         return false;
      }
   }

   @NotNull
   public ModuleMap getModules() {
      return this.modules;
   }

   @NotNull
   public ConfigManager getConfigManager() {
      return this.configManager;
   }

   public void unregister(Module module) {
      this.modules.values().removeIf(moduleHolder -> moduleHolder.getModule() == module);
   }

   @NotNull
   public <ModuleT extends Module> ModuleT getModule(Class<? extends ModuleT> clazz) {
      return this.modules.get(clazz);
   }

   @NotNull
   public BindManager getBindManager() {
      return this.bindManager;
   }

   public boolean isAnyEnabled(Modules... modulesArray) {
      return Arrays.stream(modulesArray).anyMatch(modules -> modules.<Module>getModule().isEnabled());
   }

   public <ModuleT extends Module> void register(@NotNull String string, @NotNull ModuleFactory<ModuleT> moduleFactory, boolean flag) {
      Checks.notBlank(string, "name");
      FactoryModuleHolder factoryModuleHolder = FactoryModuleHolder.create(this, string, moduleFactory);
      if (this.isRegistered(factoryModuleHolder.getTypeToken().getRawType()) && flag) {
         throw new IllegalStateException("module may not be registered twice as holder " + factoryModuleHolder.getName() + " exists");
      } else {
         this.modules.put(string, factoryModuleHolder);
      }
   }

   @NotNull
   public Novoline getNovoline() {
      return this.novoline;
   }

   @Nullable
   public <ModuleT extends Module> ModuleT getModule(String string) {
      return this.modules.getByName(string);
   }

   @NotNull
   public List<Module> getModules(ModuleCategory moduleCategory) {
      return this.modules.getByCategory(moduleCategory);
   }

   public ModuleManager(@NotNull Novoline novoline, int n) {
      this.novoline = novoline;
      this.configManager = new ConfigManager(this, n);
      this.bindManager = new BindManager(this, n);
   }
}
