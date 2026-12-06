package wtf.novoline.command;

import java.awt.Color;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.EnumChatFormatting;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.glu.GLU;
import wtf.novoline.module.visuals.HUD;
import wtf.novoline.font.CustomFontRenderer;
import wtf.novoline.font.SfRegular16;
import wtf.novoline.module.Modules;
import wtf.novoline.utils.Checks;
import wtf.novoline.utils.RotationUtils;
import wtf.novoline.utils.render.GuiScaleUtil;
import wtf.novoline.utils.render.RenderUtils;

public final class Waypoint {
   private final int y;
   private final int z;
   private transient double[] screenPosition = new double[]{0.0, 0.0, 0.0};
   private final String name;
   private final int x;

   public int getDistance() {
      int n = (int)Math.abs(Minecraft.getMinecraft().thePlayer.posX - this.getX());
      int n2 = (int)Math.abs(Minecraft.getMinecraft().thePlayer.posY - this.getY());
      int n3 = (int)Math.abs(Minecraft.getMinecraft().thePlayer.posZ - this.getZ());
      return (int)Math.sqrt(n * n + n2 * n2 + n3 * n3);
   }

   public boolean isInView() {
      Minecraft minecraft = Minecraft.getMinecraft();
      float f = RotationUtils.getRotationsToXZY(this.getX(), this.getZ(), this.getY())[0];
      float f2 = RotationUtils.getRotationsToXZY(this.getX(), this.getZ(), this.getY())[1];
      boolean flag = false;
      float f3 = (minecraft.gameSettings.getNumber() == 0 ? minecraft.getRenderViewEntity().rotationYaw : minecraft.getRenderViewEntity().freeLookYaw)
         + (minecraft.gameSettings.getNumber() == 2 ? 180 : 0);
      return RotationUtils.getAngleDifference(f, RotationUtils.wrapAngle(f3)) < 90.0F
         && RotationUtils.getAngleDifference(f2, minecraft.gameSettings.getNumber() == 0 ? minecraft.thePlayer.rotationPitch : minecraft.thePlayer.freeLookPitch) < 90.0F;
   }

   public int getX() {
      return this.x;
   }

   public int getZ() {
      return this.z;
   }

   public Waypoint(String name, int x, int y, int z) {
      this.name = name;
      this.x = x;
      this.y = y;
      this.z = z;
   }

   public void setScreenPosition(double[] dArray) {
      this.screenPosition = dArray;
   }

   public void run() {
      ScaledResolution scaledResolution = new ScaledResolution(Minecraft.getMinecraft());
      CustomFontRenderer customFontRenderer = SfRegular16.FONT;
      if (this.isInView()) {
         GL11.glPushMatrix();
         GL11.glTranslated(
            this.screenPosition[0] / scaledResolution.getScaleFactor(),
            this.screenPosition[1] / scaledResolution.getScaleFactor(),
            this.screenPosition[2] / scaledResolution.getScaleFactor()
         );
         GuiScaleUtil.getInverseScale(true);
         switch (Minecraft.getMinecraft().gameSettings.guiScale) {
            case 0:
            case 1:
            case 2:
            case 3:
            default:
               scaledResolution.getScaledWidth();
               scaledResolution.getScaledHeight();
               customFontRenderer.getStringWidth(this.name + " " + this.getDistance() + "m");
               GL11.glTranslated(0.0, -2.5, 0.0);
               GlStateManager.disableDepth();
               RenderUtils.drawRect(
                  (float)(-(customFontRenderer.getStringWidth(this.name + " " + this.getDistance() + "m") / 2) - 2),
                  -5.0F,
                  (float)(customFontRenderer.getStringWidth(this.name + " " + this.getDistance() + "m") / 2 + 2),
                  10.0F,
                  new Color(0, 0, 0, 100).getRGB()
               );
               HUD module = Modules.HUD.getModule();
               RenderUtils.drawRect(
                  (float)(-(customFontRenderer.getStringWidth(this.name + " " + this.getDistance() + "m") / 2) - 2),
                  -6.0F,
                  (float)(customFontRenderer.getStringWidth(this.name + " " + this.getDistance() + "m") / 2 + 2),
                  -5.0F,
                  module.getColor().getValue()
               );
               customFontRenderer.drawString(
                  this.name + " " + EnumChatFormatting.GRAY + this.getDistance() + "m",
                  -(customFontRenderer.getStringWidth(this.name + " " + this.getDistance() + "m") / 2.0F),
                  0.0F,
                  -1
               );
               GlStateManager.enableDepth();
               GL11.glPopMatrix();
         }
      }
   }

   public String getName() {
      return this.name;
   }

   public int getY() {
      return this.y;
   }

   public static Waypoint createWaypoint(String string, int n, int n2, int n3) {
      Checks.notBlank(string, "name");
      return new Waypoint(string, n, n2, n3);
   }

   public double[] computeAmountArray(double d, double d2, double d3) {
      FloatBuffer floatBuffer = BufferUtils.createFloatBuffer(3);
      FloatBuffer floatBuffer2 = BufferUtils.createFloatBuffer(16);
      FloatBuffer floatBuffer3 = BufferUtils.createFloatBuffer(16);
      IntBuffer intBuffer = BufferUtils.createIntBuffer(16);
      GL11.glGetFloat(2982, floatBuffer2);
      GL11.glGetFloat(2983, floatBuffer3);
      GL11.glGetInteger(2978, intBuffer);
      boolean flag = true;
      boolean flag2 = GLU.gluProject((float)d, (float)d2, (float)d3, floatBuffer2, floatBuffer3, intBuffer, floatBuffer);
      return flag2 ? new double[]{floatBuffer.get(0), Display.getHeight() - floatBuffer.get(1), floatBuffer.get(2)} : null;
   }
}
