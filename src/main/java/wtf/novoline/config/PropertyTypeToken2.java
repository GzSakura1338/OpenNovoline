package wtf.novoline.config;

import com.google.common.reflect.TypeToken;
import wtf.novoline.config.ConfigManager;
import wtf.novoline.module.value.Property;

public class PropertyTypeToken2 extends TypeToken<Property<?>> {
   public final ConfigManager configManager;

   public PropertyTypeToken2(ConfigManager configManager) {
      this.configManager = configManager;
   }
}
