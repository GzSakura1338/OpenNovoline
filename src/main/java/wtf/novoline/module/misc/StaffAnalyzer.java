package wtf.novoline.module.misc;

import wtf.novoline.module.ConfigKey;
import wtf.novoline.utils.Timer;
import wtf.novoline.module.ModuleSettings;
import java.util.HashMap;
import java.util.Map;
import org.checkerframework.checker.nullness.qual.NonNull;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.value.IntegerValue;

public class StaffAnalyzer extends Module {
   private static final Map MAP = new HashMap(13);
   private Timer fastBow;
   private int drawTicks;
   @ConfigKey("delay")
   private IntegerValue delay = IntegerValue.createIntegerValue(60).minimum(10).maximum(180);
   private int intValue;

   public StaffAnalyzer(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String name, String displayName) {
      super(moduleManager, moduleCategory, name, displayName);
      this.fastBow = new Timer();
      ModuleSettings.register(new ModuleSetting("SA_DELAY", "Delay", SettingType.SLIDER, this, this.delay, 5.0, "s"));
   }
}
