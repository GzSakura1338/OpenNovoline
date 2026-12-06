package wtf.novoline.module.visuals;

import wtf.novoline.event.RenderLivingEvent;
import wtf.novoline.event.EventTarget;
import wtf.novoline.module.ConfigKey;
import wtf.novoline.utils.render.Colors;
import wtf.novoline.event.RenderStage;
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
import wtf.novoline.module.value.IntegerValue;
import wtf.novoline.module.value.ColorValue;
import wtf.novoline.module.value.StringValue;

public class Wings extends Module {
   private static final Map MAP = new HashMap(13);
   @ConfigKey("color-mode")
   private final StringValue colorMode;
   @ConfigKey("scale")
   private IntegerValue scale;
   private WingsModel wingsModel = new WingsModel();
   @ConfigKey("color")
   private final ColorValue color;

   @EventTarget
   public void onRenderLiving(RenderLivingEvent renderLivingEvent) {
      if (renderLivingEvent.getRenderStage() == RenderStage.PRE && renderLivingEvent.getEntity() == this.minecraft.thePlayer) {
         this.wingsModel.handleEntityPlayer(this.minecraft.thePlayer, this.minecraft.timer.renderPartialTicks, this.scale.getValue(), this.getColor());
      }
   }

   private Color getColor() {
      return this.colorMode.checkText2("Custom") ? this.color.getColor() : new Color(Colors.getHudColor(0L));
   }

   public Wings(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String displayName) {
      super(moduleManager, moduleCategory, displayName);
      this.colorMode = StringValue.createStringValue("Client").computeStringValue("Client", "Custom");
      this.color = ColorValue.createColorValue(new Color(200, 200, 200).getRGB());
      this.scale = IntegerValue.createIntegerValue(100).minimum(50).maximum(250);
      ModuleSettings.register(new ModuleSetting("WINGS_COLOR_MODE", "Color Mode", SettingType.COMBOBOX, this, this.colorMode));
      ModuleSettings.register(
         new ModuleSetting("WINGS_COLOR", "Color", SettingType.COLOR_PICKER, this, this.color, null, () -> this.colorMode.checkText2("Custom"))
      );
      ModuleSettings.register(new ModuleSetting("WINGS_SCALE", "Scale", SettingType.SLIDER, this, this.scale, 5.0));
   }
}
