package wtf.novoline.module.movement;

import wtf.novoline.event.PacketEvent;
import wtf.novoline.event.MotionUpdateEvent;
import wtf.novoline.event.EventTarget;
import wtf.novoline.module.ConfigKey;
import wtf.novoline.utils.Timer;
import wtf.novoline.event.SettingChangeEvent;
import wtf.novoline.event.PacketDirection;
import wtf.novoline.event.EventState;
import wtf.novoline.module.Modules;
import wtf.novoline.module.ModuleSettings;
import wtf.novoline.utils.RotationUtils;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemBucketMilk;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.network.play.client.C07PacketPlayerDigging;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import org.checkerframework.checker.nullness.qual.NonNull;
import wtf.novoline.event.RunTickEvent;
import wtf.novoline.event.SlowdownEvent;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.combat.KillAura;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.value.StringValue;
import wtf.novoline.module.value.MultiSelectValue;
import wtf.novoline.utils.notification.NotificationType;

public final class NoSlowDown extends Module {
   private static final Map MAP = new HashMap(13);
   private float floatValue;
   private float floatValue2;
   private Timer timer;
   private boolean flag;
   @ConfigKey("mode")
   private final StringValue mode = StringValue.createStringValue("Hypixel").computeStringValue("NCP", "Vanilla", "Hypixel");
   @ConfigKey("items")
   private final MultiSelectValue<String> items = MultiSelectValue.of("Sword", "Consumables").withAcceptableValues("Bow", "Sword", "Consumables");

   @EventTarget
   public void onSlowdown(SlowdownEvent slowdownEvent) {
      if (this.isBlockingSword() || this.isConsuming() || this.isUsingBow()) {
         slowdownEvent.setCancelled(true);
      }
   }

   public boolean isModeForBow(String string) {
      return this.mode.checkText2(string) && this.isUsingBow();
   }

   public boolean isUsingBow() {
      if (!this.items.contains("Bow")) {
         return false;
      } else {
         ItemStack heldItem = this.minecraft.thePlayer.getHeldItem();
         return this.isEnabled()
            && this.minecraft.gameSettings.keyBindUseItem.isKeyDown()
            && this.minecraft.thePlayer.inventory.hasItem(Items.arrow)
            && heldItem != null
            && heldItem.getItem() instanceof ItemBow;
      }
   }

   public boolean isBlockingSword() {
      KillAura module = Modules.KILLAURA.getModule();
      if (!this.isEnabled() || module.shouldAutoblock() || this.checkModulesArray(Modules.SCAFFOLD)) {
         return false;
      } else if (!this.items.contains("Sword")) {
         return false;
      } else {
         ItemStack heldItem = this.minecraft.thePlayer.getHeldItem();
         return this.minecraft.gameSettings.keyBindUseItem.isKeyDown() && heldItem != null && heldItem.getItem() instanceof ItemSword;
      }
   }

   public boolean isModeForConsumable(String string) {
      return this.mode.checkText2(string) && this.isConsuming();
   }

   public boolean isModeForSword(String string) {
      return this.mode.checkText2(string) && this.isBlockingSword();
   }

   public StringValue getMode() {
      return this.mode;
   }

   public NoSlowDown(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String name, String displayName) {
      super(moduleManager, moduleCategory, name, displayName);
      this.timer = new Timer();
      ModuleSettings.register(new ModuleSetting("NS_MODE", "Mode", SettingType.COMBOBOX, this, this.mode));
      ModuleSettings.register(new ModuleSetting("NS_ITEMS", "Items", SettingType.SELECTBOX, this, this.items));
   }

   public MultiSelectValue<String> getItems() {
      return this.items;
   }

   public boolean isConsuming() {
      if (!this.items.contains("Consumables")) {
         return false;
      } else {
         ItemStack heldItem = this.minecraft.thePlayer.getHeldItem();
         return this.isEnabled()
            && this.minecraft.gameSettings.keyBindUseItem.isKeyDown()
            && heldItem != null
            && (
               heldItem.getItem() instanceof ItemFood
                     && (this.minecraft.thePlayer.getFoodStats().needFood() || heldItem.getItem() == Items.golden_apple || heldItem.getItem() == Items.golden_carrot)
                  || heldItem.getItem() instanceof ItemBucketMilk
                  || heldItem.getItem() instanceof ItemPotion && !ItemPotion.isSplash(heldItem.getMetadata())
            );
      }
   }

   @EventTarget
   public void onRunTick(RunTickEvent runTickEvent) {
      this.setSuffix(this.mode.getValue());
   }

   @Override
   public void onEnable() {
      this.setSuffix(this.mode.getValue());
   }

   public void setSettingChangeEvent(SettingChangeEvent settingChangeEvent) {
      if ((settingChangeEvent == null || settingChangeEvent.getSettingKey().equals("NS_MODE")) && !this.mode.checkText2("Hypixel")) {
         this.notify(this.getDisplayName(), "Mode was set to HYPIXEL due to unstable " + this.mode.getValue() + " bypass", 3500, NotificationType.WARNING);
         this.mode.setValue("Hypixel");
      }
   }

   @EventTarget
   public void onPacket(PacketEvent packetEvent) {
      if (packetEvent.getPacketDirection() == PacketDirection.OUTGOING) {
         if (packetEvent.getPacket() instanceof C08PacketPlayerBlockPlacement) {
            C08PacketPlayerBlockPlacement c08PacketPlayerBlockPlacement = (C08PacketPlayerBlockPlacement)packetEvent.getPacket();
            if (c08PacketPlayerBlockPlacement.getPlacedBlockDirection() == 255 && this.mode.checkText2("Hypixel") && (this.isConsuming() || this.isUsingBow() || this.isBlockingSword())) {
               packetEvent.setCancelled(true);
            }
         } else if (packetEvent.getPacket() instanceof C07PacketPlayerDigging) {
            C07PacketPlayerDigging c07PacketPlayerDigging = (C07PacketPlayerDigging)packetEvent.getPacket();
            if (c07PacketPlayerDigging.getStatus() == C07PacketPlayerDigging.Action.RELEASE_USE_ITEM && this.flag) {
               packetEvent.setCancelled(true);
            }
         }
      }
   }

   @EventTarget(0)
   public void onMotionUpdate(MotionUpdateEvent motionUpdateEvent) {
      if (this.isModeForSword("NCP")) {
         if (motionUpdateEvent.getEventState() == EventState.PRE) {
            this.unblock.run();
         } else {
            this.sendPacketSilently(new C08PacketPlayerBlockPlacement(this.minecraft.thePlayer.getHeldItem()));
         }
      } else if (!this.isModeForConsumable("Hypixel") && !this.isModeForBow("Hypixel")) {
         if (this.isModeForSword("Hypixel")) {
            if (motionUpdateEvent.getEventState() == EventState.POST) {
               this.sendPacketSilently(new C08PacketPlayerBlockPlacement(this.fakeSwordStack));
               this.flag = true;
            }
         } else if (this.flag) {
            this.transactionThenUnblock.run();
            this.flag = false;
         }
      } else if (this.minecraft.thePlayer.getNearestBlockPos() != null && this.minecraft.thePlayer.getItemInUseDuration() == 1) {
         BlockPos nearestBlockPos = this.minecraft.thePlayer.getNearestBlockPos();
         if (motionUpdateEvent.getEventState() == EventState.PRE) {
            float[] fArray = RotationUtils.getRotationsToBlock(nearestBlockPos);
            motionUpdateEvent.setYaw(fArray[0]);
            motionUpdateEvent.setPitch(fArray[1]);
         } else {
            EnumFacing enumFacing = Block.createEnumFacing(nearestBlockPos);
            float[] fArray2 = RotationUtils.getHitVecOffset(nearestBlockPos, enumFacing);
            this.sendPacketSilently(
               new C08PacketPlayerBlockPlacement(
                  nearestBlockPos, this.minecraft.isSingleplayer() ? 255 : enumFacing.getIndex(), this.minecraft.thePlayer.getHeldItem(), fArray2[0], fArray2[1], fArray2[2]
               )
            );
         }
      }
   }

   public boolean isInteractableBlock(BlockPos blockPos) {
      Block block = this.minecraft.theWorld.getBlockState(blockPos).getBlock();
      return block == Blocks.chest
         || block == Blocks.crafting_table
         || block == Blocks.dropper
         || block == Blocks.dispenser
         || block == Blocks.trapped_chest
         || block == Blocks.furnace
         || block == Blocks.hopper
         || block == Blocks.command_block
         || block == Blocks.ender_chest;
   }
}
