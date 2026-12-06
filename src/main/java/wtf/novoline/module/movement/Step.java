package wtf.novoline.module.movement;

import wtf.novoline.event.BlockCollisionEvent;
import wtf.novoline.event.StepEvent;
import wtf.novoline.event.MotionUpdateEvent;
import wtf.novoline.event.EventTarget;
import wtf.novoline.module.ConfigKey;
import wtf.novoline.utils.Timer;
import wtf.novoline.event.SettingChangeEvent;
import wtf.novoline.event.Render3DEvent;
import wtf.novoline.event.EventState;
import wtf.novoline.event.StepStage;
import wtf.novoline.module.Modules;
import wtf.novoline.module.ModuleSettings;
import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C03PacketPlayer;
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
import wtf.novoline.module.value.FloatValue;
import wtf.novoline.module.value.StringValue;
import wtf.novoline.utils.notification.NotificationType;

public class Step extends Module {
   private static final Map MAP = new HashMap(13);
   public double doubleValue;
   public double doubleValue2;
   @ConfigKey("timer-speed")
   private FloatValue timerSpeed;
   private Timer timer;
   private List<Double> oneBlockOffsets = Lists.<Double>newArrayList((double)0.42F, 0.7531999805212);
   private int ticksSinceStep;
   private List<Double> twoBlockOffsets;
   @ConfigKey("height")
   private FloatValue height;
   public double doubleValue3;
   private List<Double> oneAndHalfBlockOffsets = Lists.<Double>newArrayList((double)0.42F, 0.7531999805212, 1.00133597911214, 1.084, 1.006);
   private List<Double> twoAndHalfBlockOffsets;
   private List<Packet> pendingPackets;
   @ConfigKey("mode")
   private StringValue mode;
   private boolean motionStepping;

   @EventTarget
   public void onMotionUpdate(MotionUpdateEvent motionUpdateEvent) {
      if (motionUpdateEvent.getEventState() == EventState.PRE) {
         this.minecraft.thePlayer.stepHeight = 0.625F;
         if (this.checkModulesArray(Modules.SPEED, Modules.SCAFFOLD, Modules.LONGJUMP, Modules.FLY)
            || this.minecraft.thePlayer.getMovementInput().isEnabled()
            || !this.minecraft.thePlayer.onGround) {
            return;
         }

         if (this.mode.checkText2("Motion")) {
            double d = this.minecraft.thePlayer.posX;
            double d2 = MathHelper.floor_double(this.minecraft.thePlayer.posY);
            double d3 = this.minecraft.thePlayer.posZ;
            double d4 = -MathHelper.calculateAmount(Math.toRadians(this.minecraft.thePlayer.getMoveYaw()));
            double d5 = MathHelper.calculateAmount2(Math.toRadians(this.minecraft.thePlayer.getMoveYaw()));
            double d6 = 0.5;
            Block block = this.minecraft.theWorld.getBlockState(new BlockPos(d + d4 * d6, d2 + 2.0, d3 + d5 * d6)).getBlock();
            Block block2 = this.minecraft.theWorld.getBlockState(new BlockPos(d + d4 * d6, d2 + 1.0, d3 + d5 * d6)).getBlock();
            Block block3 = this.minecraft.theWorld.getBlockState(new BlockPos(d + d4 * d6, d2, d3 + d5 * d6)).getBlock();
            boolean flag2 = block == Blocks.air || block.getMaterial().isLiquid();
            boolean flag = block2 == Blocks.snow_layer ? block2.getAmount() == 0.125 : block2 == Blocks.air || block2.getMaterial().isLiquid();
            boolean enabled = block3.isEnabled();
            boolean flag5 = flag2 && flag && enabled;
            if (this.minecraft.thePlayer.isCollidedHorizontally && this.minecraft.thePlayer.onGround && flag5) {
               this.minecraft.thePlayer.motionY = 0.42F;
               this.motionStepping = true;
            } else if (this.minecraft.thePlayer.onGround || !this.minecraft.thePlayer.isMoving()) {
               this.motionStepping = false;
            }

            if (this.motionStepping) {
               this.minecraft.thePlayer.cameraPitch = 0.0F;
               this.minecraft.thePlayer.cameraYaw = 0.0F;
               if (this.minecraft.thePlayer.offGroundTicks > 2 && this.minecraft.thePlayer.offGroundTicks < 7) {
                  this.minecraft.thePlayer.motionY = 0.0;
               }

               if (this.minecraft.thePlayer.offGroundTicks == 4) {
                  motionUpdateEvent.setY(d2 + 0.166109260938216);
               } else if (this.minecraft.thePlayer.offGroundTicks == 5) {
                  motionUpdateEvent.setY(d2 + 0.249187078744683);
               } else if (this.minecraft.thePlayer.offGroundTicks == 6) {
                  motionUpdateEvent.setY(d2 + 0.170783338727846);
               } else if (this.minecraft.thePlayer.offGroundTicks == 7) {
                  motionUpdateEvent.setY(d2 + 0.015547670490035);
               }
            }
         } else {
            this.minecraft.thePlayer.stepHeight = this.height.getValue();
            this.ticksSinceStep++;
            if (this.mode.checkText2("Hypixel")) {
               if (this.ticksSinceStep == 1) {
                  this.pendingPackets.add(motionUpdateEvent.toPacket());
                  motionUpdateEvent.setCancelled(true);
               } else if (this.ticksSinceStep == 2) {
                  this.pendingPackets.forEach(this::sendPacket);
                  this.pendingPackets.clear();
                  this.minecraft.timer.timerSpeed = 0.6F;
               } else if (this.ticksSinceStep == 3) {
                  this.minecraft.timer.timerSpeed = 1.0F;
               }
            } else if (this.ticksSinceStep == 2) {
               this.minecraft.timer.timerSpeed = 1.0F;
            }
         }
      }
   }

   @Override
   public void onDisable() {
      if (!this.pendingPackets.isEmpty()) {
         this.pendingPackets.forEach(this::sendPacket);
         this.pendingPackets.clear();
      }

      this.minecraft.timer.timerSpeed = 1.0F;
      this.minecraft.thePlayer.stepHeight = 0.625F;
      this.motionStepping = false;
   }

   public void setSettingChangeEvent(SettingChangeEvent settingChangeEvent) {
      if ((settingChangeEvent == null || settingChangeEvent.getSettingKey().equals("STEP_MODE")) && (this.mode.checkText2("Packet") || this.mode.checkText2("Motion"))) {
         this.notify(
            this.getDisplayName(), "Mode was set to HYPIXEL due to unstable " + this.mode.getValue().toUpperCase() + " bypass", 3500, NotificationType.WARNING
         );
         this.mode.setValue("Hypixel");
      }
   }

   public FloatValue getHeight() {
      return this.height;
   }

   @EventTarget
   public void onStep(StepEvent stepEvent) {
      if (stepEvent.getStepStage() == StepStage.CONFIRM) {
         if (this.checkModulesArray(Modules.SPEED, Modules.SCAFFOLD, Modules.LONGJUMP, Modules.FLY)
            || this.minecraft.thePlayer.getMovementInput().isEnabled()
            || !this.minecraft.thePlayer.onGround) {
            return;
         }

         double d = this.minecraft.thePlayer.posX;
         double d2 = this.minecraft.thePlayer.posY;
         double d3 = this.minecraft.thePlayer.posZ;
         double d4 = this.minecraft.thePlayer.getEntityBoundingBox().minY - d2;
         if (this.mode.checkText2("Hypixel")) {
            if (d4 == 1.0) {
               this.minecraft.timer.timerSpeed = 0.18F;
               this.ticksSinceStep = 0;
               double d5 = -MathHelper.calculateAmount(Math.toRadians(this.minecraft.thePlayer.getMoveYaw()));
               double d6 = MathHelper.calculateAmount2(Math.toRadians(this.minecraft.thePlayer.getMoveYaw()));
               this.pendingPackets.add(new C03PacketPlayer.C04PacketPlayerPosition(d - d5 * 0.28, d2 + 0.42F, d3 - d6 * 0.28, false));
               this.pendingPackets.add(new C03PacketPlayer.C04PacketPlayerPosition(d - d5 * 0.12, d2 + 0.7531999805212, d3 - d6 * 0.12, false));
               this.pendingPackets.add(new C03PacketPlayer.C04PacketPlayerPosition(d + d5 * 0.04, d2 + 1.001335979112147, d3 + d6 * 0.04, false));
               this.pendingPackets.add(new C03PacketPlayer.C04PacketPlayerPosition(d + d5 * 0.2, d2 + 1.0, d3 + d6 * 0.2, true));
            }
         } else if (this.mode.checkText2("Packet") && d4 > 0.625 && d4 <= 2.5) {
            this.minecraft.timer.timerSpeed = (float)(this.timerSpeed.getValue().floatValue() * (1.0 - 0.15 * d4 / 0.5)) + 0.075F;
            this.ticksSinceStep = 0;
            if (d4 == 1.5) {
               this.oneAndHalfBlockOffsets.forEach(doubleValue -> this.sendPacket(new C03PacketPlayer.C04PacketPlayerPosition(d, d2 + doubleValue, d3, false)));
            } else if (d4 == 2.0) {
               this.twoBlockOffsets.forEach(doubleValue5 -> this.sendPacket(new C03PacketPlayer.C04PacketPlayerPosition(d, d2 + doubleValue5, d3, false)));
            } else if (d4 == 2.5) {
               this.twoAndHalfBlockOffsets.forEach(doubleValue6 -> this.sendPacket(new C03PacketPlayer.C04PacketPlayerPosition(d, d2 + doubleValue6, d3, false)));
            } else if (d4 > 0.625) {
               double d7 = (Double)this.oneBlockOffsets.get(0);
               double d8 = (Double)this.oneBlockOffsets.get(1);
               d7 *= d4;
               d8 *= d4;
               if (d7 > 0.425) {
                  d7 = 0.425F;
               }

               if (d7 > 0.78) {
                  d7 = 0.78F;
               }

               this.sendPacket(new C03PacketPlayer.C04PacketPlayerPosition(d, d2 + d7, d3, false));
               this.sendPacket(new C03PacketPlayer.C04PacketPlayerPosition(d, d2 + d8, d3, false));
            }
         }
      }
   }

   @EventTarget
   public void onRender3D(Render3DEvent render3DEvent) {
   }

   public boolean isMotionStepping() {
      return this.isEnabled() && this.mode.checkText2("Motion") && this.motionStepping;
   }

   @EventTarget
   public void onRunTick(RunTickEvent runTickEvent) {
      this.setSuffix(this.mode.getValue());
   }

   @Override
   public void onEnable() {
      this.setSuffix(this.mode.getValue());
   }

   public Step(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String displayName) {
      super(moduleManager, moduleCategory, displayName);
      this.twoBlockOffsets = Lists.<Double>newArrayList((double)0.425F, 0.821, 0.699, 0.599, 1.022, 1.372, 1.652, 1.869);
      this.twoAndHalfBlockOffsets = Lists.<Double>newArrayList((double)0.425F, 0.821, 0.699, 0.599, 1.022, 1.372, 1.652, 1.869, 2.019, 1.907);
      this.mode = StringValue.createStringValue("Motion").computeStringValue("Packet", "Motion", "Hypixel");
      this.height = FloatValue.createFloatValue(1.5F).minimum(1.0F).maximum(2.5F);
      this.timerSpeed = FloatValue.createFloatValue(0.6F).minimum(0.1F).maximum(1.0F);
      this.pendingPackets = new ArrayList();
      this.timer = new Timer();
      ModuleSettings.register(new ModuleSetting("STEP_MODE", "Mode", SettingType.COMBOBOX, this, this.mode));
      ModuleSettings.register(
         new ModuleSetting("STEP_HEIGHT", "Height", SettingType.SLIDER, this, this.height, 0.5, (Supplier<Boolean>)(() -> this.mode.checkText2("Packet")))
      );
      ModuleSettings.register(
         new ModuleSetting(
            "STEP_TIMER_SPEED", "Timer Speed", SettingType.SLIDER, this, this.timerSpeed, 0.05F, (Supplier<Boolean>)(() -> this.mode.checkText2("Packet"))
         )
      );
   }

   @EventTarget
   public void onPlayerMove(PlayerMoveEvent playerMoveEvent) {
   }

   @EventTarget
   public void onBlockCollision(BlockCollisionEvent blockCollisionEvent) {
   }
}
