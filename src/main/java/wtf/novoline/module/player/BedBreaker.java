package wtf.novoline.module.player;

import wtf.novoline.event.PacketEvent;
import wtf.novoline.event.MotionUpdateEvent;
import wtf.novoline.event.EventTarget;
import wtf.novoline.module.ConfigKey;
import wtf.novoline.utils.Vec3d;
import wtf.novoline.utils.Timer;
import wtf.novoline.event.Render3DEvent;
import wtf.novoline.event.PacketDirection;
import wtf.novoline.event.EventState;
import wtf.novoline.module.Modules;
import wtf.novoline.module.ModuleSettings;
import wtf.novoline.utils.render.RenderUtils;
import wtf.novoline.utils.RotationUtils;
import com.google.common.collect.Lists;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.network.play.client.C07PacketPlayerDigging;
import net.minecraft.network.play.server.S22PacketMultiBlockChange;
import net.minecraft.network.play.server.S23PacketBlockChange;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MovingObjectPosition;
import org.checkerframework.checker.nullness.qual.NonNull;
import wtf.novoline.event.UpdateEvent;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.value.BooleanValue;
import wtf.novoline.module.value.DoubleValue;
import wtf.novoline.module.value.StringValue;

public class BedBreaker extends Module {
   private static final Map MAP = new HashMap(13);
   private BlockPos targetPos;
   private boolean canBreak;
   private List<BlockPos> list;
   @ConfigKey("esp")
   private BooleanValue esp;
   @ConfigKey("mode")
   private StringValue mode = StringValue.createStringValue("Hypixel").computeStringValue("Basic", "Hypixel", "Advanced");
   private List<BlockPos> list2;
   private float breakProgress;
   @ConfigKey("range")
   private DoubleValue range = DoubleValue.createDoubleValue(4.5).minimum(3.0).maximum(5.0);
   private Timer timer;

   private MovingObjectPosition rayTraceBlock(float[] fArray) {
      Vec3d vec3d = new Vec3d(
         this.minecraft.thePlayer.posX, this.minecraft.thePlayer.posY + this.minecraft.thePlayer.getEyeHeight(), this.minecraft.thePlayer.posZ
      );
      Vec3d vec3d2 = RotationUtils.getVectorForRotation(fArray[1], fArray[0]);
      Vec3d vec3d3 = vec3d.computeVec3d2(vec3d2.doubleValue * 5.0, vec3d2.doubleValue3 * 5.0, vec3d2.doubleValue2 * 5.0);
      return this.minecraft.theWorld.rayTraceBlocks(vec3d, vec3d3, false, false, false);
   }

   @EventTarget
   public void onPacket(PacketEvent packetEvent) {
      String string = ChestStealer.createText();
      if (packetEvent.getPacketDirection() == PacketDirection.INCOMING) {
         if (packetEvent.getPacket() instanceof S22PacketMultiBlockChange) {
            S22PacketMultiBlockChange s22PacketMultiBlockChange = (S22PacketMultiBlockChange)packetEvent.getPacket();

            for (S22PacketMultiBlockChange.BlockUpdateData blockUpdateData : s22PacketMultiBlockChange.getChangedBlocks()) {
               if (blockUpdateData.getPos().equals(this.targetPos) && blockUpdateData.getBlockState().getBlock() == Blocks.air) {
                  this.targetPos = null;
                  this.canBreak = true;
               }
            }
         } else if (packetEvent.getPacket() instanceof S23PacketBlockChange) {
            S23PacketBlockChange s23PacketBlockChange = (S23PacketBlockChange)packetEvent.getPacket();
            if (s23PacketBlockChange.getBlockPosition().equals(this.targetPos) && s23PacketBlockChange.getBlockState().getBlock() == Blocks.air) {
               this.targetPos = null;
               this.canBreak = true;
            }
         }
      }
   }

   private List<BlockPos> getNeighbours(BlockPos blockPos, BedBreakerTarget bedBreakerTarget) {
      ChestStealer.createText();
      ArrayList arrayList = Lists.newArrayList();
      arrayList.add(blockPos.add(0, 0, 1));
      arrayList.add(blockPos.add(1, 0, 0));
      arrayList.add(blockPos.add(0, 1, 0));
      arrayList.add(blockPos.add(0, 0, -1));
      arrayList.add(blockPos.add(-1, 0, 0));
      if (bedBreakerTarget == BedBreakerTarget.AIR_BLOCK) {
         arrayList.removeIf(object -> this.getBlock((BlockPos) object) == Blocks.bed);
      } else {
         arrayList.removeIf(object2 -> this.getBlock((BlockPos) object2) != Blocks.bed);
      }

      return arrayList;
   }

   private boolean anyAir(List<BlockPos> list) {
      return list.stream().anyMatch(blockPos -> this.getBlock(blockPos) == Blocks.air);
   }

   private List<BlockPos> removeAll(List<BlockPos> list, List<BlockPos> list4) {
      list.removeAll(list4);
      return list;
   }

   public List<BlockPos> getList2() {
      return this.list2;
   }

   private Block getBlock(BlockPos blockPos) {
      return this.minecraft.theWorld.getBlockState(blockPos).getBlock();
   }

   @EventTarget(1)
   public void onMotionUpdate(MotionUpdateEvent motionUpdateEvent) {
      String string = ChestStealer.createText();
      if (motionUpdateEvent.getEventState() == EventState.PRE) {
         List list = this.removeAll(this.list2, this.list);
         BlockPos blockPos = this.targetPos != null ? this.targetPos : (list.isEmpty() ? null : (BlockPos)this.sortByDistance(list).get(0));
         if (blockPos != null
            && this.minecraft.thePlayer.horizontalDistanceTo(blockPos) < this.range.getValue() + (this.targetPos != null ? 1.0 : 0.0)
            && this.minecraft.thePlayer.verticalDistanceTo(blockPos) < 2.4
            && this.timer.hasElapsed(180L)) {
            if (this.targetPos == null) {
               if (this.mode.checkText2("Basic")) {
                  this.targetPos = blockPos;
               } else if (this.mode.checkText2("Advanced")) {
                  this.aimAt(blockPos);
               } else if (this.mode.checkText2("Hypixel")) {
                  this.setBlockPos(blockPos);
               }
            } else if (this.canBreak) {
               this.continueBreaking(motionUpdateEvent, Modules.SPEEDMINE.getModule());
            }
         } else {
            if (this.breakProgress > 0.0F) {
               this.abortBreaking();
            }

            if (this.targetPos != null) {
               this.targetPos = null;
            }

            this.canBreak = true;
         }
      }
   }

   @EventTarget
   public void onRender3D(Render3DEvent render3DEvent) {
      ChestStealer.createText();
      if (this.esp.getValue()) {
         for (BlockPos blockPos2 : this.removeAll(this.without(this.list2, this.targetPos), this.list)) {
            RenderUtils.drawBlockOutline(blockPos2, Color.WHITE.getRGB());
         }

         for (BlockPos blockPos : this.list) {
            RenderUtils.drawBlockOutline(blockPos, Color.CYAN.getRGB());
         }

         if (this.targetPos != null) {
            RenderUtils.drawBlockOutline(this.targetPos, Color.ORANGE.getRGB());
         }
      }
   }

   @Override
   public void onEnable() {
      this.canBreak = true;
   }

   @EventTarget
   public void onUpdate(UpdateEvent updateEvent) {
      ChestStealer.createText();
      this.list2.removeIf(blockPos2 -> this.getBlock(blockPos2) != Blocks.bed);
      this.list.removeIf(blockPos -> this.getBlock(blockPos) != Blocks.bed);
      if (this.minecraft.thePlayer.fallDistance > 1.8) {
         this.timer.reset();
      }
   }

   private void abortBreaking() {
      this.sendPacket(new C07PacketPlayerDigging(C07PacketPlayerDigging.Action.ABORT_DESTROY_BLOCK, this.targetPos, EnumFacing.DOWN));
      this.minecraft.theWorld.sendBlockBreakProgress(this.minecraft.thePlayer.getEntityId(), this.targetPos, -1);
      this.breakProgress = 0.0F;
   }

   public List<BlockPos> getList() {
      return this.list;
   }

   private void continueBreaking(MotionUpdateEvent motionUpdateEvent, SpeedMine speedMine) {
      ChestStealer.createText();
      if (this.breakProgress == 0.0F) {
         this.sendPacket(new C07PacketPlayerDigging(C07PacketPlayerDigging.Action.START_DESTROY_BLOCK, this.targetPos, this.getFacing(this.targetPos)));
      }

      this.breakProgress = this.breakProgress + this.minecraft.playerController.calculateAmount(this.targetPos, this.minecraft.thePlayer.getHeldItem());
      this.minecraft.theWorld.sendBlockBreakProgress(this.minecraft.thePlayer.getEntityId(), this.targetPos, (int)(this.breakProgress * 10.0F - 1.0F));
      this.minecraft.thePlayer.swingItemWithoutEvent();
      if (this.breakProgress + this.minecraft.playerController.floatValue >= 1.0 && this.breakProgress < 1.0) {
         float[] fArray = RotationUtils.getRotationsToBlock(this.targetPos);
         motionUpdateEvent.setYaw(fArray[0]);
         motionUpdateEvent.setPitch(fArray[1]);
         if (speedMine.shouldIgnoreFatigueNow()) {
            motionUpdateEvent.setOnGround(true);
         }
      }

      if (this.breakProgress >= 1.0) {
         this.sendPacket(new C07PacketPlayerDigging(C07PacketPlayerDigging.Action.STOP_DESTROY_BLOCK, this.targetPos, this.getFacing(this.targetPos)));
         this.minecraft.theWorld.sendBlockBreakProgress(this.minecraft.thePlayer.getEntityId(), this.targetPos, -1);
         this.minecraft.playerController.handleBlockPos(this.targetPos, EnumFacing.DOWN);
         this.breakProgress = 0.0F;
         this.canBreak = false;
      }
   }

   public BedBreaker(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String name, String displayName) {
      super(moduleManager, moduleCategory, name, displayName);
      this.esp = BooleanValue.createBooleanValue(true);
      this.list2 = new ArrayList();
      this.list = new ArrayList();
      this.timer = new Timer();
      ModuleSettings.register(new ModuleSetting("BB_MODE", "Mode", SettingType.COMBOBOX, this, this.mode));
      ModuleSettings.register(new ModuleSetting("BB_RANGE", "Range", SettingType.SLIDER, this, this.range, 0.1));
   }

   public List<BlockPos> sortByDistance(List<BlockPos> list) {
      return (List<BlockPos>)list.stream().sorted(Comparator.comparing(blockPos -> this.minecraft.thePlayer.distanceTo(blockPos))).collect(Collectors.toList());
   }

   public float getBreakProgress() {
      return this.breakProgress;
   }

   private EnumFacing getFacing(BlockPos blockPos) {
      return Block.createEnumFacing(blockPos);
   }

   @Override
   public void onDisable() {
      String string = ChestStealer.createText();
      if (this.breakProgress > 0.0F) {
         this.abortBreaking();
      }

      if (this.targetPos != null) {
         this.targetPos = null;
      }
   }

   private void aimAt(BlockPos blockPos) {
      MovingObjectPosition movingObjectPosition = this.rayTraceBlock(RotationUtils.getRotationsToBlockFace(blockPos));
      if (movingObjectPosition != null) {
         this.targetPos = movingObjectPosition.getBlockPos();
      }
   }

   private List<BlockPos> without(List<BlockPos> list, BlockPos blockPos2) {
      return (List<BlockPos>)list.stream().filter(blockPos -> {
         String string = ChestStealer.createText();
         return !blockPos.equals(blockPos2);
      }).collect(Collectors.toList());
   }

   private void setBlockPos(BlockPos blockPos) {
      String string = ChestStealer.createText();
      if (this.anyAir(this.getNeighbours(blockPos, BedBreakerTarget.AIR_BLOCK))) {
         this.targetPos = blockPos;
      } else {
         List list = this.getNeighbours(blockPos, BedBreakerTarget.BED_PART);
         if (!list.isEmpty() && this.anyAir(this.getNeighbours((BlockPos)list.get(0), BedBreakerTarget.AIR_BLOCK))) {
            this.targetPos = (BlockPos)list.get(0);
         } else {
            this.targetPos = (BlockPos)this.sortByDistance(this.getNeighbours(blockPos, BedBreakerTarget.AIR_BLOCK)).get(0);
         }
      }
   }
}
