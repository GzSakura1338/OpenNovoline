package wtf.novoline.module.combat;

import wtf.novoline.event.PacketEvent;
import wtf.novoline.event.EventTarget;
import wtf.novoline.module.ConfigKey;
import wtf.novoline.utils.Timer;
import wtf.novoline.event.SettingChangeEvent;
import wtf.novoline.event.PacketDirection;
import wtf.novoline.module.Modules;
import wtf.novoline.module.ModuleSettings;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import org.checkerframework.checker.nullness.qual.NonNull;
import wtf.novoline.event.JumpEvent;
import wtf.novoline.event.RunTickEvent;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.exploits.NoFall;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.value.IntegerValue;
import wtf.novoline.module.value.StringValue;

public final class Velocity extends Module {
   private static final Map MAP = new HashMap(13);
   @ConfigKey("horizontal")
   private IntegerValue horizontal;
   @ConfigKey("mode")
   private StringValue mode = StringValue.createStringValue("Basic").computeStringValue("Delay", "Basic", "OnGround");
   @ConfigKey("velocity-delay")
   private IntegerValue velocityDelay = IntegerValue.createIntegerValue(400).minimum(200).maximum(1000);
   private double doubleValue;
   @ConfigKey("vertical")
   private IntegerValue vertical;
   private double doubleValue2;
   private Timer timer;
   private double doubleValue3;

   @EventTarget
   public void onRunTick(RunTickEvent runTickEvent) {
      this.setSuffix(this.horizontal.getValue() + "% " + this.vertical.getValue() + "%");
   }

   @Override
   public void onEnable() {
      this.setSuffix(this.horizontal.getValue() + "% " + this.vertical.getValue() + "%");
   }

   public StringValue getMode() {
      return this.mode;
   }

   @EventTarget
   private void onPacket(PacketEvent packetEvent) {
      if (packetEvent.getPacketDirection().equals(PacketDirection.INCOMING) && packetEvent.getPacket() instanceof S12PacketEntityVelocity) {
         S12PacketEntityVelocity s12PacketEntityVelocity = (S12PacketEntityVelocity)packetEvent.getPacket();
         if (s12PacketEntityVelocity.getEntityID() == this.minecraft.thePlayer.getEntityId()) {
            this.doubleValue = this.doubleValue3 = this.doubleValue2 = 0.0;
            packetEvent.setCancelled(true);
            NoFall module = Modules.NOFALL.getModule();
            if (module.isEnabled() && module.isEnabled2()
               || this.checkModulesArray(Modules.LONGJUMP)
               || this.checkModulesArray(Modules.FIREBALL)) {
               return;
            }

            int n = this.horizontal.getValue();
            int n2 = this.vertical.getValue();
            this.doubleValue = n == 0 ? this.minecraft.thePlayer.motionX : s12PacketEntityVelocity.getAmount() / 100.0 * n;
            this.doubleValue3 = n2 == 0 ? this.minecraft.thePlayer.motionY : s12PacketEntityVelocity.getAmount3() / 100.0 * n2;
            this.doubleValue2 = n == 0 ? this.minecraft.thePlayer.motionZ : s12PacketEntityVelocity.getAmount2() / 100.0 * n;
            String string = this.mode.getValue();
            switch (string) {
               case "Delay":
                  if (this.timer.hasElapsed(this.velocityDelay.getValue() - 10)) {
                     this.minecraft.thePlayer.motionX = this.doubleValue;
                     this.minecraft.thePlayer.motionY = this.doubleValue3;
                     this.minecraft.thePlayer.motionZ = this.doubleValue2;
                     this.timer.reset();
                  }
                  break;
               case "OnGround":
                  if (this.minecraft.thePlayer.onGround) {
                     this.minecraft.thePlayer.motionX = this.doubleValue;
                     this.minecraft.thePlayer.motionY = this.doubleValue3;
                     this.minecraft.thePlayer.motionZ = this.doubleValue2;
                     this.doubleValue3 = 0.0;
                  }
                  break;
               case "Basic":
                  this.minecraft.thePlayer.motionX = this.doubleValue;
                  this.minecraft.thePlayer.motionY = this.doubleValue3;
                  this.minecraft.thePlayer.motionZ = this.doubleValue2;
            }
         }
      }
   }

   @EventTarget
   public void onJump(JumpEvent jumpEvent) {
      if (this.mode.checkText2("OnGround") && this.doubleValue3 > 0.0) {
         if (this.minecraft.thePlayer.prevOffGroundTicks < 12) {
            jumpEvent.setMotionY(this.doubleValue3);
         }

         this.doubleValue3 = 0.0;
      }
   }

   public Velocity(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String displayName) {
      super(moduleManager, moduleCategory, displayName);
      this.horizontal = IntegerValue.createIntegerValue(0).minimum(-100).maximum(100);
      this.vertical = IntegerValue.createIntegerValue(100).minimum(0).maximum(100);
      this.timer = new Timer();
      ModuleSettings.register(new ModuleSetting("VEL_MODE", "Mode", SettingType.COMBOBOX, this, this.mode));
      ModuleSettings.register(
         new ModuleSetting("VEL_DELAY", "Velocity Tick", SettingType.SLIDER, this, this.velocityDelay, 50.0, "ms", () -> this.mode.checkText2("Delay"))
      );
      ModuleSettings.register(new ModuleSetting("VEL_HOR", "Horizontal", SettingType.SLIDER, this, this.horizontal, 5.0, "%"));
      ModuleSettings.register(new ModuleSetting("VEL_VER", "Vertical", SettingType.SLIDER, this, this.vertical, 5.0, "%"));
   }

   public void setSettingChangeEvent(SettingChangeEvent settingChangeEvent) {
      if ((settingChangeEvent == null || settingChangeEvent.getSettingKey().equals("VEL_VER")) && this.vertical.getValue() < 100) {
         this.vertical.setValue(100);
      }
   }
}
