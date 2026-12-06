package wtf.novoline.module.visuals;

import wtf.novoline.event.EventTarget;
import wtf.novoline.module.ConfigKey;
import wtf.novoline.utils.Vec3d;
import wtf.novoline.utils.render.Colors;
import wtf.novoline.event.Render3DEvent;
import wtf.novoline.module.ModuleSettings;
import wtf.novoline.utils.render.RenderUtils;
import wtf.novoline.utils.RotationUtils;
import java.awt.Color;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MovingObjectPosition;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.lwjgl.opengl.GL11;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.value.BooleanValue;
import wtf.novoline.module.value.ColorValue;
import wtf.novoline.module.value.StringValue;

public class BlockOutline extends Module {
   private static final Map MAP = new HashMap(13);
   @ConfigKey("color-mode")
   private final StringValue colorMode = StringValue.createStringValue("Client").computeStringValue("Client", "Custom");
   @ConfigKey("color")
   private final ColorValue color = ColorValue.createColorValue(new Color(200, 200, 200).getRGB());
   @ConfigKey("vector")
   private final BooleanValue vector;
   @ConfigKey("mode")
   private StringValue mode = StringValue.createStringValue("Outline").computeStringValue("Chams", "Outline");

   @EventTarget
   public void onRender3D(Render3DEvent render3DEvent) {
      if (this.getMovingObjectPosition() != null
         && this.getMovingObjectPosition() != null
         && this.getMovingObjectPosition().typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) {
         BlockPos blockPos = this.getMovingObjectPosition().getBlockPos();
         if (this.mode.checkText2("Chams")) {
            this.setBlockPos(blockPos);
         } else {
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
            RenderUtils.glColor(this.getColor().getRGB());
            double d = blockPos.getX() - this.minecraft.getRenderManager().renderPosX;
            double d2 = blockPos.getY() - this.minecraft.getRenderManager().renderPosY;
            double d3 = blockPos.getZ() - this.minecraft.getRenderManager().renderPosZ;
            double d4 = this.minecraft.theWorld.getBlockState(blockPos).getBlock().getBlockBoundsMaxY()
               - this.minecraft.theWorld.getBlockState(blockPos).getBlock().getBlockBoundsMinY();
            GL11.glLineWidth(1.0F);
            GL11.glBegin(3);
            GL11.glVertex3d(d, d2, d3);
            GL11.glVertex3d(d, d2 + d4, d3);
            GL11.glEnd();
            GL11.glBegin(3);
            GL11.glVertex3d(d + 1.0, d2, d3);
            GL11.glVertex3d(d + 1.0, d2 + d4, d3);
            GL11.glEnd();
            GL11.glBegin(3);
            GL11.glVertex3d(d + 1.0, d2, d3 + 1.0);
            GL11.glVertex3d(d + 1.0, d2 + d4, d3 + 1.0);
            GL11.glEnd();
            GL11.glBegin(3);
            GL11.glVertex3d(d, d2, d3 + 1.0);
            GL11.glVertex3d(d, d2 + d4, d3 + 1.0);
            GL11.glEnd();
            GL11.glBegin(3);
            GL11.glVertex3d(d, d2, d3);
            GL11.glVertex3d(d + 1.0, d2, d3);
            GL11.glEnd();
            GL11.glBegin(3);
            GL11.glVertex3d(d, d2 + d4, d3);
            GL11.glVertex3d(d + 1.0, d2 + d4, d3);
            GL11.glEnd();
            GL11.glBegin(3);
            GL11.glVertex3d(d, d2, d3);
            GL11.glVertex3d(d, d2, d3 + 1.0);
            GL11.glEnd();
            GL11.glBegin(3);
            GL11.glVertex3d(d, d2 + d4, d3);
            GL11.glVertex3d(d, d2 + d4, d3 + 1.0);
            GL11.glEnd();
            GL11.glBegin(3);
            GL11.glVertex3d(d + 1.0, d2, d3 + 1.0);
            GL11.glVertex3d(d + 1.0, d2, d3 + 1.0);
            GL11.glEnd();
            GL11.glBegin(3);
            GL11.glVertex3d(d + 1.0, d2 + d4, d3 + 1.0);
            GL11.glVertex3d(d + 1.0, d2 + d4, d3 + 1.0);
            GL11.glEnd();
            GL11.glBegin(3);
            GL11.glVertex3d(d + 1.0, d2, d3 + 1.0);
            GL11.glVertex3d(d + 1.0, d2, d3);
            GL11.glEnd();
            GL11.glBegin(3);
            GL11.glVertex3d(d + 1.0, d2 + d4, d3 + 1.0);
            GL11.glVertex3d(d + 1.0, d2 + d4, d3);
            GL11.glEnd();
            GL11.glBegin(3);
            GL11.glVertex3d(d, d2, d3 + 1.0);
            GL11.glVertex3d(d + 1.0, d2, d3 + 1.0);
            GL11.glEnd();
            GL11.glBegin(3);
            GL11.glVertex3d(d, d2 + d4, d3 + 1.0);
            GL11.glVertex3d(d + 1.0, d2 + d4, d3 + 1.0);
            GL11.glEnd();
            GL11.glDepthMask(true);
            GL11.glEnable(2929);
            GL11.glDisable(2848);
            GL11.glEnable(3553);
            GL11.glDisable(3042);
            GL11.glPopMatrix();
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         }
      }
   }

   private Color getColor() {
      return this.colorMode.checkText2("Custom") ? this.color.getColor() : new Color(Colors.getHudColor(0L));
   }

   public MovingObjectPosition getMovingObjectPosition() {
      float collisionBorderSize = this.minecraft.thePlayer.getCollisionBorderSize();
      boolean flag = true;
      float f = this.vector.getValue() ? 250.0F : this.minecraft.playerController.getBlockReachDistance();
      Vec3d eyePosition = RotationUtils.getEyePosition();
      Vec3d vec3d2 = RotationUtils.getVectorForRotation(this.minecraft.thePlayer.rotationPitch, this.minecraft.thePlayer.rotationYaw);
      Vec3d vec3d = eyePosition.computeVec3d2(vec3d2.doubleValue * f, vec3d2.doubleValue3 * f, vec3d2.doubleValue2 * f);
      return this.minecraft.theWorld.rayTraceBlocks(eyePosition, vec3d, false, false, false);
   }

   private void setBlockPos(BlockPos blockPos) {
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
      RenderUtils.glColor(new Color(this.getColor().getRed(), this.getColor().getGreen(), this.getColor().getBlue(), 100));
      double d = blockPos.getX() - this.minecraft.getRenderManager().renderPosX;
      double d2 = blockPos.getY() - this.minecraft.getRenderManager().renderPosY;
      double d3 = blockPos.getZ() - this.minecraft.getRenderManager().renderPosZ;
      double d4 = this.minecraft.theWorld.getBlockState(blockPos).getBlock().getBlockBoundsMaxY()
         - this.minecraft.theWorld.getBlockState(blockPos).getBlock().getBlockBoundsMinY();
      double blockBoundsMinX = this.minecraft.theWorld.getBlockState(blockPos).getBlock().getBlockBoundsMinX();
      double blockBoundsMaxX = this.minecraft.theWorld.getBlockState(blockPos).getBlock().getBlockBoundsMaxX();
      double blockBoundsMinZ = this.minecraft.theWorld.getBlockState(blockPos).getBlock().getBlockBoundsMinZ();
      double blockBoundsMaxZ = this.minecraft.theWorld.getBlockState(blockPos).getBlock().getBlockBoundsMaxZ();
      GL11.glLineWidth(1.0F);
      GL11.glPolygonMode(1032, 6914);
      GL11.glBegin(7);
      GL11.glVertex3d(d + blockBoundsMinX, d2 + d4, d3 + blockBoundsMinZ);
      GL11.glVertex3d(d + blockBoundsMinX, d2 + d4, d3 + blockBoundsMaxZ);
      GL11.glVertex3d(d + blockBoundsMaxX, d2 + d4, d3 + blockBoundsMaxZ);
      GL11.glVertex3d(d + blockBoundsMaxX, d2 + d4, d3 + blockBoundsMinZ);
      GL11.glEnd();
      GL11.glBegin(7);
      GL11.glVertex3d(d + blockBoundsMaxX, d2 + d4, d3 + blockBoundsMinZ);
      GL11.glVertex3d(d + blockBoundsMaxX, d2 + d4, d3 + blockBoundsMaxZ);
      GL11.glVertex3d(d + blockBoundsMaxX, d2, d3 + blockBoundsMaxZ);
      GL11.glVertex3d(d + blockBoundsMaxX, d2, d3 + blockBoundsMinZ);
      GL11.glEnd();
      GL11.glBegin(7);
      GL11.glVertex3d(d + blockBoundsMinX, d2 + d4, d3 + blockBoundsMinZ);
      GL11.glVertex3d(d + blockBoundsMaxX, d2 + d4, d3 + blockBoundsMinZ);
      GL11.glVertex3d(d + blockBoundsMaxX, d2, d3 + blockBoundsMinZ);
      GL11.glVertex3d(d + blockBoundsMinX, d2, d3 + blockBoundsMinZ);
      GL11.glEnd();
      GL11.glBegin(7);
      GL11.glVertex3d(d + blockBoundsMinX, d2 + d4, d3 + blockBoundsMaxZ);
      GL11.glVertex3d(d + blockBoundsMinX, d2 + d4, d3 + blockBoundsMinZ);
      GL11.glVertex3d(d + blockBoundsMinX, d2, d3 + blockBoundsMinZ);
      GL11.glVertex3d(d + blockBoundsMinX, d2, d3 + blockBoundsMaxZ);
      GL11.glEnd();
      GL11.glBegin(7);
      GL11.glVertex3d(d + blockBoundsMaxX, d2 + d4, d3 + blockBoundsMaxZ);
      GL11.glVertex3d(d + blockBoundsMinX, d2 + d4, d3 + blockBoundsMaxZ);
      GL11.glVertex3d(d + blockBoundsMinX, d2, d3 + blockBoundsMaxZ);
      GL11.glVertex3d(d + blockBoundsMaxX, d2, d3 + blockBoundsMaxZ);
      GL11.glEnd();
      GL11.glBegin(7);
      GL11.glVertex3d(d + blockBoundsMaxX, d2, d3 + blockBoundsMaxZ);
      GL11.glVertex3d(d + blockBoundsMinX, d2, d3 + blockBoundsMaxZ);
      GL11.glVertex3d(d + blockBoundsMinX, d2, d3 + blockBoundsMinZ);
      GL11.glVertex3d(d + blockBoundsMaxX, d2, d3 + blockBoundsMinZ);
      GL11.glEnd();
      GL11.glDepthMask(true);
      GL11.glEnable(2929);
      GL11.glDisable(2848);
      GL11.glEnable(3553);
      GL11.glDisable(3042);
      GL11.glPopMatrix();
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
   }

   public BlockOutline(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String name, String displayName) {
      super(moduleManager, moduleCategory, name, displayName);
      this.vector = BooleanValue.createBooleanValue(false);
      ModuleSettings.register(new ModuleSetting("BO_COLOR_MODE", "Color Mode", SettingType.COMBOBOX, this, this.colorMode));
      ModuleSettings.register(
         new ModuleSetting("BO_COLOR", "Color", SettingType.COLOR_PICKER, this, this.color, null, () -> this.colorMode.checkText2("Custom"))
      );
      ModuleSettings.register(new ModuleSetting("BO_MODE", "Mode", SettingType.COMBOBOX, this, this.mode));
      ModuleSettings.register(new ModuleSetting("BO_VECTOR", "Infinite", SettingType.CHECKBOX, this, this.vector));
   }
}
