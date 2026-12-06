package wtf.novoline.config;

import com.google.common.reflect.TypeToken;
import java.util.Map;
import wtf.novoline.config.BindManager;
import wtf.novoline.module.value.Keybind;

public class KeybindMapTypeToken extends TypeToken<Map<String, Keybind>> {
   public final BindManager bindManager;

   public KeybindMapTypeToken(BindManager bindManager) {
      this.bindManager = bindManager;
   }
}
