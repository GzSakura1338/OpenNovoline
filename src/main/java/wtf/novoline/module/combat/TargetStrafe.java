package wtf.novoline.module.combat;

import wtf.novoline.event.PacketEvent;
import wtf.novoline.event.EventTarget;
import wtf.novoline.module.ConfigKey;
import wtf.novoline.utils.Vec3d;
import wtf.novoline.utils.Timer;
import wtf.novoline.utils.render.Colors;
import wtf.novoline.event.SettingChangeEvent;
import wtf.novoline.event.Render3DEvent;
import wtf.novoline.event.PacketDirection;
import wtf.novoline.module.Modules;
import wtf.novoline.module.ModuleSettings;
import wtf.novoline.utils.render.RenderUtils;
import wtf.novoline.utils.RotationUtils;
import wtf.novoline.utils.hypixel.ServerUtils;
import java.awt.Color;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.network.play.server.S08PacketPlayerPosLook;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.lwjgl.opengl.GL11;
import wtf.novoline.enums.RelationType;
import wtf.novoline.event.RunTickEvent;
import wtf.novoline.event.UpdateEvent;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.value.BooleanValue;
import wtf.novoline.module.value.DoubleValue;
import wtf.novoline.module.value.IntegerValue;
import wtf.novoline.module.value.StringValue;
import wtf.novoline.module.value.MultiSelectValue;
import wtf.novoline.utils.notification.NotificationType;

public final class TargetStrafe extends Module {
   private static final Map MAP = new HashMap(13);
   @ConfigKey("range")
   private final DoubleValue range = DoubleValue.createDoubleValue(2.0).minimum(0.7).maximum(4.5);
   @ConfigKey("auto-third-person")
   private BooleanValue autoThirdPerson;
   @ConfigKey("only-target")
   private final BooleanValue onlyTarget = BooleanValue.createBooleanValue(false);
   private final Timer timer;
   private boolean reverseDirection;
   private int pointIndex;
   @ConfigKey("strafe-on")
   private MultiSelectValue<String> strafeOn;
   private boolean lastReverseDirection;
   @ConfigKey("modules-support")
   private MultiSelectValue<String> modulesSupport;
   private static final double CONSTANT_3_5 = 3.5;
   @ConfigKey("avoid-edges")
   private final BooleanValue avoidEdges;
   @ConfigKey("points")
   private final BooleanValue points = BooleanValue.createBooleanValue(false);
   @ConfigKey("strafe-mode")
   private StringValue strafeMode;
   private static final double CONSTANT_6_283185307179586 = Math.PI * 2;
   private double distanceToPoint;
   @ConfigKey("height")
   private final IntegerValue height;
   private float pointReachDistance;

   @EventTarget
   public void onRender3D(Render3DEvent render3DEvent) {
      KillAura module = Modules.KILLAURA.getModule();
      if (module.getTarget() != null
         && this.points.getValue()
         && this.minecraft.thePlayer.getDistanceToEntity(module.getTarget()) < module.getRange().getValue()
         && module.getTarget().isEntityAlive()
         && this.isStrafing()) {
         GL11.glPushMatrix();
         GL11.glEnable(3042);
         GL11.glBlendFunc(770, 771);
         GL11.glShadeModel(7425);
         GL11.glDisable(3553);
         GL11.glEnable(2848);
         GL11.glDisable(2929);
         GL11.glDisable(2896);
         GL11.glDepthMask(false);
         GL11.glHint(3154, 4354);
         this.handleRender3DEvent(render3DEvent, module.getTarget(), 4.0F, Color.BLACK);
         this.handleRender3DEvent(render3DEvent, module.getTarget(), 2.0F);
         GlStateManager.disableBlend();
         GL11.glDepthMask(true);
         GL11.glEnable(2929);
         GL11.glDisable(2848);
         GL11.glEnable(3553);
         GL11.glDisable(3042);
         GL11.glPopMatrix();
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      }
   }

   public double getDistanceToPoint() {
      return this.distanceToPoint;
   }

   private boolean isTriggerActive() {
      return this.strafeOn.isEmpty() || this.strafeOn.contains("Damage") && this.strafeOn.contains("Jump Key")
         ? this.minecraft.thePlayer.velocityTicks > 4 && this.minecraft.gameSettings.keyBindJump.isKeyDown()
         : this.strafeOn.contains("Damage") && this.minecraft.thePlayer.velocityTicks > 4
            || this.strafeOn.contains("Jump Key") && this.minecraft.gameSettings.keyBindJump.isKeyDown();
   }

   public boolean isReverseDirection() {
      return this.reverseDirection;
   }

   @EventTarget
   public void onRunTick(RunTickEvent runTickEvent) {
      if (this.isBlockedBehind()) {
         if (this.timer.hasElapsed(200L)) {
            this.reverseDirection = !this.reverseDirection;
            this.pointIndex = this.reverseDirection ? this.pointIndex - 1 : this.pointIndex + 1;
         }

         this.timer.reset();
      }

      KillAura module = Modules.KILLAURA.getModule();
      double d = this.range.getValue();
      int n = (int)(Math.PI * d);
      double d2 = (Math.PI * 2) / n;
      Entity target = module.getTarget();
      double d3 = MathHelper.calculateAmount(d2 * (this.pointIndex + 1) * d);
      double d4 = MathHelper.calculateAmount2(d2 * (this.pointIndex + 1)) * d;
      if (!this.hasGroundBelow(target.posX + d3, target.posY, target.posZ + d4)) {
         this.reverseDirection = !this.reverseDirection;
      }

      this.pointReachDistance = 0.7F;
   }

   public boolean shouldUseThirdPerson() {
      return this.isEnabled() && this.isStrafing() && this.autoThirdPerson.getValue();
   }

   private void handleRender3DEvent(Render3DEvent render3DEvent, Entity entity, float f, Color color) {
      GL11.glLineWidth(f);
      GL11.glBegin(3);
      double d = this.range.getValue();
      double d2 = (Math.PI * 2) / (Math.PI * d * this.getPointDensity());
      RenderUtils.glColor(color);

      for (double d3 = 0.0; d3 < Math.PI * 2; d3 += d2) {
         double d4 = entity.lastTickPosX
            + (entity.posX - entity.lastTickPosX) * render3DEvent.getPartialTicks()
            + Math.sin(d3) * d
            - this.minecraft.getRenderManager().renderPosX;
         double d5 = entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * render3DEvent.getPartialTicks() - this.minecraft.getRenderManager().renderPosY;
         double d6 = entity.lastTickPosZ
            + (entity.posZ - entity.lastTickPosZ) * render3DEvent.getPartialTicks()
            + Math.cos(d3) * d
            - this.minecraft.getRenderManager().renderPosZ;
         GL11.glVertex3d(d4, d5, d6);
      }

      double d7 = entity.lastTickPosX
         + (entity.posX - entity.lastTickPosX) * render3DEvent.getPartialTicks()
         + Math.sin(0.0) * d
         - this.minecraft.getRenderManager().renderPosX;
      double d8 = entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * render3DEvent.getPartialTicks() - this.minecraft.getRenderManager().renderPosY;
      double d9 = entity.lastTickPosZ
         + (entity.posZ - entity.lastTickPosZ) * render3DEvent.getPartialTicks()
         + Math.cos(0.0) * d
         - this.minecraft.getRenderManager().renderPosZ;
      GL11.glVertex3d(d7, d8, d9);
      GL11.glEnd();
   }

   private int getClosestPointIndex(Entity entity) {
      return ((StrafePoint)((List)this.getCirclePoints(entity).stream().sorted(Comparator.comparingDouble(StrafePoint::getAmount)).collect(Collectors.toList())).get(0)).intValue;
   }

   public TargetStrafe(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String name, String displayName) {
      super(moduleManager, moduleCategory, name, displayName);
      this.avoidEdges = BooleanValue.createBooleanValue(false);
      this.height = IntegerValue.createIntegerValue(5).minimum(4).maximum(10);
      this.modulesSupport = MultiSelectValue.of("Speed").withAcceptableValues("Fly", "Speed");
      this.strafeOn = MultiSelectValue.of("Damage").withAcceptableValues("Damage", "Jump Key");
      this.strafeMode = StringValue.createStringValue("Bypass").computeStringValue("Bypass", "Vanilla");
      this.autoThirdPerson = BooleanValue.createBooleanValue(false);
      this.timer = new Timer();
      this.pointReachDistance = 0.0F;
      ModuleSettings.register(new ModuleSetting("TS_RADIUS", "Radius", SettingType.SLIDER, this, this.range, 0.1));
      ModuleSettings.register(new ModuleSetting("TS_STRAFE_MODE", "Strafe Mode", SettingType.COMBOBOX, this, this.strafeMode));
      ModuleSettings.register(new ModuleSetting("TS_TAR", "Only target", SettingType.CHECKBOX, this, this.onlyTarget));
      ModuleSettings.register(new ModuleSetting("TS_TARGET_ON", "Target On", SettingType.SELECTBOX, this, this.strafeOn));
      ModuleSettings.register(new ModuleSetting("POINTS", "Draw circle", SettingType.CHECKBOX, this, this.points));
      ModuleSettings.register(new ModuleSetting("TS_AUTO_THIRD_PERSON", "Auto Third Person", SettingType.CHECKBOX, this, this.autoThirdPerson));
      ModuleSettings.register(new ModuleSetting("TS_EDGES", "Stop on Edges", SettingType.CHECKBOX, this, this.avoidEdges));
      ModuleSettings.register(
         new ModuleSetting("TS_EDGES_MIN_AMOUNT", "Maximum Height", SettingType.SLIDER, this, this.height, 1.0, this.avoidEdges::getValue)
      );
      ModuleSettings.register(new ModuleSetting("TS_SUPPORT", "Modules Support", SettingType.SELECTBOX, this, this.modulesSupport));
   }

   private boolean isBlockedBehind() {
      return !this.minecraft
            .theWorld
            .getCollidingBoundingBoxes(this.minecraft.thePlayer, this.minecraft.thePlayer.getEntityBoundingBox().offset(0.0, 0.0, -0.5))
            .isEmpty()
         || !this.minecraft
            .theWorld
            .getCollidingBoundingBoxes(this.minecraft.thePlayer, this.minecraft.thePlayer.getEntityBoundingBox().offset(0.5, 0.0, 0.0))
            .isEmpty()
         || !this.minecraft
            .theWorld
            .getCollidingBoundingBoxes(this.minecraft.thePlayer, this.minecraft.thePlayer.getEntityBoundingBox().offset(0.0, 0.0, 0.5))
            .isEmpty()
         || !this.minecraft
            .theWorld
            .getCollidingBoundingBoxes(this.minecraft.thePlayer, this.minecraft.thePlayer.getEntityBoundingBox().offset(-0.5, 0.0, 0.0))
            .isEmpty();
   }

   public BooleanValue getOnlyTarget() {
      return this.onlyTarget;
   }

   public StringValue getStrafeMode() {
      return this.strafeMode;
   }

   public void setSettingChangeEvent(SettingChangeEvent settingChangeEvent) {
      if ((settingChangeEvent == null || settingChangeEvent.getSettingKey().equals("TS_STRAFE_MODE")) && this.strafeMode.checkText2("Vanilla")) {
         this.notify(this.getDisplayName(), "Strafe Mode was set to BYPASS due to unstable VANILLA bypass", 3500, NotificationType.WARNING);
         this.strafeMode.setValue("Bypass");
      }
   }

   public void setReverseDirection(boolean flag) {
      this.reverseDirection = flag;
   }

   @EventTarget
   public void onPacket(PacketEvent packetEvent) {
      if (packetEvent.getPacketDirection() == PacketDirection.INCOMING && packetEvent.getPacket() instanceof S08PacketPlayerPosLook && this.isStrafing()) {
         S08PacketPlayerPosLook s08PacketPlayerPosLook = (S08PacketPlayerPosLook)packetEvent.getPacket();
      }
   }

   public float getStrafeYaw() {
      KillAura module = Modules.KILLAURA.getModule();
      Entity target = module.getTarget();
      double d = this.range.getValue();
      int n = (int)((int)(Math.PI * d) * this.getPointDensity());
      double d2 = (Math.PI * 2) / n;
      double d3 = MathHelper.calculateAmount(d2 * this.pointIndex) * d;
      double d4 = MathHelper.calculateAmount2(d2 * this.pointIndex) * d;
      Vec3d vec3d = new Vec3d(
         this.minecraft.thePlayer.posX, this.minecraft.thePlayer.posY + this.minecraft.thePlayer.getEyeHeight(), this.minecraft.thePlayer.posZ
      );
      Vec3d vec3d2 = this.computeVec3d(90.0F, 0.0F);
      Vec3d vec3d3 = vec3d.computeVec3d2(
         vec3d2.doubleValue * this.height.getValue().intValue(),
         vec3d2.doubleValue3 * this.height.getValue().intValue(),
         vec3d2.doubleValue2 * this.height.getValue().intValue()
      );
      MovingObjectPosition movingObjectPosition = this.minecraft.theWorld.rayTraceBlocks(vec3d, vec3d3, false, false, false);
      double d5 = Math.abs(target.posX + d3 - this.minecraft.thePlayer.posX);
      double d6 = Math.abs(target.posZ + d4 - this.minecraft.thePlayer.posZ);
      this.distanceToPoint = Math.sqrt(d5 * d5 + d6 * d6);
      if (this.distanceToPoint <= this.pointReachDistance) {
         this.pointIndex = this.pointIndex + (this.reverseDirection ? -1 : 1) % n;
         this.lastReverseDirection = this.reverseDirection;
      } else if (this.distanceToPoint > 3.0) {
         this.pointIndex = this.getClosestPointIndex(target);
      }

      return RotationUtils.getRotationsToPoint(target.posX + d3, target.posY, target.posZ + d4)[0];
   }

   private List<StrafePoint> getCirclePoints(Entity entity) {
      CopyOnWriteArrayList copyOnWriteArrayList = new CopyOnWriteArrayList();
      double d = this.range.getValue();
      int n = (int)((int)(Math.PI * d) * this.getPointDensity());

      for (int i = 0; i <= n; i++) {
         double d2 = (Math.PI * 2) / n;
         double d3 = MathHelper.calculateAmount(d2 * i) * d;
         double d4 = MathHelper.calculateAmount2(d2 * i) * d;
         copyOnWriteArrayList.add(new StrafePoint(entity.posX + d3, entity.posZ + d4, i));
      }

      return copyOnWriteArrayList;
   }

   private double getPointDensity() {
      return 8.0;
   }

   @EventTarget
   public void onUpdate(UpdateEvent updateEvent) {
      if (ServerUtils.isOnHypixel()) {
         this.notify(this.getDisplayName(), "Module does not bypass on Hypixel", 3500, NotificationType.ERROR);
         this.toggle();
      }
   }

   public boolean canStrafe(boolean flag) {
      KillAura module = Modules.KILLAURA.getModule();
      return this.isEnabled()
         && (!flag || module.shouldAttack())
         && module.getTarget() != null
         && this.minecraft.thePlayer.canEntityBeSeen(module.getTarget())
         && (!this.onlyTarget.getValue() || this.novoline.getRelationManager().checkText2(module.getTarget().getName(), RelationType.TARGET))
         && this.minecraft.thePlayer.horizontalDistanceTo(module.getTarget()) < module.getRange().getValue() + 2.0
         && this.minecraft.thePlayer.posY >= module.getTarget().posY - 3.4
         && module.getTarget().isEntityAlive()
         && this.minecraft.thePlayer.isMoving()
         && this.minecraft.thePlayer.posY <= module.getTarget().posY + 3.4
         && this.isTriggerActive()
         && (
            this.modulesSupport.contains("Speed") && Modules.SPEED.<Module>getModule().isEnabled()
               || this.modulesSupport.contains("Fly") && Modules.FLY.<Module>getModule().isEnabled()
         );
   }

   public boolean isStrafing() {
      KillAura module = Modules.KILLAURA.getModule();
      return this.isEnabled()
         && module.shouldAttack()
         && module.getTarget() != null
         && this.minecraft.thePlayer.canEntityBeSeen(module.getTarget())
         && (!this.onlyTarget.getValue() || this.novoline.getRelationManager().checkText2(module.getTarget().getName(), RelationType.TARGET))
         && this.minecraft.thePlayer.horizontalDistanceTo(module.getTarget()) < module.getRange().getValue() + 2.0
         && this.minecraft.thePlayer.posY >= module.getTarget().posY - 3.4
         && module.getTarget().isEntityAlive()
         && this.minecraft.thePlayer.isMoving()
         && this.minecraft.thePlayer.posY <= module.getTarget().posY + 3.4
         && this.isTriggerActive()
         && (
            this.modulesSupport.contains("Speed") && Modules.SPEED.<Module>getModule().isEnabled()
               || this.modulesSupport.contains("Fly") && Modules.FLY.<Module>getModule().isEnabled()
         );
   }

   private boolean hasGroundBelow(double d, double d2, double d3) {
      for (int i = (int)d2; i > 0; i--) {
         if (this.minecraft.theWorld.getBlockState(new BlockPos(d, (double)i, d3)).getBlock() != Blocks.air) {
            return true;
         }
      }

      return false;
   }

   private void handleRender3DEvent(Render3DEvent render3DEvent, Entity entity, float f) {
      GL11.glLineWidth(f);
      GL11.glBegin(3);
      double d = this.range.getValue();
      double d2 = (Math.PI * 2) / (Math.PI * d * this.getPointDensity());
      int n = 0;

      for (double d3 = 0.0; d3 < Math.PI * 2; d3 += d2) {
         double d4 = entity.lastTickPosX
            + (entity.posX - entity.lastTickPosX) * render3DEvent.getPartialTicks()
            + Math.sin(d3) * d
            - this.minecraft.getRenderManager().renderPosX;
         double d5 = entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * render3DEvent.getPartialTicks() - this.minecraft.getRenderManager().renderPosY;
         double d6 = entity.lastTickPosZ
            + (entity.posZ - entity.lastTickPosZ) * render3DEvent.getPartialTicks()
            + Math.cos(d3) * d
            - this.minecraft.getRenderManager().renderPosZ;
         RenderUtils.glColor(Colors.getHudColor((long)n));
         GL11.glVertex3d(d4, d5, d6);
         n -= 360;
      }

      double d7 = entity.lastTickPosX
         + (entity.posX - entity.lastTickPosX) * render3DEvent.getPartialTicks()
         + Math.sin(0.0) * d
         - this.minecraft.getRenderManager().renderPosX;
      double d8 = entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * render3DEvent.getPartialTicks() - this.minecraft.getRenderManager().renderPosY;
      double d9 = entity.lastTickPosZ
         + (entity.posZ - entity.lastTickPosZ) * render3DEvent.getPartialTicks()
         + Math.cos(0.0) * d
         - this.minecraft.getRenderManager().renderPosZ;
      RenderUtils.glColor(Colors.getHudColor((long)n));
      GL11.glVertex3d(d7, d8, d9);
      GL11.glEnd();
   }

   private Vec3d computeVec3d(float f, float f2) {
      float f3 = MathHelper.calculateAmount2(Math.toRadians(-f2) - (float) Math.PI);
      float f4 = MathHelper.calculateAmount(Math.toRadians(-f2) - (float) Math.PI);
      float f5 = -MathHelper.calculateAmount2(Math.toRadians(-f));
      float f6 = MathHelper.calculateAmount(Math.toRadians(-f));
      return new Vec3d(f4 * f5, f6, f3 * f5);
   }
}
