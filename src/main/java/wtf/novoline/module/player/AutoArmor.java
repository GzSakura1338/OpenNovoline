package wtf.novoline.module.player;

import wtf.novoline.utils.hypixel.HypixelGame;
import wtf.novoline.event.MotionUpdateEvent;
import wtf.novoline.event.EventTarget;
import wtf.novoline.module.ConfigKey;
import wtf.novoline.utils.Timer;
import wtf.novoline.event.SettingChangeEvent;
import wtf.novoline.event.EventState;
import wtf.novoline.module.Modules;
import wtf.novoline.module.ModuleSettings;
import wtf.novoline.utils.hypixel.ServerUtils;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import org.checkerframework.checker.nullness.qual.NonNull;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.exploits.Disabler;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.value.BooleanValue;
import wtf.novoline.module.value.IntegerValue;
import wtf.novoline.utils.notification.NotificationType;

public class AutoArmor extends Module {
   private static final Map MAP = new HashMap(13);
   @ConfigKey("no-move")
   private final BooleanValue noMove;
   @ConfigKey("open-inventory")
   private final BooleanValue openInventory;
   private final Timer timer = new Timer();
   @ConfigKey("equip-delay")
   private final IntegerValue equipDelay = IntegerValue.createIntegerValue(3).minimum(1).maximum(10);

   public int getNumber() {
      return this.equipDelay.getValue();
   }

   public Timer getTimer() {
      return this.timer;
   }

   public boolean checkItemStack(@NonNull ItemStack itemStack, int n) {
      ChestStealer.createText();
      String string = "";
      switch (n) {
         case 1:
            string = "helmet";
            break;
         case 2:
            string = "chestplate";
            break;
         case 3:
            string = "leggings";
            break;
         case 4:
            string = "boots";
      }

      if (!itemStack.getUnlocalizedName().contains(string)) {
         return false;
      } else {
         float f = this.calculateAmount(itemStack);

         for (int i = 5; i < 45; i++) {
            if (this.minecraft.thePlayer.inventoryContainer.getSlot(i).getHasStack()) {
               ItemStack stack = this.minecraft.thePlayer.inventoryContainer.getSlot(i).getStack();
               if (this.calculateAmount(stack) > f && stack.getUnlocalizedName().contains(string)) {
                  return false;
               }
            }
         }

         return true;
      }
   }

   public AutoArmor(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String name, String displayName) {
      super(moduleManager, moduleCategory, name, displayName);
      this.openInventory = BooleanValue.createBooleanValue(false);
      this.noMove = BooleanValue.createBooleanValue(false);
      ModuleSettings.register(new ModuleSetting("AA_EQUIP_DELAY", "Delay", SettingType.SLIDER, this, this.equipDelay, 1.0));
      ModuleSettings.register(new ModuleSetting("AA_OPEN_INV", "Open Inventory", SettingType.CHECKBOX, this, this.openInventory));
      ModuleSettings.register(new ModuleSetting("AA_NO_MOVE", "No Moving", SettingType.CHECKBOX, this, this.noMove));
   }

   @EventTarget
   public void onMotionUpdate(MotionUpdateEvent motionUpdateEvent) {
      ChestStealer.createText();
      if (motionUpdateEvent.getEventState().equals(EventState.PRE)) {
         if (ServerUtils.isPlaying(HypixelGame.PRE) || ServerUtils.isPlaying(HypixelGame.LOBBY) || this.noMove.getValue() && this.minecraft.thePlayer.isMoving()) {
            return;
         }

         if (this.openInventory.getValue()
            ? this.minecraft.currentScreen instanceof GuiInventory
            : this.minecraft.currentScreen == null || this.minecraft.currentScreen instanceof GuiInventory || this.minecraft.currentScreen instanceof GuiChat) {
            for (int i = 1; i < 5; i++) {
               if (this.minecraft.thePlayer.inventoryContainer.getSlot(4 + i).getHasStack()) {
                  ItemStack itemStack = this.minecraft.thePlayer.inventoryContainer.getSlot(4 + i).getStack();
                  if (this.checkItemStack(itemStack, i)) {
                     continue;
                  }

                  if (this.timer.hasElapsed(this.equipDelay.getValue() * 50)) {
                     this.minecraft.thePlayer.dropSlotInOwnContainer(4 + i);
                     this.timer.reset();
                  }
               }

               for (int j = 9; j < 45; j++) {
                  if (this.minecraft.thePlayer.inventoryContainer.getSlot(j).getHasStack()) {
                     ItemStack stack = this.minecraft.thePlayer.inventoryContainer.getSlot(j).getStack();
                     if (this.checkItemStack(stack, i) && this.calculateAmount(stack) > 0.0F && this.timer.hasElapsed(this.equipDelay.getValue() * 50)) {
                        this.minecraft.thePlayer.shiftClickSlot(j);
                        this.timer.reset();
                     }
                  }
               }
            }
         }
      }
   }

   public IntegerValue getEquipDelay() {
      return this.equipDelay;
   }

   public BooleanValue getOpenInventory() {
      return this.openInventory;
   }

   private void run() {
      ChestStealer.createText();
      Disabler module = Modules.DISABLER.getModule();
      if ((!module.isEnabled() || !module.isEnabled3()) && !this.noMove.getValue()) {
         if (!module.isEnabled()) {
            this.notify(
               this.getDisplayName(),
               "No Moving keept enabled for your safety, enable Disabler module to bypass inventory moving click",
               5000,
               NotificationType.WARNING
            );
         } else {
            this.notify(
               this.getDisplayName(),
               "No Moving keept enabled for your safety, enable Inventory Click Bypass feature in Disabler to bypass inventory move click",
               5000,
               NotificationType.WARNING
            );
         }

         this.noMove.setValue(true);
      }
   }

   public void setSettingChangeEvent(SettingChangeEvent settingChangeEvent) {
      String string = ChestStealer.createText();
      if (settingChangeEvent == null || settingChangeEvent.getSettingKey().equals("AA_NO_MOVE") || settingChangeEvent.getSettingKey().equals("DISABLER_CLICK_BYPASS_ENABLED")) {
         this.run();
      }
   }

   public BooleanValue getNoMove() {
      return this.noMove;
   }

   private float calculateAmount(@NonNull ItemStack itemStack) {
      ChestStealer.createText();
      float f = 0.0F;
      if (itemStack.getItem() instanceof ItemArmor) {
         ItemArmor itemArmor = (ItemArmor)itemStack.getItem();
         f = (float)(
            f
               + (
                  itemArmor.damageReduceAmount
                     + (100 - itemArmor.damageReduceAmount) * EnchantmentHelper.getEnchantmentLevel(Enchantment.protection.effectId, itemStack) * 0.0075
               )
         );
         f = (float)(f + EnchantmentHelper.getEnchantmentLevel(Enchantment.blastProtection.effectId, itemStack) / 100.0);
         f = (float)(f + EnchantmentHelper.getEnchantmentLevel(Enchantment.fireProtection.effectId, itemStack) / 100.0);
         f = (float)(f + EnchantmentHelper.getEnchantmentLevel(Enchantment.thorns.effectId, itemStack) / 100.0);
         f = (float)(f + EnchantmentHelper.getEnchantmentLevel(Enchantment.unbreaking.effectId, itemStack) / 50.0);
         f = (float)(f + EnchantmentHelper.getEnchantmentLevel(Enchantment.projectileProtection.effectId, itemStack) / 100.0);
      }

      return f;
   }
}
