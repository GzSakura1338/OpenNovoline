package wtf.novoline.module.combat;

import wtf.novoline.event.EventTarget;
import wtf.novoline.module.ConfigKey;
import wtf.novoline.utils.Timer;
import wtf.novoline.event.InputTickEvent;
import wtf.novoline.module.ModuleSettings;
import wtf.novoline.utils.AttackUtils;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemSword;
import org.checkerframework.checker.nullness.qual.NonNull;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.value.BooleanValue;
import wtf.novoline.module.value.IntegerValue;

public final class AutoClicker extends Module {
   private static final Map MAP = new HashMap(13);
   private Timer timer = new Timer();
   @ConfigKey("minimum-cps")
   private IntegerValue minimumCps;
   @ConfigKey("only-swords-axe")
   private BooleanValue onlySwordsAxe;
   private double doubleValue = 0.0;
   @ConfigKey("maximum-cps")
   private IntegerValue maximumCps;

   public IntegerValue getMaximumCps() {
      return this.maximumCps;
   }

   public AutoClicker(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String name, String displayName) {
      super(moduleManager, moduleCategory, name, displayName);
      this.minimumCps = IntegerValue.createIntegerValue(8).minimum(1).maximum(20);
      this.maximumCps = IntegerValue.createIntegerValue(10).minimum(1).maximum(20);
      this.onlySwordsAxe = BooleanValue.createBooleanValue(true);
      ModuleSettings.register(new ModuleSetting("AC_MIN_CPS", "Min CPS", SettingType.SLIDER, this, this.minimumCps, 1.0));
      ModuleSettings.register(new ModuleSetting("AC_MAX_CPS", "Max CPS", SettingType.SLIDER, this, this.maximumCps, 1.0));
      ModuleSettings.register(new ModuleSetting("ONLY_SWORD_AXE", "Only Sword/Axe", SettingType.CHECKBOX, this, this.onlySwordsAxe));
   }

   public IntegerValue getMinimumCps() {
      return this.minimumCps;
   }

   @EventTarget
   public void onInputTick(InputTickEvent inputTickEvent) {
      if (this.minecraft.gameSettings.keyBindAttack.isKeyDown()) {
         boolean flag = !this.onlySwordsAxe.getValue()
            || this.minecraft.thePlayer.getHeldItem() != null
               && (this.minecraft.thePlayer.getHeldItem().getItem() instanceof ItemSword || this.minecraft.thePlayer.getHeldItem().getItem() instanceof ItemAxe);
         if (this.timer.hasPassed(this.doubleValue) && flag) {
            if (this.minecraft.objectMouseOver.entityHit != null) {
               AttackUtils.attack(this.minecraft.thePlayer, this.minecraft.objectMouseOver.entityHit);
            } else {
               this.minecraft.thePlayer.swingItem();
            }

            this.doubleValue = 1000L / ThreadLocalRandom.current().nextInt(this.minimumCps.getValue(), this.maximumCps.getValue() + 1);
            this.timer.reset();
         }
      }
   }
}
