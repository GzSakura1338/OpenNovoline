package wtf.novoline.config;

import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import ninja.leaping.configurate.objectmapping.Setting;
import ninja.leaping.configurate.objectmapping.serialize.ConfigSerializable;
import wtf.novoline.module.ModuleMap;
import wtf.novoline.utils.Checks;

@ConfigSerializable
public final class ClientConfig {
   @Setting("modules")
   private ModuleMap options;
   @Setting("config-version")
   private int configVersion;

   public ClientConfig() {
   }

   public static @NonNull ClientConfig of(@NonNull ConfigManager configManager, @NonNull String string) {
      Checks.notNull(configManager, "module manager");
      return new ClientConfig(configManager.getModuleManager().getModules(), configManager.getNumber());
   }

   public @NonNull String toString() {
      return "ClientConfig{options=" + this.options + ", configVersion=" + this.configVersion + '}';
   }

   public static @NonNull ClientConfig of(
      @NonNull String string, @Nullable ModuleMap moduleMap, int n
   ) {
      Checks.notNull(moduleMap, "modules");
      return new ClientConfig(moduleMap, n);
   }

   public int getConfigVersion() {
      return this.configVersion;
   }

   private ClientConfig(@Nullable ModuleMap options, int configVersion) {
      this.options = options;
      this.configVersion = configVersion;
   }

   public ModuleMap getOptions() {
      return this.options;
   }
}
