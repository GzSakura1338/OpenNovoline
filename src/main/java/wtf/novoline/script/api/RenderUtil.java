package wtf.novoline.script.api;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import javax.vecmath.Vector3d;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.BlockPos;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.glu.GLU;
import wtf.novoline.event.ScriptApi;
import wtf.novoline.utils.render.RenderUtils;

public class RenderUtil {
   private final IntBuffer intBuffer = ByteBuffer.allocateDirect(16 << 2).order(ByteOrder.nativeOrder()).asIntBuffer();
   private final FloatBuffer floatBuffer;
   private final FloatBuffer floatBuffer2;
   private final FloatBuffer floatBuffer3 = ByteBuffer.allocateDirect(16 << 2).order(ByteOrder.nativeOrder()).asFloatBuffer();

   @ScriptApi
   public void drawBlockBox(double d, double d2, double d3, int n) {
      RenderUtils.drawBlockOutline(d, d2, d3, n);
   }

   public RenderUtil() {
      int n = 43;
      this.floatBuffer = ByteBuffer.allocateDirect(16 << 2).order(ByteOrder.nativeOrder()).asFloatBuffer();
      this.floatBuffer2 = ByteBuffer.allocateDirect(4 << 2).order(ByteOrder.nativeOrder()).asFloatBuffer();
   }

   @ScriptApi
   public void renderString(String string, float f, float f2, int n, boolean flag) {
      Minecraft.getMinecraft().fontRendererObj.drawString(string, f, f2, n, flag);
   }

   @ScriptApi
   public double getRenderPosY() {
      return Minecraft.getMinecraft().getRenderManager().renderPosY;
   }

   @ScriptApi
   public void drawRainbowBox(double d, double d2, double d3, double d4, float f, boolean flag, boolean flag2) {
      RenderUtils.draw2DBox(d, d2, d3, d4, f, flag, flag2);
   }

   @ScriptApi
   public void drawFilledRectangle(double d, double d2, double d3, double d4, int n) {
      RenderUtils.drawRect(d, d2, d3, d4, n);
   }

   @ScriptApi
   public void drawRoundedRectangle(float f, float f2, float f3, float f4, float f5, int n) {
      RenderUtils.drawRoundedRectF(f, f2, f3, f4, f5, n);
   }

   @ScriptApi
   private Vector3d worldToScreen(ScaledResolution scaledResolution, double d, double d2, double d3) {
      GL11.glGetFloat(2982, this.floatBuffer3);
      GL11.glGetFloat(2983, this.floatBuffer);
      GL11.glGetInteger(2978, this.intBuffer);
      return GLU.gluProject((float)d, (float)d2, (float)d3, this.floatBuffer3, this.floatBuffer, this.intBuffer, this.floatBuffer2)
         ? new Vector3d(
            this.floatBuffer2.get(0) / scaledResolution.getScaleFactor(),
            (Display.getHeight() - this.floatBuffer2.get(1)) / scaledResolution.getScaleFactor(),
            this.floatBuffer2.get(2)
         )
         : null;
   }

   @ScriptApi
   public void drawBorderedRectangle(float f, float f2, float f3, float f4, float f5, int n, int n2) {
      RenderUtils.drawBorderedRect(f, f2, f3, f4, f5, n, n2);
   }

   @ScriptApi
   public double getRenderPosZ() {
      return Minecraft.getMinecraft().getRenderManager().renderPosZ;
   }

   @ScriptApi
   public void drawBlockBox(BlockPos blockPos, int n) {
      RenderUtils.drawBlockOutline(blockPos, n);
   }

   @ScriptApi
   public void drawEntityOnScreen(int n, int n2, float f, EntityLivingBase entityLivingBase) {
      RenderUtils.drawEntityOnScreen(n, n2, f, entityLivingBase);
   }

   @ScriptApi
   public void drawCircle(float f, float f2, float f3, int n) {
      RenderUtils.drawCircleOutline(f, f2, f3, 360.0F, n);
   }

   @ScriptApi
   public double getRenderPosX() {
      return Minecraft.getMinecraft().getRenderManager().renderPosX;
   }
}
