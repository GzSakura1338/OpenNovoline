package wtf.novoline.module.combat;

import wtf.novoline.utils.hypixel.HypixelGame;
import wtf.novoline.event.PacketEvent;
import wtf.novoline.event.EventTarget;
import wtf.novoline.module.ConfigKey;
import wtf.novoline.utils.Timer;
import wtf.novoline.event.PacketDirection;
import wtf.novoline.module.ModuleSettings;
import wtf.novoline.utils.hypixel.ServerUtils;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.init.Items;
import net.minecraft.item.ItemSkull;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.network.play.client.C09PacketHeldItemChange;
import net.minecraft.potion.Potion;
import org.checkerframework.checker.nullness.qual.NonNull;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.player.ChestStealer;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.value.BooleanValue;
import wtf.novoline.module.value.DoubleValue;

public class AutoHead extends Module {
   private static final Map MAP = new HashMap(13);
   @ConfigKey("health")
   private final DoubleValue health;
   @ConfigKey("force-absorption")
   private final BooleanValue forceAbsorption;
   private Timer timer = new Timer();
   @ConfigKey("check-regen")
   private final BooleanValue checkRegen;

   private boolean checkNumber(int n) {
      ChestStealer.createText();
      return n != -1
         && (
            this.forceAbsorption.getValue()
               ? this.minecraft.thePlayer.getAbsorptionAmount() <= 0.0F
               : this.minecraft.thePlayer.getHealth() < this.health.getValue()
                  && (!this.checkRegen.getValue() || !this.minecraft.thePlayer.isPotionActive(Potion.regeneration))
         );
   }

   public int getNumber() {
      return this.minecraft.thePlayer.findHotbarSlot(Items.skull);
   }

   @EventTarget
   public void onPacket(PacketEvent packetEvent) {
      ChestStealer.createText();
      if (packetEvent.getPacketDirection() == PacketDirection.OUTGOING
         && packetEvent.getPacket() instanceof C03PacketPlayer
         && !ServerUtils.isPlaying(HypixelGame.LOBBY)
         && !ServerUtils.isPlaying(HypixelGame.PRE)
         && this.checkNumber(this.getNumber())) {
         ItemStack itemStack = this.minecraft.thePlayer.inventory.getStackInSlot(this.getNumber());
         if (itemStack != null && itemStack.getItem() instanceof ItemSkull) {
            this.sendPacket(new C09PacketHeldItemChange(this.getNumber()));
            this.sendPacket(new C08PacketPlayerBlockPlacement(itemStack));
            this.sendPacket(new C09PacketHeldItemChange(this.minecraft.thePlayer.inventory.currentItem));
         }
      }
   }

   public AutoHead(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String name, String displayName) {
      super(moduleManager, moduleCategory, name, displayName);
      this.health = DoubleValue.createDoubleValue(14.0).minimum(1.0).maximum(20.0);
      this.forceAbsorption = BooleanValue.createBooleanValue(false);
      this.checkRegen = BooleanValue.createBooleanValue(false);
      ModuleSettings.register(new ModuleSetting("AH_FORCE_ABS", "Force absorption", SettingType.CHECKBOX, this, this.forceAbsorption));
      ModuleSettings.register(new ModuleSetting("AH_CHECK_REGEN", "Check Regen", SettingType.CHECKBOX, this, this.checkRegen, () -> {
         String string3 = ChestStealer.createText();
         return !this.forceAbsorption.getValue();
      }));
      ModuleSettings.register(new ModuleSetting("AH_HEALTH", "Health", SettingType.SLIDER, this, this.health, 1.0, (Supplier<Boolean>)(() -> {
         String string = ChestStealer.createText();
         return !this.forceAbsorption.getValue();
      })));
   }
}
