package wtf.novoline.config;

import com.google.common.reflect.TypeToken;
import wtf.novoline.config.ConfigFile;
import wtf.novoline.module.value.Property;

public class PropertyTypeToken extends TypeToken<Property<?>> {
   public final ConfigFile configFile;

   public PropertyTypeToken(ConfigFile configFile) {
      this.configFile = configFile;
   }
}
