package wtf.novoline.module.movement;

import wtf.novoline.event.PacketEvent;
import wtf.novoline.event.MotionUpdateEvent;
import wtf.novoline.event.EventTarget;
import wtf.novoline.module.ConfigKey;
import wtf.novoline.event.SettingChangeEvent;
import wtf.novoline.event.PacketDirection;
import wtf.novoline.event.EventState;
import wtf.novoline.module.Modules;
import wtf.novoline.module.ModuleSettings;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.network.play.server.S08PacketPlayerPosLook;
import net.minecraft.potion.Potion;
import net.minecraft.util.MathHelper;
import org.checkerframework.checker.nullness.qual.NonNull;
import wtf.novoline.event.JumpEvent;
import wtf.novoline.event.PlayerMoveEvent;
import wtf.novoline.event.RunTickEvent;
import wtf.novoline.event.UpdateEvent;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.combat.TargetStrafe;
import wtf.novoline.module.exploits.Disabler;
import wtf.novoline.module.player.Scaffold;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.value.BooleanValue;
import wtf.novoline.module.value.DoubleValue;
import wtf.novoline.module.value.StringValue;
import wtf.novoline.utils.notification.NotificationType;

public final class Speed extends Module {
   private static final Map MAP = new HashMap(13);
   private double moveSpeed;
   @ConfigKey("damage-boost")
   private BooleanValue damageBoost;
   @ConfigKey("collide")
   private BooleanValue collide;
   private double baseSpeed;
   @ConfigKey("strafe-mode")
   private StringValue strafeMode;
   @ConfigKey("down-motion")
   private BooleanValue downMotion;
   @ConfigKey("ice-boost")
   private BooleanValue iceBoost;
   private double lastDistance;
   private boolean damageBoostReady;
   private double friction;
   private boolean jumpedInLiquid;
   private boolean jumpedOnIce;
   private float lastYaw;
   private double frictionStepDecay;
   @ConfigKey("in-liquid")
   private BooleanValue inLiquid;
   private double frictionStep;
   @ConfigKey("lagback-check")
   private BooleanValue lagbackCheck;
   private float targetYaw;
   @ConfigKey("mode")
   private StringValue mode = StringValue.createStringValue("Hypixel").computeStringValue("NCP", "Hypixel", "Motion");
   @ConfigKey("damage-boost-multiplier")
   private DoubleValue damageBoostMultiplier;
   @ConfigKey("speed-amplifier")
   private DoubleValue speedAmplifier;

   @EventTarget
   public void onPlayerMove(PlayerMoveEvent playerMoveEvent) {
      if (this.mode.checkText2("Hypixel")) {
         this.hypixelMove(playerMoveEvent);
      } else if (this.mode.checkText2("NCP")) {
         this.hypixelLowMove(playerMoveEvent);
      }
   }

   public boolean isHypixelSpeedActive() {
      return this.isEnabled() && this.mode.checkText2("Hypixel") && this.minecraft.thePlayer.isMoving();
   }

   public void setMoveSpeed(double d) {
      this.moveSpeed = d;
   }

   public double getLastDistance() {
      return this.lastDistance;
   }

   private void hypixelLowMove(PlayerMoveEvent playerMoveEvent) {
      if (this.minecraft.thePlayer.isMoving()) {
         int n = this.minecraft.thePlayer.calculateNumber(Potion.moveSpeed) - this.minecraft.thePlayer.calculateNumber(Potion.moveSlowdown);
         if (this.minecraft.thePlayer.onGround) {
            playerMoveEvent.setSpeed(this.minecraft.thePlayer.motionY = this.minecraft.thePlayer.getJumpMotion());
            this.moveSpeed = this.baseSpeed * 2.13999998;
         } else if (this.minecraft.thePlayer.offGroundTicks == 1) {
            this.moveSpeed = this.lastDistance - 0.81999 * (this.lastDistance - this.baseSpeed);
            this.friction = n == 0 ? 0.9808305162963192 : (n == 1 ? 0.9775896153661018 : (n == 2 ? 0.9746325193602489 : 0.9719226917746409));
            this.frictionStep = n == 0 ? 0.00138324022307878 : (n == 1 ? 0.0015492432535351 : (n == 2 ? 0.00168274354355435 : 0.001789345235545));
            this.frictionStepDecay = n == 0 ? 7.03245479062E-5 : (n == 1 ? 7.069516069901E-5 : (n == 2 ? 7.43379728481E-5 : 7.63243776977E-5));
            if (this.minecraft.thePlayer.velocityTicks > 8 && this.damageBoost.getValue()) {
               this.moveSpeed = this.moveSpeed * this.damageBoostMultiplier.getValue();
               this.damageBoostReady = false;
            }
         } else {
            this.moveSpeed = this.moveSpeed * Math.min(this.friction, 1.0);
            this.friction = this.friction + Math.max(this.frictionStep, 0.0);
            this.frictionStep = this.frictionStep - this.frictionStepDecay;
         }

         TargetStrafe module = Modules.TARGETSTRAFE.getModule();
         boolean strafing = module.isStrafing();
         if (strafing) {
            this.targetYaw = module.getStrafeYaw();
         } else if (this.strafeMode.checkText2("Bypass") || this.strafeMode.checkText2("Vanilla")) {
            this.targetYaw = this.minecraft.thePlayer.getMoveYaw();
         } else if (this.minecraft.thePlayer.onGround) {
            this.targetYaw = this.minecraft.thePlayer.getMoveYaw();
         }

         int n2 = (int)Math.abs(MathHelper.wrapAngleTo180_double(this.lastYaw - this.targetYaw));
         if (this.minecraft.thePlayer.offGroundTicks > 0) {
            if (strafing) {
               if (this.damageBoostReady && module.getStrafeMode().checkText2("Bypass")) {
                  if (n2 > 40) {
                     this.moveSpeed *= 0.56;
                  } else if (n2 > 25) {
                     this.moveSpeed *= 0.72;
                  } else if (n2 > 10) {
                     this.moveSpeed *= 0.82;
                  }
               }
            } else if (this.strafeMode.checkText2("Bypass")) {
               if (n2 >= 180) {
                  this.moveSpeed *= 0.24;
               } else if (n2 > 10) {
                  this.moveSpeed *= 0.64;
               }
            }
         }

         playerMoveEvent.setMoveSpeed(this.targetYaw, this.moveSpeed);
         this.moveSpeed = Math.max(this.moveSpeed, 0.22);
         this.lastYaw = this.targetYaw;
      }
   }

   @EventTarget
   public void onJump(JumpEvent jumpEvent) {
      if (!this.mode.checkText2("Motion")) {
         jumpEvent.setCancelled(true);
      }
   }

   public StringValue getMode() {
      return this.mode;
   }

   private void hypixelMove(PlayerMoveEvent playerMoveEvent) {
      if (this.minecraft.thePlayer.isMoving()) {
         int n = this.minecraft.thePlayer.calculateNumber(Potion.moveSpeed) - this.minecraft.thePlayer.calculateNumber(Potion.moveSlowdown);
         if (this.minecraft.thePlayer.onGround) {
            this.jumpedOnIce = this.iceBoost.getValue() && this.minecraft.thePlayer.getBlockUnderFeet().slipperiness == 0.98F;
            this.jumpedInLiquid = this.inLiquid.getValue() && this.minecraft.thePlayer.isInLiquid();
            this.targetYaw = this.minecraft.thePlayer.getMoveYaw();
            playerMoveEvent.setSpeed(this.minecraft.thePlayer.motionY = this.minecraft.thePlayer.getJumpMotion());
            this.moveSpeed = this.baseSpeed * (this.jumpedInLiquid ? 0.42999998 : (this.jumpedOnIce ? 2.01399998 : 2.13999998));
         } else if (this.minecraft.thePlayer.offGroundTicks != 1) {
            this.moveSpeed = this.moveSpeed * Math.min(this.friction, 1.0);
            this.friction = this.friction + Math.max(this.frictionStep, 0.0);
            this.frictionStep = this.frictionStep - this.frictionStepDecay;
         } else {
            if (this.jumpedOnIce && !this.jumpedInLiquid) {
               this.moveSpeed *= 0.93598615916;
            } else {
               this.moveSpeed = this.lastDistance - (n > 0 ? 0.66 : 0.77499) * (this.lastDistance - this.baseSpeed);
            }

            this.friction = n == 0 ? 0.9808305162963192 : (n == 1 ? 0.9775896153661018 : (n == 2 ? 0.9746325193602489 : 0.9719226917746409));
            this.frictionStep = n == 0 ? 0.00138324022307878 : (n == 1 ? 0.0015492432535351 : (n == 2 ? 0.00168274354355435 : 0.001789345235545));
            this.frictionStepDecay = n == 0 ? 7.03245479062E-5 : (n == 1 ? 7.069516069901E-5 : (n == 2 ? 7.43379728481E-5 : 7.63243776977E-5));
            if (this.jumpedOnIce) {
               this.friction -= 0.026479009717;
            }
         }

         playerMoveEvent.setMoveSpeed(this.targetYaw, this.collide.getValue() && this.minecraft.thePlayer.isCollidedHorizontally ? 0.02 : this.moveSpeed);
         this.moveSpeed = Math.max(this.moveSpeed, 0.1);
      }
   }

   public boolean shouldStrafeBypass() {
      TargetStrafe module = Modules.TARGETSTRAFE.getModule();
      int n = this.minecraft.thePlayer.calculateNumber(Potion.moveSpeed) - this.minecraft.thePlayer.calculateNumber(Potion.moveSlowdown);
      boolean flag = this.strafeMode.checkText2("Bypass") || module.isStrafing() && module.getStrafeMode().checkText2("Bypass");
      return this.isEnabled()
         && this.mode.checkText2("Hypixel")
         && this.minecraft.thePlayer.offGroundTicks > 1
         && this.minecraft.thePlayer.offGroundTicks % 2 == 0
         && this.lastDistance > 0.09
         && this.minecraft.thePlayer.fallDistance < 1.1455
         && this.minecraft.thePlayer.velocityTicks < 19
         && !this.minecraft.thePlayer.isInLiquid()
         && (n > 0 || flag);
   }

   public double getMoveSpeed() {
      return this.moveSpeed;
   }

   @Override
   public void onDisable() {
   }

   @EventTarget
   public void onPacket(PacketEvent packetEvent) {
      if (packetEvent.getPacketDirection() == PacketDirection.INCOMING && packetEvent.getPacket() instanceof S08PacketPlayerPosLook && this.lagbackCheck.getValue()) {
         this.disableConflicting(this.getClass());
      }
   }

   @EventTarget
   public void onMotionUpdate(MotionUpdateEvent motionUpdateEvent) {
      if (motionUpdateEvent.getEventState() == EventState.PRE) {
         if (this.mode.checkText2("Motion") && this.minecraft.thePlayer.isMoving()) {
            if (this.minecraft.thePlayer.onGround) {
               this.minecraft.thePlayer.jump();
               this.minecraft.thePlayer.setMotionAlongMoveYaw(this.minecraft.thePlayer.getBaseMoveSpeed(true, this.speedAmplifier.getValue() / 10.0) * 1.69);
            } else {
               this.targetYaw = this.minecraft.thePlayer.getMoveYaw();
               double d = Math.abs(MathHelper.wrapAngleTo180_double(this.lastYaw - this.targetYaw));
               if (this.strafeMode.checkText2("Vanilla")) {
                  this.minecraft.thePlayer.setMotionAlongMoveYaw(this.minecraft.thePlayer.getHorizontalSpeed());
               } else if (this.strafeMode.checkText2("Bypass") && d > 14.0) {
                  this.minecraft.thePlayer.setMotionAlongMoveYaw(this.minecraft.thePlayer.getHorizontalSpeed() * 0.72);
               }

               this.lastYaw = this.targetYaw;
               if (this.downMotion.getValue() && this.minecraft.thePlayer.offGroundTicks == 4) {
                  this.minecraft.thePlayer.motionY -= 0.184;
               }
            }
         }

         if (this.shouldStrafeBypass()) {
            motionUpdateEvent.setOnGround(true);
         }
      }
   }

   @EventTarget
   public void onRunTick(RunTickEvent runTickEvent) {
      this.setSuffix(this.mode.getValue());
   }

   @EventTarget
   public void onUpdate(UpdateEvent updateEvent) {
      if (this.mode.checkText2("Hypixel")) {
         Disabler module = Modules.DISABLER.getModule();
         this.baseSpeed = this.minecraft.thePlayer.getBaseMoveSpeed(true, this.jumpedInLiquid ? 0.0 : (module.isEnabled() && module.isEnabled2() ? 0.06 : 0.005));
      } else {
         this.baseSpeed = this.minecraft.thePlayer.getBaseMoveSpeed(true, 0.18);
      }

      this.lastDistance = this.minecraft.thePlayer.getHorizontalMovement();
      if (this.minecraft.thePlayer.onGround) {
         this.damageBoostReady = true;
      }
   }

   @Override
   public void onEnable() {
      this.setSuffix(this.mode.getValue());
      this.disableConflicting(LongJump.class, Scaffold.class, Fly.class);
      this.moveSpeed = this.baseSpeed = this.minecraft.thePlayer.getBaseMoveSpeed(true, 0.05);
      this.targetYaw = this.lastYaw = this.minecraft.thePlayer.getMoveYaw();
      this.damageBoostReady = true;
   }

   public void setSettingChangeEvent(SettingChangeEvent settingChangeEvent) {
      if ((settingChangeEvent == null || settingChangeEvent.getSettingKey().equals("SPEED_MODE")) && this.mode.checkText2("NCP")) {
         this.notify(
            this.getDisplayName(), "Mode was set to HYPIXEL due to unstable " + this.mode.getValue().toUpperCase() + " bypass", 3500, NotificationType.WARNING
         );
         this.mode.setValue("Hypixel");
      }

      if ((settingChangeEvent == null || settingChangeEvent.getSettingKey().equals("SPEED_STRAFE_MODE")) && !this.strafeMode.checkText2("Disabled")) {
         this.notify(
            this.getDisplayName(),
            "Strafe Mode was set to DISABLED due to unstable " + this.strafeMode.getValue().toUpperCase() + " bypass",
            3500,
            NotificationType.WARNING
         );
         this.strafeMode.setValue("Disabled");
      }

      if ((settingChangeEvent == null || settingChangeEvent.getSettingKey().equals("SPEED_DOWN_MOTION")) && this.downMotion.getValue()) {
         this.notify(this.getDisplayName(), "Down Motion keept disabled due to unstable bypass", 3500, NotificationType.WARNING);
         this.downMotion.setValue(false);
      }

      if ((settingChangeEvent == null || settingChangeEvent.getSettingKey().equals("SPEED_DAMAGE_BOOST")) && this.damageBoost.getValue()) {
         this.notify(this.getDisplayName(), "Damage Boost keept disabled due to unstable bypass", 3500, NotificationType.WARNING);
         this.damageBoost.setValue(false);
      }
   }

   public Speed(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String displayName) {
      super(moduleManager, moduleCategory, displayName);
      this.strafeMode = StringValue.createStringValue("Bypass").computeStringValue("Vanilla", "Bypass", "Disabled");
      this.damageBoost = BooleanValue.createBooleanValue(false);
      this.damageBoostMultiplier = DoubleValue.createDoubleValue(1.3).minimum(1.1).maximum(1.8);
      this.downMotion = BooleanValue.createBooleanValue(false);
      this.lagbackCheck = BooleanValue.createBooleanValue(false);
      this.iceBoost = BooleanValue.createBooleanValue(false);
      this.inLiquid = BooleanValue.createBooleanValue(true);
      this.collide = BooleanValue.createBooleanValue(true);
      this.speedAmplifier = DoubleValue.createDoubleValue(1.0).minimum(0.5).maximum(2.0);
      ModuleSettings.register(new ModuleSetting("SPEED_MODE", "Mode", SettingType.COMBOBOX, this, this.mode));
      ModuleSettings.register(new ModuleSetting("SPEED_STRAFE_MODE", "Strafe Mode", SettingType.COMBOBOX, this, this.strafeMode));
      ModuleSettings.register(
         new ModuleSetting(
            "SPEED_AMPLIFIER", "Speed Amplifier", SettingType.SLIDER, this, this.speedAmplifier, 0.1, (Supplier<Boolean>)(() -> this.mode.checkText2("Motion"))
         )
      );
      ModuleSettings.register(
         new ModuleSetting("SPEED_COMMON", "COMMON", SettingType.SEPARATOR, this, (Supplier<Boolean>)(() -> this.mode.checkText2("Hypixel")))
      );
      ModuleSettings.register(
         new ModuleSetting("SPEED_ICE_BOOST", "Ice Boost", SettingType.CHECKBOX, this, this.iceBoost, () -> this.mode.checkText2("Hypixel"))
      );
      ModuleSettings.register(
         new ModuleSetting(
            "SPEED_IN_LIQUID_CHECK", "Slowdown in Liquid", SettingType.CHECKBOX, this, this.inLiquid, () -> this.mode.checkText2("Hypixel")
         )
      );
      ModuleSettings.register(
         new ModuleSetting(
            "SPEED_COLLIDE_CHECK", "Slowdown on Collide", SettingType.CHECKBOX, this, this.collide, () -> this.mode.checkText2("Hypixel")
         )
      );
      ModuleSettings.register(new ModuleSetting("SPEED_FEATURES", "FEATURES", SettingType.SEPARATOR, this));
      ModuleSettings.register(
         new ModuleSetting("SPEED_DOWN_MOTION", "Down Motion", SettingType.CHECKBOX, this, this.downMotion, () -> !this.mode.checkText2("Hypixel"))
      );
      ModuleSettings.register(new ModuleSetting("SPEED_LAGBACK_CHECK", "Disable on Lagback", SettingType.CHECKBOX, this, this.lagbackCheck));
      ModuleSettings.register(
         new ModuleSetting("SPEED_DAMAGE_BOOST", "Damage Boost", SettingType.CHECKBOX, this, this.damageBoost, () -> !this.mode.checkText2("Motion"))
      );
      ModuleSettings.register(
         new ModuleSetting(
            "SPEED_DAMAGE_BOOST_MULTIPLIER",
            "Boost Multiplier",
            SettingType.SLIDER,
            this,
            this.damageBoostMultiplier,
            0.1,
            (Supplier<Boolean>)(() -> this.damageBoost.getValue() && !this.mode.checkText2("Motion"))
         )
      );
   }
}
