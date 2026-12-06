package wtf.novoline.module.player;

import wtf.novoline.event.MotionUpdateEvent;
import wtf.novoline.event.EventTarget;
import wtf.novoline.module.ConfigKey;
import wtf.novoline.event.EventState;
import wtf.novoline.module.ModuleSettings;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.block.material.Material;
import org.checkerframework.checker.nullness.qual.NonNull;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.value.BooleanValue;
import wtf.novoline.module.value.FloatValue;
import wtf.novoline.module.value.MultiSelectValue;

public class SpeedMine extends Module {
   private static final Map MAP = new HashMap(13);
   @ConfigKey("no-hit-delay")
   private BooleanValue noHitDelay;
   @ConfigKey("multiplier")
   private FloatValue multiplier = FloatValue.createFloatValue(1.0F).minimum(1.0F).maximum(1.4F);
   @ConfigKey("no-fatigue")
   private MultiSelectValue<String> noFatigue;
   @ConfigKey("no-progress-reset")
   private BooleanValue noProgressReset;

   public boolean ignoresWaterFatigue() {
      String string = ChestStealer.createText();
      return this.isEnabled() && this.noFatigue.contains("Water");
   }

   public boolean shouldIgnoreFatigueNow() {
      String string = ChestStealer.createText();
      return this.ignoresAirFatigue() && !this.minecraft.thePlayer.onGround || this.ignoresWaterFatigue() && this.minecraft.thePlayer.isInsideOfMaterial(Material.water);
   }

   public boolean isNoHitDelay() {
      String string = ChestStealer.createText();
      return this.isEnabled() && this.noHitDelay.getValue();
   }

   public boolean ignoresEffectFatigue() {
      String string = ChestStealer.createText();
      return this.isEnabled() && this.noFatigue.contains("Effect");
   }

   public boolean ignoresAirFatigue() {
      String string = ChestStealer.createText();
      return this.isEnabled() && this.noFatigue.contains("Air");
   }

   public float getMultiplier() {
      String string = ChestStealer.createText();
      return this.isEnabled() ? this.multiplier.getValue() : 1.0F;
   }

   public boolean isEnabled2() {
      String string = ChestStealer.createText();
      return this.isEnabled() && this.noProgressReset.getValue();
   }

   public SpeedMine(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String name, String displayName) {
      super(moduleManager, moduleCategory, name, displayName);
      this.noHitDelay = BooleanValue.createBooleanValue(true);
      this.noProgressReset = BooleanValue.createBooleanValue(true);
      this.noFatigue = MultiSelectValue.of("Effect").withAcceptableValues("Air", "Water", "Effect");
      ModuleSettings.register(new ModuleSetting("SM_MULTIPLIER", "Multiplier", SettingType.SLIDER, this, this.multiplier, 0.05));
      ModuleSettings.register(new ModuleSetting("SM_FEATURES", "Features", SettingType.SEPARATOR, this));
      ModuleSettings.register(new ModuleSetting("SM_NO_HIT_DELAY", "No Hit Delay", SettingType.CHECKBOX, this, this.noHitDelay));
      ModuleSettings.register(new ModuleSetting("SM_NO_PROGRESS_RESET", "No Progress Reset", SettingType.CHECKBOX, this, this.noProgressReset));
      ModuleSettings.register(new ModuleSetting("SM_NO_FATIGUE", "No Fatigue", SettingType.SELECTBOX, this, this.noFatigue));
   }

   @EventTarget
   public void onMotionUpdate(MotionUpdateEvent motionUpdateEvent) {
      String string = ChestStealer.createText();
      if (motionUpdateEvent.getEventState() == EventState.PRE && this.shouldIgnoreFatigueNow()) {
         float f = this.minecraft.playerController.curBlockDamageMP;
         float f2 = this.minecraft.playerController.floatValue;
         if (f > 0.0F && f + f2 >= 1.0) {
            motionUpdateEvent.setOnGround(true);
         }
      }
   }
}
