package wtf.novoline.module.visuals;

import wtf.novoline.event.EventTarget;
import wtf.novoline.module.ConfigKey;
import wtf.novoline.module.ModuleSettings;
import java.util.HashMap;
import java.util.Map;
import org.checkerframework.checker.nullness.qual.NonNull;
import wtf.novoline.event.RunTickEvent;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.value.StringValue;

public final class Brightness extends Module {
   private static final Map MAP = new HashMap(13);
   @ConfigKey("mode")
   private final StringValue mode = StringValue.createStringValue("Gamma").computeStringValue("Gamma", "Effect");

   public boolean checkText(String string) {
      return this.isEnabled() && this.mode.checkText2(string);
   }

   public StringValue getMode() {
      return this.mode;
   }

   public Brightness(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String displayName) {
      super(moduleManager, moduleCategory, displayName);
      ModuleSettings.register(new ModuleSetting("BN_MODE", "Mode", SettingType.COMBOBOX, this, this.mode));
   }

   @EventTarget
   public void onRunTick(RunTickEvent runTickEvent) {
      this.setSuffix(this.mode.getValue());
   }
}
