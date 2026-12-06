package wtf.novoline.module.visuals;

import wtf.novoline.event.PacketEvent;
import wtf.novoline.event.MotionUpdateEvent;
import wtf.novoline.event.EventTarget;
import wtf.novoline.module.ConfigKey;
import wtf.novoline.utils.Timer;
import wtf.novoline.utils.render.Colors;
import wtf.novoline.event.SettingChangeEvent;
import wtf.novoline.event.Render3DEvent;
import wtf.novoline.event.PacketDirection;
import wtf.novoline.event.EventState;
import wtf.novoline.module.ModuleSettings;
import wtf.novoline.utils.render.RenderUtils;
import wtf.novoline.utils.RotationUtils;
import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.block.BlockOre;
import net.minecraft.block.BlockRedstoneOre;
import net.minecraft.init.Blocks;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C07PacketPlayerDigging;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.network.play.server.S23PacketBlockChange;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import org.checkerframework.checker.nullness.qual.NonNull;
import wtf.novoline.event.RunTickEvent;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.value.BooleanValue;
import wtf.novoline.module.value.IntegerValue;
import wtf.novoline.module.value.StringValue;
import wtf.novoline.module.value.MultiSelectValue;

public final class XRay extends Module {
   private static final Map MAP = new HashMap(13);
   @ConfigKey("tracers-filter")
   private final MultiSelectValue tracersFilter;
   private int goldColor;
   private int appliedOpacity;
   @ConfigKey("chunk-update")
   private final BooleanValue chunkUpdate;
   private Timer chunkReloadTimer;
   private int diamondColor;
   private List<BlockPos> oreBlocks;
   private Timer timer2;
   @ConfigKey("tracers")
   private final BooleanValue tracers;
   private int lapisColor;
   @ConfigKey("mode")
   private final StringValue mode;
   private List<Integer> visibleBlockIds = Lists.<Integer>newArrayList(
      10, 11, 8, 9, 14, 15, 16, 21, 41, 42, 46, 48, 52, 56, 57, 61, 62, 73, 74, 84, 89, 103, 116, 117, 118, 120, 129, 133, 137, 145, 152, 153, 154
   );
   private int coalColor;
   private BlockPos digPos;
   @ConfigKey("delay")
   private IntegerValue delay;
   @ConfigKey("distance")
   private final IntegerValue distance;
   @ConfigKey("esp")
   private final BooleanValue esp;
   private int emeraldColor;
   private List<Packet> pendingPackets;
   @ConfigKey("opacity")
   private final IntegerValue opacity;
   @ConfigKey("esp-filter")
   private final MultiSelectValue espFilter;
   private List<BlockPos> probedBlocks;
   private int redstoneColor;
   private int ironColor;

   @Override
   public void onDisable() {
      this.minecraft.renderGlobal.loadRenderers();
      this.oreBlocks.clear();
      this.probedBlocks.clear();
      this.pendingPackets.clear();
   }

   public int getDistance() {
      return this.distance.getValue();
   }

   public IntegerValue getOpacity() {
      return this.opacity;
   }

   @EventTarget
   public void onRunTick(RunTickEvent runTickEvent) {
      if (this.minecraft.theWorld != null && this.chunkUpdate.getValue() && this.chunkReloadTimer.hasElapsed(this.delay.getValue().intValue())) {
         this.minecraft.renderGlobal.loadRenderers();
         this.chunkReloadTimer.reset();
      }
   }

   public boolean isEnabled2() {
      return this.esp.getValue();
   }

   @EventTarget
   public void onSettingChange(SettingChangeEvent settingChangeEvent) {
      if (settingChangeEvent.getSettingKey().equals("XRAY_ESP") || settingChangeEvent.getSettingKey().equals("XRAY_TRACERS")) {
         this.minecraft.renderGlobal.loadRenderers();
      } else if (settingChangeEvent.getSettingKey().equals("XRAY_OPACITY") && this.appliedOpacity != this.opacity.getValue()) {
         this.minecraft.renderGlobal.loadRenderers();
         this.appliedOpacity = this.opacity.getValue();
      }
   }

   @EventTarget
   public void onMotionUpdate(MotionUpdateEvent motionUpdateEvent) {
      if (motionUpdateEvent.getEventState() == EventState.PRE && this.digPos != null) {
         double d = -MathHelper.calculateAmount(Math.toRadians(this.minecraft.thePlayer.rotationYaw));
         double d2 = MathHelper.calculateAmount2(Math.toRadians(this.minecraft.thePlayer.rotationYaw));
         double d3 = 2.0;

         for (int i = -6; i < 7; i++) {
            for (int j = -6; j < 7; j++) {
               if (i % 2 == 0 && j % 2 != 0) {
                  BlockPos blockPos2 = this.digPos;
                  double d4 = blockPos2.getX() + d * d3;
                  double d5 = blockPos2.getY();
                  double d6 = blockPos2.getZ() + d2 * d3;
                  if (this.minecraft.thePlayer.rotationPitch < -60.0F || this.minecraft.thePlayer.rotationPitch > 60.0F) {
                     blockPos2 = new BlockPos(d4 + i, d5, d6 + j);
                  } else if (this.minecraft.thePlayer.getHorizontalFacing().getFrontOffsetX() == 0) {
                     blockPos2 = new BlockPos(d4 + i, d5 + j, d6);
                  } else {
                     blockPos2 = new BlockPos(d4, d5 + j, d6 + i);
                  }

                  if (!this.probedBlocks.contains(blockPos2)
                     && this.minecraft.theWorld.getBlockState(blockPos2).getBlock().isEnabled()
                     && this.minecraft.thePlayer.distanceBetween(this.digPos, blockPos2) > 2.0) {
                     EnumFacing enumFacing = Block.createEnumFacing(blockPos2);
                     float[] fArray = RotationUtils.getHitVecOffset(blockPos2, enumFacing);
                     this.pendingPackets
                        .add(new C08PacketPlayerBlockPlacement(blockPos2, enumFacing.getIndex(), this.minecraft.thePlayer.getHeldItem(), fArray[0], fArray[1], fArray[2]));
                     this.probedBlocks.add(blockPos2);
                  }
               }
            }
         }

         this.probedBlocks.removeIf(blockPos -> this.minecraft.thePlayer.distanceTo(blockPos) > 8.0);
         this.digPos = null;
      }
   }

   @EventTarget
   public void onRender3D(Render3DEvent render3DEvent) {
      if (this.esp.getValue()) {
         for (BlockPos blockPos : this.oreBlocks) {
            if (this.minecraft.thePlayer.horizontalDistanceTo((double)blockPos.getX(), (double)blockPos.getZ()) <= this.distance.getValue().intValue()) {
               Block block = this.minecraft.theWorld.getBlockState(blockPos).getBlock();
               if (this.esp.getValue()) {
                  boolean flag = block == Blocks.diamond_ore && this.espFilter.contains("Diamond");
                  boolean flag2 = block == Blocks.iron_ore && this.espFilter.contains("Iron");
                  boolean flag3 = block == Blocks.lapis_ore && this.espFilter.contains("Lapis");
                  boolean flag4 = block == Blocks.redstone_ore && this.espFilter.contains("Redstone");
                  boolean flag5 = block == Blocks.coal_ore && this.espFilter.contains("Coal");
                  boolean flag6 = block == Blocks.emerald_ore && this.espFilter.contains("Emerald");
                  boolean flag7 = block == Blocks.gold_ore && this.espFilter.contains("Gold");
                  if (flag) {
                     RenderUtils.drawBlockOutline(blockPos, this.diamondColor);
                  } else if (flag2) {
                     RenderUtils.drawBlockOutline(blockPos, this.ironColor);
                  } else if (flag3) {
                     RenderUtils.drawBlockOutline(blockPos, this.lapisColor);
                  } else if (flag4) {
                     RenderUtils.drawBlockOutline(blockPos, this.redstoneColor);
                  } else if (flag5) {
                     RenderUtils.drawBlockOutline(blockPos, this.coalColor);
                  } else if (flag6) {
                     RenderUtils.drawBlockOutline(blockPos, this.emeraldColor);
                  } else if (flag7) {
                     RenderUtils.drawBlockOutline(blockPos, this.goldColor);
                  }
               }

               if (this.tracers.getValue()) {
                  boolean flag8 = block == Blocks.diamond_ore && this.tracersFilter.contains("Diamond");
                  boolean flag9 = block == Blocks.iron_ore && this.tracersFilter.contains("Iron");
                  boolean flag10 = block == Blocks.lapis_ore && this.tracersFilter.contains("Lapis");
                  boolean flag11 = block == Blocks.redstone_ore && this.tracersFilter.contains("Redstone");
                  boolean flag12 = block == Blocks.coal_ore && this.tracersFilter.contains("Coal");
                  boolean flag13 = block == Blocks.emerald_ore && this.tracersFilter.contains("Emerald");
                  boolean flag14 = block == Blocks.gold_ore && this.tracersFilter.contains("Gold");
                  if (flag8) {
                     RenderUtils.drawBlockTracer(blockPos, this.diamondColor);
                  } else if (flag9) {
                     RenderUtils.drawBlockTracer(blockPos, this.ironColor);
                  } else if (flag10) {
                     RenderUtils.drawBlockTracer(blockPos, this.lapisColor);
                  } else if (flag11) {
                     RenderUtils.drawBlockTracer(blockPos, this.redstoneColor);
                  } else if (flag12) {
                     RenderUtils.drawBlockTracer(blockPos, this.coalColor);
                  } else if (flag13) {
                     RenderUtils.drawBlockTracer(blockPos, this.emeraldColor);
                  } else if (flag14) {
                     RenderUtils.drawBlockTracer(blockPos, this.goldColor);
                  }
               }
            }
         }
      }

      if (this.minecraft.thePlayer != null && this.minecraft.playerController.isBreakingBlock() && !this.pendingPackets.isEmpty()) {
         int n = 1800;
         int n2 = 180;
         if (this.pendingPackets.size() > n2) {
            List<Packet> list = this.pendingPackets.subList(0, n2);
            if (this.timer2.hasElapsed(n)) {
               list.forEach(this::sendPacketSilently);
               this.pendingPackets.removeAll(list);
               this.timer2.reset();
            }
         } else if (this.timer2.hasElapsed(n)) {
            this.pendingPackets.forEach(this::sendPacketSilently);
            this.pendingPackets.clear();
            this.timer2.reset();
         }
      }
   }

   @EventTarget
   public void onPacket(PacketEvent packetEvent) {
      if (packetEvent.getPacketDirection() == PacketDirection.OUTGOING) {
         if (packetEvent.getPacket() instanceof C07PacketPlayerDigging) {
            C07PacketPlayerDigging c07PacketPlayerDigging = (C07PacketPlayerDigging)packetEvent.getPacket();
            if (c07PacketPlayerDigging.getStatus() == C07PacketPlayerDigging.Action.STOP_DESTROY_BLOCK) {
               this.oreBlocks.remove(c07PacketPlayerDigging.getPosition());
            } else if (c07PacketPlayerDigging.getStatus() == C07PacketPlayerDigging.Action.START_DESTROY_BLOCK
               && this.mode.checkText2("Advanced")
               && (
                  c07PacketPlayerDigging.getPosition().getY() == this.minecraft.thePlayer.getPosition().getY()
                     || this.minecraft.thePlayer.rotationPitch < -60.0F
                     || this.minecraft.thePlayer.rotationPitch > 60.0F
               )) {
               this.digPos = c07PacketPlayerDigging.getPosition();
            }
         }
      } else if (packetEvent.getPacket() instanceof S23PacketBlockChange) {
         S23PacketBlockChange s23PacketBlockChange = (S23PacketBlockChange)packetEvent.getPacket();
         BlockPos blockPosition = s23PacketBlockChange.getBlockPosition();
         Block block = this.minecraft.theWorld.getBlockState(blockPosition).getBlock();
         if ((block instanceof BlockOre || block instanceof BlockRedstoneOre) && !this.oreBlocks.contains(blockPosition)) {
            this.oreBlocks.add(blockPosition);
         }
      }
   }

   public StringValue getMode() {
      return this.mode;
   }

   public List<Integer> getVisibleBlockIds() {
      return this.visibleBlockIds;
   }

   @Override
   public void onEnable() {
      this.minecraft.renderGlobal.loadRenderers();
   }

   public List<BlockPos> getOreBlocks() {
      return this.oreBlocks;
   }

   public XRay(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String displayName) {
      super(moduleManager, moduleCategory, displayName);
      this.oreBlocks = new ArrayList();
      this.probedBlocks = new ArrayList();
      this.chunkReloadTimer = new Timer();
      this.timer2 = new Timer();
      this.pendingPackets = new ArrayList();
      this.mode = StringValue.createStringValue("Advanced").computeStringValue("Basic", "Advanced");
      this.opacity = IntegerValue.createIntegerValue(160).minimum(0).maximum(255);
      this.esp = BooleanValue.createBooleanValue(true);
      this.tracers = BooleanValue.createBooleanValue(true);
      this.espFilter = MultiSelectValue.of("Diamond", "Gold", "Iron").withAcceptableValues("Redstone", "Diamond", "Emerald", "Lapis", "Iron", "Coal", "Gold");
      this.tracersFilter = MultiSelectValue.of("Diamond", "Gold", "Iron")
         .withAcceptableValues("Redstone", "Diamond", "Emerald", "Lapis", "Iron", "Coal", "Gold");
      this.distance = IntegerValue.createIntegerValue(42).minimum(16).maximum(64);
      this.chunkUpdate = BooleanValue.createBooleanValue(false);
      this.delay = IntegerValue.createIntegerValue(5000).minimum(1000).maximum(10000);
      this.diamondColor = Colors.rgba(0, 255, 255, 255);
      this.ironColor = Colors.rgba(225, 225, 225, 255);
      this.redstoneColor = Colors.rgba(255, 0, 0, 255);
      this.emeraldColor = Colors.rgba(0, 255, 0, 255);
      this.goldColor = Colors.rgba(255, 255, 0, 255);
      this.lapisColor = Colors.rgba(0, 0, 255, 255);
      this.coalColor = Colors.rgba(0, 30, 30, 255);
      ModuleSettings.register(new ModuleSetting("XRAY_MODE", "Mode", SettingType.COMBOBOX, this, this.mode));
      ModuleSettings.register(new ModuleSetting("XRAY_ESP", "ESP", SettingType.CHECKBOX, this, this.esp));
      ModuleSettings.register(new ModuleSetting("XRAY_ESP_FILTER", "ESP Filter", SettingType.SELECTBOX, this, this.espFilter, this.esp::getValue));
      ModuleSettings.register(new ModuleSetting("XRAY_TRACERS", "Tracers", SettingType.CHECKBOX, this, this.tracers));
      ModuleSettings.register(
         new ModuleSetting("XRAY_TRACERS_FILTER", "Tracers Filter", SettingType.SELECTBOX, this, this.tracersFilter, this.tracers::getValue)
      );
      ModuleSettings.register(new ModuleSetting("XRAY_OPACITY", "Opacity", SettingType.SLIDER, this, this.opacity, 5.0));
      ModuleSettings.register(new ModuleSetting("XRAY_DISTANCE", "Distance", SettingType.SLIDER, this, this.distance, 4.0));
      ModuleSettings.register(new ModuleSetting("XRAY_UPDATE", "Chunks Update", SettingType.CHECKBOX, this, this.chunkUpdate));
      ModuleSettings.register(
         new ModuleSetting("XRAY_DELAY", "Update Delay", SettingType.SLIDER, this, this.delay, 500.0, "ms", this.chunkUpdate::getValue)
      );
   }
}
