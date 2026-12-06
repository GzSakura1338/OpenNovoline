package wtf.novoline.module.misc;

import wtf.novoline.event.PacketEvent;
import wtf.novoline.event.MotionUpdateEvent;
import wtf.novoline.event.EventTarget;
import wtf.novoline.module.ConfigKey;
import wtf.novoline.event.PacketDirection;
import wtf.novoline.event.EventState;
import wtf.novoline.module.Modules;
import wtf.novoline.module.ModuleSettings;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemShears;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemTool;
import net.minecraft.network.play.client.C07PacketPlayerDigging;
import net.minecraft.network.play.client.C09PacketHeldItemChange;
import org.checkerframework.checker.nullness.qual.NonNull;
import wtf.novoline.event.RunTickEvent;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.combat.KillAura;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.value.BooleanValue;
import wtf.novoline.module.value.StringValue;

public class AutoTool extends Module {
   private static final Map MAP = new HashMap(13);
   private boolean flag;
   @ConfigKey("switch-back")
   private BooleanValue switchBack;
   private int intValue;
   @ConfigKey("mode")
   private StringValue mode = StringValue.createStringValue("Basic").computeStringValue("Basic", "Silent");

   @EventTarget
   public void onMotionUpdate(MotionUpdateEvent motionUpdateEvent) {
      if (motionUpdateEvent.getEventState().equals(EventState.PRE) && this.mode.checkText2("Basic")) {
         if (this.minecraft.playerController.isBreakingBlock()) {
            int n = this.calculateNumber(this.minecraft.theWorld.getBlockState(this.minecraft.objectMouseOver.getBlockPos()).getBlock());
            if (n != this.minecraft.thePlayer.inventory.currentItem) {
               this.minecraft.thePlayer.inventory.currentItem = n;
               this.flag = this.switchBack.getValue();
            }
         } else if (this.flag) {
            this.minecraft.thePlayer.inventory.currentItem = this.intValue;
            this.flag = false;
         } else {
            this.intValue = this.minecraft.thePlayer.inventory.currentItem;
         }
      }
   }

   public AutoTool(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String name, String displayName) {
      super(moduleManager, moduleCategory, name, displayName);
      this.switchBack = BooleanValue.createBooleanValue(true);
      ModuleSettings.register(new ModuleSetting("AT_MODE", "Mode", SettingType.COMBOBOX, this, this.mode));
      ModuleSettings.register(
         new ModuleSetting("AT_SWITCH_BACK", "Switch Back", SettingType.CHECKBOX, this, this.switchBack, () -> this.mode.checkText2("Basic"))
      );
   }

   @EventTarget
   public void onPacket(PacketEvent packetEvent) {
      if (packetEvent.getPacketDirection() == PacketDirection.OUTGOING && packetEvent.getPacket() instanceof C07PacketPlayerDigging) {
         C07PacketPlayerDigging c07PacketPlayerDigging = (C07PacketPlayerDigging)packetEvent.getPacket();
         if (c07PacketPlayerDigging.getStatus() == C07PacketPlayerDigging.Action.STOP_DESTROY_BLOCK && this.mode.checkText2("Silent")) {
            int n = this.calculateNumber(this.minecraft.theWorld.getBlockState(c07PacketPlayerDigging.getPosition()).getBlock());
            if (n != this.minecraft.thePlayer.inventory.currentItem) {
               KillAura module = Modules.KILLAURA.getModule();
               if (module.isBlockingWith("Hypixel")) {
                  this.sendTransactionOrFakeAttack.run();
               }

               this.sendPacketSilently(new C09PacketHeldItemChange(n));
               packetEvent.resendSilently();
               this.sendPacketSilently(new C09PacketHeldItemChange(this.minecraft.thePlayer.inventory.currentItem));
            }
         }
      }
   }

   @EventTarget
   public void onRunTick(RunTickEvent runTickEvent) {
      this.setSuffix(this.mode.getValue());
   }

   public StringValue getMode() {
      return this.mode;
   }

   public int calculateNumber(Block block) {
      int n = this.minecraft.thePlayer.inventory.currentItem;
      float f = 1.0F;
      int n2 = 0;

      for (boolean flag = false; n2 < 9; n2++) {
         float f2 = this.calculateAmount(block, this.minecraft.thePlayer.inventory.getStackInSlot(n2));
         if (f2 > f) {
            n = n2;
            f = f2;
         }
      }

      return n;
   }

   @Override
   public void onDisable() {
      this.intValue = this.minecraft.thePlayer.inventory.currentItem;
      this.flag = false;
   }

   @Override
   public void onEnable() {
      this.setSuffix(this.mode.getValue());
   }

   public float calculateAmount(Block block, ItemStack itemStack) {
      float f = 1.0F;
      if (block != Blocks.air && itemStack != null && (itemStack.getItem() instanceof ItemTool || itemStack.getItem() instanceof ItemShears)) {
         f = itemStack.getStrVsBlock(block);
         f += EnchantmentHelper.getEnchantmentLevel(Enchantment.efficiency.effectId, itemStack);
      }

      return f;
   }
}
