package wtf.novoline.module.visuals;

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
import wtf.novoline.module.value.DoubleValue;
import wtf.novoline.module.value.IntegerValue;
import wtf.novoline.module.value.FloatValue;
import wtf.novoline.module.value.StringValue;

public final class Animations extends Module {
   private static final Map MAP = new HashMap(13);
   @ConfigKey("hit")
   private final StringValue hit;
   @ConfigKey("downscale-factor")
   private final DoubleValue downscaleFactor;
   @ConfigKey("slowdown")
   private final IntegerValue slowdown;
   private float animatedHeight;
   @ConfigKey("block-height")
   private final FloatValue blockHeight;
   @ConfigKey("hit-height")
   private final FloatValue hitHeight;
   @ConfigKey("type")
   private final StringValue type = StringValue.createStringValue("Swank")
      .computeStringValue(
         "Swank",
         "Swing",
         "Swang",
         "Swong",
         "Swaing",
         "Punch",
         "Stella",
         "Styles",
         "Slide",
         "Interia",
         "Ethereal",
         "1.7",
         "Sigma",
         "Exhibition",
         "Smooth",
         "Spinning"
      );
   @ConfigKey("rotating")
   private final BooleanValue rotating;

   public boolean isEnabled2() {
      return this.rotating.getValue();
   }

   public DoubleValue getDownscale() {
      return this.downscaleFactor;
   }

   public StringValue getHit() {
      return this.hit;
   }

   public IntegerValue getSlowdown() {
      return this.slowdown;
   }

   @Override
   public void onEnable() {
      this.setSuffix(this.type.getValue());
   }

   public float getAnimatedHeight() {
      return this.animatedHeight;
   }

   public StringValue getType() {
      return this.type;
   }

   public Animations(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String displayName) {
      super(moduleManager, moduleCategory, displayName);
      this.hit = StringValue.createStringValue("Vanilla").computeStringValue("Vanilla", "Smooth");
      this.slowdown = IntegerValue.createIntegerValue(0).minimum(-4).maximum(6);
      this.downscaleFactor = DoubleValue.createDoubleValue(0.3).minimum(0.0).maximum(0.5);
      this.hitHeight = FloatValue.createFloatValue(10.0F).minimum(-10.0F).maximum(30.0F);
      this.blockHeight = FloatValue.createFloatValue(10.0F).minimum(0.0F).maximum(60.0F);
      this.rotating = BooleanValue.createBooleanValue(false);
      ModuleSettings.register(new ModuleSetting("BLOCK_ANIMATION", "Block Animation", SettingType.COMBOBOX, this, this.type));
      ModuleSettings.register(new ModuleSetting("HIT_ANIM_MODE", "Hit Animation", SettingType.COMBOBOX, this, this.hit));
      ModuleSettings.register(new ModuleSetting("SWING_SLOW", "Slowdown", SettingType.SLIDER, this, this.slowdown, 1.0));
      ModuleSettings.register(new ModuleSetting("SCALE_FACTOR", "Downscale Factor", SettingType.SLIDER, this, this.downscaleFactor, 0.1));
      ModuleSettings.register(new ModuleSetting("BLOCK_HEIGHT", "Block Height", SettingType.SLIDER, this, this.blockHeight, 1.0));
      ModuleSettings.register(new ModuleSetting("HIT_HEIGHT", "Hit Height", SettingType.SLIDER, this, this.hitHeight, 1.0));
      ModuleSettings.register(new ModuleSetting("BLOCK_ROTATING", "Rotating", SettingType.CHECKBOX, this, this.rotating));
   }
}
