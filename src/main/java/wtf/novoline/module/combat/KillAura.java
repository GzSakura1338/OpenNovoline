package wtf.novoline.module.combat;

import net.minecraft.client.entity.EntityPlayerSP;
import wtf.novoline.utils.hypixel.HypixelGame;
import wtf.novoline.event.PacketEvent;
import wtf.novoline.event.MotionUpdateEvent;
import wtf.novoline.event.EventTarget;
import wtf.novoline.module.ConfigKey;
import wtf.novoline.utils.Vec3d;
import wtf.novoline.utils.Timer;
import wtf.novoline.utils.render.Colors;
import wtf.novoline.event.InputTickEvent;
import wtf.novoline.event.LoadWorldEvent;
import wtf.novoline.event.SettingChangeEvent;
import wtf.novoline.event.Render3DEvent;
import wtf.novoline.utils.RotationSmoother;
import wtf.novoline.event.PacketDirection;
import wtf.novoline.event.EventState;
import wtf.novoline.module.Modules;
import wtf.novoline.module.ModuleSettings;
import wtf.novoline.utils.render.RenderUtils;
import wtf.novoline.utils.RotationUtils;
import wtf.novoline.utils.hypixel.ServerUtils;
import wtf.novoline.utils.TeamUtils;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityGolem;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.monster.EntitySlime;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C02PacketUseEntity;
import net.minecraft.network.play.client.C07PacketPlayerDigging;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.network.play.client.C0APacketAnimation;
import net.minecraft.network.play.server.S45PacketTitle;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import org.checkerframework.checker.nullness.qual.NonNull;
import wtf.novoline.enums.RelationType;
import wtf.novoline.event.RunTickEvent;
import wtf.novoline.event.SlowdownEvent;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.exploits.Blink;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.value.BooleanValue;
import wtf.novoline.module.value.DoubleValue;
import wtf.novoline.module.value.IntegerValue;
import wtf.novoline.module.value.ColorValue;
import wtf.novoline.module.value.StringValue;
import wtf.novoline.module.value.MultiSelectValue;
import wtf.novoline.platform.ViaMCP;
import wtf.novoline.utils.notification.NotificationType;

public final class KillAura extends Module {
   private static final Map MAP = new HashMap(13);
   @ConfigKey("prediction")
   private BooleanValue prediction;
   private float unusedFloat;
   @ConfigKey("min-aps")
   private IntegerValue minAps;
   @ConfigKey("no-swing")
   private BooleanValue noSwing;
   private List<Entity> currentTargets;
   @ConfigKey("attack-event")
   private StringValue attackEvent;
   @ConfigKey("server-lag-check")
   private BooleanValue serverLagCheck;
   @ConfigKey("switch-delay")
   private IntegerValue switchDelay;
   private float yaw;
   private RotationSmoother rotationSmoother;
   private float prevPitch;
   @ConfigKey("enchant-particles")
   private BooleanValue enchantParticles;
   @ConfigKey("show-autoblock-settings")
   private BooleanValue showAutoblockSettings;
   @ConfigKey("ray-trace")
   private BooleanValue rayTrace;
   private Timer switchTimer;
   @ConfigKey("ticks-existed")
   private IntegerValue ticksExisted;
   private int unusedCounter;
   @ConfigKey("esp-color")
   private ColorValue espColor;
   @ConfigKey("show-target-settings")
   private BooleanValue showTargetSettings;
   @ConfigKey("target-esp")
   private BooleanValue targetEsp;
   @ConfigKey("range")
   private DoubleValue range;
   private List<Packet> pendingPackets = new ArrayList();
   @ConfigKey("mode")
   private StringValue mode;
   @ConfigKey("auto-block-mode")
   private StringValue autoBlockMode;
   @ConfigKey("show-render-settings")
   private BooleanValue showRenderSettings;
   @ConfigKey("wall-range")
   private DoubleValue wallRange;
   private long attackDelay;
   @ConfigKey("limit-angle")
   private BooleanValue limitAngle;
   private boolean blocking;
   private float prevYaw;
   @ConfigKey("show-combat-settings")
   private BooleanValue showCombatSettings;
   @ConfigKey("fov-check")
   private IntegerValue fovCheck;
   private int switchIndex;
   @ConfigKey("max-aps")
   private IntegerValue maxAps;
   @ConfigKey("filters")
   private MultiSelectValue<String> filters;
   @ConfigKey("aura-sort")
   private StringValue auraSort;
   private Timer lagTimer;
   @ConfigKey("attack-method")
   private StringValue attackMethod;
   @ConfigKey("block-range")
   private DoubleValue blockRange;
   @ConfigKey("assistance")
   private BooleanValue assistance;
   @ConfigKey("auto-block")
   private BooleanValue autoBlock;
   @ConfigKey("auto-disable")
   private BooleanValue autoDisable;
   @ConfigKey("show-assistance-settings")
   private BooleanValue showAssistanceSettings;
   @ConfigKey("rotations")
   private BooleanValue rotations;
   private Timer attackTimer;
   @ConfigKey("show-rotations-settings")
   private BooleanValue showRotationsSettings;
   @ConfigKey("rotations-mode")
   private StringValue rotationsMode;
   @ConfigKey("esp-color-type")
   private StringValue espColorType;
   private float pitch;
   @ConfigKey("max-targets")
   private IntegerValue maxTargets;
   private float unusedFloat2;
   private Entity target;
   @ConfigKey("targets")
   private MultiSelectValue<String> targets;
   @ConfigKey("max-angle")
   private IntegerValue maxAngle;
   @ConfigKey("show-features-settings")
   private BooleanValue showFeaturesSettings;
   @ConfigKey("critical-particles")
   private BooleanValue criticalParticles;

   @EventTarget
   public void onMotionUpdate(MotionUpdateEvent motionUpdateEvent) {
      if (motionUpdateEvent.getEventState() == EventState.PRE && this.shouldRotate()) {
         float[] fArray = RotationUtils.getRotationsToEntity(this.target);
         float f = this.limitAngle.getValue() ? this.rotationSmoother.approach(fArray[0], this.maxAngle) : fArray[0];
         float f2 = fArray[1];
         if (this.rotationsMode.checkText2("GCD")) {
            f = RotationUtils.applyGcdDuplicate(f);
            f2 = RotationUtils.applyGcd(f2);
         }

         this.prevYaw = this.yaw;
         this.prevPitch = this.pitch;
         motionUpdateEvent.setYaw(this.yaw = f);
         motionUpdateEvent.setPitch(this.pitch = f2);
      }
   }

   private float[] getRotationsTo(Entity entity) {
      if (entity == null) {
         return null;
      } else {
         EntityPlayerSP entityPlayerSP = this.minecraft.thePlayer;
         double d = entity.posX + (this.prediction.getValue() ? entity.motionX : 0.0);
         double d2 = entity.posY + (this.prediction.getValue() ? entity.motionY : 0.0);
         double d3 = entity.posZ + (this.prediction.getValue() ? entity.motionZ : 0.0);
         double d4 = d - entityPlayerSP.posX;
         double d5 = d2 + entity.getEyeHeight() * 0.9 - (entityPlayerSP.posY + entityPlayerSP.getEyeHeight());
         double d6 = d3 - entityPlayerSP.posZ;
         double d7 = (float)Math.sqrt(d4 * d4 + d6 * d6);
         float f = (float)(Math.atan2(d6, d4) * 180.0 / Math.PI) - 90.0F;
         float f2 = (float)(-(Math.atan2(d5, d7) * 180.0 / Math.PI));
         return new float[]{
            entityPlayerSP.rotationYaw + MathHelper.wrapAngleTo180_float(f - entityPlayerSP.rotationYaw),
            entityPlayerSP.rotationPitch + MathHelper.wrapAngleTo180_float(f2 - entityPlayerSP.rotationPitch)
         };
      }
   }

   public boolean shouldAutoblockAnd(Boolean... booleanValueArray) {
      return Arrays.stream(booleanValueArray).allMatch(booleanValue -> booleanValue) && this.shouldAutoblock();
   }

   public float getPitch() {
      return this.pitch;
   }

   public boolean isValidTarget(@NonNull Entity entity) {
      if (entity.isEntityAlive() && (!entity.isInvisible() || this.targets.contains("Invisibles"))) {
         if (entity instanceof EntityMob || entity instanceof EntitySlime || entity instanceof EntityGolem) {
            return this.targets.contains("Mobs");
         }

         if (entity instanceof EntityAnimal || entity instanceof EntityVillager) {
            return this.targets.contains("Animals");
         }

         if (entity instanceof EntityPlayer) {
            boolean flag = ServerUtils.isOnHypixel() && ServerUtils.isPlaying(HypixelGame.BW);
            boolean flag2 = !flag || !entity.getDisplayName().getFormattedText().replace("§r", "").equals(entity.getName());
            return this.targets.contains("Players")
               && entity != this.minecraft.thePlayer
               && flag2
               && !this.novoline.getRelationManager().checkText2(entity.getName(), RelationType.FRIEND)
               && (!this.filters.contains("Armor") || this.hasArmor((EntityPlayer)entity))
               && (!this.filters.contains("Teams") || !TeamUtils.isTeammate(entity));
         }
      }

      return false;
   }

   public void setSettingChangeEvent(SettingChangeEvent settingChangeEvent) {
      if ((settingChangeEvent == null || settingChangeEvent.getSettingKey().equals("KA_ATTACK_EVENT")) && this.attackEvent.checkText2("Post")) {
         this.notify(this.getDisplayName(), "Attack Event was set to PRE due to unstable POST bypass", 3500, NotificationType.WARNING);
         this.attackEvent.setValue("Pre");
      }

      if ((settingChangeEvent == null || settingChangeEvent.getSettingKey().equals("KA_ATTACK_METHOD")) && !this.attackMethod.checkText2("Auto")) {
         this.notify(
            this.getDisplayName(),
            "Attack Method was set to AUTO due to unstable " + this.attackMethod.getValue().toUpperCase() + " bypass",
            3500,
            NotificationType.WARNING
         );
         this.attackMethod.setValue("Auto");
      }

      if ((settingChangeEvent == null || settingChangeEvent.getSettingKey().equals("KA_AUTOBLOCK_MODE")) && !this.autoBlockMode.checkText2("Hypixel") && !this.autoBlockMode.checkText2("Fake")) {
         this.notify(
            this.getDisplayName(),
            "Autoblock Method was set to HYPIXEL due to unstable " + this.autoBlockMode.getValue().toUpperCase() + " bypass",
            4000,
            NotificationType.WARNING
         );
         this.autoBlockMode.setValue("Hypixel");
      }

      if ((settingChangeEvent == null || settingChangeEvent.getSettingKey().equals("KA_ROTATIONS")) && !this.rotations.getValue()) {
         this.notify(this.getDisplayName(), "Rotations keept enabled for your safety", 2500, NotificationType.WARNING);
         this.rotations.setValue(true);
      }
   }

   public IntegerValue getSwitchDelay() {
      return this.switchDelay;
   }

   public EntityPlayer getTargetPlayer() {
      return this.target instanceof EntityPlayer ? (EntityPlayer)this.target : null;
   }

   private boolean passesTicksExisted() {
      return this.minecraft.thePlayer.ticksExisted < this.ticksExisted.getValue() || this.target.ticksExisted > this.ticksExisted.getValue();
   }

   private boolean isUsingBow() {
      return this.minecraft.thePlayer.getHeldItem() != null
         && this.minecraft.thePlayer.getHeldItem().getItem() instanceof ItemBow
         && this.minecraft.gameSettings.keyBindUseItem.isKeyDown();
   }

   public List<Entity> getCurrentTargets() {
      return this.currentTargets;
   }

   public float getPrevPitch() {
      return this.prevPitch;
   }

   public void tryAttack() {
      if (this.attackTimer.hasElapsed(this.attackDelay)) {
         if (this.mode.checkText2("Multi")) {
            this.attackAll(this.getTargetsInAttackRange());
         } else {
            this.attack(this.target);
         }

         this.attackDelay = 1000L / ThreadLocalRandom.current().nextInt(this.minAps.getValue(), this.maxAps.getValue() + 1);
         this.attackTimer.reset();
      }
   }

   @EventTarget
   public void onMotionUpdate2(MotionUpdateEvent motionUpdateEvent) {
      if (motionUpdateEvent.getEventState() == EventState.PRE) {
         if (this.countTargetsInRange() > 0) {
            this.currentTargets = this.getTargetsInAttackRange();
         } else {
            this.currentTargets = this.getSortedTargets(this.auraSort.getValue());
         }

         if (this.target != null && !this.target.isEntityAlive()) {
            this.target = null;
         }

         if (this.currentTargets == null) {
            return;
         }

         if (this.mode.checkText2("Multi")) {
            this.target = (Entity)this.currentTargets.get(0);
            return;
         }

         if (this.switchTimer.hasElapsed(this.switchDelay.getValue().intValue())) {
            this.nextSwitchTarget();
         }

         if (!this.hasMarkedTargetInRange(this.getEffectiveMode().equals("Switch"))) {
            if (this.target == null) {
               this.target = (Entity)this.currentTargets.get(this.getEffectiveMode().equals("Switch") ? this.switchIndex : 0);
               return;
            }

            if (this.minecraft.thePlayer.getDistanceToEntity(this.target) > this.getAttackRange() && this.countTargetsInRange() > 0) {
               this.target = this.findTarget();
            } else if (this.minecraft.thePlayer.getDistanceToEntity(this.target) > this.getBlockRange()) {
               this.target = null;
               this.nextSwitchTarget();
            } else if (!this.target.isEntityAlive() && ((EntityLivingBase)this.target).getHealth() <= 0.0F) {
               this.target = null;
               this.nextSwitchTarget();
            } else if (this.getEffectiveMode().equals("Switch")) {
               this.target = (Entity)this.currentTargets.get(this.switchIndex);
            }

            return;
         }

         for (Entity entity : this.currentTargets) {
            if (this.novoline.getRelationManager().checkText2(entity.getName(), RelationType.TARGET)) {
               this.target = entity;
            }
         }
      }
   }

   public DoubleValue getBlockRange2() {
      return this.blockRange;
   }

   private float getArmorValue(ItemStack[] itemStackArray) {
      float f = 0.0F;

      for (ItemStack itemStack : itemStackArray) {
         if (itemStack != null && itemStack.getItem() instanceof ItemArmor) {
            ItemArmor itemArmor = (ItemArmor)itemStack.getItem();
            f = (float)(
               f
                  + (
                     itemArmor.damageReduceAmount
                        + (100 - itemArmor.damageReduceAmount) * EnchantmentHelper.getEnchantmentLevel(Enchantment.protection.effectId, itemStack) * 0.0075
                  )
            );
            f = (float)(f + EnchantmentHelper.getEnchantmentLevel(Enchantment.blastProtection.effectId, itemStack) / 100.0);
            f = (float)(f + EnchantmentHelper.getEnchantmentLevel(Enchantment.fireProtection.effectId, itemStack) / 100.0);
            f = (float)(f + EnchantmentHelper.getEnchantmentLevel(Enchantment.thorns.effectId, itemStack) / 100.0);
            f = (float)(f + EnchantmentHelper.getEnchantmentLevel(Enchantment.unbreaking.effectId, itemStack) / 50.0);
            f = (float)(f + EnchantmentHelper.getEnchantmentLevel(Enchantment.projectileProtection.effectId, itemStack) / 100.0);
         }
      }

      return f;
   }

   private boolean isServerLagging() {
      return this.serverLagCheck.getValue() && this.lagTimer.hasElapsed(100L);
   }

   public BooleanValue getRotations() {
      return this.rotations;
   }

   public void setSettingChangeEvent3(SettingChangeEvent settingChangeEvent) {
      if (settingChangeEvent == null || settingChangeEvent.getSettingKey().equals("KA_MINIMUM_APS") || settingChangeEvent.getSettingKey().equals("KA_MAXIMUM_APS")) {
         if (this.maxAps.getValue() < this.minAps.getValue()) {
            this.minAps.setValue((Integer)this.maxAps.getValue());
         } else if (this.minAps.getValue() > this.maxAps.getValue()) {
            this.maxAps.setValue((Integer)this.minAps.getValue());
         }
      }

      if (settingChangeEvent == null || settingChangeEvent.getSettingKey().equals("KA_ATTACK_RANGE") || settingChangeEvent.getSettingKey().equals("KA_WALL_RANGE") || settingChangeEvent.getSettingKey().equals("KA_AUTOBLOCK_RANGE")) {
         if (this.range.getValue() < this.wallRange.getValue()) {
            this.wallRange.setValue((Double)this.range.getValue());
         } else if (this.wallRange.getValue() > this.range.getValue()) {
            this.range.setValue((Double)this.wallRange.getValue());
         }

         if (this.autoBlock.getValue()) {
            if (this.blockRange.getValue() < this.range.getValue()) {
               this.range.setValue((Double)this.blockRange.getValue());
            } else if (this.range.getValue() > this.blockRange.getValue()) {
               this.blockRange.setValue((Double)this.range.getValue());
            }
         }
      }

      if ((settingChangeEvent == null || settingChangeEvent.getSettingKey().equals("KA_AUTOBLOCK")) && this.autoBlock.getValue()) {
         if (this.blockRange.getValue() < this.range.getValue()) {
            this.range.setValue((Double)this.blockRange.getValue());
         } else if (this.range.getValue() > this.blockRange.getValue()) {
            this.blockRange.setValue((Double)this.range.getValue());
         }
      }
   }

   public boolean isBlockingWithAny(String... stringArray) {
      return this.autoBlockMode.checkTextArray(stringArray) && this.shouldAutoblock();
   }

   public MultiSelectValue<String> getFilters() {
      return this.filters;
   }

   private double getYawDifference(Entity entity) {
      float[] fArray = this.getRotationsTo(entity);
      float f = (int)fArray[0];
      return this.minecraft.thePlayer.rotationYaw > f ? this.minecraft.thePlayer.rotationYaw - f : f - this.minecraft.thePlayer.rotationYaw;
   }

   @EventTarget
   public void onRender3D(Render3DEvent render3DEvent) {
      if (this.targetEsp.getValue() && (this.shouldAutoblock() || this.shouldAttack())) {
         if (this.mode.checkText2("Multi")) {
            int n = 0;

            for (Entity entity : this.getTargetsInAttackRange()) {
               RenderUtils.drawTargetRing(entity, this.getEspColor(this.target, n));
               n -= 600;
            }
         } else {
            RenderUtils.drawTargetRing(this.target, this.getEspColor(this.target, 0));
         }
      }
   }

   @EventTarget
   public void onLoadWorld(LoadWorldEvent loadWorldEvent) {
      if (this.autoDisable.getValue()) {
         this.notify(this.getDisplayName(), "Module was disabled due to world change", 3000, NotificationType.WARNING);
         this.toggle();
      }
   }

   public MultiSelectValue<String> getTargets() {
      return this.targets;
   }

   public boolean isBlockingWith(String string) {
      return this.autoBlockMode.checkText2(string) && this.shouldAutoblock();
   }

   private boolean passesRayTrace() {
      TargetStrafe module = Modules.TARGETSTRAFE.getModule();
      return !this.rotations.getValue()
         || this.mode.checkText2("Multi")
         || !this.rayTrace.getValue()
         || this.getMovingObjectPosition() != null
         || this.novoline.getRelationManager().checkText2(this.target.getName(), RelationType.TARGET)
         || module.canStrafe(false) && this.checkModulesArray(Modules.FLY);
   }

   public MovingObjectPosition getMovingObjectPosition() {
      float collisionBorderSize = this.target.getCollisionBorderSize();
      Vec3d eyePosition = RotationUtils.getEyePosition();
      Vec3d vec3d = RotationUtils.getVectorForRotation(this.pitch, this.yaw);
      Vec3d vec3d3 = eyePosition.computeVec3d2(vec3d.doubleValue * this.getAttackRange(), vec3d.doubleValue3 * this.getAttackRange(), vec3d.doubleValue2 * this.getAttackRange());
      return this.target.getEntityBoundingBox().expand(collisionBorderSize, collisionBorderSize, collisionBorderSize).calculateIntercept(eyePosition, vec3d3);
   }

   public DoubleValue getRange() {
      return this.range;
   }

   public KillAura(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String displayName) {
      super(moduleManager, moduleCategory, displayName);
      this.currentTargets = new ArrayList();
      this.attackTimer = new Timer();
      this.switchTimer = new Timer();
      this.lagTimer = new Timer();
      this.mode = StringValue.createStringValue("Switch").computeStringValue("Multi", "Switch", "Single");
      this.maxTargets = IntegerValue.createIntegerValue(1).minimum(1).maximum(20);
      this.auraSort = StringValue.createStringValue("Distance").computeStringValue("Distance", "Health", "Armor", "FOV", "HurtTime");
      this.switchDelay = IntegerValue.createIntegerValue(400).minimum(50).maximum(1000);
      this.attackEvent = StringValue.createStringValue("Pre").computeStringValue("Pre", "Post", "Tick");
      this.attackMethod = StringValue.createStringValue("Auto").computeStringValue("Auto", "1.8.X", "1.9+");
      this.minAps = IntegerValue.createIntegerValue(5).minimum(1).maximum(20);
      this.maxAps = IntegerValue.createIntegerValue(5).minimum(1).maximum(20);
      this.range = DoubleValue.createDoubleValue(3.5).minimum(3.0).maximum(7.0);
      this.wallRange = DoubleValue.createDoubleValue(3.5).minimum(3.0).maximum(7.0);
      this.noSwing = BooleanValue.createBooleanValue(false);
      this.targets = MultiSelectValue.of("Players").withAcceptableValues("Players", "Animals", "Mobs", "Invisibles");
      this.filters = MultiSelectValue.of("Teams").withAcceptableValues("Teams", "Armor");
      this.fovCheck = IntegerValue.createIntegerValue(180).minimum(30).maximum(180);
      this.ticksExisted = IntegerValue.createIntegerValue(50).minimum(0).maximum(100);
      this.rotations = BooleanValue.createBooleanValue(false);
      this.rotationsMode = StringValue.createStringValue("Basic").computeStringValue("Basic", "GCD");
      this.prediction = BooleanValue.createBooleanValue(false);
      this.rayTrace = BooleanValue.createBooleanValue(false);
      this.limitAngle = BooleanValue.createBooleanValue(false);
      this.maxAngle = IntegerValue.createIntegerValue(30).minimum(5).maximum(90);
      this.autoBlock = BooleanValue.createBooleanValue(false);
      this.autoBlockMode = StringValue.createStringValue("Post").computeStringValue("Pre", "Post", "Hypixel", "Fake");
      this.blockRange = DoubleValue.createDoubleValue(3.5).minimum(3.0).maximum(7.0);
      this.assistance = BooleanValue.createBooleanValue(false);
      this.serverLagCheck = BooleanValue.createBooleanValue(false);
      this.autoDisable = BooleanValue.createBooleanValue(true);
      this.targetEsp = BooleanValue.createBooleanValue(true);
      this.criticalParticles = BooleanValue.createBooleanValue(true);
      this.enchantParticles = BooleanValue.createBooleanValue(true);
      this.espColorType = StringValue.createStringValue("Custom").computeStringValue("Custom", "Synced", "Team");
      this.espColor = ColorValue.createColorValue(Color.WHITE.getRGB());
      this.showTargetSettings = BooleanValue.createBooleanValue(true);
      this.showCombatSettings = BooleanValue.createBooleanValue(true);
      this.showFeaturesSettings = BooleanValue.createBooleanValue(true);
      this.showRotationsSettings = BooleanValue.createBooleanValue(true);
      this.showAutoblockSettings = BooleanValue.createBooleanValue(true);
      this.showRenderSettings = BooleanValue.createBooleanValue(true);
      this.showAssistanceSettings = BooleanValue.createBooleanValue(true);
      ModuleSettings.register(new ModuleSetting("KA_MODE", "Mode", SettingType.COMBOBOX, this, this.mode));
      ModuleSettings.register(
         new ModuleSetting(
            "KA_MAXIMUM_TARGETS",
            "Maximum Targets",
            SettingType.SLIDER,
            this,
            this.maxTargets,
            1.0,
            (Supplier<Boolean>)(() -> this.mode.checkText2("Multi"))
         )
      );
      ModuleSettings.register(new ModuleSetting("KA_SORT_TYPE", "Sort Type", SettingType.COMBOBOX, this, this.auraSort, () -> this.mode.checkText2("Single")));
      ModuleSettings.register(
         new ModuleSetting(
            "KA_SWITCH_DELAY", "Switch Delay", SettingType.SLIDER, this, this.switchDelay, 50.0, (Supplier<Boolean>)(() -> this.mode.checkText2("Switch"))
         )
      );
      ModuleSettings.register(new ModuleSetting("KA_TARGET_SECTION", "TARGET", SettingType.SEPARATOR, this, this.showTargetSettings));
      ModuleSettings.register(new ModuleSetting("KA_TARGET_LIST", "List", SettingType.SELECTBOX, this, this.targets, this.showTargetSettings::getValue));
      ModuleSettings.register(new ModuleSetting("KA_TARGET_FILTER", "Filter", SettingType.SELECTBOX, this, this.filters, this.showTargetSettings::getValue));
      ModuleSettings.register(
         new ModuleSetting("KA_TARGET_TICKS_EXISTED", "Ticks Existed", SettingType.SLIDER, this, this.ticksExisted, 5.0, this.showTargetSettings::getValue)
      );
      ModuleSettings.register(new ModuleSetting("KA_FOV_CHECK", "Fov", SettingType.SLIDER, this, this.fovCheck, 5.0, this.showTargetSettings::getValue));
      ModuleSettings.register(new ModuleSetting("KA_COMBAT_SECTION", "COMBAT", SettingType.SEPARATOR, this, this.showCombatSettings));
      ModuleSettings.register(new ModuleSetting("KA_ATTACK_EVENT", "Attack Event", SettingType.COMBOBOX, this, this.attackEvent, this.showCombatSettings::getValue));
      ModuleSettings.register(new ModuleSetting("KA_ATTACK_METHOD", "Attack Method", SettingType.COMBOBOX, this, this.attackMethod, this.showCombatSettings::getValue));
      ModuleSettings.register(new ModuleSetting("KA_MINIMUM_APS", "Minimum APS", SettingType.SLIDER, this, this.minAps, 1.0, this.showCombatSettings::getValue));
      ModuleSettings.register(new ModuleSetting("KA_MAXIMUM_APS", "Maximum APS", SettingType.SLIDER, this, this.maxAps, 1.0, this.showCombatSettings::getValue));
      ModuleSettings.register(new ModuleSetting("KA_ATTACK_RANGE", "Attack Range", SettingType.SLIDER, this, this.range, 0.1, this.showCombatSettings::getValue));
      ModuleSettings.register(new ModuleSetting("KA_WALL_RANGE", "Wall Range", SettingType.SLIDER, this, this.wallRange, 0.1, this.showCombatSettings::getValue));
      ModuleSettings.register(new ModuleSetting("KA_NO_SWING", "No Swing", SettingType.CHECKBOX, this, this.noSwing, this.showCombatSettings::getValue));
      ModuleSettings.register(new ModuleSetting("KA_FEATURES", "FEATURES", SettingType.SEPARATOR, this, this.showFeaturesSettings));
      ModuleSettings.register(new ModuleSetting("KA_ROTATIONS", "Rotations", SettingType.CHECKBOX, this, this.rotations, this.showFeaturesSettings::getValue));
      ModuleSettings.register(new ModuleSetting("KA_AUTOBLOCK", "Autoblock", SettingType.CHECKBOX, this, this.autoBlock, this.showFeaturesSettings::getValue));
      ModuleSettings.register(new ModuleSetting("KA_ASSISTANCE", "Assistance", SettingType.CHECKBOX, this, this.assistance, this.showFeaturesSettings::getValue));
      ModuleSettings.register(new ModuleSetting("KA_ROTATIONS_SECTION", "ROTATIONS", SettingType.SEPARATOR, this, this.showRotationsSettings, this.rotations::getValue));
      ModuleSettings.register(
         new ModuleSetting(
            "KA_ROTATIONS_MODE", "Method", SettingType.COMBOBOX, this, this.rotationsMode, () -> this.showRotationsSettings.getValue() && this.rotations.getValue()
         )
      );
      ModuleSettings.register(
         new ModuleSetting(
            "KA_ROTATIONS_RAY_TRACE", "Ray Trace", SettingType.CHECKBOX, this, this.rayTrace, () -> this.showRotationsSettings.getValue() && this.rotations.getValue()
         )
      );
      ModuleSettings.register(
         new ModuleSetting(
            "KA_ROTATIONS_PREDICTION", "Prediction", SettingType.CHECKBOX, this, this.prediction, () -> this.showRotationsSettings.getValue() && this.rotations.getValue()
         )
      );
      ModuleSettings.register(
         new ModuleSetting(
            "KA_ROTATIONS_LIMIT_ANGLE",
            "Limit Angle Change",
            SettingType.CHECKBOX,
            this,
            this.limitAngle,
            () -> this.showRotationsSettings.getValue() && this.rotations.getValue()
         )
      );
      ModuleSettings.register(
         new ModuleSetting(
            "KA_ROTATIONS_MAX_ANGLE",
            "Max Angle",
            SettingType.SLIDER,
            this,
            this.maxAngle,
            5.0,
            (Supplier<Boolean>)(() -> this.showRotationsSettings.getValue() && this.rotations.getValue() && this.limitAngle.getValue())
         )
      );
      ModuleSettings.register(new ModuleSetting("KA_AUTOBLOCK_SECTION", "AUTOBLOCK", SettingType.SEPARATOR, this, this.showAutoblockSettings, this.autoBlock::getValue));
      ModuleSettings.register(
         new ModuleSetting("KA_AUTOBLOCK_MODE", "Method", SettingType.COMBOBOX, this, this.autoBlockMode, () -> this.showAutoblockSettings.getValue() && this.autoBlock.getValue())
      );
      ModuleSettings.register(
         new ModuleSetting(
            "KA_AUTOBLOCK_RANGE",
            "Block Range",
            SettingType.SLIDER,
            this,
            this.blockRange,
            0.1,
            (Supplier<Boolean>)(() -> this.showAutoblockSettings.getValue() && this.autoBlock.getValue())
         )
      );
      ModuleSettings.register(new ModuleSetting("KA_RENDER", "RENDER", SettingType.SEPARATOR, this, this.showRenderSettings));
      ModuleSettings.register(
         new ModuleSetting("KA_CRITICAL_PARTICLES", "Critical Particles", SettingType.CHECKBOX, this, this.criticalParticles, this.showRenderSettings::getValue)
      );
      ModuleSettings.register(
         new ModuleSetting("KA_ENCHANT_PARTICLES", "Enchant Particles", SettingType.CHECKBOX, this, this.enchantParticles, this.showRenderSettings::getValue)
      );
      ModuleSettings.register(new ModuleSetting("KA_TARGET_ESP", "Target ESP", SettingType.CHECKBOX, this, this.targetEsp, this.showRenderSettings::getValue));
      ModuleSettings.register(
         new ModuleSetting(
            "KA_ESP_COLOR_TYPE", "ESP Color Type", SettingType.COMBOBOX, this, this.espColorType, () -> this.targetEsp.getValue() && this.showRenderSettings.getValue()
         )
      );
      ModuleSettings.register(
         new ModuleSetting(
            "KA_ESP_COLOR",
            "ESP Color",
            SettingType.COLOR_PICKER,
            this,
            this.espColor,
            null,
            () -> this.targetEsp.getValue() && this.showRenderSettings.getValue() && this.espColorType.checkText2("Custom")
         )
      );
      ModuleSettings.register(new ModuleSetting("KA_ASSITANCE_SECTION", "ASSISTANCE", SettingType.SEPARATOR, this, this.showAssistanceSettings, this.assistance::getValue));
      ModuleSettings.register(
         new ModuleSetting(
            "KA_SERVER_LAG_CHECK",
            "Server Lag Check",
            SettingType.CHECKBOX,
            this,
            this.serverLagCheck,
            () -> this.assistance.getValue() && this.showAssistanceSettings.getValue()
         )
      );
      ModuleSettings.register(
         new ModuleSetting(
            "KA_AUTO_DISABLE", "Auto Disable", SettingType.CHECKBOX, this, this.autoDisable, () -> this.assistance.getValue() && this.showAssistanceSettings.getValue()
         )
      );
   }

   private boolean isInFov() {
      if (this.target == null) {
         return false;
      } else {
         float[] fArray = RotationUtils.getRotationsToEntity(this.target);
         int n = (int)fArray[1];
         int n2 = (int)fArray[0];
         int n3 = (int)this.minecraft.thePlayer.rotationYaw;
         int n4 = (int)this.minecraft.thePlayer.rotationPitch;
         int n5 = Math.abs(n3 - n2);
         int n6 = Math.abs(n4 - n);
         TargetStrafe module = Modules.TARGETSTRAFE.getModule();
         return n5 <= this.fovCheck.getValue() && n6 <= this.fovCheck.getValue() || module.canStrafe(false) && this.checkModulesArray(Modules.FLY);
      }
   }

   public Entity getTarget() {
      return this.target;
   }

   public List<Entity> getTargetsInRange() {
      double d = this.shouldAutoblock() ? this.getBlockRange() : this.getAttackRange();
      return (List<Entity>)this.getSortedTargets(this.auraSort.getValue())
         .stream()
         .filter(entity -> this.minecraft.thePlayer.getDistanceToEntity(entity) <= d)
         .collect(Collectors.toList());
   }

   public StringValue getMode() {
      return this.mode;
   }

   private double getWallRange() {
      return this.wallRange.getValue();
   }

   public BooleanValue getAutoBlock() {
      return this.autoBlock;
   }

   private void swing() {
      if (this.noSwing.getValue()) {
         this.sendPacket(new C0APacketAnimation());
      } else {
         this.minecraft.thePlayer.swingItem();
      }
   }

   public boolean shouldAttack() {
      Blink module = Modules.BLINK.getModule();
      boolean flag = module.isEnabled() && module.getMode().checkText2("Basic");
      return this.isEnabled()
         && !this.checkModulesArray(Modules.SCAFFOLD)
         && !flag
         && !this.isServerLagging()
         && !this.isUsingBow()
         && this.target != null
         && this.target.isEntityAlive()
         && this.passesTicksExisted()
         && this.isInFov()
         && this.passesRayTrace()
         && this.minecraft.thePlayer.getDistanceToEntity(this.target)
            <= (this.minecraft.thePlayer.canEntityBeSeen(this.target) ? this.getAttackRange() : this.getWallRange());
   }

   private boolean isInRange(Entity entity) {
      return this.minecraft.thePlayer.getDistanceToEntity(entity)
         <= (this.minecraft.thePlayer.canEntityBeSeen(entity) ? Math.max(this.getAttackRange(), this.getBlockRange()) : this.getWallRange());
   }

   @Override
   public void onEnable() {
      this.setSuffix(this.mode.getValue());
      this.yaw = this.minecraft.thePlayer.rotationYaw;
      this.prevYaw = this.minecraft.thePlayer.prevRotationYaw;
      this.pitch = this.minecraft.thePlayer.rotationPitch;
      this.prevPitch = this.minecraft.thePlayer.prevRotationPitch;
      this.rotationSmoother = new RotationSmoother(this.yaw);
      this.attackDelay = 1000L / ThreadLocalRandom.current().nextInt(this.minAps.getValue(), this.maxAps.getValue() + 1);
      this.unusedCounter = 0;
   }

   @EventTarget
   public void onPacket(PacketEvent packetEvent) {
      if (packetEvent.getPacketDirection() == PacketDirection.OUTGOING) {
         if (packetEvent.getPacket() instanceof C07PacketPlayerDigging) {
            C07PacketPlayerDigging c07PacketPlayerDigging = (C07PacketPlayerDigging)packetEvent.getPacket();
            if (this.shouldAutoblock() && c07PacketPlayerDigging.getStatus() == C07PacketPlayerDigging.Action.RELEASE_USE_ITEM) {
               packetEvent.setCancelled(true);
            }
         } else if (packetEvent.getPacket() instanceof C08PacketPlayerBlockPlacement) {
            C08PacketPlayerBlockPlacement c08PacketPlayerBlockPlacement = (C08PacketPlayerBlockPlacement)packetEvent.getPacket();
            if (this.shouldAutoblock() && c08PacketPlayerBlockPlacement.getPlacedBlockDirection() == 255 && c08PacketPlayerBlockPlacement.getStack() != null && c08PacketPlayerBlockPlacement.getStack().getItem() instanceof ItemSword) {
               packetEvent.setCancelled(true);
            }
         }
      } else {
         this.lagTimer.reset();
         if (packetEvent.getPacket() instanceof S45PacketTitle) {
            S45PacketTitle s45PacketTitle = (S45PacketTitle)packetEvent.getPacket();
            if (s45PacketTitle.getMessage().getFormattedText().equals("§cYOU DIED§r")) {
               this.notify(this.getDisplayName(), "Module was disabled due to Death", 2000, NotificationType.WARNING);
               this.toggle();
            }
         }
      }
   }

   private boolean hasMarkedTargetInRange(boolean flag) {
      for (Entity entity : this.getSortedTargets(this.auraSort.getValue())
         .stream()
         .filter(entity2 -> this.minecraft.thePlayer.getDistanceToEntity(entity2) < this.getAttackRange())
         .collect(Collectors.toCollection(ObjectArrayList::new))) {
         if (this.novoline.getRelationManager().checkText2(entity.getName(), RelationType.TARGET)) {
            return true;
         }
      }

      return false;
   }

   private Entity findTarget() {
      for (Entity entity : this.getSortedTargets(this.auraSort.getValue())) {
         if (this.minecraft.thePlayer.getDistanceToEntity(entity) <= this.getAttackRange()) {
            return entity;
         }
      }

      return null;
   }

   public boolean shouldAttackOn(String string) {
      return this.attackEvent.checkText2(string) && this.shouldAttack();
   }

   public boolean shouldAutoblock() {
      Blink module = Modules.BLINK.getModule();
      boolean flag = module.isEnabled() && module.getMode().checkText2("Basic");
      return this.isEnabled()
         && !this.checkModulesArray(Modules.SCAFFOLD)
         && !flag
         && this.autoBlock.getValue()
         && this.target != null
         && this.target.isEntityAlive()
         && this.passesTicksExisted()
         && this.isInFov()
         && this.minecraft.thePlayer.getHeldItem() != null
         && this.minecraft.thePlayer.getHeldItem().getItem() instanceof ItemSword
         && this.minecraft.thePlayer.getDistanceToEntity(this.target)
            <= (this.minecraft.thePlayer.canEntityBeSeen(this.target) ? this.getBlockRange() : this.getWallRange());
   }

   public boolean shouldRotate() {
      Blink module = Modules.BLINK.getModule();
      boolean flag = module.isEnabled() && module.getMode().checkText2("Basic");
      return this.isEnabled()
         && !this.checkModulesArray(Modules.SCAFFOLD)
         && !flag
         && this.rotations.getValue()
         && !this.isUsingBow()
         && this.target != null
         && this.target.isEntityAlive()
         && this.passesTicksExisted()
         && this.isInFov()
         && this.minecraft.thePlayer.getDistanceToEntity(this.target)
            <= (this.minecraft.thePlayer.canEntityBeSeen(this.target) ? this.getAttackRange() : this.getWallRange());
   }

   private int countTargetsInRange() {
      int n = 0;
      if (this.getSortedTargets(this.auraSort.getValue()).isEmpty()) {
         return 0;
      } else {
         for (Entity entity : this.getSortedTargets(this.auraSort.getValue())) {
            if (this.minecraft.thePlayer.getDistanceToEntity(entity) <= this.getAttackRange()) {
               n++;
            }
         }

         return n;
      }
   }

   public boolean isBlockingWith(String string, Boolean... booleanValueArray) {
      return Arrays.stream(booleanValueArray).allMatch(booleanValue -> booleanValue) && this.isBlockingWith(string);
   }

   public String getEffectiveMode() {
      TargetStrafe module = Modules.TARGETSTRAFE.getModule();
      return module.isStrafing() ? "Single" : this.mode.getValue();
   }

   @EventTarget
   public void onRunTick(RunTickEvent runTickEvent) {
      this.setSuffix(this.mode.getValue());
   }

   private List<Entity> getSortedTargets(String string) {
      List<Entity> list = ((List<Entity>)this.minecraft.theWorld.getLoadedEntityList()).stream().filter(this::isValidTarget).collect(Collectors.toList());
      if (this.getEffectiveMode().equalsIgnoreCase("Single")) {
         switch (string) {
            case "Distance":
               list = list.stream()
                  .sorted(Comparator.comparing(entity -> entity.getDistanceToEntity(this.minecraft.thePlayer)))
                  .collect(Collectors.toCollection(ObjectArrayList::new));
               break;
            case "Armor":
               list = list.stream()
                  .sorted(
                     Comparator.comparing(
                        entity2 -> entity2 instanceof EntityPlayer ? this.getArmorValue(((EntityPlayer)entity2).inventory.armorInventory) : 99999.0F
                     )
                  )
                  .collect(Collectors.toCollection(ObjectArrayList::new));
               break;
            case "Health":
               list = list.stream()
                  .sorted(Comparator.comparing(entity3 -> ((EntityLivingBase)entity3).getHealth()))
                  .collect(Collectors.toCollection(ObjectArrayList::new));
               break;
            case "FOV":
               list = list.stream().sorted(Comparator.comparing(this::getYawDifference)).collect(Collectors.toCollection(ObjectArrayList::new));
               break;
            case "HurtTime":
               list = list.stream().sorted(Comparator.comparing(entity4 -> entity4.hurtResistantTime)).collect(Collectors.toCollection(ObjectArrayList::new));
         }
      }

      List<Entity> list2 = list.stream().filter(this::isInRange).collect(Collectors.toList());
      return this.getEffectiveMode().equals("Multi") ? list2.subList(0, Math.min(list2.size(), this.maxTargets.getValue())) : list2;
   }

   private double getBlockRange() {
      return this.blockRange.getValue();
   }

   private void attack(Entity entity) {
      if ((ViaMCP.getViaMCP().getVersion() <= 47 || !this.attackMethod.checkText2("Auto")) && !this.attackMethod.checkText2("1.9+")) {
         this.swing();
         this.sendPacket(new C02PacketUseEntity(entity, C02PacketUseEntity.Action.ATTACK));
      } else {
         this.sendPacket(new C02PacketUseEntity(entity, C02PacketUseEntity.Action.ATTACK));
         this.swing();
      }

      if (this.criticalParticles.getValue()) {
         this.minecraft.thePlayer.onCriticalHit(entity);
      }

      if (this.enchantParticles.getValue()) {
         this.minecraft.thePlayer.onEnchantmentCritical(entity);
      }
   }

   public float getYaw() {
      return this.yaw;
   }

   @EventTarget
   public void onInputTick(InputTickEvent inputTickEvent) {
      if (this.shouldAttackOn("Tick")) {
         this.tryAttack();
      }
   }

   public IntegerValue getMinAps() {
      return this.minAps;
   }

   public IntegerValue getMaxAps() {
      return this.maxAps;
   }

   @EventTarget
   public void onSlowdown(SlowdownEvent slowdownEvent) {
      if (this.shouldAutoblock()) {
         slowdownEvent.setCancelled(true);
      }
   }

   public StringValue getAuraSort() {
      return this.auraSort;
   }

   public List<Entity> getTargetsInAttackRange() {
      return (List<Entity>)this.getSortedTargets(this.auraSort.getValue())
         .stream()
         .filter(entity -> this.minecraft.thePlayer.getDistanceToEntity(entity) <= this.getAttackRange())
         .collect(Collectors.toList());
   }

   public DoubleValue getWallRange2() {
      return this.wallRange;
   }

   public void setTarget(Entity entity) {
      this.target = entity;
   }

   public StringValue getAutoBlockMode() {
      return this.autoBlockMode;
   }

   @EventTarget
   public void onSettingChange(SettingChangeEvent settingChangeEvent) {
      if (settingChangeEvent.getSettingKey().equals("KA_FILTER") && this.filters.contains("Teams") && this.target != null) {
         this.target = null;
      }
   }

   private void attackAll(List<Entity> list) {
      if (ViaMCP.getViaMCP().getVersion() > 47) {
         list.forEach(entity -> this.sendPacket(new C02PacketUseEntity(entity, C02PacketUseEntity.Action.ATTACK)));
         this.swing();
      } else {
         this.swing();
         list.forEach(entity2 -> this.sendPacket(new C02PacketUseEntity(entity2, C02PacketUseEntity.Action.ATTACK)));
      }

      this.getTargetsInAttackRange().forEach(entity3 -> {
         if (this.criticalParticles.getValue()) {
            this.minecraft.thePlayer.onCriticalHit(entity3);
         }

         if (this.enchantParticles.getValue()) {
            this.minecraft.thePlayer.onEnchantmentCritical(entity3);
         }
      });
   }

   private void nextSwitchTarget() {
      this.switchIndex = (this.switchIndex + 1) % this.currentTargets.size();
      this.switchTimer.reset();
   }

   public IntegerValue getFovCheck() {
      return this.fovCheck;
   }

   private int getEspColor(Entity entity, int n) {
      if (this.espColorType.checkText2("Synced")) {
         return Colors.getHudColor((long)n);
      } else if (this.espColorType.checkText2("Custom")) {
         return this.espColor.getValue();
      } else if (entity instanceof EntityPlayer) {
         EntityPlayer entityPlayer = (EntityPlayer)entity;
         return TeamUtils.getTeamColor(entityPlayer).getRGB();
      } else {
         return Colors.WHITE.getColor();
      }
   }

   @EventTarget
   public void onMotionUpdate3(MotionUpdateEvent motionUpdateEvent) {
      if (motionUpdateEvent.getEventState() == EventState.POST && this.shouldAttackOn("Post")) {
         this.tryAttack();
      }

      if (this.shouldAutoblock()) {
         this.blocking = !this.autoBlockMode.checkText2("Fake");
         if (this.autoBlockMode.checkText2("Pre")) {
            if (motionUpdateEvent.getEventState() == EventState.PRE) {
               this.sendPacketSilently(new C08PacketPlayerBlockPlacement(this.minecraft.thePlayer.getHeldItem()));
            }
         } else if (this.autoBlockMode.checkText2("Post")) {
            if (motionUpdateEvent.getEventState() == EventState.PRE) {
               this.unblock.run();
            } else {
               this.sendPacketSilently(new C08PacketPlayerBlockPlacement(this.minecraft.thePlayer.getHeldItem()));
            }
         } else if (this.autoBlockMode.checkText2("Hypixel") && motionUpdateEvent.getEventState() == EventState.POST) {
            this.sendPacketSilently(new C08PacketPlayerBlockPlacement(this.fakeSwordStack));
         }
      } else if (this.blocking) {
         if (this.autoBlockMode.checkText2("Hypixel")) {
            this.transactionThenUnblock.run();
         } else {
            this.unblock.run();
         }

         this.blocking = false;
      }

      if (motionUpdateEvent.getEventState() == EventState.PRE && this.shouldAttackOn("Pre")) {
         this.tryAttack();
      }
   }

   @Override
   public void onDisable() {
      this.yaw = this.minecraft.thePlayer.rotationYaw;
      this.pitch = this.minecraft.thePlayer.rotationPitch;
      this.target = null;
      this.currentTargets.clear();
      if (this.blocking) {
         this.transactionThenUnblock.run();
         this.blocking = false;
      }

      if (!this.pendingPackets.isEmpty()) {
         this.pendingPackets.forEach(this::sendPacket);
         this.pendingPackets.clear();
      }
   }

   private double getAttackRange() {
      return this.range.getValue();
   }

   private boolean hasArmor(@NonNull EntityPlayer entityPlayer) {
      return entityPlayer.inventory.armorInventory[0] != null
         || entityPlayer.inventory.armorInventory[1] != null
         || entityPlayer.inventory.armorInventory[2] != null
         || entityPlayer.inventory.armorInventory[3] != null;
   }

   public float getPrevYaw() {
      return this.prevYaw;
   }
}
