package wtf.novoline.module.misc;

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
import wtf.novoline.module.value.BooleanValue;
import wtf.novoline.module.value.IntegerValue;

public final class FastPlace extends Module {
   private static final Map MAP = new HashMap(13);
   @ConfigKey("blocks-only")
   public final BooleanValue blocksOnly;
   @ConfigKey("place-delay")
   public final IntegerValue placeDelay = IntegerValue.createIntegerValue(3).minimum(1).maximum(4);

   public FastPlace(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String name, String displayName) {
      super(moduleManager, moduleCategory, name, displayName);
      this.blocksOnly = BooleanValue.createBooleanValue(true);
      ModuleSettings.register(new ModuleSetting("PLACE_DELAY", "Place Delay", SettingType.SLIDER, this, this.placeDelay, 1.0));
      ModuleSettings.register(new ModuleSetting("BLOCKS_ONLY", "Blocks Only", SettingType.CHECKBOX, this, this.blocksOnly));
   }
}
