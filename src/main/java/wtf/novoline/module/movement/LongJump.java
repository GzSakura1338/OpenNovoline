package wtf.novoline.module.movement;

import wtf.novoline.event.BlockCollisionEvent;
import wtf.novoline.event.PlaySoundEvent;
import wtf.novoline.event.PacketEvent;
import wtf.novoline.event.MotionUpdateEvent;
import wtf.novoline.event.MoveInputEvent;
import wtf.novoline.event.EventTarget;
import wtf.novoline.module.ConfigKey;
import wtf.novoline.utils.Stopwatch;
import wtf.novoline.utils.render.Colors;
import wtf.novoline.event.Render2DEvent;
import wtf.novoline.event.PacketDirection;
import wtf.novoline.event.EventState;
import wtf.novoline.module.Modules;
import wtf.novoline.utils.TaskTiming;
import wtf.novoline.utils.task.LongJumpResetTask;
import wtf.novoline.module.ModuleSettings;
import wtf.novoline.utils.render.RenderUtils;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.network.play.client.C0BPacketEntityAction;
import net.minecraft.network.play.server.S08PacketPlayerPosLook;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import net.minecraft.potion.Potion;
import net.minecraft.util.AxisAlignedBB;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.lwjgl.opengl.GL11;
import wtf.novoline.event.RunTickEvent;
import wtf.novoline.event.UpdateEvent;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.exploits.Disabler;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.value.BooleanValue;

public class LongJump extends Module {
   private static final Map MAP = new HashMap(13);
   private Disabler disabler;
   private boolean launched;
   @ConfigKey("autism")
   private BooleanValue autism;
   private float jumpYaw;
   private int boostJumps;
   @ConfigKey("view-bobbing")
   private BooleanValue viewBobbing;
   private boolean flag2;
   private double startY;
   private boolean falling;
   @ConfigKey("visual-airwalk")
   private BooleanValue visualAirwalk = BooleanValue.createBooleanValue(false);
   private int velocityCountdown;
   private boolean boostJumpsDone;
   @ConfigKey("auto-disable")
   private BooleanValue autoDisable = BooleanValue.createBooleanValue(true);
   private boolean readyToLaunch;
   private boolean sprintStarted;
   private Stopwatch stopwatch;

   @Override
   public void onEnable() {
      this.disabler = Modules.DISABLER.getModule();
      this.stopwatch.reset();
      this.setSuffix("Hypixel");
      if (this.disabler.isEnabled() && this.disabler.isEnabled2()) {
         this.jumpYaw = this.minecraft.thePlayer.rotationYaw;
         this.startY = this.minecraft.thePlayer.posY;
         this.velocityCountdown = 0;
         this.boostJumps = 0;
         this.launched = false;
         this.flag2 = false;
         this.falling = false;
         this.readyToLaunch = false;
         this.boostJumpsDone = true;
         if (this.minecraft.thePlayer.isMoving() && this.minecraft.thePlayer.onGround) {
            this.sendPacketSilently(new C0BPacketEntityAction(this.minecraft.thePlayer, C0BPacketEntityAction.Action.START_SPRINTING));
            this.sprintStarted = true;
         } else {
            this.disableWithWarning("To turn on the module you should move and be on the ground", 4000);
         }
      } else {
         this.disableWithWarning("You need to enabled Disabler module and Ping Spoof option in it to use HYPIXEL mode", 4000);
      }
   }

   @EventTarget
   public void onPlaySound(PlaySoundEvent playSoundEvent) {
      this.setPlaySoundEvent(playSoundEvent);
   }

   private void setBlockCollisionEvent2(BlockCollisionEvent blockCollisionEvent) {
      if (this.minecraft.thePlayer != null
         && !(this.minecraft.thePlayer.posY > this.startY + 1)
         && !this.launched
         && this.autism.getValue()) {
         if (blockCollisionEvent.getPos().getY() == this.startY - 1) {
            blockCollisionEvent.setBoundingBox(new AxisAlignedBB(blockCollisionEvent.getPos(), blockCollisionEvent.getPos().add(1, 1, 1)));
         }
      }
   }

   private void setUpdateEvent2(UpdateEvent updateEvent) {
      if (this.minecraft.thePlayer.motionY < 0 && !this.boostJumpsDone) {
         this.falling = true;
      }

      if (this.falling && this.velocityCountdown > 0) {
         this.velocityCountdown--;
      }
   }

   public LongJump(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String name, String displayName) {
      super(moduleManager, moduleCategory, name, displayName);
      this.autism = BooleanValue.createBooleanValue(true);
      this.viewBobbing = BooleanValue.createBooleanValue(false);
      this.stopwatch = new Stopwatch();
      ModuleSettings.register(new ModuleSetting("LJ_FEATURES", "FEATURES", SettingType.SEPARATOR, this));
      ModuleSettings.register(new ModuleSetting("LJ_AUTISM", "Autism", SettingType.CHECKBOX, this, this.autism));
      ModuleSettings.register(new ModuleSetting("LJ_VISUAL_AIRWALK", "Airwalk", SettingType.CHECKBOX, this, this.visualAirwalk));
      ModuleSettings.register(
         new ModuleSetting(
            "LJ_VIEW_BOBBING", "View Bobbing", SettingType.CHECKBOX, this, this.viewBobbing, () -> this.autism.getValue() || this.visualAirwalk.getValue()
         )
      );
      ModuleSettings.register(new ModuleSetting("LJ_AUTO_DISABLE", "Auto Disable", SettingType.CHECKBOX, this, this.autoDisable));
   }

   private void setMotionUpdateEvent(MotionUpdateEvent motionUpdateEvent) {
      if (motionUpdateEvent.getEventState() == EventState.PRE) {
         if (this.boostJumps < this.getJumpBoostTicks() && this.minecraft.thePlayer.onGround) {
            this.minecraft.thePlayer.motionY = 0.42F;
            motionUpdateEvent.setOnGround(false);
            this.boostJumps++;
            if (this.boostJumps == this.getJumpBoostTicks()) {
               this.boostJumpsDone = false;
            }
         }

         if (this.minecraft.thePlayer.onGround && this.readyToLaunch) {
            if (!this.launched && !this.minecraft.thePlayer.getBlockUnderFeet().getMaterial().isSolid()) {
               this.placeStoneBelow.run();
               this.minecraft.thePlayer.motionY = 0.42F;
               this.minecraft.thePlayer.setMotionTowardsYaw(0.54, this.jumpYaw);
               this.launched = true;
            } else {
               this.disableConflicting(this.getClass());
            }
         } else if (this.boostJumpsDone) {
            this.minecraft.thePlayer.setMotionAlongMoveYaw(0.0);
         } else if (this.minecraft.thePlayer.onGround) {
            this.minecraft.thePlayer.motionY = 0.42F;
            this.minecraft
               .thePlayer
               .setMotionTowardsYaw(
                  this.minecraft.thePlayer.getBaseMoveSpeed(true, 0.13) * 1.8,
                  this.jumpYaw = this.minecraft.thePlayer.rotationYaw
               );
            motionUpdateEvent.setOnGround(false);
         } else if (this.minecraft.thePlayer.offGroundTicks == 2) {
            if (!this.launched) {
               motionUpdateEvent.setOnGround(this.readyToLaunch = true);
               if (this.disabler.isEnabled() && this.disabler.isEnabled2()) {
                  this.disabler.setNumber(0);
               }
            }
         } else if (this.velocityCountdown == 19) {
            this.minecraft.thePlayer.motionY = 0.333125;
            this.minecraft.thePlayer.multiplyMotion(1.18);
            this.minecraft.thePlayer.fallDistance = 0;
         } else if (this.velocityCountdown == 18) {
            this.minecraft.thePlayer.motionY = 0.42F;
         } else if (this.launched) {
            if (this.minecraft.thePlayer.offGroundTicks == 1) {
               this.minecraft.thePlayer.motionY = this.minecraft.thePlayer.motionY
                  + (this.minecraft.thePlayer.isPotionActive(Potion.moveSpeed) ? 0 : 0.084);
            } else if (this.minecraft.thePlayer.motionY > 0) {
               this.minecraft.thePlayer.motionY = this.minecraft.thePlayer.motionY + 0.028;
            }
         } else if (this.minecraft.thePlayer.offGroundTicks > 5 && this.minecraft.thePlayer.motionY > 0) {
            this.minecraft.thePlayer.motionY = this.minecraft.thePlayer.motionY + 0.028;
         }

         if (!this.boostJumpsDone && this.minecraft.thePlayer.offGroundTicks > 2) {
            this.minecraft.thePlayer.multiplyMotion(1.004);
         }

         if ((this.boostJumpsDone || this.launched || this.visualAirwalk.getValue()) && motionUpdateEvent.getY() > this.startY) {
            this.minecraft.getRenderViewEntity().posY = this.startY;
            this.minecraft.thePlayer.cameraYaw = this.viewBobbing.getValue()
               ? this.minecraft.thePlayer.getClampedSpeedRatio(this.minecraft.thePlayer.getHorizontalMovement())
               : 0;
            this.minecraft.thePlayer.cameraPitch = 0;
         }
      }
   }

   public static Minecraft minecraftOf(LongJump longJump) {
      return longJump.minecraft;
   }

   @EventTarget
   public void onRender2D(Render2DEvent render2DEvent) {
      this.setRender2DEvent2(render2DEvent);
   }

   private void setMoveInputEvent(MoveInputEvent moveInputEvent) {
      if (this.boostJumpsDone) {
         moveInputEvent.setCancelled(true);
      }
   }

   @EventTarget
   public void onPacket(PacketEvent packetEvent) {
      this.setPacketEvent(packetEvent);
   }

   @EventTarget
   public void onMoveInput(MoveInputEvent moveInputEvent) {
      this.setMoveInputEvent(moveInputEvent);
   }

   @EventTarget
   public void onRunTick(RunTickEvent runTickEvent) {
      this.setSuffix("Hypixel");
   }

   private void setRender2DEvent2(Render2DEvent render2DEvent) {
      if (this.boostJumpsDone) {
         int scaledWidth = render2DEvent.getScaledResolution().getScaledWidth();
         int scaledHeight = render2DEvent.getScaledResolution().getScaledHeight();
         double d = scaledWidth / 2;
         double d2 = scaledHeight / 2 + 20;
         double d3 = 100.0;
         double d4 = 6.0;
         long l = 36L + 12L * (this.getJumpBoostTicks() - 4);
         double d5 = this.stopwatch.progress(l * 50L, d3);
         d -= d3 / 2.0;
         d2 -= d4 / 2.0;
         RenderUtils.drawRect(d - 1.0, d2 - 1.0, d + d3 + 1.0, d2 + d4 + 1.0, Colors.withAlpha(Colors.BLACK.getColor(), 150));
         int n = 0;

         for (double d6 = d; d6 < d + d5; d6 += 0.5) {
            RenderUtils.drawRect(d6, d2, d6 + 0.5, d2 + d4, Colors.withAlpha(Colors.getHudColor((long)n), 150));
            n -= 15;
         }

         d += d3 / 2.0 - 5.0;
         d2++;
         GL11.glPushMatrix();
         GL11.glTranslated(d, d2, 0.0);
         GL11.glScaled(0.5, 0.5, 0.0);
         GL11.glTranslated(-d, -d2, 0.0);
         this.minecraft.standardGalacticFontRenderer.drawStringWithShadow(String.format("%.2f", d5) + "%", (float)d, (float)d2, 16777215);
         GL11.glPopMatrix();
      }
   }

   private int getJumpBoostTicks() {
      int n = this.minecraft.thePlayer.calculateNumber(Potion.jump);
      int n2 = 3;
      if (n == 1) {
         n2 = 4;
      } else if (n == 2) {
         n2 = 5;
      } else if (n == 3) {
         n2 = 5;
      } else if (n == 4) {
         n2 = 6;
      } else if (n > 4) {
         n2 = 3 + n;
      }

      return n2 + 1;
   }

   private void setPacketEvent(PacketEvent packetEvent) {
      if (packetEvent.getPacketDirection() == PacketDirection.INCOMING) {
         if (packetEvent.getPacket() instanceof S12PacketEntityVelocity) {
            S12PacketEntityVelocity s12PacketEntityVelocity = (S12PacketEntityVelocity)packetEvent.getPacket();
            if (s12PacketEntityVelocity.getEntityID() == this.minecraft.thePlayer.getEntityId()) {
               packetEvent.setCancelled(true);
               if (!this.launched) {
                  this.velocityCountdown = 20;
               }
            }
         } else if (packetEvent.getPacket() instanceof S08PacketPlayerPosLook) {
            this.disableConflicting(this.getClass());
         }
      }
   }

   @Override
   public void onDisable() {
      if (this.sprintStarted) {
         this.sendPacketSilently(new C0BPacketEntityAction(this.minecraft.thePlayer, C0BPacketEntityAction.Action.STOP_SPRINTING));
         if (this.minecraft.thePlayer.onGround) {
            this.novoline.getTaskScheduler().schedule(new LongJumpResetTask(this, 40, TaskTiming.UPDATE));
         }

         this.sprintStarted = false;
      }
   }

   @EventTarget
   public void onMotionUpdate(MotionUpdateEvent motionUpdateEvent) {
      this.setMotionUpdateEvent(motionUpdateEvent);
   }

   private void setPlaySoundEvent(PlaySoundEvent playSoundEvent) {
      if (playSoundEvent.getSoundName().equals(this.fallSoundName)) {
         playSoundEvent.setCancelled(true);
      }
   }

   @EventTarget
   public void onUpdate(UpdateEvent updateEvent) {
      this.setUpdateEvent2(updateEvent);
   }

   @EventTarget
   public void onBlockCollision(BlockCollisionEvent blockCollisionEvent) {
      this.setBlockCollisionEvent2(blockCollisionEvent);
   }
}
