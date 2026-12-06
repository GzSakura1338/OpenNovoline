package wtf.novoline.module.misc;

import wtf.novoline.event.PacketEvent;
import wtf.novoline.event.EventTarget;
import wtf.novoline.module.ConfigKey;
import wtf.novoline.event.PacketDirection;
import wtf.novoline.module.Modules;
import wtf.novoline.module.ModuleSettings;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.network.play.server.S1DPacketEntityEffect;
import org.checkerframework.checker.nullness.qual.NonNull;
import wtf.novoline.event.UpdateEvent;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.value.MultiSelectValue;
import wtf.novoline.module.visuals.Brightness;

public final class NoEffects extends Module {
   private static final Map MAP = new HashMap(13);
   @ConfigKey("effects")
   private final MultiSelectValue<String> effects = MultiSelectValue.of("Night Vision", "Blindness", "Nausea")
      .withAcceptableValues("Night Vision", "Blindness", "Nausea");

   @EventTarget
   public void onUpdate(UpdateEvent updateEvent) {
      if (this.effects.contains("Nausea") && this.minecraft.thePlayer.isPotionActive(9)) {
         this.minecraft.thePlayer.removePotionEffectClient(9);
      }

      Brightness module = Modules.BRIGHTNESS.getModule();
      if ((!module.isEnabled() || !module.getMode().checkText2("Effect"))
         && this.effects.contains("Night Vision")
         && this.minecraft.thePlayer.isPotionActive(16)) {
         this.minecraft.thePlayer.removePotionEffectClient(16);
      }

      if (this.effects.contains("Blindness") && this.minecraft.thePlayer.isPotionActive(15)) {
         this.minecraft.thePlayer.removePotionEffectClient(15);
      }
   }

   public NoEffects(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String name, String displayName) {
      super(moduleManager, moduleCategory, name, displayName);
      ModuleSettings.register(new ModuleSetting("NF_EFFECTS", "Effects", SettingType.SELECTBOX, this, this.effects));
   }

   @EventTarget
   public void onPacket(PacketEvent packetEvent) {
      if (packetEvent.getPacketDirection().equals(PacketDirection.INCOMING) && packetEvent.getPacket() instanceof S1DPacketEntityEffect) {
         S1DPacketEntityEffect s1DPacketEntityEffect = (S1DPacketEntityEffect)packetEvent.getPacket();
         if (this.effects.contains("Nausea") && s1DPacketEntityEffect.getPotionEffect().getPotionID() == 9
            || this.effects.contains("Night Vision") && s1DPacketEntityEffect.getPotionEffect().getPotionID() == 16
            || this.effects.contains("Blindness") && s1DPacketEntityEffect.getPotionEffect().getPotionID() == 15) {
            s1DPacketEntityEffect.getPotionEffect().setShowParticles(false);
            packetEvent.setCancelled(true);
         }
      }
   }
}
