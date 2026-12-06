package ninja.leaping.configurate.hocon;

import com.typesafe.config.ConfigParseOptions;
import com.typesafe.config.ConfigRenderOptions;
import org.jetbrains.annotations.NotNull;
import ninja.leaping.configurate.hocon.HoconConfigurationLoader;
import ninja.leaping.configurate.loader.AbstractConfigurationLoaderBuilder;

public class HoconConfigurationLoaderBuilder extends AbstractConfigurationLoaderBuilder<HoconConfigurationLoaderBuilder> {
   private ConfigParseOptions configParseOptions;
   private ConfigRenderOptions configRenderOptions = HoconConfigurationLoader.getDEFAULT_RENDER_OPTIONS();

   @NotNull
   public ConfigRenderOptions getConfigRenderOptions() {
      return this.configRenderOptions;
   }

   @NotNull
   public HoconConfigurationLoader getAbstractConfigurationLoaderSub() {
      return new HoconConfigurationLoader(this, null);
   }

   public HoconConfigurationLoaderBuilder() {
      this.configParseOptions = ConfigParseOptions.defaults();
   }

   @NotNull
   public HoconConfigurationLoaderBuilder computeHoconConfigurationLoaderBuilder(ConfigParseOptions configParseOptions) {
      this.configParseOptions = configParseOptions;
      return this;
   }

   @NotNull
   public HoconConfigurationLoaderBuilder computeHoconConfigurationLoaderBuilder(@NotNull ConfigRenderOptions configRenderOptions) {
      this.configRenderOptions = configRenderOptions;
      return this;
   }

   @NotNull
   public ConfigParseOptions getConfigParseOptions() {
      return this.configParseOptions;
   }
}
