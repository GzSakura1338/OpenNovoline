package wtf.novoline.module.visuals;

import wtf.novoline.module.ConfigKey;
import wtf.novoline.utils.render.Colors;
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
import wtf.novoline.module.value.ColorValue;

public class GlintColorize extends Module {
   private static final Map MAP = new HashMap(13);
   @ConfigKey("glint-color")
   private final ColorValue glintColor = ColorValue.createColorValue(-7697665);
   @ConfigKey("synced")
   private final BooleanValue synced = BooleanValue.createBooleanValue(false);

   public GlintColorize(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String name, String displayName) {
      super(moduleManager, moduleCategory, name, displayName);
      ModuleSettings.register(
         new ModuleSetting("GLINT_COLOR", "Glint color", SettingType.COLOR_PICKER, this, this.glintColor, null, () -> !this.synced.getValue())
      );
      ModuleSettings.register(new ModuleSetting("GLINT_SYNCED", "Synced", SettingType.CHECKBOX, this, this.synced));
   }

   public int getNumber() {
      return this.synced.getValue() ? Colors.getHudColor(0L) : this.glintColor.getValue();
   }

   public ColorValue getGlintColor() {
      return this.glintColor;
   }
}
