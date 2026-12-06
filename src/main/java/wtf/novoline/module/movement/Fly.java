package wtf.novoline.module.movement;

import wtf.novoline.event.BlockCollisionEvent;
import wtf.novoline.event.PacketEvent;
import wtf.novoline.event.MotionUpdateEvent;
import wtf.novoline.event.EventTarget;
import wtf.novoline.module.ConfigKey;
import wtf.novoline.event.PacketDirection;
import wtf.novoline.event.EventState;
import wtf.novoline.module.Modules;
import wtf.novoline.module.ModuleSettings;
import wtf.novoline.utils.hypixel.ServerUtils;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.item.ItemSword;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.network.play.server.S08PacketPlayerPosLook;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import org.checkerframework.checker.nullness.qual.NonNull;
import wtf.novoline.event.PlayerMoveEvent;
import wtf.novoline.event.RunTickEvent;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.combat.TargetStrafe;
import wtf.novoline.module.player.Scaffold;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.value.BooleanValue;
import wtf.novoline.module.value.DoubleValue;
import wtf.novoline.module.value.StringValue;

public class Fly extends Module {
   private static final Map MAP = new HashMap(13);
   @ConfigKey("glide")
   private BooleanValue glide;
   private String activeMode;
   @ConfigKey("motion-speed")
   private DoubleValue motionSpeed;
   private double speed;
   private double airWalkY;
   @ConfigKey("toggle-jump")
   private BooleanValue toggleJump;
   private double doubleValue3;
   @ConfigKey("mode")
   private StringValue mode = StringValue.createStringValue("Hypixel").computeStringValue("Motion", "Hypixel");
   @ConfigKey("air-walk")
   private BooleanValue airWalk;
   private double doubleValue4;
   private int ticks;
   private boolean flag;
   @ConfigKey("auto-motion")
   private BooleanValue autoMotion;

   @EventTarget
   public void onPacket(PacketEvent packetEvent) {
      if (packetEvent.getPacketDirection() == PacketDirection.INCOMING) {
         if (packetEvent.getPacket() instanceof S08PacketPlayerPosLook) {
            if (this.activeMode.equals(this.mode.getList().get(1))) {
               S08PacketPlayerPosLook s08PacketPlayerPosLook = (S08PacketPlayerPosLook)packetEvent.getPacket();
               this.sendPacketSilently(new C03PacketPlayer.C06PacketPlayerPosLook(s08PacketPlayerPosLook.getX(), s08PacketPlayerPosLook.getY(), s08PacketPlayerPosLook.getZ(), s08PacketPlayerPosLook.getYaw(), s08PacketPlayerPosLook.getPitch(), false));
               this.minecraft.thePlayer.setPosition(s08PacketPlayerPosLook.getX(), s08PacketPlayerPosLook.getY(), s08PacketPlayerPosLook.getZ());
               if (this.airWalk.getValue() && this.minecraft.thePlayer.posY >= this.airWalkY) {
                  this.minecraft.getRenderViewEntity().posY = this.minecraft.thePlayer.prevPosY;
               }

               this.speed = this.minecraft.thePlayer.getPotionAdjustedMoveSpeed(true) * 0.98;
               this.minecraft.thePlayer.motionY = 0.42F;
               this.minecraft.thePlayer.offGroundTicks = 0;
               if (!this.minecraft.getNetHandler().doneLoadingTerrain) {
                  this.minecraft.displayGuiScreen(null);
                  this.minecraft.getNetHandler().doneLoadingTerrain = true;
               }

               packetEvent.setCancelled(true);
            }
         } else if (packetEvent.getPacket() instanceof S12PacketEntityVelocity) {
            S12PacketEntityVelocity s12PacketEntityVelocity = (S12PacketEntityVelocity)packetEvent.getPacket();
            if (s12PacketEntityVelocity.getEntityID() == this.minecraft.thePlayer.getEntityId()) {
               if (ServerUtils.isOnCubecraft() && this.activeMode.equals(this.mode.getList().get(0))) {
                  this.minecraft.thePlayer.motionY = s12PacketEntityVelocity.getMotionY() / 8000.0;
               }

               packetEvent.setCancelled(true);
            }
         }
      } else if (packetEvent.getPacket() instanceof C08PacketPlayerBlockPlacement) {
         C08PacketPlayerBlockPlacement c08PacketPlayerBlockPlacement = (C08PacketPlayerBlockPlacement)packetEvent.getPacket();
         if (c08PacketPlayerBlockPlacement.getPlacedBlockDirection() == 255
            && this.activeMode.equals(this.mode.getList().get(1))
            && this.minecraft.thePlayer.getHeldItem() != null
            && this.minecraft.thePlayer.getHeldItem().getItem() instanceof ItemSword) {
            packetEvent.setCancelled(true);
         }
      }
   }

   public StringValue getMode() {
      return this.mode;
   }

   @EventTarget
   public void onPlayerMove(PlayerMoveEvent playerMoveEvent) {
      if (this.activeMode.equals(this.mode.getList().get(1))) {
         if (!this.minecraft.thePlayer.onGround && (!this.minecraft.thePlayer.getMovementInput().isEnabled() || this.minecraft.thePlayer.offGroundTicks <= 6)) {
            this.speed = this.speed - this.speed / 229.0;
            playerMoveEvent.setMoveSpeed(this.speed);
         } else {
            playerMoveEvent.setMoveSpeed(0.0);
         }
      } else if (this.activeMode.equals(this.mode.getList().get(0))) {
         TargetStrafe module = Modules.TARGETSTRAFE.getModule();
         playerMoveEvent.setMoveSpeed(
            module.isStrafing() ? module.getStrafeYaw() : this.minecraft.thePlayer.getMoveYaw(), module.isStrafing() ? 0.7 : this.motionSpeed.getValue()
         );
      }
   }

   @EventTarget
   public void onMotionUpdate(MotionUpdateEvent motionUpdateEvent) {
      if (motionUpdateEvent.getEventState() == EventState.PRE) {
         if (this.activeMode.equals(this.mode.getList().get(1))) {
            if (this.airWalk.getValue() && motionUpdateEvent.getY() >= this.airWalkY) {
               this.minecraft.thePlayer.cameraYaw = this.minecraft.thePlayer.getClampedSpeedRatio(this.minecraft.thePlayer.getHorizontalMovement());
               this.minecraft.getRenderViewEntity().posY = this.airWalkY;
               this.minecraft.thePlayer.cameraPitch = 0.0F;
            }

            if (this.minecraft.thePlayer.getMovementInput().isEnabled()) {
               this.airWalkY = MathHelper.floor_double(motionUpdateEvent.getY()) - 1.0;
               if (this.minecraft.thePlayer.offGroundTicks > 6) {
                  this.minecraft.thePlayer.motionY = 0.0;
                  if (this.minecraft.thePlayer.offGroundTicks == 7) {
                     motionUpdateEvent.setY(-999.0);
                  }
               }
            } else if (this.minecraft.thePlayer.onGroundTicks == 1) {
               motionUpdateEvent.setY(-999.0);
            }
         } else if (this.activeMode.equals(this.mode.getList().get(0))) {
            this.minecraft.thePlayer.cameraYaw = this.minecraft.thePlayer.getClampedSpeedRatio(this.minecraft.thePlayer.getHorizontalMovement());
            this.minecraft.thePlayer.cameraPitch = 0.0F;
            if (this.minecraft.thePlayer.getMovementInput().isEnabled()) {
               TargetStrafe module = Modules.TARGETSTRAFE.getModule();
               this.minecraft.thePlayer.motionY = module.isStrafing() ? 0.0 : 0.42F;
            } else if (this.minecraft.thePlayer.getMovementInput().isEnabled2()) {
               this.minecraft.thePlayer.motionY = -0.42F;
            } else if (!this.toggleJump.getValue() || this.minecraft.thePlayer.offGroundTicks > 4) {
               this.minecraft.thePlayer.motionY = this.glide.getValue() ? -0.024 : 0.0;
               if (this.minecraft.thePlayer.isBlockBelow(1.0E-4)) {
                  motionUpdateEvent.setOnGround(true);
               }
            }
         }
      }
   }

   @EventTarget
   public void onRunTick(RunTickEvent runTickEvent) {
      this.setSuffix(this.activeMode);
      this.ticks++;
   }

   @EventTarget
   public void onBlockCollision(BlockCollisionEvent blockCollisionEvent) {
      if (!this.minecraft.thePlayer.getMovementInput().isEnabled()
         && this.activeMode.equals(this.mode.getList().get(1))
         && blockCollisionEvent.getPos().getY() == this.airWalkY - (this.airWalkY % 1.0 == 0.0 ? 1.0 : this.airWalkY % 1.0)) {
         blockCollisionEvent.setBoundingBox(new AxisAlignedBB(blockCollisionEvent.getPos(), blockCollisionEvent.getPos().add(1, 1, 1)));
      }
   }

   @Override
   public void onEnable() {
      this.disableConflicting(Scaffold.class, Speed.class, LongJump.class);
      this.activeMode = this.mode.getValue();
      this.ticks = 0;
      if (!this.minecraft.thePlayer.onGround && this.autoMotion.getValue()) {
         this.activeMode = (String)this.mode.getList().get(0);
      }

      this.setSuffix(this.activeMode);
      if (this.activeMode.equals(this.mode.getList().get(1))) {
         this.speed = this.minecraft.thePlayer.getPotionAdjustedMoveSpeed(true) * 0.98;
         if (this.minecraft.thePlayer.onGround) {
            this.airWalkY = this.minecraft.thePlayer.posY;
            this.minecraft.thePlayer.jump();
         } else {
            this.airWalkY = MathHelper.clamp(this.minecraft.thePlayer.posY, 0.125) - 1.0;
         }
      }

      if (this.activeMode.equals(this.mode.getList().get(0)) && this.toggleJump.getValue() && this.minecraft.thePlayer.onGround) {
         this.minecraft.thePlayer.motionY = 0.42F;
      }
   }

   public Fly(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String displayName) {
      super(moduleManager, moduleCategory, displayName);
      this.motionSpeed = DoubleValue.createDoubleValue(1.0).minimum(0.25).maximum(5.0);
      this.autoMotion = BooleanValue.createBooleanValue(true);
      this.airWalk = BooleanValue.createBooleanValue(false);
      this.toggleJump = BooleanValue.createBooleanValue(false);
      this.glide = BooleanValue.createBooleanValue(false);
      ModuleSettings.register(new ModuleSetting("FLY_MODE", "Mode", SettingType.COMBOBOX, this, this.mode));
      ModuleSettings.register(new ModuleSetting("FLY_AIRWALK", "Airwalk", SettingType.CHECKBOX, this, this.airWalk, () -> this.mode.checkText2("Hypixel")));
      ModuleSettings.register(
         new ModuleSetting("FLY_AUTO_MOTION", "Auto Motion", SettingType.CHECKBOX, this, this.autoMotion, () -> this.mode.checkText2("Hypixel"))
      );
      ModuleSettings.register(
         new ModuleSetting("FLY_TOGGLE_JUMP", "Toggle Jump", SettingType.CHECKBOX, this, this.toggleJump, () -> this.mode.checkText2("Motion"))
      );
      ModuleSettings.register(new ModuleSetting("FLY_GLIDE", "Glide", SettingType.CHECKBOX, this, this.glide, () -> this.mode.checkText2("Motion")));
      ModuleSettings.register(
         new ModuleSetting(
            "FLY_MOTION_SPEED",
            "Motion Speed",
            SettingType.SLIDER,
            this,
            this.motionSpeed,
            0.25,
            (Supplier<Boolean>)(() -> this.mode.checkText2("Motion") || this.autoMotion.getValue())
         )
      );
   }
}
