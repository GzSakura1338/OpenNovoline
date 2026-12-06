package wtf.novoline.module.visuals;

import wtf.novoline.event.PacketEvent;
import wtf.novoline.event.EventTarget;
import wtf.novoline.module.ConfigKey;
import wtf.novoline.event.Render2DEvent;
import wtf.novoline.event.PacketDirection;
import wtf.novoline.module.ModuleSettings;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.network.play.server.S03PacketTimeUpdate;
import net.minecraft.network.play.server.S2BPacketChangeGameState;
import org.checkerframework.checker.nullness.qual.NonNull;
import wtf.novoline.event.RunTickEvent;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.value.BooleanValue;
import wtf.novoline.module.value.DoubleValue;
import wtf.novoline.module.value.IntegerValue;
import wtf.novoline.module.value.StringValue;

public final class Atmosphere extends Module {
   private static final Map MAP = new HashMap(13);
   @ConfigKey("time")
   private final DoubleValue time;
   @ConfigKey("weather-mode")
   private final StringValue weatherMode;
   @ConfigKey("cycle-speed")
   private final IntegerValue cycleSpeed;
   private long longValue;
   @ConfigKey("weather-control")
   private final BooleanValue weatherControl;
   @ConfigKey("time-mode")
   private final StringValue timeMode = StringValue.createStringValue("Static").computeStringValue("Static", "Cycle");

   @EventTarget
   public void onPacket(PacketEvent packetEvent) {
      if (packetEvent.getPacketDirection().equals(PacketDirection.INCOMING)) {
         if (this.weatherControl.getValue() && packetEvent.getPacket() instanceof S2BPacketChangeGameState) {
            S2BPacketChangeGameState s2BPacketChangeGameState = (S2BPacketChangeGameState)packetEvent.getPacket();
            if (s2BPacketChangeGameState.getGameState() == 1 || s2BPacketChangeGameState.getGameState() == 2 || s2BPacketChangeGameState.getGameState() == 7 || s2BPacketChangeGameState.getGameState() == 8) {
               packetEvent.setCancelled(true);
            }
         }

         if (packetEvent.getPacket() instanceof S03PacketTimeUpdate) {
            packetEvent.setCancelled(true);
         }
      }
   }

   @EventTarget
   public void onRunTick(RunTickEvent runTickEvent) {
      if (this.minecraft.theWorld != null) {
         if (this.weatherControl.getValue()) {
            String string = this.weatherMode.getValue();
            switch (string) {
               case "Snowfall":
               case "Rain":
                  this.minecraft.theWorld.setRainStrength(1.0F);
                  this.minecraft.theWorld.setThunderStrength(0.0F);
                  break;
               case "Snowstorm":
               case "Thunder":
                  this.minecraft.theWorld.setRainStrength(1.0F);
                  this.minecraft.theWorld.setThunderStrength(1.0F);
                  break;
               default:
                  this.minecraft.theWorld.setRainStrength(0.0F);
                  this.minecraft.theWorld.setThunderStrength(0.0F);
            }
         }

         if (this.timeMode.checkText2("Static")) {
            this.minecraft.theWorld.setWorldTime(this.time.getValue().longValue() * 1000L);
         }
      }
   }

   public StringValue getWeatherMode() {
      return this.weatherMode;
   }

   @EventTarget
   public void onRender2D(Render2DEvent render2DEvent) {
      if (this.timeMode.checkText2("Cycle")) {
         this.longValue = this.longValue + this.cycleSpeed.getValue().intValue();
         this.minecraft.theWorld.setWorldTime(this.longValue);
         if (this.longValue > 24000L) {
            this.longValue = 0L;
         }
      }
   }

   public Atmosphere(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String displayName) {
      super(moduleManager, moduleCategory, displayName);
      this.time = DoubleValue.createDoubleValue(12.0).minimum(1.0).maximum(24.0);
      this.cycleSpeed = IntegerValue.createIntegerValue(5).minimum(1).maximum(20);
      this.weatherMode = StringValue.createStringValue("Clean").computeStringValue("Clean", "Rain", "Thunder", "Snowfall", "Snowstorm");
      this.weatherControl = BooleanValue.createBooleanValue(false);
      ModuleSettings.register(new ModuleSetting("WORLD_TIME_MODE", "Time Mode", SettingType.COMBOBOX, this, this.timeMode));
      ModuleSettings.register(
         new ModuleSetting("WORLD_TIME", "Hour", SettingType.SLIDER, this, this.time, 0.5, (Supplier<Boolean>)(() -> this.timeMode.checkText2("Static")))
      );
      ModuleSettings.register(
         new ModuleSetting(
            "WORLD_CYCLE_SPEED", "Cycle Speed", SettingType.SLIDER, this, this.cycleSpeed, 1.0, (Supplier<Boolean>)(() -> this.timeMode.checkText2("Cycle"))
         )
      );
      ModuleSettings.register(new ModuleSetting("WEATHER_CONTROL", "Weather control", SettingType.CHECKBOX, this, this.weatherControl));
      ModuleSettings.register(new ModuleSetting("WEATHER_MODE", "Weather", SettingType.COMBOBOX, this, this.weatherMode, this.weatherControl::getValue));
   }
}
