package wtf.novoline.module.visuals;

import wtf.novoline.event.EventTarget;
import wtf.novoline.module.ConfigKey;
import wtf.novoline.utils.render.MaskedRoundedRectShaderHolder;
import wtf.novoline.utils.render.Colors;
import wtf.novoline.event.Render2DEvent;
import wtf.novoline.module.ModuleSettings;
import wtf.novoline.utils.render.GuiScaleUtil;
import java.awt.Color;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.util.MathHelper;
import org.checkerframework.checker.nullness.qual.NonNull;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.value.BooleanValue;
import wtf.novoline.module.value.DoubleValue;
import wtf.novoline.module.value.ColorValue;
import wtf.novoline.module.value.StringValue;

public class Crosshair extends Module {
   private static final Map MAP = new HashMap(13);
   @ConfigKey("gap")
   private DoubleValue gap;
   @ConfigKey("dot")
   private BooleanValue dot;
   @ConfigKey("color-mode")
   private StringValue colorMode = StringValue.createStringValue("Synced").computeStringValue("Synced", "Custom");
   @ConfigKey("color")
   private ColorValue color = ColorValue.createColorValue(Color.CYAN.getRGB());
   private double doubleValue;
   @ConfigKey("sise")
   private DoubleValue sise;
   @ConfigKey("length")
   private DoubleValue length;
   @ConfigKey("width")
   private DoubleValue width = DoubleValue.createDoubleValue(1.0).minimum(0.5).maximum(2.0);
   @ConfigKey("dynamic")
   private BooleanValue dynamic;

   @EventTarget
   public void onRender2D(Render2DEvent render2DEvent) {
      ScaledResolution scaledResolution = render2DEvent.getScaledResolution();
      Color color = this.colorMode.checkText2("Custom") ? this.color.getColor() : new Color(Colors.getHudColor(0L));
      double d = scaledResolution.getAmount2() / 2.0;
      double d2 = scaledResolution.getAmount() / 2.0;
      double d3 = GuiScaleUtil.getInverseScale(true);
      double d4 = 2000 / this.minecraft.getRightClickDelayTimer();
      if (this.dynamic.getValue()) {
         double d5 = this.minecraft.thePlayer.getHorizontalMovement() * 5.0;
         if (this.doubleValue < d5) {
            this.doubleValue = MathHelper.clamp_double(this.doubleValue + 0.025 * d4, 0.0, d5);
         } else if (this.doubleValue > d5) {
            this.doubleValue = MathHelper.clamp_double(this.doubleValue - 0.025 * d4, d5, 999.0);
         }
      } else {
         this.doubleValue = 0.0;
      }

      if (this.dot.getValue()) {
         double d6 = this.sise.getValue() + this.doubleValue;
         MaskedRoundedRectShaderHolder.get(MaskedRoundedRectShaderHolder.INSTANCE).draw(d, d2, d6, 2.0, color, true);
      } else {
         double d7 = this.width.getValue();
         double d8 = this.length.getValue();
         double d9 = this.gap.getValue() + this.doubleValue;
         MaskedRoundedRectShaderHolder.get(MaskedRoundedRectShaderHolder.INSTANCE).draw(d + d9 + 1.0, d2, d8, 1.0, 0.0, d7, color, true);
         MaskedRoundedRectShaderHolder.get(MaskedRoundedRectShaderHolder.INSTANCE).draw(d - d8 - d9, d2, d8, 1.0, 0.0, d7, color, true);
         MaskedRoundedRectShaderHolder.get(MaskedRoundedRectShaderHolder.INSTANCE).draw(d, d2 + d9 + 1.0, 1.0, d8, 0.0, d7, color, true);
         MaskedRoundedRectShaderHolder.get(MaskedRoundedRectShaderHolder.INSTANCE).draw(d, d2 - d8 - d9, 1.0, d8, 0.0, d7, color, true);
      }

      GuiScaleUtil.undoScale(d3);
   }

   public Crosshair(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String displayName) {
      super(moduleManager, moduleCategory, displayName);
      this.gap = DoubleValue.createDoubleValue(4.0).minimum(1.0).maximum(8.0);
      this.length = DoubleValue.createDoubleValue(5.0).minimum(2.0).maximum(16.0);
      this.dot = BooleanValue.createBooleanValue(false);
      this.sise = DoubleValue.createDoubleValue(4.0).minimum(2.0).maximum(8.0);
      this.dynamic = BooleanValue.createBooleanValue(false);
      ModuleSettings.register(new ModuleSetting("CH_COLOR_TYPE", "Color Type", SettingType.COMBOBOX, this, this.colorMode));
      ModuleSettings.register(
         new ModuleSetting("CH_COLOR", "Color", SettingType.COLOR_PICKER, this, this.color, null, () -> this.colorMode.checkText2("Custom"))
      );
      ModuleSettings.register(new ModuleSetting("CH_DOT", "Dot", SettingType.CHECKBOX, this, this.dot));
      ModuleSettings.register(
         new ModuleSetting("CH_DOT_SIZE", "Size", SettingType.SLIDER, this, this.sise, 0.5, (Supplier<Boolean>)(() -> this.dot.getValue()))
      );
      ModuleSettings.register(
         new ModuleSetting("CH_WIDTH", "Width", SettingType.SLIDER, this, this.width, 0.1, (Supplier<Boolean>)(() -> !this.dot.getValue()))
      );
      ModuleSettings.register(new ModuleSetting("CH_GAP", "Gap", SettingType.SLIDER, this, this.gap, 0.5, (Supplier<Boolean>)(() -> !this.dot.getValue())));
      ModuleSettings.register(
         new ModuleSetting("CH_LENGTH", "Length", SettingType.SLIDER, this, this.length, 0.5, (Supplier<Boolean>)(() -> !this.dot.getValue()))
      );
      ModuleSettings.register(new ModuleSetting("CH_DYNAMIC", "Dynamic", SettingType.CHECKBOX, this, this.dynamic));
   }
}
