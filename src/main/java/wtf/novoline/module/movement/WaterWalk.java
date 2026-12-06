package wtf.novoline.module.movement;

import wtf.novoline.event.BlockCollisionEvent;
import wtf.novoline.event.MotionUpdateEvent;
import wtf.novoline.event.EventTarget;
import wtf.novoline.module.ConfigKey;
import wtf.novoline.event.SettingChangeEvent;
import wtf.novoline.event.EventState;
import wtf.novoline.module.Modules;
import wtf.novoline.module.ModuleSettings;
import wtf.novoline.utils.hypixel.ServerUtils;
import io.netty.util.internal.ThreadLocalRandom;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.block.BlockLiquid;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import org.checkerframework.checker.nullness.qual.NonNull;
import wtf.novoline.event.PlayerMoveEvent;
import wtf.novoline.event.RunTickEvent;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.value.StringValue;
import wtf.novoline.utils.notification.NotificationType;

public final class WaterWalk extends Module {
   private static final Map MAP = new HashMap(13);
   private boolean flag;
   private int intValue;
   private int intValue2;
   @ConfigKey("mode")
   private StringValue mode = StringValue.createStringValue("Solid").computeStringValue("Solid", "Bounce", "Dolphin", "Hypixel");
   private double doubleValue;

   private boolean checkMotionUpdateEvent(MotionUpdateEvent motionUpdateEvent) {
      return this.minecraft
         .theWorld
         .getBlockState(new BlockPos(motionUpdateEvent.getX(), this.minecraft.thePlayer.getEntityBoundingBox().maxY - 1.0, motionUpdateEvent.getZ()))
         .getBlock() instanceof BlockLiquid;
   }

   public WaterWalk(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String name, String displayName) {
      super(moduleManager, moduleCategory, name, displayName);
      ModuleSettings.register(new ModuleSetting("WW_MODE", "Mode", SettingType.COMBOBOX, this, this.mode));
   }

   @EventTarget
   public void onRunTick(RunTickEvent runTickEvent) {
      this.setSuffix(this.mode.getValue());
   }

   private boolean checkAmount(double d) {
      return this.minecraft
         .theWorld
         .getBlockState(new BlockPos(this.minecraft.thePlayer.posX, d, this.minecraft.thePlayer.posZ))
         .getBlock()
         .getMaterial()
         .isLiquid();
   }

   @Override
   public void onDisable() {
      this.minecraft.thePlayer.stepHeight = 0.625F;
      this.flag = false;
      this.intValue = 0;
      this.intValue2 = 0;
   }

   public StringValue getMode() {
      return this.mode;
   }

   @EventTarget
   public void onPlayerMove(PlayerMoveEvent playerMoveEvent) {
      Speed module = Modules.SPEED.getModule();
      if (ServerUtils.isOnHypixel() && !this.minecraft.thePlayer.getMovementInput().isEnabled2() && !module.isEnabled()) {
         if (this.mode.checkText2("Solid")) {
            if (this.minecraft.thePlayer.isOnLiquid() && !this.minecraft.thePlayer.isInLiquid()) {
               playerMoveEvent.setMoveSpeed(0.16);
            }
         } else if (this.mode.checkText2("Bounce")
            && this.checkAmount(MathHelper.clamp(this.minecraft.thePlayer.posY, 1.0) - 0.001)
            && !this.checkAmount(this.minecraft.thePlayer.posY + 0.5)) {
            if (this.minecraft.thePlayer.ticksExisted % 8 == 0) {
               playerMoveEvent.setMoveSpeed(0.16);
            } else {
               playerMoveEvent.setMoveSpeed(0.16);
            }
         }
      }
   }

   @EventTarget
   public void onBlockCollision(BlockCollisionEvent blockCollisionEvent) {
      if (this.mode.checkText2("Solid")) {
         Speed module = Modules.SPEED.getModule();
         if (blockCollisionEvent.getBlock().getMaterial().isLiquid()
            && !this.minecraft.thePlayer.isInLiquid()
            && !this.minecraft.thePlayer.getMovementInput().isEnabled2()
            && this.checkAmount(blockCollisionEvent.getPos().getX(), blockCollisionEvent.getPos().getY(), blockCollisionEvent.getPos().getZ())
            && !module.isEnabled()) {
            blockCollisionEvent.setBoundingBox(new AxisAlignedBB(blockCollisionEvent.getPos(), blockCollisionEvent.getPos().add(1, 1, 1)));
         }
      }
   }

   private boolean checkAmount(double d, double d2, double d3) {
      return (Integer)this.minecraft.theWorld.getBlockState(new BlockPos(d, d2, d3)).getProperties().get(BlockLiquid.LEVEL) < 4;
   }

   @Override
   public void onEnable() {
      this.setSuffix(this.mode.getValue());
   }

   @EventTarget
   public void onMotionUpdate(MotionUpdateEvent motionUpdateEvent) {
      if (motionUpdateEvent.getEventState().equals(EventState.PRE)) {
         if (this.checkModulesArray(Modules.SPEED)) {
            return;
         }

         if (this.mode.checkText2("Hypixel")) {
            if (this.minecraft.thePlayer.isInLiquid()
               && this.checkAmount(this.minecraft.thePlayer.posX, this.minecraft.thePlayer.posY, this.minecraft.thePlayer.posZ)) {
               if (this.minecraft.thePlayer.getMovementInput().isEnabled2()) {
                  this.minecraft.thePlayer.motionY = -0.15;
               } else if (this.minecraft.thePlayer.getMovementInput().isEnabled()) {
                  this.minecraft.thePlayer.motionY = 0.0735;
               } else if (motionUpdateEvent.getY() % 1.0 < 0.6) {
                  this.minecraft.thePlayer.motionY = 0.008;
               }

               if (this.minecraft.thePlayer.isMoving()) {
                  if (this.minecraft.thePlayer.motionY < 0.0 && !this.minecraft.thePlayer.getMovementInput().isEnabled2()) {
                     this.minecraft.thePlayer.setMotionAlongMoveYaw(0.22);
                  } else {
                     this.minecraft.thePlayer.setMotionAlongMoveYaw(0.11);
                  }
               }
            }
         } else if (this.mode.checkText2("Solid")) {
            if (this.minecraft.thePlayer.getMovementInput().isEnabled2() || !this.minecraft.thePlayer.isOnLiquid() || this.minecraft.thePlayer.isInLiquid()) {
               this.intValue2 = 0;
               this.minecraft.thePlayer.stepHeight = 0.625F;
               if (!this.minecraft.thePlayer.getMovementInput().isEnabled2()
                  && this.minecraft.thePlayer.isInLiquid()
                  && (
                     this.checkAmount(this.minecraft.thePlayer.posX, this.minecraft.thePlayer.posY, this.minecraft.thePlayer.posZ)
                        || this.checkAmount(this.minecraft.thePlayer.posY - 1.0)
                        || this.checkAmount(this.minecraft.thePlayer.posY + 1.0)
                  )) {
                  this.minecraft.thePlayer.motionY = 0.11999998688698;
               }
            } else if (this.minecraft.thePlayer.fallDistance == 0.0F) {
               this.minecraft.thePlayer.stepHeight = 0.015625F;
               this.intValue2++;
               if (ServerUtils.isOnHypixel()) {
                  if (this.intValue2 == 1) {
                     motionUpdateEvent.setY(motionUpdateEvent.getY() - ThreadLocalRandom.current().nextDouble(0.015525, 0.015625));
                  } else if (this.intValue2 == 2) {
                     motionUpdateEvent.setY(motionUpdateEvent.getY() + ThreadLocalRandom.current().nextDouble(0.0149, 0.015));
                  } else if (this.intValue2 == 3) {
                     motionUpdateEvent.setY(motionUpdateEvent.getY() + ThreadLocalRandom.current().nextDouble(0.0199, 0.02));
                  } else if (this.intValue2 >= 4) {
                     motionUpdateEvent.setY(motionUpdateEvent.getY() + 0.015625);
                     this.intValue2 = 0;
                  }

                  motionUpdateEvent.setOnGround(this.minecraft.thePlayer.isVanillaGroundOffset(motionUpdateEvent.getY()));
               } else if (this.intValue2 % 2 == 0) {
                  motionUpdateEvent.setY(motionUpdateEvent.getY() - 1.0E-13);
               } else {
                  motionUpdateEvent.setY(motionUpdateEvent.getY() + 1.0E-13);
               }
            }
         } else if (this.mode.checkText2("Bounce") && this.minecraft.thePlayer.isInLiquid() && !this.minecraft.thePlayer.getMovementInput().isEnabled2()) {
            this.minecraft.thePlayer.motionY = 0.11999998688698;
         } else if (this.mode.checkText2("Dolphin") && !this.minecraft.thePlayer.getMovementInput().isEnabled2()) {
            if (this.minecraft.thePlayer.onGround || this.minecraft.thePlayer.isOnLadder()) {
               this.flag = false;
            }

            if (this.minecraft.thePlayer.motionY > 0.0 && this.flag) {
               if (this.minecraft.thePlayer.motionY <= 0.1127) {
                  this.minecraft.thePlayer.motionY *= 1.267;
               }

               this.minecraft.thePlayer.motionY += 0.05172;
            }

            if (this.minecraft.thePlayer.isInLiquid()) {
               if (!this.checkMotionUpdateEvent(motionUpdateEvent)) {
                  if (this.intValue < 3) {
                     this.minecraft.thePlayer.motionY = 0.13;
                     this.intValue++;
                     this.flag = false;
                  } else {
                     this.minecraft.thePlayer.motionY = 0.5;
                     this.intValue = 0;
                     this.flag = true;
                  }
               } else if (!this.minecraft.thePlayer.getMovementInput().isEnabled()) {
                  this.minecraft.thePlayer.motionY = 0.09;
               }
            }
         }
      }
   }

   public void setSettingChangeEvent(SettingChangeEvent settingChangeEvent) {
      if ((settingChangeEvent == null || settingChangeEvent.getSettingKey().equals("WW_MODE")) && !this.mode.checkText2("Hypixel")) {
         this.notify(
            this.getDisplayName(), "Mode was set to HYPIXEL due to unstable " + this.mode.getValue().toUpperCase() + " bypass", 3500, NotificationType.WARNING
         );
         this.mode.setValue("Hypixel");
      }
   }
}
