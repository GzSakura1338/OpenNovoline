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

public final class Reach extends Module {
   private static final Map MAP = new HashMap(13);
   private boolean flag;
   @ConfigKey("range")
   private final FloatValue range = FloatValue.createFloatValue(5.0F).minimum(3.0F).maximum(5.0F);

   public float getAmount() {
      return this.range.getValue();
   }

   public Reach(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String displayName) {
      super(moduleManager, moduleCategory, displayName);
      ModuleSettings.register(new ModuleSetting("Reach_Distance", "Range", SettingType.SLIDER, this, this.range, 0.1));
   }
}
