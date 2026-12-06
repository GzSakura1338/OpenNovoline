package wtf.novoline.module.player;

import wtf.novoline.event.PacketEvent;
import wtf.novoline.event.SprintStateEvent;
import wtf.novoline.event.MotionUpdateEvent;
import wtf.novoline.gui.SlotSelectorScreen;
import wtf.novoline.event.EventTarget;
import wtf.novoline.module.ConfigKey;
import wtf.novoline.event.SneakInputEvent;
import wtf.novoline.utils.animation.ScaleAnimation;
import wtf.novoline.utils.Timer;
import wtf.novoline.event.SettingChangeEvent;
import wtf.novoline.event.PlayerSpeedEvent;
import wtf.novoline.utils.RotationSmoother;
import wtf.novoline.event.PacketDirection;
import wtf.novoline.event.EventState;
import wtf.novoline.module.Modules;
import wtf.novoline.module.ModuleSettings;
import wtf.novoline.utils.RotationUtils;
import wtf.novoline.utils.hypixel.ServerUtils;
import wtf.novoline.event.EventBus;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.block.Block;
import net.minecraft.block.BlockSnow;
import net.minecraft.client.Minecraft;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C07PacketPlayerDigging;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.network.play.client.C09PacketHeldItemChange;
import net.minecraft.network.play.client.C0APacketAnimation;
import net.minecraft.network.play.client.C0BPacketEntityAction;
import net.minecraft.network.play.server.S29PacketSoundEffect;
import net.minecraft.potion.Potion;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovementInput;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.jetbrains.annotations.NotNull;
import wtf.novoline.event.JumpEvent;
import wtf.novoline.event.PlayerMoveEvent;
import wtf.novoline.event.RunTickEvent;
import wtf.novoline.event.UpdateEvent;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.exploits.Disabler;
import wtf.novoline.module.movement.Fly;
import wtf.novoline.module.movement.LongJump;
import wtf.novoline.module.movement.Speed;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.value.BooleanValue;
import wtf.novoline.module.value.DoubleValue;
import wtf.novoline.module.value.IntegerValue;
import wtf.novoline.module.value.StringValue;
import wtf.novoline.module.visuals.HUD;
import wtf.novoline.utils.notification.NotificationType;

public class Scaffold extends Module {
   private static final Map MAP = new HashMap(13);
   @ConfigKey("item-spoof")
   private BooleanValue itemSpoof;
   private ScaleAnimation scaleAnimation;
   @ConfigKey("slot")
   private IntegerValue slot = IntegerValue.createIntegerValue(5).minimum(1).maximum(9);
   private double startY;
   @ConfigKey("icon")
   private BooleanValue icon;
   private boolean pendingHop;
   @ConfigKey("roundness")
   private DoubleValue roundness;
   private Timer timer;
   @ConfigKey("swapper")
   private BooleanValue swapper;
   private float yaw;
   @ConfigKey("spoof-mode")
   private StringValue spoofMode;
   @ConfigKey("block-indicator")
   private BooleanValue blockIndicator;
   private boolean slotSpoofed;
   private float prevPitch;
   private ScaffoldPlacer scaffoldPlacer;
   private float targetYaw;
   private ScaffoldBlockCounter scaffoldBlockCounter;
   @ConfigKey("towermove-mode")
   private StringValue towermoveMode;
   @ConfigKey("no-sprint")
   private BooleanValue noSprint;
   @ConfigKey("max-angle")
   private IntegerValue maxAngle;
   private int intValue;
   private List<Packet> pendingPackets;
   @ConfigKey("place-method")
   private StringValue placeMethod = StringValue.createStringValue("Pre").computeStringValue("Pre", "Post");
   private int originalSlot;
   private float moveYaw;
   @ConfigKey("background")
   private BooleanValue background;
   @ConfigKey("item-swing")
   private BooleanValue itemSwing;
   private float pitch;
   @ConfigKey("sprint-mode")
   private StringValue sprintMode;
   private float upFacePitch;
   private float targetPitch;
   @ConfigKey("smoothness")
   private IntegerValue smoothness;
   @ConfigKey("rotations-method")
   private StringValue rotationsMethod = StringValue.createStringValue("Backward").computeStringValue("Backward", "Basic");
   @ConfigKey("speed-amplifier-hypixel")
   private DoubleValue speedAmplifierHypixel;
   private RotationSmoother rotationSmoother;
   @ConfigKey("swapper-delay")
   private IntegerValue swapperDelay;
   private BlockPos targetPos;
   private int intValue3;
   private double randomFactor;
   private List<Block> blacklistedBlocks;
   private float prevYaw;
   @ConfigKey("tower-mode")
   private StringValue towerMode;
   private float sideFacePitch;
   @ConfigKey("alpha")
   private IntegerValue alpha;
   @ConfigKey("speed-amplifier")
   private DoubleValue speedAmplifier;

   public static BooleanValue iconOf(Scaffold scaffold) {
      return scaffold.icon;
   }

   private void flushPackets() {
      this.pendingPackets.forEach(this::sendPacket);
      this.pendingPackets.clear();
   }

   public static ScaleAnimation scaleAnimationOf(Scaffold scaffold) {
      return scaffold.scaleAnimation;
   }

   public boolean isHypixelSprint() {
      return this.sprintMode.checkText2("Hypixel") && this.isEnabled4() && this.minecraft.thePlayer.onGround;
   }

   public float getYaw() {
      return this.yaw;
   }

   @EventTarget
   public void onPlayerMove(PlayerMoveEvent playerMoveEvent) {
      if (this.isEnabled4()) {
         if (this.sprintMode.checkText2("Hypixel")) {
            if (this.minecraft.thePlayer.onGround) {
               playerMoveEvent.setMoveSpeedAndMotion(this.minecraft.thePlayer.getBaseMoveSpeed(true, this.speedAmplifierHypixel.getValue() / 10.0) * 0.972);
            } else {
               playerMoveEvent.setMoveSpeedAndMotion(this.minecraft.thePlayer.getBaseMoveSpeed(false) * 0.95);
            }
         } else if (this.sprintMode.checkText2("Vanilla")) {
            playerMoveEvent.setMoveSpeedAndMotion(this.minecraft.thePlayer.getBaseMoveSpeed(true, this.speedAmplifier.getValue() / 10.0) * 0.98);
         } else if (this.sprintMode.checkText2("None")) {
            playerMoveEvent.setMoveSpeedAndMotion(this.minecraft.thePlayer.getBaseMoveSpeed(false) * (ServerUtils.isOnHypixel() ? 0.95 : 0.98));
         }
      } else if (this.isEnabled2()) {
         if (this.towermoveMode.checkText2("Vanilla")) {
            this.setPlayerMoveEvent(playerMoveEvent);
         } else if (this.towermoveMode.checkText2("Basic") || this.towermoveMode.checkText2("Slow")) {
            this.towerMove(playerMoveEvent);
         } else if (this.towerMode.checkText2("None") && this.minecraft.thePlayer.onGround) {
            playerMoveEvent.setSpeed(this.minecraft.thePlayer.motionY = 0.42F);
         }

         if (this.towermoveMode.checkText2("Slow")) {
            playerMoveEvent.setMoveSpeedAndMotion(this.minecraft.thePlayer.getBaseMoveSpeed(false) * (this.minecraft.thePlayer.onGround ? 0.95 : 0.725));
         } else if (this.sprintMode.checkText2("Hypixel")) {
            playerMoveEvent.setMoveSpeedAndMotion(this.minecraft.thePlayer.getBaseMoveSpeed(false) * (this.minecraft.thePlayer.onGround ? 0.95 : 0.9));
         } else if (this.sprintMode.checkText2("Vanilla")) {
            if (this.noSprint.getValue()) {
               playerMoveEvent.setMoveSpeedAndMotion(this.minecraft.thePlayer.getBaseMoveSpeed(false) * 0.98);
            } else {
               playerMoveEvent.setMoveSpeedAndMotion(this.minecraft.thePlayer.getBaseMoveSpeed(true, this.speedAmplifier.getValue() / 10.0) * 0.98);
            }
         }
      } else if (this.isEnabled3()) {
         if (this.towerMode.checkText2("Vanilla")) {
            this.setPlayerMoveEvent(playerMoveEvent);
         } else if (this.towerMode.checkText2("Basic")) {
            this.towerMove(playerMoveEvent);
         } else if (this.towerMode.checkText2("None") && this.minecraft.thePlayer.onGround) {
            playerMoveEvent.setSpeed(this.minecraft.thePlayer.motionY = 0.42F);
         }

         playerMoveEvent.setMoveSpeed(0.0);
      }
   }

   @EventTarget
   public void onJump(JumpEvent jumpEvent) {
      jumpEvent.setCancelled(true);
   }

   public static IntegerValue alphaOf(Scaffold scaffold) {
      return scaffold.alpha;
   }

   public static Minecraft minecraftOf(Scaffold scaffold) {
      return scaffold.minecraft;
   }

   private boolean isEnabled2() {
      return this.minecraft.thePlayer.isMoving() && this.minecraft.thePlayer.getMovementInput().isEnabled();
   }

   @EventTarget
   public void onSprintState(SprintStateEvent sprintStateEvent) {
      sprintStateEvent.setCancelled(true);
   }

   public Scaffold(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String displayName) {
      super(moduleManager, moduleCategory, displayName);
      this.sprintMode = StringValue.createStringValue("Hypixel").computeStringValue("None", "Hypixel", "Vanilla");
      this.towermoveMode = StringValue.createStringValue("Vanilla").computeStringValue("None", "Slow", "Basic", "Vanilla");
      this.noSprint = BooleanValue.createBooleanValue(false);
      this.towerMode = StringValue.createStringValue("None").computeStringValue("None", "Basic", "Vanilla");
      this.swapper = BooleanValue.createBooleanValue(true);
      this.swapperDelay = IntegerValue.createIntegerValue(300).minimum(50).maximum(500);
      this.itemSpoof = BooleanValue.createBooleanValue(true);
      this.itemSwing = BooleanValue.createBooleanValue(false);
      this.blockIndicator = BooleanValue.createBooleanValue(true);
      this.icon = BooleanValue.createBooleanValue(true);
      this.background = BooleanValue.createBooleanValue(true);
      this.alpha = IntegerValue.createIntegerValue(120).minimum(100).maximum(255);
      this.roundness = DoubleValue.createDoubleValue(12.0).minimum(0.0).maximum(24.0);
      this.smoothness = IntegerValue.createIntegerValue(8).minimum(0).maximum(16);
      this.spoofMode = StringValue.createStringValue("Fake").computeStringValue("Basic", "Fake");
      this.speedAmplifier = DoubleValue.createDoubleValue(1.4).minimum(0.0).maximum(2.0);
      this.speedAmplifierHypixel = DoubleValue.createDoubleValue(0.3).minimum(0.0).maximum(1.0);
      this.maxAngle = IntegerValue.createIntegerValue(45).minimum(30).maximum(90);
      this.blacklistedBlocks = Arrays.asList(
         Blocks.air,
         Blocks.water,
         Blocks.flowing_water,
         Blocks.lava,
         Blocks.wooden_slab,
         Blocks.wooden_slab,
         Blocks.chest,
         Blocks.flowing_lava,
         Blocks.enchanting_table,
         Blocks.carpet,
         Blocks.glass_pane,
         Blocks.skull,
         Blocks.stained_glass_pane,
         Blocks.iron_bars,
         Blocks.snow_layer,
         Blocks.ice,
         Blocks.packed_ice,
         Blocks.coal_ore,
         Blocks.diamond_ore,
         Blocks.emerald_ore,
         Blocks.chest,
         Blocks.trapped_chest,
         Blocks.torch,
         Blocks.anvil,
         Blocks.trapped_chest,
         Blocks.noteblock,
         Blocks.jukebox,
         Blocks.gold_ore,
         Blocks.iron_ore,
         Blocks.lapis_ore,
         Blocks.lit_redstone_ore,
         Blocks.quartz_ore,
         Blocks.redstone_ore,
         Blocks.wooden_pressure_plate,
         Blocks.stone_pressure_plate,
         Blocks.trapped_chest,
         Blocks.light_weighted_pressure_plate,
         Blocks.heavy_weighted_pressure_plate,
         Blocks.stone_button,
         Blocks.wooden_button,
         Blocks.lever,
         Blocks.tallgrass,
         Blocks.tripwire,
         Blocks.tripwire_hook,
         Blocks.rail,
         Blocks.waterlily,
         Blocks.red_flower,
         Blocks.red_mushroom,
         Blocks.brown_mushroom,
         Blocks.vine,
         Blocks.trapdoor,
         Blocks.yellow_flower,
         Blocks.ladder,
         Blocks.furnace,
         Blocks.sand,
         Blocks.cactus,
         Blocks.dispenser,
         Blocks.noteblock,
         Blocks.dropper,
         Blocks.crafting_table,
         Blocks.pumpkin,
         Blocks.sapling,
         Blocks.cobblestone_wall,
         Blocks.oak_fence,
         Blocks.activator_rail,
         Blocks.detector_rail,
         Blocks.golden_rail,
         Blocks.redstone_torch,
         Blocks.acacia_stairs,
         Blocks.birch_stairs,
         Blocks.brick_stairs,
         Blocks.dark_oak_stairs,
         Blocks.jungle_stairs,
         Blocks.nether_brick_stairs,
         Blocks.oak_stairs,
         Blocks.quartz_stairs,
         Blocks.red_sandstone_stairs,
         Blocks.sandstone_stairs,
         Blocks.spruce_stairs,
         Blocks.stone_brick_stairs,
         Blocks.stone_stairs,
         Blocks.wooden_slab,
         Blocks.double_wooden_slab,
         Blocks.stone_slab,
         Blocks.double_stone_slab,
         Blocks.stone_slab2,
         Blocks.double_stone_slab2,
         Blocks.web,
         Blocks.gravel,
         Blocks.daylight_detector_inverted,
         Blocks.daylight_detector,
         Blocks.soul_sand,
         Blocks.piston,
         Blocks.piston_extension,
         Blocks.piston_head,
         Blocks.sticky_piston,
         Blocks.iron_trapdoor,
         Blocks.ender_chest,
         Blocks.end_portal,
         Blocks.end_portal_frame,
         Blocks.standing_banner,
         Blocks.wall_banner,
         Blocks.deadbush,
         Blocks.slime_block,
         Blocks.acacia_fence_gate,
         Blocks.birch_fence_gate,
         Blocks.dark_oak_fence_gate,
         Blocks.jungle_fence_gate,
         Blocks.spruce_fence_gate,
         Blocks.oak_fence_gate,
         Blocks.double_plant
      );
      this.scaffoldBlockCounter = new ScaffoldBlockCounter(this);
      this.scaleAnimation = new ScaleAnimation();
      this.pendingPackets = new ArrayList();
      this.timer = new Timer();
      this.randomFactor = ThreadLocalRandom.current().nextDouble(0.9, 0.95);
      ModuleSettings.register(
         new ModuleSetting(
            "SF_BLOCK_SLOT", "Block Slot", SettingType.BUTTON, this, (Consumer<String>)(string -> this.minecraft.displayGuiScreen(new SlotSelectorScreen()))
         )
      );
      ModuleSettings.register(new ModuleSetting("SF_PLACE_METHOD", "Place Method", SettingType.COMBOBOX, this, this.placeMethod));
      ModuleSettings.register(new ModuleSetting("SF_ROTATIONS_METHOD", "Rotations Method", SettingType.COMBOBOX, this, this.rotationsMethod));
      ModuleSettings.register(new ModuleSetting("SF_MAX_ANGLE", "Max Angle", SettingType.SLIDER, this, this.maxAngle, 15.0));
      ModuleSettings.register(new ModuleSetting("SF_FEATURES_SECTION", "FEATURES", SettingType.SEPARATOR, this));
      ModuleSettings.register(new ModuleSetting("SF_ITEM_SPOOF", "Item Spoof", SettingType.CHECKBOX, this, this.itemSpoof));
      ModuleSettings.register(new ModuleSetting("SF_ITEM_SPOOF_MODE", "Spoof Mode", SettingType.COMBOBOX, this, this.spoofMode, this.itemSpoof::getValue));
      ModuleSettings.register(new ModuleSetting("SF_ITEM_SWING", "Item Swing", SettingType.CHECKBOX, this, this.itemSwing));
      ModuleSettings.register(new ModuleSetting("SF_SWAPPER", "Swapper", SettingType.CHECKBOX, this, this.swapper));
      ModuleSettings.register(new ModuleSetting("SF_BLOCK_INDICATOR", "Block Indicator", SettingType.CHECKBOX, this, this.blockIndicator));
      ModuleSettings.register(new ModuleSetting("SF_SWAPPER_SECTION", "SWAPPER", SettingType.SEPARATOR, this, this.swapper::getValue));
      ModuleSettings.register(new ModuleSetting("SF_SWAPPER_DELAY", "Delay", SettingType.SLIDER, this, this.swapperDelay, 50.0, this.swapper::getValue));
      ModuleSettings.register(new ModuleSetting("SF_BLOCK_INDICATOR_SECTION", "BLOCK INDICATOR", SettingType.SEPARATOR, this, this.blockIndicator::getValue));
      ModuleSettings.register(new ModuleSetting("SF_BLOCK_INDICATOR_ICON", "Icon", SettingType.CHECKBOX, this, this.icon, this.blockIndicator::getValue));
      ModuleSettings.register(
         new ModuleSetting("SF_BLOCK_INDICATOR_BACKGROUND", "Background", SettingType.CHECKBOX, this, this.background, this.blockIndicator::getValue)
      );
      ModuleSettings.register(
         new ModuleSetting(
            "SF_BLOCK_INDICATOR_ALPHA",
            "Alpha",
            SettingType.SLIDER,
            this,
            this.alpha,
            5.0,
            (Supplier<Boolean>)(() -> this.blockIndicator.getValue() && this.background.getValue())
         )
      );
      ModuleSettings.register(
         new ModuleSetting(
            "SF_BLOCK_INDICATOR_ROUNDNESS",
            "Roundess",
            SettingType.SLIDER,
            this,
            this.roundness,
            1.0,
            (Supplier<Boolean>)(() -> this.blockIndicator.getValue() && this.background.getValue())
         )
      );
      ModuleSettings.register(
         new ModuleSetting(
            "SF_BLOCK_INDICATOR_SMOOTHNESS",
            "Smoothness",
            SettingType.SLIDER,
            this,
            this.smoothness,
            1.0,
            (Supplier<Boolean>)(() -> this.blockIndicator.getValue() && this.background.getValue())
         )
      );
      ModuleSettings.register(new ModuleSetting("SF_MOVING_SECTION", "MOVING", SettingType.SEPARATOR, this));
      ModuleSettings.register(new ModuleSetting("SF_SPRINT_METHOD", "Sprint Mode", SettingType.COMBOBOX, this, this.sprintMode));
      ModuleSettings.register(
         new ModuleSetting(
            "SF_SPRINT_SPEED_AMPLIFIER",
            "Speed Potion Amplifier",
            SettingType.SLIDER,
            this,
            this.speedAmplifier,
            0.1,
            (Supplier<Boolean>)(() -> this.sprintMode.checkText2("Vanilla"))
         )
      );
      ModuleSettings.register(
         new ModuleSetting(
            "SF_SPRINT_SPEED_AMPLIFIER_HYPIXEL",
            "Speed Potion Amplifier",
            SettingType.SLIDER,
            this,
            this.speedAmplifierHypixel,
            0.1,
            (Supplier<Boolean>)(() -> this.sprintMode.checkText2("Hypixel"))
         )
      );
      ModuleSettings.register(new ModuleSetting("SF_TOWERMOVE_SECTION", "TOWERMOVE", SettingType.SEPARATOR, this));
      ModuleSettings.register(new ModuleSetting("SF_TOWERMOVE_METHOD", "Mode", SettingType.COMBOBOX, this, this.towermoveMode));
      ModuleSettings.register(
         new ModuleSetting("SF_TOWERMOVE_NO_SPRINT", "No Sprint", SettingType.CHECKBOX, this, this.noSprint, () -> this.sprintMode.checkText2("Vanilla"))
      );
      ModuleSettings.register(new ModuleSetting("SF_TOWER_SECTION", "TOWER", SettingType.SEPARATOR, this));
      ModuleSettings.register(new ModuleSetting("SF_TOWER_METHOD", "Mode", SettingType.COMBOBOX, this, this.towerMode));
   }

   @EventTarget
   public void onUpdate(UpdateEvent updateEvent) {
      if (this.countBlocks() == 0) {
         this.notify(this.getDisplayName(), "Out of Blocks", 2000, NotificationType.WARNING);
         this.toggle();
      }
   }

   private int getStackSizeInSlot(int n) {
      int n2 = -1;

      for (int i = 0; i < this.minecraft.thePlayer.inventoryContainer.inventorySlots.size(); i++) {
         if (i == n) {
            ItemStack stack = ((Slot)this.minecraft.thePlayer.inventoryContainer.inventorySlots.get(i)).getStack();
            if (stack != null) {
               n2 = stack.stackSize;
            }
         }
      }

      return n2;
   }

   public float getPitch() {
      return this.pitch;
   }

   @EventTarget(1)
   public void onMotionUpdate(MotionUpdateEvent motionUpdateEvent) {
      if (motionUpdateEvent.getEventState() == EventState.PRE) {
         if (this.minecraft.thePlayer.serverSneakState) {
            this.sendPacket(new C0BPacketEntityAction(this.minecraft.thePlayer, C0BPacketEntityAction.Action.STOP_SPRINTING));
            this.minecraft.thePlayer.serverSneakState = false;
         }

         if (this.minecraft.thePlayer.onGround || !this.isEnabled2()) {
            this.moveYaw = this.minecraft.thePlayer.getMoveYaw();
         }

         if (this.isEnabled2() || this.isEnabled3()) {
            this.startY = MathHelper.floor_double(this.minecraft.thePlayer.posY);
         } else if (this.isEnabled4() && this.minecraft.thePlayer.onGround) {
            this.startY = MathHelper.floor_double(this.minecraft.thePlayer.posY);
         }

         double d = this.minecraft.thePlayer.posX;
         double d2 = this.startY - 1.0;
         double d3 = this.minecraft.thePlayer.posZ;
         boolean flag = this.isReplaceable(this.minecraft.theWorld.getBlockState(new BlockPos(d, d2, d3)).getBlock());
         this.targetPos = new BlockPos(flag ? d : this.getExpandPosition(d2)[0], d2, flag ? d3 : this.getExpandPosition(d2)[1]);
         Block block = this.minecraft.theWorld.getBlockState(this.targetPos).getBlock();
         this.scaffoldPlacer = !block.getMaterial().isLiquid() && block.getMaterial().isReplaceable()
            ? ScaffoldPlacer.createScaffoldPlacer2(this.targetPos)
            : null;
         int n = this.slot.getValue() - 1;
         ItemStack itemStack = this.minecraft.thePlayer.inventory.getStackInSlot(n);
         if (itemStack == null || !this.isUsableBlock(itemStack.getItem())) {
            Disabler module = Modules.DISABLER.getModule();
            this.minecraft.thePlayer.swap(this.findLargestBlockStack(), n);
            if (module.checkState(true)) {
               module.closeWindowThrottled();
            }
         } else if (this.swapper.getValue() && this.timer.hasElapsed(this.swapperDelay.getValue().intValue())) {
            int n2 = this.getStackSizeInSlot(35 + this.slot.getValue());
            int n3 = this.getStackSizeInSlot(this.findLargestBlockStack());
            if (n3 > n2) {
               this.minecraft.thePlayer.swap(this.findLargestBlockStack(), n);
               this.timer.reset();
            }
         }

         if (!this.itemSpoof.getValue()) {
            this.minecraft.thePlayer.inventory.currentItem = this.slot.getValue() - 1;
         }

         this.prevYaw = this.yaw;
         this.prevPitch = this.pitch;
         if (this.scaffoldPlacer != null) {
            float[] fArray = this.getRotationsTo(this.scaffoldPlacer.getBlockPos(), this.scaffoldPlacer.getEnumFacing());
            this.targetYaw = fArray[0];
            if (this.rotationsMethod.checkText2("Basic")) {
               this.targetPitch = fArray[1];
            } else {
               this.targetPitch = this.scaffoldPlacer.getEnumFacing() == EnumFacing.UP ? this.upFacePitch : this.sideFacePitch;
            }
         }

         if (this.rotationsMethod.checkText2("Basic")) {
            motionUpdateEvent.setYaw(this.yaw = this.rotationSmoother.approach(this.targetYaw, this.maxAngle));
            motionUpdateEvent.setPitch(this.pitch = this.targetPitch);
         } else {
            motionUpdateEvent.setYaw(this.yaw = this.rotationSmoother.approach(this.minecraft.thePlayer.getMoveYaw(-180.0F), this.maxAngle));
            motionUpdateEvent.setPitch(this.pitch = this.targetPitch);
         }

         if (this.isEnabled2() || this.isEnabled3()) {
            this.minecraft.thePlayer.cameraPitch = 0.0F;
            this.minecraft.thePlayer.cameraYaw = 0.0F;
            this.pendingHop = true;
            if (motionUpdateEvent.getY() % 1.0 == 0.0 && !motionUpdateEvent.isOnGround()) {
               motionUpdateEvent.setOnGround(true);
            }
         }

         if (this.isHypixelSprint()) {
            if (this.pendingHop) {
               this.minecraft.thePlayer.motionY = 0.42F;
               this.pendingHop = false;
            }

            if (this.minecraft.thePlayer.onGroundTicks % 2 == 0) {
               this.flushPackets();
            } else {
               double horizontalMovement = this.minecraft.thePlayer.getHorizontalMovement();
               double d5 = this.minecraft.thePlayer.getBaseMoveSpeed(false) * ThreadLocalRandom.current().nextDouble(0.9, 0.95);
               if (horizontalMovement > d5) {
                  double d6 = -MathHelper.calculateAmount(Math.toRadians(this.minecraft.thePlayer.getMoveYaw()));
                  double d7 = MathHelper.calculateAmount2(Math.toRadians(this.minecraft.thePlayer.getMoveYaw()));
                  double d8 = horizontalMovement - d5;
                  motionUpdateEvent.setX(motionUpdateEvent.getX() - d6 * d8);
                  motionUpdateEvent.setZ(motionUpdateEvent.getZ() - d7 * d8);
               }
            }
         } else if (!this.pendingPackets.isEmpty()) {
            this.flushPackets();
         }
      }

      if (this.scaffoldPlacer != null
         && motionUpdateEvent.getEventState() == (!this.placeMethod.checkText2("Post") && this.scaffoldPlacer.getEnumFacing() != EnumFacing.UP ? EventState.PRE : EventState.POST)
         && (!this.isEnabled3() || !this.towerMode.checkText2("None") || motionUpdateEvent.getY() % 1.0 > 0.24 || this.minecraft.thePlayer.isPotionActive(Potion.jump))) {
         this.placeBlock(this.scaffoldPlacer.getBlockPos(), this.scaffoldPlacer.getEnumFacing());
      }
   }

   @EventTarget
   public void onPlayerSpeed(PlayerSpeedEvent playerSpeedEvent) {
      if (this.minecraft.thePlayer.isMovementKeyDown()) {
      }
   }

   @Override
   public void onDisable() {
      this.pendingHop = false;
      if (!this.pendingPackets.isEmpty()) {
         this.flushPackets();
      }

      if (this.slotSpoofed) {
         if (this.itemSpoof.getValue()) {
            if (this.spoofMode.checkText2("Fake")) {
               this.sendPacketSilently(new C09PacketHeldItemChange(this.minecraft.thePlayer.inventory.currentItem));
            }
         } else if (this.originalSlot != this.minecraft.thePlayer.inventory.currentItem) {
            this.minecraft.thePlayer.inventory.currentItem = this.originalSlot;
         }

         if (this.blockIndicator.getValue()) {
            this.scaleAnimation.pulse();
         }
      }

      HUD module = Modules.HUD.getModule();
      module.setBpsOverride(0.0);
   }

   @EventTarget
   public void onPacket(PacketEvent packetEvent) {
      if (packetEvent.getPacketDirection() == PacketDirection.OUTGOING) {
         if (packetEvent.getPacket() instanceof C07PacketPlayerDigging) {
            C07PacketPlayerDigging c07PacketPlayerDigging = (C07PacketPlayerDigging)packetEvent.getPacket();
            if (c07PacketPlayerDigging.getStatus() == C07PacketPlayerDigging.Action.RELEASE_USE_ITEM) {
               packetEvent.setCancelled(true);
            }
         } else if (packetEvent.getPacket() instanceof C09PacketHeldItemChange && this.itemSpoof.getValue()) {
            packetEvent.setCancelled(true);
         }
      } else if (packetEvent.getPacket() instanceof S29PacketSoundEffect) {
         S29PacketSoundEffect s29PacketSoundEffect = (S29PacketSoundEffect)packetEvent.getPacket();
         if (s29PacketSoundEffect.getSoundName().startsWith("dig.")) {
            packetEvent.setCancelled(true);
         }
      }
   }

   public List<Block> getBlacklistedBlocks() {
      return this.blacklistedBlocks;
   }

   public static Minecraft minecraftOf2(Scaffold scaffold) {
      return scaffold.minecraft;
   }

   public float getPrevPitch() {
      return this.prevPitch;
   }

   private void towerMove(PlayerMoveEvent playerMoveEvent) {
      if (this.minecraft.thePlayer.onGround) {
         playerMoveEvent.setSpeed(this.minecraft.thePlayer.motionY = 0.42F);
      } else if (this.minecraft.thePlayer.offGroundTicks == 3) {
         playerMoveEvent.setSpeed(this.minecraft.thePlayer.motionY = -0.0785);
      }
   }

   public static IntegerValue slotOf(Scaffold scaffold) {
      return scaffold.slot;
   }

   public int findHotbarBlockSlot() {
      for (int i = 0; i < 9; i++) {
         if (this.minecraft.thePlayer.inventory.getStackInSlot(i) != null && this.minecraft.thePlayer.inventory.getStackInSlot(i).stackSize != 0) {
            Item item = this.minecraft.thePlayer.inventory.getStackInSlot(i).getItem();
            if (this.isUsableBlock(item)) {
               return i;
            }
         }
      }

      return this.minecraft.thePlayer.inventory.currentItem;
   }

   @Override
   public void onEnable() {
      this.setSuffix(this.sprintMode.checkText2("Hypixel") ? "Hypixel" : "");
      EventBus.unregister(this.scaffoldBlockCounter);
      this.moveYaw = this.minecraft.thePlayer.getMoveYaw();
      if (this.countBlocks() == 0) {
         this.slotSpoofed = false;
      } else {
         this.disableConflicting(Speed.class, LongJump.class, Fly.class);
         this.rotationSmoother = new RotationSmoother(MathHelper.wrapAngleTo180_float(this.minecraft.thePlayer.rotationYaw));
         this.slotSpoofed = true;
         if (this.blockIndicator.getValue()) {
            EventBus.register(this.scaffoldBlockCounter);
            this.scaleAnimation.start(0.02);
         }

         this.startY = MathHelper.floor_double(this.minecraft.thePlayer.posY);
         this.sideFacePitch = (float)ThreadLocalRandom.current().nextDouble(74.0, 78.0);
         this.upFacePitch = (float)ThreadLocalRandom.current().nextDouble(88.0, 90.0);
         this.yaw = this.minecraft.thePlayer.rotationYaw;
         this.prevYaw = this.minecraft.thePlayer.prevRotationYaw;
         this.pitch = this.minecraft.thePlayer.rotationPitch;
         this.prevPitch = this.minecraft.thePlayer.prevRotationPitch;
         if (this.itemSpoof.getValue()) {
            if (this.spoofMode.checkText2("Fake")) {
               this.sendPacketSilently(new C09PacketHeldItemChange(this.slot.getValue() - 1));
            }
         } else {
            this.originalSlot = this.minecraft.thePlayer.inventory.currentItem;
         }
      }
   }

   @EventTarget
   public void onRunTick(RunTickEvent runTickEvent) {
      this.setSuffix(this.sprintMode.checkText2("Hypixel") ? "Hypixel" : "");
   }

   public int countBlocks() {
      int n = 0;

      for (int i = 0; i < 45; i++) {
         if (this.minecraft.thePlayer.inventoryContainer.getSlot(i).getHasStack()) {
            ItemStack stack = this.minecraft.thePlayer.inventoryContainer.getSlot(i).getStack();
            if (this.isUsableBlock(stack.getItem())) {
               n += stack.stackSize;
            }
         }
      }

      return n;
   }

   private boolean isUsableBlock(Item item) {
      if (item instanceof ItemBlock) {
         ItemBlock itemBlock = (ItemBlock)item;
         Block block = itemBlock.getBlock();
         return !this.blacklistedBlocks.contains(block);
      } else {
         return false;
      }
   }

   private int findLargestBlockStack() {
      return this.getStackSizeInSlot(this.findLargestHotbarBlockStack()) > this.getStackSizeInSlot(this.findLargestInventoryBlockStack()) ? this.findLargestHotbarBlockStack() : this.findLargestInventoryBlockStack();
   }

   public static IntegerValue smoothnessOf(Scaffold scaffold) {
      return scaffold.smoothness;
   }

   public float getPrevYaw() {
      return this.prevYaw;
   }

   private void placeBlock(BlockPos blockPos, EnumFacing enumFacing) {
      int n = this.slot.getValue() - 1;
      ItemStack itemStack = this.minecraft.thePlayer.inventory.getStackInSlot(n);
      double d = blockPos.getX();
      double d2 = blockPos.getY();
      double d3 = blockPos.getZ();
      float[] fArray = RotationUtils.getHitVecOffset(blockPos, enumFacing);
      if (this.spoofMode.checkText2("Basic")) {
         this.sendPacketSilently(new C09PacketHeldItemChange(n));
      }

      if (this.isHypixelSprint()) {
         this.pendingPackets.add(new C08PacketPlayerBlockPlacement(blockPos, enumFacing.getIndex(), itemStack, fArray[0], fArray[1], fArray[2]));
         this.pendingPackets.add(new C0APacketAnimation());
      } else {
         this.sendPacket(new C08PacketPlayerBlockPlacement(blockPos, enumFacing.getIndex(), itemStack, fArray[0], fArray[1], fArray[2]));
         this.sendPacket(new C0APacketAnimation());
      }

      if (this.spoofMode.checkText2("Basic")) {
         this.sendPacketSilently(new C09PacketHeldItemChange(this.minecraft.thePlayer.inventory.currentItem));
      }

      itemStack.onItemUse(this.minecraft.thePlayer, this.minecraft.theWorld, blockPos, enumFacing, fArray[0], fArray[1], fArray[2]);
      if (this.itemSwing.getValue()) {
         this.minecraft.thePlayer.swingItemWithoutEvent();
      }

      Block block = ((ItemBlock)this.minecraft.thePlayer.inventory.getStackInSlot(n).getItem()).getBlock();
      this.minecraft.theWorld.playSound(d, d2, d3, block.stepSound.getPlaceSound(), 1.0F, 0.8F, false);
   }

   private float[] getRotationsTo(BlockPos blockPos, EnumFacing enumFacing) {
      double d = blockPos.getX() + 0.5 - this.minecraft.thePlayer.posX + enumFacing.getFrontOffsetX() / 2.0;
      double d2 = blockPos.getZ() + 0.5 - this.minecraft.thePlayer.posZ + enumFacing.getFrontOffsetZ() / 2.0;
      double d3 = blockPos.getY() + 0.5;
      double d4 = this.minecraft.thePlayer.posY + this.minecraft.thePlayer.getEyeHeight() - d3;
      double d5 = (float)Math.sqrt(d * d + d2 * d2);
      float f = (float)(Math.atan2(d2, d) * 180.0 / Math.PI) - 90.0F;
      float f2 = (float)(Math.atan2(d4, d5) * 180.0 / Math.PI);
      if (f < 0.0F) {
         f += 360.0F;
      }

      return new float[]{f, f2};
   }

   @EventTarget
   public void onSneakInput(SneakInputEvent sneakInputEvent) {
      sneakInputEvent.setSneaking(false);
   }

   public void setSettingChangeEvent(SettingChangeEvent settingChangeEvent) {
      if ((settingChangeEvent == null || settingChangeEvent.getSettingKey().equals("SF_ROTATIONS_METHOD")) && this.rotationsMethod.checkText2("Basic")) {
         this.notify(
            this.getDisplayName(),
            "Rotations Method was set to BACKWARD due to unstable " + this.rotationsMethod.getValue().toUpperCase() + " bypass",
            3500,
            NotificationType.WARNING
         );
         this.rotationsMethod.setValue("Backward");
      }

      if ((settingChangeEvent == null || settingChangeEvent.getSettingKey().equals("SF_PLACE_METHOD")) && !this.placeMethod.checkText2("Pre")) {
         this.notify(
            this.getDisplayName(),
            "Place Method was set to PRE due to unstable " + this.placeMethod.getValue().toUpperCase() + " bypass",
            3500,
            NotificationType.WARNING
         );
         this.placeMethod.setValue("Pre");
      }

      if ((settingChangeEvent == null || settingChangeEvent.getSettingKey().equals("SF_TOWERMOVE_METHOD")) && this.towermoveMode.checkText2("Vanilla")) {
         this.notify(
            this.getDisplayName(),
            "TowerMove Mode was set to BASIC due to unstable " + this.towermoveMode.getValue().toUpperCase() + " bypass",
            3500,
            NotificationType.WARNING
         );
         this.towermoveMode.setValue("Basic");
      }

      if (settingChangeEvent == null || settingChangeEvent.getSettingKey().equals("SF_SWAPPER")) {
         Disabler module = Modules.DISABLER.getModule();
         if ((!module.isEnabled() || !module.isEnabled3()) && this.swapper.getValue()) {
            if (module.isEnabled()) {
               this.notify(
                  this.getDisplayName(), "You need to enable Inventory Click Bypass feature in Disabler module to bypass Swapper", 5000, NotificationType.WARNING
               );
            } else {
               this.notify(this.getDisplayName(), "You need to enable Disabler module to bypass Swapper", 3500, NotificationType.WARNING);
            }

            this.swapper.setValue(false);
         }
      }

      if ((settingChangeEvent == null || settingChangeEvent.getSettingKey().equals("SF_SPRINT_METHOD")) && this.sprintMode.checkText2("Vanilla")) {
         this.notify(this.getDisplayName(), "Sprint Mode was set to HYPIXEL due to unstable VANILLA bypass", 3500, NotificationType.WARNING);
         this.sprintMode.setValue("Hypixel");
      }

      if ((settingChangeEvent == null || settingChangeEvent.getSettingKey().equals("SF_ITEM_SPOOF_MODE")) && this.spoofMode.checkText2("Basic")) {
         this.notify(
            this.getDisplayName(),
            "Spoof Mode was set to FAKE due to unstable " + this.spoofMode.getValue().toUpperCase() + " bypass",
            3500,
            NotificationType.WARNING
         );
         this.spoofMode.setValue("Fake");
      }

      if ((settingChangeEvent == null || settingChangeEvent.getSettingKey().equals("SF_TOWER_METHOD")) && !this.towerMode.checkText2("None")) {
         this.notify(
            this.getDisplayName(), "Tower Mode was set to NONE due to unstable " + this.towerMode.getValue().toUpperCase() + " bypass", 3500, NotificationType.WARNING
         );
         this.towerMode.setValue("None");
      }
   }

   private int findLargestInventoryBlockStack() {
      int n = -1;
      int n2 = 0;
      if (this.countBlocks() == 0) {
         return -1;
      } else {
         for (int i = 9; i < 36; i++) {
            Slot slot = this.minecraft.thePlayer.inventoryContainer.getSlot(i);
            if (slot.getHasStack()) {
               Item item = slot.getStack().getItem();
               ItemStack stack = slot.getStack();
               if (item instanceof ItemBlock && this.isUsableBlock(item) && stack.stackSize > n2) {
                  n2 = stack.stackSize;
                  n = i;
               }
            }
         }

         return n;
      }
   }

   public IntegerValue getSlot() {
      return this.slot;
   }

   private void setPlayerMoveEvent(PlayerMoveEvent playerMoveEvent) {
      if (this.minecraft.thePlayer.isBlockBelow(0.76)
         && !this.minecraft.thePlayer.isBlockBelow(0.75)
         && this.minecraft.thePlayer.motionY > 0.23
         && this.minecraft.thePlayer.motionY < 0.25) {
         playerMoveEvent.setSpeed(this.minecraft.thePlayer.motionY = Math.round(this.minecraft.thePlayer.posY) - this.minecraft.thePlayer.posY);
      }

      if (this.minecraft.thePlayer.isBlockBelow(1.0E-4)) {
         playerMoveEvent.setSpeed(this.minecraft.thePlayer.motionY = 0.42F);
      }
   }

   public double[] getExpandPosition(double d) {
      BlockPos blockPos = new BlockPos(this.minecraft.thePlayer.posX, d, this.minecraft.thePlayer.posZ);
      Block block = this.minecraft.theWorld.getBlockState(blockPos).getBlock();
      MovementInput movementInput = this.minecraft.thePlayer.getMovementInput();
      float f = movementInput.getAmount();
      float f2 = movementInput.getAmount2();
      float f3 = this.minecraft.thePlayer.rotationYaw;
      double d2 = -999.0;
      double d3 = -999.0;
      double d4 = 0.0;
      double d5 = this.isEnabled2() ? 0.4 : 0.0;

      while (!this.isReplaceable(block)) {
         d2 = this.minecraft.thePlayer.posX;
         d3 = this.minecraft.thePlayer.posZ;
         if (++d4 > d5) {
            d4 = d5;
         }

         d2 += (
               f * 0.45 * MathHelper.calculateAmount2(Math.toRadians(f3 + 90.0F)) + f2 * 0.45 * MathHelper.calculateAmount(Math.toRadians(f3 + 90.0F))
            )
            * d4;
         d3 += (
               f * 0.45 * MathHelper.calculateAmount(Math.toRadians(f3 + 90.0F)) - f2 * 0.45 * MathHelper.calculateAmount2(Math.toRadians(f3 + 90.0F))
            )
            * d4;
         if (d4 == d5) {
            break;
         }

         blockPos = new BlockPos(d2, d, d3);
         block = this.minecraft.theWorld.getBlockState(blockPos).getBlock();
      }

      return new double[]{d2, d3};
   }

   private boolean isEnabled3() {
      return !this.minecraft.thePlayer.isMoving() && this.minecraft.thePlayer.getMovementInput().isEnabled();
   }

   public static BooleanValue backgroundOf(Scaffold scaffold) {
      return scaffold.background;
   }

   public static DoubleValue roundnessOf(Scaffold scaffold) {
      return scaffold.roundness;
   }

   private int findLargestHotbarBlockStack() {
      int n = -1;
      int n2 = 0;
      if (this.countBlocks() == 0) {
         return -1;
      } else {
         for (int i = 36; i < 45; i++) {
            Slot slot = this.minecraft.thePlayer.inventoryContainer.getSlot(i);
            if (slot.getHasStack()) {
               Item item = slot.getStack().getItem();
               ItemStack stack = slot.getStack();
               if (item instanceof ItemBlock && this.isUsableBlock(item) && stack.stackSize > n2) {
                  n2 = stack.stackSize;
                  n = i;
               }
            }
         }

         return n;
      }
   }

   private boolean isEnabled4() {
      return this.minecraft.thePlayer.isMoving() && !this.minecraft.thePlayer.getMovementInput().isEnabled();
   }

   public boolean isReplaceable(@NotNull Block block) {
      return !block.getMaterial().isReplaceable() ? false : !(block instanceof BlockSnow) || !(block.getBlockBoundsMaxY() > 0.125);
   }
}
