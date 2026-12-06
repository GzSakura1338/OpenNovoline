package wtf.novoline.module.misc;

import wtf.novoline.event.MotionUpdateEvent;
import wtf.novoline.event.EventTarget;
import wtf.novoline.module.ConfigKey;
import wtf.novoline.event.EventState;
import wtf.novoline.module.ModuleSettings;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.util.MathHelper;
import org.checkerframework.checker.nullness.qual.NonNull;
import wtf.novoline.event.PlayerMoveEvent;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.value.DoubleValue;
import wtf.novoline.module.value.IntegerValue;

public class ResetVL extends Module {
   private static final Map MAP = new HashMap(13);
   @ConfigKey("jumps")
   private IntegerValue jumps;
   private int intValue;
   @ConfigKey("timer-speed")
   public DoubleValue timerSpeed = DoubleValue.createDoubleValue(1.0).minimum(1.0).maximum(2.0);

   @Override
   public void onEnable() {
      this.intValue = 0;
   }

   @Override
   public void onDisable() {
      this.minecraft.timer.timerSpeed = 1.0F;
   }

   @EventTarget
   public void onPlayerMove(PlayerMoveEvent playerMoveEvent) {
      if (this.intValue < this.jumps.getValue() * 2) {
         playerMoveEvent.setMoveSpeed(0.0);
      }
   }

   public ResetVL(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String name, String displayName) {
      super(moduleManager, moduleCategory, name, displayName);
      this.jumps = IntegerValue.createIntegerValue(10).minimum(5).maximum(25);
      ModuleSettings.register(new ModuleSetting("RESET_VL_JUMPS", "Jumps", SettingType.SLIDER, this, this.jumps, 1.0));
      ModuleSettings.register(new ModuleSetting("RESET_VL_TIMER_SPEED", "Timer Speed", SettingType.SLIDER, this, this.timerSpeed, 0.1));
   }

   @EventTarget
   public void onMotionUpdate(MotionUpdateEvent motionUpdateEvent) {
      if (motionUpdateEvent.getEventState() == EventState.PRE) {
         if (this.intValue < this.jumps.getValue() * 2) {
            this.minecraft.timer.timerSpeed = this.timerSpeed.getValue().floatValue();
            if (this.minecraft.thePlayer.onGround) {
               if (this.intValue % 2 == 0) {
                  double d = -MathHelper.calculateAmount(Math.toRadians(this.minecraft.thePlayer.getMoveYaw()));
                  double d2 = MathHelper.calculateAmount2(Math.toRadians(this.minecraft.thePlayer.getMoveYaw()));
                  motionUpdateEvent.setX(motionUpdateEvent.getX() + d * this.minecraft.thePlayer.getBaseMoveSpeed(false) * 0.15);
                  motionUpdateEvent.setZ(motionUpdateEvent.getZ() + d2 * this.minecraft.thePlayer.getBaseMoveSpeed(false) * 0.15);
                  motionUpdateEvent.setY(motionUpdateEvent.getY() + MathHelper.calculateAmount(4.0E-4, 5.0E-4));
                  motionUpdateEvent.setOnGround(false);
               } else {
                  motionUpdateEvent.setY(motionUpdateEvent.getY() + 0.1249999999);
                  motionUpdateEvent.setOnGround(false);
               }

               this.intValue++;
            }

            this.minecraft.getRenderViewEntity().posY = motionUpdateEvent.getY();
         } else {
            this.minecraft.timer.timerSpeed = 1.0F;
            this.toggle();
         }
      }
   }
}
