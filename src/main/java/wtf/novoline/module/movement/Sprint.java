package wtf.novoline.module.movement;

import wtf.novoline.event.SprintStateEvent;
import wtf.novoline.event.MotionUpdateEvent;
import wtf.novoline.event.EventTarget;
import wtf.novoline.module.ConfigKey;
import wtf.novoline.event.EventState;
import wtf.novoline.module.Modules;
import wtf.novoline.module.ModuleSettings;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.network.play.client.C0BPacketEntityAction;
import org.checkerframework.checker.nullness.qual.NonNull;
import wtf.novoline.event.RunTickEvent;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.value.BooleanValue;
import wtf.novoline.module.value.StringValue;

public class Sprint extends Module {
   private static final Map MAP = new HashMap(13);
   @ConfigKey("keep-sprint")
   private BooleanValue keepSprint;
   @ConfigKey("all-directions")
   private BooleanValue allDirections;
   @ConfigKey("mode")
   private StringValue mode = StringValue.createStringValue("Basic").computeStringValue("Basic", "Packet");

   @Override
   public void onEnable() {
      this.setSuffix(this.mode.getValue());
   }

   @EventTarget
   public void onSprintState(SprintStateEvent sprintStateEvent) {
      sprintStateEvent.setCancelled(true);
   }

   public boolean isEnabled2() {
      return this.isEnabled() && this.keepSprint.getValue();
   }

   public Sprint(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String displayName) {
      super(moduleManager, moduleCategory, displayName);
      this.allDirections = BooleanValue.createBooleanValue(true);
      this.keepSprint = BooleanValue.createBooleanValue(true);
      ModuleSettings.register(new ModuleSetting("SPRINT_MODE", "Mode", SettingType.COMBOBOX, this, this.mode));
      ModuleSettings.register(new ModuleSetting("SPRINT_ALL_DIRECTIONS", "All Directions", SettingType.CHECKBOX, this, this.allDirections));
      ModuleSettings.register(new ModuleSetting("SPRINT_KEEP_SPRINT", "Keep Sprint", SettingType.CHECKBOX, this, this.keepSprint));
   }

   @EventTarget
   public void onMotionUpdate(MotionUpdateEvent motionUpdateEvent) {
      if (motionUpdateEvent.getEventState() == EventState.PRE) {
         if (this.mode.checkText2("Basic")) {
            boolean flag = this.minecraft.thePlayer.checkKillAura(Modules.KILLAURA.getModule());
            boolean sneaking = this.minecraft.thePlayer.isSneaking();
            boolean flag3 = this.minecraft.thePlayer.getFoodStats().getFoodLevel() < 6;
            boolean flag4 = this.minecraft.thePlayer.isCollidedHorizontally;
            if (flag || sneaking || flag3 || flag4 || this.checkModulesArray(Modules.SCAFFOLD)) {
               this.minecraft.thePlayer.setSprinting(false);
            }
         } else if (this.checkModulesArray(Modules.SCAFFOLD)) {
            this.minecraft.thePlayer.setSprinting(false);
         }

         if (this.minecraft.thePlayer.isSprinting() != this.minecraft.thePlayer.serverSneakState) {
            this.sendPacket(
               new C0BPacketEntityAction(
                  this.minecraft.thePlayer,
                  this.minecraft.thePlayer.isSprinting() ? C0BPacketEntityAction.Action.START_SPRINTING : C0BPacketEntityAction.Action.STOP_SPRINTING
               )
            );
            this.minecraft.thePlayer.serverSneakState = this.minecraft.thePlayer.isSprinting();
         }

         this.minecraft
            .thePlayer
            .setSprinting(this.allDirections.getValue() ? this.minecraft.thePlayer.isMoving() : this.minecraft.thePlayer.moveForward > 0.0F);
      }
   }

   @EventTarget
   public void onRunTick(RunTickEvent runTickEvent) {
      this.setSuffix(this.mode.getValue());
   }
}
