package wtf.novoline.module.combat;

import wtf.novoline.module.ConfigKey;
import wtf.novoline.module.ModuleSettings;
import java.util.HashMap;
import java.util.Map;
import org.checkerframework.checker.nullness.qual.NonNull;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.value.FloatValue;

public final class HitBox extends Module {
   private static final Map MAP = new HashMap(13);
   @ConfigKey("size")
   private final FloatValue size = FloatValue.createFloatValue(0.3F).minimum(0.1F).maximum(1.0F);

   public HitBox(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String name, String displayName) {
      super(moduleManager, moduleCategory, name, displayName);
      ModuleSettings.register(new ModuleSetting("ENTITY_BOX", "Box Size", SettingType.SLIDER, this, this.size, 0.1F));
   }

   public FloatValue getSize() {
      return this.size;
   }
}
