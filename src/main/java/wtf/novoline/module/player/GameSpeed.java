package wtf.novoline.module.player;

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
import java.util.function.Supplier;
import net.minecraft.network.play.server.S08PacketPlayerPosLook;
import net.minecraft.util.BlockPos;
import org.checkerframework.checker.nullness.qual.NonNull;
import wtf.novoline.event.RunTickEvent;
import wtf.novoline.event.UpdateEvent;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.exploits.Disabler;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.value.BooleanValue;
import wtf.novoline.module.value.IntegerValue;
import wtf.novoline.module.value.FloatValue;
import wtf.novoline.module.value.StringValue;
import wtf.novoline.utils.notification.NotificationType;

public class GameSpeed extends Module {
   private static final Map MAP = new HashMap(13);
   private int intValue;
   private Timer timer;
   @ConfigKey("mode")
   private StringValue mode = StringValue.createStringValue("Balance").computeStringValue("Basic", "Balance");
   @ConfigKey("timer-boost")
   private final FloatValue timerBoost = FloatValue.createFloatValue(2.0F).minimum(0.5F).maximum(2.0F);
   @ConfigKey("lag-check")
   private final BooleanValue lagCheck = BooleanValue.createBooleanValue(true);
   @ConfigKey("ticks")
   private IntegerValue ticks = IntegerValue.createIntegerValue(30).minimum(15).maximum(150);
   private BlockPos blockPos;

   @Override
   public void onEnable() {
      this.setSuffix(this.mode.getValue());
      this.intValue = 0;
   }

   public StringValue getMode() {
      return this.mode;
   }

   public GameSpeed(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String name, String displayName) {
      super(moduleManager, moduleCategory, name, displayName);
      this.timer = new Timer();
      ModuleSettings.register(new ModuleSetting("GS_MODE", "Mode", SettingType.COMBOBOX, this, this.mode));
      ModuleSettings.register(
         new ModuleSetting("GS_TICKS", "Ticks", SettingType.SLIDER, this, this.ticks, 15.0, (Supplier<Boolean>)(() -> this.mode.checkText2("Balance")))
      );
      ModuleSettings.register(
         new ModuleSetting(
            "GS_TIMER_BOOST", "Timer Speed", SettingType.SLIDER, this, this.timerBoost, 0.05F, (Supplier<Boolean>)(() -> this.mode.checkText2("Basic"))
         )
      );
      ModuleSettings.register(new ModuleSetting("GS_LAG_BACK_CHECK", "Lagback check", SettingType.CHECKBOX, this, this.lagCheck));
   }

   @EventTarget
   public void onRunTick(RunTickEvent runTickEvent) {
      this.setSuffix(this.mode.getValue());
   }

   public void setSettingChangeEvent(SettingChangeEvent settingChangeEvent) {
      String string = ChestStealer.createText();
      if (settingChangeEvent == null || settingChangeEvent.getSettingKey().equals("GS_MODE") || settingChangeEvent.getSettingKey().equals("DISABLER_PING_SPOOF_TOGGLE")) {
         Disabler module = Modules.DISABLER.getModule();
         boolean flag = module.isEnabled() && module.isEnabled2();
         if (this.mode.checkText2("Balance") && !flag) {
            this.notify(
               this.getDisplayName(), "You need to enabled Disabler and turn on Ping Spoof option in it to use BALANCE mode", 4500, NotificationType.WARNING
            );
            this.mode.setValue("Basic");
         }
      }
   }

   @EventTarget
   public void onUpdate(UpdateEvent updateEvent) {
      String string = ChestStealer.createText();
      if (!this.checkModulesArray(Modules.SPEED, Modules.LONGJUMP, Modules.SCAFFOLD, Modules.FLY)) {
         if (this.mode.checkText2("Basic")) {
            this.minecraft.timer.timerSpeed = this.timerBoost.getValue();
         } else if (this.mode.checkText2("Balance")) {
            this.intValue++;
            if (this.intValue < this.ticks.getValue() / 15 + 1) {
               this.minecraft.timer.timerSpeed = 0.1F;
            } else if (this.intValue > this.ticks.getValue()) {
               this.intValue = 0;
            } else {
               this.minecraft.timer.timerSpeed = 2.0F;
            }
         }
      }
   }

   @EventTarget
   public void onPacket(PacketEvent packetEvent) {
      String string = ChestStealer.createText();
      if (packetEvent.getPacketDirection().equals(PacketDirection.INCOMING) && packetEvent.getPacket() instanceof S08PacketPlayerPosLook && this.lagCheck.getValue()) {
         this.disableConflicting(this.getClass());
      }
   }

   @Override
   public void onDisable() {
      this.minecraft.timer.timerSpeed = 1.0F;
   }
}
