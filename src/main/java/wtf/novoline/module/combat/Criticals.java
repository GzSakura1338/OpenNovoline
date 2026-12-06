package wtf.novoline.module.combat;

import wtf.novoline.event.PacketEvent;
import wtf.novoline.event.MotionUpdateEvent;
import wtf.novoline.event.EventTarget;
import wtf.novoline.module.ConfigKey;
import wtf.novoline.event.LoadWorldEvent;
import wtf.novoline.event.SettingChangeEvent;
import wtf.novoline.event.PacketDirection;
import wtf.novoline.event.EventState;
import wtf.novoline.module.Modules;
import wtf.novoline.module.ModuleSettings;
import wtf.novoline.utils.hypixel.ServerUtils;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.network.play.client.C02PacketUseEntity;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.network.play.client.C0APacketAnimation;
import net.minecraft.util.MathHelper;
import org.checkerframework.checker.nullness.qual.NonNull;
import wtf.novoline.event.PlayerMoveEvent;
import wtf.novoline.event.RunTickEvent;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.exploits.Blink;
import wtf.novoline.module.movement.Speed;
import wtf.novoline.module.player.Scaffold;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.value.BooleanValue;
import wtf.novoline.module.value.IntegerValue;
import wtf.novoline.module.value.StringValue;
import wtf.novoline.utils.notification.NotificationType;

public final class Criticals extends Module {
   private static final Map MAP = new HashMap(13);
   @ConfigKey("fight-check")
   private BooleanValue fightCheck;
   private boolean flag;
   @ConfigKey("mode")
   private StringValue mode = StringValue.createStringValue("Edit").computeStringValue("Edit", "Jump", "Packet", "NoGround");
   private boolean flag2;
   @ConfigKey("spoof-tick")
   private IntegerValue spoofTick = IntegerValue.createIntegerValue(30).minimum(5).maximum(30);

   @EventTarget
   public void onLoadWorld(LoadWorldEvent loadWorldEvent) {
      this.flag = false;
      this.flag2 = false;
   }

   @EventTarget
   public void onPacket(PacketEvent packetEvent) {
      if (packetEvent.getPacketDirection().equals(PacketDirection.OUTGOING)) {
         if (this.mode.checkText2("Packet") && this.isEnabled3() && packetEvent.getPacket() instanceof C0APacketAnimation && this.isEnabled2()) {
            double d = this.minecraft.thePlayer.posX;
            double d2 = this.minecraft.thePlayer.posY;
            double d3 = this.minecraft.thePlayer.posZ;
            if (ServerUtils.isOnHypixel()) {
               this.sendPacket(new C03PacketPlayer.C04PacketPlayerPosition(d, d2 + MathHelper.calculateAmount(5.0E-4, 7.0E-4), d3, false));
               this.sendPacket(new C03PacketPlayer.C04PacketPlayerPosition(d, d2 + MathHelper.calculateAmount(2.0E-4, 3.0E-4), d3, false));
            } else {
               double d4 = MathHelper.calculateAmount(0.004, 0.005);
               this.sendPacket(new C03PacketPlayer.C04PacketPlayerPosition(d, d2 + 0.0625 + d4, d3, false));
               this.sendPacket(new C03PacketPlayer.C04PacketPlayerPosition(d, d2 + 0.015625 + d4, d3, false));
            }
         }

         if (packetEvent.getPacket() instanceof C02PacketUseEntity) {
            C02PacketUseEntity c02PacketUseEntity = (C02PacketUseEntity)packetEvent.getPacket();
            if (c02PacketUseEntity.getAction() == C02PacketUseEntity.Action.ATTACK) {
               this.flag = true;
            }
         } else if (packetEvent.getPacket() instanceof C03PacketPlayer) {
            C03PacketPlayer c03PacketPlayer = (C03PacketPlayer)packetEvent.getPacket();
            if (this.mode.checkText2("NoGround")) {
               if (this.checkModulesArray(Modules.SPEED, Modules.LONGJUMP, Modules.FLY, Modules.SCAFFOLD)) {
                  this.flag = false;
                  this.flag2 = false;
                  return;
               }

               if (!this.minecraft.thePlayer.onGround
                  && this.minecraft.thePlayer.motionY < 0.0
                  && this.minecraft.thePlayer.isBlockBelow(-this.minecraft.thePlayer.motionY)) {
                  c03PacketPlayer.setOnGround(true);
               }

               if (!this.minecraft.thePlayer.onGround) {
                  this.flag2 = true;
               } else if (!this.flag2 || this.minecraft.thePlayer.onGroundTicks > this.spoofTick.getValue() || this.fightCheck.getValue() && !this.flag) {
                  this.flag = false;
                  this.flag2 = false;
               } else {
                  c03PacketPlayer.setOnGround(false);
               }
            }
         }
      }
   }

   public StringValue getMode() {
      return this.mode;
   }

   @EventTarget
   public void onMotionUpdate(MotionUpdateEvent motionUpdateEvent) {
      if (motionUpdateEvent.getEventState() == EventState.PRE && this.mode.checkText2("Edit") && this.isEnabled3()) {
         KillAura module = Modules.KILLAURA.getModule();
         EntityLivingBase entityLivingBase = (EntityLivingBase)module.getTarget();
         if (entityLivingBase.hurtTime == 9) {
            motionUpdateEvent.setY(motionUpdateEvent.getY() + 0.03125 + MathHelper.calculateAmount(4.0E-4, 5.0E-4));
            motionUpdateEvent.setOnGround(false);
         } else if (entityLivingBase.hurtTime == 8) {
            motionUpdateEvent.setY(motionUpdateEvent.getY() + MathHelper.calculateAmount(4.0E-4, 5.0E-4));
            motionUpdateEvent.setOnGround(false);
         }
      }
   }

   public Criticals(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String displayName) {
      super(moduleManager, moduleCategory, displayName);
      this.fightCheck = BooleanValue.createBooleanValue(false);
      ModuleSettings.register(new ModuleSetting("CRITICALS_MODE", "Mode", SettingType.COMBOBOX, this, this.mode));
      ModuleSettings.register(
         new ModuleSetting(
            "CRITICALS_SPOOF_TICK", "Spoof Tick", SettingType.SLIDER, this, this.spoofTick, 1.0, (Supplier<Boolean>)(() -> this.mode.checkText2("NoGround"))
         )
      );
      ModuleSettings.register(new ModuleSetting("CRITICALS_FIGHT_CHECK", "Fight Check", SettingType.CHECKBOX, this, this.fightCheck));
   }

   public boolean isEnabled3() {
      Blink blink = Modules.BLINK.getModule();
      Speed speed = Modules.SPEED.getModule();
      Scaffold scaffold = Modules.SCAFFOLD.getModule();
      KillAura module = Modules.KILLAURA.getModule();
      return this.isEnabled()
         && module.shouldAttack()
         && module.isValidTarget(module.getTarget())
         && !this.minecraft.playerController.isBreakingBlock()
         && this.minecraft.thePlayer.onGround
         && !this.minecraft.thePlayer.isOnLiquid()
         && this.minecraft.thePlayer.prevPosY - this.minecraft.thePlayer.posY == 0.0
         && !this.minecraft.thePlayer.isInLiquid()
         && !this.minecraft.thePlayer.isCollidingWithAnyBlock()
         && !this.minecraft.thePlayer.getMovementInput().isEnabled()
         && !blink.isEnabled()
         && (!speed.isEnabled() || !this.minecraft.thePlayer.isMoving())
         && (!ServerUtils.isOnHypixel() || !scaffold.isEnabled());
   }

   @Override
   public void onDisable() {
      this.flag = false;
      this.flag2 = false;
   }

   @Override
   public void onEnable() {
      this.setSuffix(this.mode.getValue());
   }

   public void setSettingChangeEvent(SettingChangeEvent settingChangeEvent) {
      if ((settingChangeEvent == null || settingChangeEvent.getSettingKey().equals("CRITICALS_MODE")) && (this.mode.checkText2("Packet") || this.mode.checkText2("Edit"))) {
         this.notify(
            this.getDisplayName(), "Mode was set to NOGROUND due to unstable " + this.mode.getValue().toUpperCase() + " bypass", 3500, NotificationType.WARNING
         );
         this.mode.setValue("NoGround");
      }
   }

   @EventTarget
   public void onPlayerMove(PlayerMoveEvent playerMoveEvent) {
      if (this.mode.checkText2("Jump") && this.isEnabled3()) {
         if (Modules.LONGJUMP.<Module>getModule().isEnabled()
            || Modules.SPEED.<Module>getModule().isEnabled()
            || Modules.SCAFFOLD.<Module>getModule().isEnabled()
            || Modules.FLY.<Module>getModule().isEnabled()) {
            return;
         }

         playerMoveEvent.setSpeed(this.minecraft.thePlayer.motionY = 0.419999986886978);
      }
   }

   @EventTarget
   public void onRunTick(RunTickEvent runTickEvent) {
      this.setSuffix(this.mode.getValue());
   }

   private boolean isEnabled2() {
      KillAura module = Modules.KILLAURA.getModule();
      Entity target = module.getTarget();
      return target.hurtResistantTime > 2 && target.hurtResistantTime <= 4 || target.hurtResistantTime >= 17;
   }
}
