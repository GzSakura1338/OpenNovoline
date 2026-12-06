package net.minecraft.client.renderer;

import wtf.novoline.utils.Vec3d;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import net.minecraft.util.AxisAlignedBB;
import org.lwjgl.opengl.GL11;

public class RenderHelper {
   private static final FloatBuffer colorBuffer = ByteBuffer.allocateDirect(16 << 2).order(ByteOrder.nativeOrder()).asFloatBuffer();
   private static final Vec3d LIGHT0_POS = new Vec3d(0.2F, 1.0, -0.7F).getVec3d();
   private static final Vec3d LIGHT1_POS = new Vec3d(-0.2F, 1.0, 0.7F).getVec3d();

   public static void handleAxisAlignedBB2(AxisAlignedBB axisAlignedBB) {
      if (axisAlignedBB != null) {
         GL11.glBegin(3);
         GL11.glVertex3d(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.minZ);
         GL11.glVertex3d(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.minZ);
         GL11.glVertex3d(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.maxZ);
         GL11.glVertex3d(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.maxZ);
         GL11.glVertex3d(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.minZ);
         GL11.glEnd();
         GL11.glBegin(3);
         GL11.glVertex3d(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.minZ);
         GL11.glVertex3d(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.minZ);
         GL11.glVertex3d(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.maxZ);
         GL11.glVertex3d(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.maxZ);
         GL11.glVertex3d(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.minZ);
         GL11.glEnd();
         GL11.glBegin(1);
         GL11.glVertex3d(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.minZ);
         GL11.glVertex3d(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.minZ);
         GL11.glVertex3d(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.minZ);
         GL11.glVertex3d(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.minZ);
         GL11.glVertex3d(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.maxZ);
         GL11.glVertex3d(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.maxZ);
         GL11.glVertex3d(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.maxZ);
         GL11.glVertex3d(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.maxZ);
         GL11.glEnd();
      }
   }

   private static FloatBuffer setColorBuffer(float f, float f2, float f3, float f4) {
      colorBuffer.clear();
      colorBuffer.put(f).put(f2).put(f3).put(f4);
      colorBuffer.flip();
      return colorBuffer;
   }

   public static void handleAxisAlignedBB(AxisAlignedBB axisAlignedBB, float f, int n) {
      GL11.glLineWidth(f);
      GL11.glEnable(2848);
      GL11.glEnable(2881);
      GL11.glHint(3154, 4354);
      GL11.glHint(3155, 4354);
      handleNumber(n);
      handleAxisAlignedBB(axisAlignedBB);
      GL11.glDisable(2848);
      GL11.glDisable(2881);
   }

   private static FloatBuffer setColorBuffer(double d, double d2, double d3, double d4) {
      return setColorBuffer((float)d, (float)d2, (float)d3, (float)d4);
   }

   public static void handleAxisAlignedBB(AxisAlignedBB axisAlignedBB) {
      if (axisAlignedBB != null) {
         GL11.glBegin(7);
         GL11.glVertex3d(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.maxZ);
         GL11.glVertex3d(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.maxZ);
         GL11.glVertex3d(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.maxZ);
         GL11.glVertex3d(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.maxZ);
         GL11.glEnd();
         GL11.glBegin(7);
         GL11.glVertex3d(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.maxZ);
         GL11.glVertex3d(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.maxZ);
         GL11.glVertex3d(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.maxZ);
         GL11.glVertex3d(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.maxZ);
         GL11.glEnd();
         GL11.glBegin(7);
         GL11.glVertex3d(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.minZ);
         GL11.glVertex3d(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.maxZ);
         GL11.glVertex3d(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.maxZ);
         GL11.glVertex3d(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.minZ);
         GL11.glEnd();
         GL11.glBegin(7);
         GL11.glVertex3d(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.maxZ);
         GL11.glVertex3d(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.minZ);
         GL11.glVertex3d(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.minZ);
         GL11.glVertex3d(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.maxZ);
         GL11.glEnd();
         GL11.glBegin(7);
         GL11.glVertex3d(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.maxZ);
         GL11.glVertex3d(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.minZ);
         GL11.glVertex3d(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.minZ);
         GL11.glVertex3d(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.maxZ);
         GL11.glEnd();
         GL11.glBegin(7);
         GL11.glVertex3d(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.minZ);
         GL11.glVertex3d(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.maxZ);
         GL11.glVertex3d(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.maxZ);
         GL11.glVertex3d(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.minZ);
         GL11.glEnd();
         GL11.glBegin(7);
         GL11.glVertex3d(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.minZ);
         GL11.glVertex3d(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.minZ);
         GL11.glVertex3d(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.minZ);
         GL11.glVertex3d(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.minZ);
         GL11.glEnd();
         GL11.glBegin(7);
         GL11.glVertex3d(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.minZ);
         GL11.glVertex3d(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.minZ);
         GL11.glVertex3d(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.minZ);
         GL11.glVertex3d(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.minZ);
         GL11.glEnd();
         GL11.glBegin(7);
         GL11.glVertex3d(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.minZ);
         GL11.glVertex3d(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.minZ);
         GL11.glVertex3d(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.maxZ);
         GL11.glVertex3d(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.maxZ);
         GL11.glEnd();
         GL11.glBegin(7);
         GL11.glVertex3d(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.minZ);
         GL11.glVertex3d(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.minZ);
         GL11.glVertex3d(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.maxZ);
         GL11.glVertex3d(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.maxZ);
         GL11.glEnd();
         GL11.glBegin(7);
         GL11.glVertex3d(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.minZ);
         GL11.glVertex3d(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.minZ);
         GL11.glVertex3d(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.maxZ);
         GL11.glVertex3d(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.maxZ);
         GL11.glEnd();
         GL11.glBegin(7);
         GL11.glVertex3d(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.minZ);
         GL11.glVertex3d(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.minZ);
         GL11.glVertex3d(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.maxZ);
         GL11.glVertex3d(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.maxZ);
         GL11.glEnd();
      }
   }

   public static void handleAxisAlignedBB2(AxisAlignedBB axisAlignedBB, float f, int n) {
      GL11.glLineWidth(f);
      GL11.glEnable(2848);
      GL11.glEnable(2881);
      GL11.glHint(3154, 4354);
      GL11.glHint(3155, 4354);
      handleNumber(n);
      handleAxisAlignedBB2(axisAlignedBB);
      GL11.glDisable(2848);
      GL11.glDisable(2881);
   }

   public static void handleNumber(int n) {
      float f = (n >> 24 & 0xFF) / 255.0F;
      float f2 = (n >> 16 & 0xFF) / 255.0F;
      float f3 = (n >> 8 & 0xFF) / 255.0F;
      float f4 = (n & 0xFF) / 255.0F;
      GL11.glColor4f(f2, f3, f4, f);
   }

   public static void enableStandardItemLighting() {
      GlStateManager.enableLighting();
      GlStateManager.enableLight(0);
      GlStateManager.enableLight(1);
      GlStateManager.enableColorMaterial();
      GlStateManager.colorMaterial(1032, 5634);
      float f = 0.4F;
      float f2 = 0.6F;
      float f3 = 0.0F;
      float f4 = 1.0F;
      GL11.glLight(16384, 4611, setColorBuffer(LIGHT0_POS.doubleValue, LIGHT0_POS.doubleValue3, LIGHT0_POS.doubleValue2, 0.0));
      GL11.glLight(16384, 4609, setColorBuffer(f2, f2, f2, f4));
      GL11.glLight(16384, 4608, setColorBuffer(0.0F, 0.0F, 0.0F, f4));
      GL11.glLight(16384, 4610, setColorBuffer(f3, f3, f3, f4));
      GL11.glLight(16385, 4611, setColorBuffer(LIGHT1_POS.doubleValue, LIGHT1_POS.doubleValue3, LIGHT1_POS.doubleValue2, 0.0));
      GL11.glLight(16385, 4609, setColorBuffer(f2, f2, f2, f4));
      GL11.glLight(16385, 4608, setColorBuffer(0.0F, 0.0F, 0.0F, f4));
      GL11.glLight(16385, 4610, setColorBuffer(f3, f3, f3, f4));
      GlStateManager.shadeModel(7424);
      GL11.glLightModel(2899, setColorBuffer(f, f, f, f4));
   }
}
