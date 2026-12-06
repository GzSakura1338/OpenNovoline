package wtf.novoline.module.combat;

import wtf.novoline.event.PacketEvent;
import wtf.novoline.event.MotionUpdateEvent;
import wtf.novoline.event.EventTarget;
import wtf.novoline.module.ConfigKey;
import wtf.novoline.utils.Timer;
import wtf.novoline.event.LoadWorldEvent;
import wtf.novoline.event.DisconnectEvent;
import wtf.novoline.event.PacketDirection;
import wtf.novoline.event.EventState;
import wtf.novoline.module.ModuleSettings;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.network.play.server.S2FPacketSetSlot;
import net.minecraft.network.play.server.S30PacketWindowItems;
import net.minecraft.potion.PotionEffect;
import org.checkerframework.checker.nullness.qual.NonNull;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.value.BooleanValue;
import wtf.novoline.module.value.DoubleValue;
import wtf.novoline.module.value.IntegerValue;
import wtf.novoline.module.value.MultiSelectValue;

public class AutoPotion extends Module {
   private static final Map MAP = new HashMap(13);
   private boolean flag;
   @ConfigKey("delay")
   private final IntegerValue delay;
   @ConfigKey("potions")
   private final MultiSelectValue<String> potions;
   private Timer timer = new Timer();
   @ConfigKey("over-pot")
   private final BooleanValue overPot;
   @ConfigKey("health")
   private final DoubleValue health = DoubleValue.createDoubleValue(14.0).minimum(0.5).maximum(20.0);

   @EventTarget(0)
   public void onMotionUpdate(MotionUpdateEvent motionUpdateEvent) {
      for (int n : this.getWantedPotionIds()) {
         if (n != -1 && this.needsPotion(n) && this.timer.hasElapsed(this.delay.getValue() - 10)) {
            int n2 = this.findPotionSlot(n);
            if (n2 != -1) {
               if (motionUpdateEvent.getEventState() == EventState.PRE) {
                  motionUpdateEvent.setPitch(90.0F);
               } else {
                  this.throwPotion(n2);
                  this.consumeSlot(n2);
                  this.flag = true;
                  this.timer.reset();
               }
            }
         }
      }
   }

   private void consumeSlot(int n) {
      ItemStack itemStack = this.minecraft.thePlayer.inventory.getStackInSlot(n);
      if (itemStack != null) {
         if (itemStack.stackSize == 1) {
            this.minecraft.thePlayer.inventory.removeStackFromSlot(n);
         } else {
            itemStack.stackSize--;
            this.minecraft.thePlayer.inventory.setInventorySlotContents(n, itemStack);
         }
      }
   }

   private int findPotionSlot(int n) {
      int n2 = -1;
      int n3 = -1;
      ItemStack[] itemStackArray = this.minecraft.thePlayer.inventory.mainInventory;

      for (int i = 0; i < itemStackArray.length; i++) {
         ItemStack itemStack = itemStackArray[i];
         if (itemStack != null && itemStack.getItem() instanceof ItemPotion && ItemPotion.isSplash(itemStack.getMetadata())) {
            ItemPotion itemPotion = (ItemPotion)itemStack.getItem();

            for (PotionEffect potionEffect : itemPotion.getEffects(itemStack)) {
               if (potionEffect.getPotionID() == n && n3 < potionEffect.getAmplifier()) {
                  n2 = i;
                  n3 = potionEffect.getAmplifier();
               }
            }
         }
      }

      return n2;
   }

   private PotionEffect findBestPotionEffect(int n) {
      PotionEffect potionEffect = null;
      int n2 = -1;

      for (int i = 0; i < this.minecraft.thePlayer.inventory.mainInventory.length; i++) {
         ItemStack itemStack = this.minecraft.thePlayer.inventory.mainInventory[i];
         if (itemStack != null && itemStack.getItem() instanceof ItemPotion && ItemPotion.isSplash(itemStack.getMetadata())) {
            ItemPotion itemPotion = (ItemPotion)itemStack.getItem();

            for (PotionEffect potionEffect2 : itemPotion.getEffects(itemStack)) {
               if (potionEffect2.getPotionID() == n && n2 < potionEffect2.getAmplifier()) {
                  potionEffect = potionEffect2;
                  n2 = potionEffect2.getAmplifier();
               }
            }
         }
      }

      return potionEffect;
   }

   @EventTarget
   public void onPacket(PacketEvent packetEvent) {
      if (packetEvent.getPacketDirection() == PacketDirection.INCOMING) {
         if (packetEvent.getPacket() instanceof S2FPacketSetSlot) {
            if (this.flag) {
               S2FPacketSetSlot s2FPacketSetSlot = (S2FPacketSetSlot)packetEvent.getPacket();
               packetEvent.setCancelled(true);
               if (s2FPacketSetSlot.getSlot() == this.minecraft.thePlayer.inventory.currentItem + 36) {
                  this.flag = false;
               }
            }
         } else if (packetEvent.getPacket() instanceof S30PacketWindowItems && this.flag) {
            packetEvent.setCancelled(true);
         }
      }
   }

   private boolean needsPotion(int n) {
      return !this.minecraft.thePlayer.isPotionActive(n)
         || this.overPot.getValue()
            && this.minecraft.thePlayer.getActivePotionsMap().containsKey(n)
            && this.minecraft.thePlayer.computePotionEffect(n).getAmplifier() < this.findBestPotionEffect(n).getAmplifier();
   }

   @EventTarget
   public void onDisconnect(DisconnectEvent disconnectEvent) {
      this.flag = false;
      this.timer.reset();
   }

   private void throwPotion(int n) {
      int n2 = n < 9 ? n + 36 : n;
      this.minecraft.thePlayer.swap(n2, this.minecraft.thePlayer.inventory.currentItem);
      this.sendPacketSilently(new C08PacketPlayerBlockPlacement(this.minecraft.thePlayer.getHeldItem()));
      this.minecraft.thePlayer.swap(n2, this.minecraft.thePlayer.inventory.currentItem);
   }

   public AutoPotion(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String name, String displayName) {
      super(moduleManager, moduleCategory, name, displayName);
      this.delay = IntegerValue.createIntegerValue(900).minimum(900).maximum(1500);
      this.potions = MultiSelectValue.of("Regen").withAcceptableValues("Heal", "Regen", "Speed", "Fire");
      this.overPot = BooleanValue.createBooleanValue(false);
      ModuleSettings.register(
         new ModuleSetting(
            "AP_HEALTH",
            "Health",
            SettingType.SLIDER,
            this,
            this.health,
            0.5,
            (Supplier<Boolean>)(() -> this.potions.contains("Regen") || this.potions.contains("Heal"))
         )
      );
      ModuleSettings.register(
         new ModuleSetting("AP_DELAY", "Throw Delay", SettingType.SLIDER, this, this.delay, 50.0, (Supplier<Boolean>)(() -> !this.potions.isEmpty()))
      );
      ModuleSettings.register(new ModuleSetting("AP_POTIONS", "Potions", SettingType.SELECTBOX, this, this.potions));
      ModuleSettings.register(new ModuleSetting("AP_OVER_POT", "Over Pot", SettingType.CHECKBOX, this, this.overPot));
   }

   private int[] getWantedPotionIds() {
      return new int[]{
         this.potions.contains("Speed") ? 1 : -1,
         this.potions.contains("Heal") && this.minecraft.thePlayer.getHealth() <= this.health.getValue() ? 6 : -1,
         this.potions.contains("Regen") && this.minecraft.thePlayer.getHealth() <= this.health.getValue() ? 10 : -1,
         this.potions.contains("Fire") && this.minecraft.thePlayer.isBurning() ? 12 : -1
      };
   }

   @EventTarget
   public void onLoadWorld(LoadWorldEvent loadWorldEvent) {
      this.flag = false;
      this.timer.reset();
   }
}
