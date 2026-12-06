package wtf.novoline.module.combat;

import wtf.novoline.event.MotionUpdateEvent;
import wtf.novoline.event.EventTarget;
import wtf.novoline.module.ConfigKey;
import wtf.novoline.event.EventState;
import wtf.novoline.module.ModuleSettings;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.init.Items;
import org.checkerframework.checker.nullness.qual.NonNull;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.value.BooleanValue;
import wtf.novoline.module.value.DoubleValue;

public class AutoGapple extends Module {
   private static final Map MAP = new HashMap(13);
   @ConfigKey("health")
   private DoubleValue health;
   private boolean flag;
   private int intValue;
   @ConfigKey("force-absorption")
   private BooleanValue forceAbsorption = BooleanValue.createBooleanValue(false);

   private int getNumber() {
      return this.minecraft.thePlayer.findHotbarSlot(Items.golden_apple);
   }

   public AutoGapple(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String name, String displayName) {
      super(moduleManager, moduleCategory, name, displayName);
      this.health = DoubleValue.createDoubleValue(14.0).minimum(0.5).maximum(20.0);
      ModuleSettings.register(
         new ModuleSetting("AG_HEALTH", "Health", SettingType.SLIDER, this, this.health, 0.5, (Supplier<Boolean>)(() -> !this.forceAbsorption.getValue()))
      );
      ModuleSettings.register(new ModuleSetting("AG_FORCE_ABSORPTION", "Force Absorption", SettingType.CHECKBOX, this, this.forceAbsorption));
   }

   @EventTarget
   public void onMotionUpdate(MotionUpdateEvent motionUpdateEvent) {
      if (motionUpdateEvent.getEventState() == EventState.PRE) {
         boolean flag = this.minecraft.thePlayer.getHealth() < this.health.getValue();
         boolean flag3 = this.forceAbsorption.getValue() && this.minecraft.thePlayer.getAbsorptionAmount() <= 0.0F;
         boolean flag4 = this.getNumber() != -1;
         if (flag4 && (flag || flag3)) {
            if (this.minecraft.thePlayer.getHeldItem() != null && this.minecraft.thePlayer.getHeldItem().getItem() == Items.golden_apple) {
               this.minecraft.gameSettings.keyBindUseItem.setPressed(this.flag = true);
            } else {
               this.minecraft.thePlayer.inventory.currentItem = this.getNumber();
            }
         } else if (this.flag) {
            this.minecraft.gameSettings.keyBindUseItem.setPressed(false);
            this.minecraft.thePlayer.inventory.currentItem = this.intValue;
            this.flag = false;
         } else {
            this.intValue = this.minecraft.thePlayer.inventory.currentItem;
         }
      }
   }
}
