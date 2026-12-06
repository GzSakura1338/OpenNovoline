package wtf.novoline.config;

import com.google.common.reflect.TypeToken;
import java.util.Map;
import wtf.novoline.config.BindManager;
import wtf.novoline.module.value.Keybind;

public class KeybindMapTypeToken2 extends TypeToken<Map<String, Keybind>> {
   public final BindManager bindManager;

   public KeybindMapTypeToken2(BindManager bindManager) {
      this.bindManager = bindManager;
   }
}
