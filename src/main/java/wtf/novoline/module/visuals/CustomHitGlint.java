package wtf.novoline.module.visuals;

import wtf.novoline.module.ConfigKey;
import wtf.novoline.utils.render.Colors;
import wtf.novoline.module.ModuleSettings;
import java.awt.Color;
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
import wtf.novoline.module.value.StringValue;

public class CustomHitGlint extends Module {
   private static final Map MAP = new HashMap(13);
   @ConfigKey("color-mode")
   private final StringValue colorMode = StringValue.createStringValue("Client").computeStringValue("Client", "Custom");
   @ConfigKey("color")
   private final ColorValue color = ColorValue.createColorValue(new Color(200, 200, 200).getRGB());
   @ConfigKey("legacy-render")
   private final BooleanValue legacyRender = BooleanValue.createBooleanValue(false);

   public CustomHitGlint(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String name, String displayName) {
      super(moduleManager, moduleCategory, name, displayName);
      ModuleSettings.register(new ModuleSetting("CHG_COLOR_MODE", "Color Mode", SettingType.COMBOBOX, this, this.colorMode));
      ModuleSettings.register(
         new ModuleSetting("CHG_COLOR", "Color", SettingType.COLOR_PICKER, this, this.color, null, () -> this.colorMode.checkText2("Custom"))
      );
      ModuleSettings.register(new ModuleSetting("CHG_LEGACY_RENDER", "Legacy render", SettingType.CHECKBOX, this, this.legacyRender));
   }

   public BooleanValue getLegacyRender() {
      return this.legacyRender;
   }

   public Color getColor() {
      return this.colorMode.checkText2("Custom") ? this.color.getColor() : new Color(Colors.getHudColor(0L));
   }
}
