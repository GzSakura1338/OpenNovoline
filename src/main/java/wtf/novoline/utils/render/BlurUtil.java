package wtf.novoline.utils.render;

import java.awt.Color;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.shader.Framebuffer;
import net.minecraft.client.shader.ShaderGroup;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.OpenGLException;
import wtf.novoline.module.visuals.ClickGUI;
import wtf.novoline.module.Modules;

public final class BlurUtil {
   private static final Minecraft MINECRAFT = Minecraft.getMinecraft();
   private static final Object VALUE = new Object();
   private static Framebuffer framebuffer;
   private static int intValue;
   private static int intValue2;
   private static boolean flag;
   private static ShaderGroup shaderGroup;

   public static void run() {
      if (shaderGroup == null || MINECRAFT.displayWidth != intValue || MINECRAFT.displayHeight != intValue2) {
         synchronized (VALUE) {
            framebuffer = new Framebuffer(MINECRAFT.displayWidth, MINECRAFT.displayHeight, false);
            framebuffer.setFramebufferColor(0.0F, 0.0F, 0.0F, 0.0F);
            if (OpenGlHelper.isFramebufferEnabled()) {
               try {
                  shaderGroup = new ShaderGroup(
                     MINECRAFT.getTextureManager(), MINECRAFT.getResourceManager(), framebuffer, new ResourceLocation("shaders/post/NovoBlur.json")
                  );
                  shaderGroup.createBindFramebuffers(MINECRAFT.displayWidth, MINECRAFT.displayHeight);
                  intValue = MINECRAFT.displayWidth;
                  intValue2 = MINECRAFT.displayHeight;
               } catch (Exception exception) {
                  throw new OpenGLException("Failed to create a shader object");
               }
            } else {
               throw new OpenGLException("Framebuffer is not supported");
            }
         }
      }
   }

   private BlurUtil() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }

   public static void handleAmount2(float f, float f2, float f3, float f4, boolean flag) {
      GL11.glEnable(3089);
      handleAmount2(f, f2, f3, f4);
      GL11.glPushMatrix();
      framebuffer.framebufferRenderExt(Minecraft.getMinecraft().displayWidth, Minecraft.getMinecraft().displayHeight, true);
      GL11.glPopMatrix();
      if (flag) {
         ScaledResolution scaledResolution = new ScaledResolution(MINECRAFT);
         GlStateManager.clear(256);
         GL11.glMatrixMode(5889);
         GL11.glLoadIdentity();
         GL11.glOrtho(0.0, scaledResolution.getScaledWidth_double(), scaledResolution.getScaledHeight_double(), 0.0, 1000.0, 3000.0);
         GL11.glMatrixMode(5888);
         GL11.glLoadIdentity();
         GL11.glTranslatef(0.0F, 0.0F, -2000.0F);
      }

      GlStateManager.enableDepth();
      GL11.glDisable(3089);
   }

   public static void handleAmount(float f, float f2, float f3, float f4, double d) {
      f3 -= f;
      boolean flag = false;
      f4 -= f2;
      ScaledResolution scaledResolution = new ScaledResolution(MINECRAFT);
      double d2 = 1.0;
      if (MINECRAFT.gameSettings.guiScale == 1) {
         d2 = 2.0;
      } else if (MINECRAFT.gameSettings.guiScale == 3) {
         d2 = 0.6666666666666667;
      }

      d2 *= d;
      f = (float)(f * d2);
      f2 = (float)(f2 * d2);
      f3 = (float)(f3 * d2);
      f4 = (float)(f4 * d2);
      int scaleFactor = scaledResolution.getScaleFactor();
      int n2 = (int)(f * scaleFactor);
      int n = (int)(MINECRAFT.displayHeight - f2 * scaleFactor - f4 * scaleFactor);
      int n4 = (int)(f3 * scaleFactor);
      int n5 = (int)(f4 * scaleFactor);
      GL11.glScissor(n2, n, n4, n5);
   }

   public static void handleAmount(double d, double d2, double d3, double d4) {
      ScaledResolution scaledResolution = new ScaledResolution(MINECRAFT);
      int scaleFactor = scaledResolution.getScaleFactor();
      d *= scaleFactor;
      d2 *= scaleFactor;
      d3 *= scaleFactor;
      d4 *= scaleFactor;
      GL11.glScissor((int)d, (int)(MINECRAFT.displayHeight - d2 - d4), (int)d3, (int)d4);
   }

   public static void handleAmount(float f, float f2, float f3, float f4) {
      ScaledResolution scaledResolution = new ScaledResolution(MINECRAFT);
      int scaleFactor = scaledResolution.getScaleFactor();
      f *= scaleFactor;
      f2 *= scaleFactor;
      f3 *= scaleFactor;
      f4 *= scaleFactor;
      GL11.glScissor((int)f, (int)(MINECRAFT.displayHeight - f2 - f4), (int)f3, (int)f4);
   }

   public static void handleAmount(float f, float f2, float f3, float f4, boolean flag) {
      int n = MINECRAFT.gameSettings.guiScale;
      if (n == 1) {
         handleAmount2(f * 0.5F, f2 * 0.5F, f3 * 0.5F, f4 * 0.5F, flag);
      } else if (n == 2) {
         handleAmount2(f, f2, f3, f4, flag);
      } else if (n == 3) {
         handleAmount2(f * 1.5F, f2 * 1.5F, f3 * 1.5F, f4 * 1.5F, flag);
      }
   }

   public static void handleState(boolean flag) {
      MINECRAFT.getFramebuffer().unbindFramebuffer();
      framebuffer.bindFramebuffer(true);
      MINECRAFT.getFramebuffer().framebufferRenderExt(MINECRAFT.displayWidth, MINECRAFT.displayHeight, true);
      if (OpenGlHelper.shadersSupported && shaderGroup != null) {
         GL11.glMatrixMode(5890);
         GL11.glPushMatrix();
         GL11.glLoadIdentity();
         shaderGroup.loadShaderGroup(MINECRAFT.timer.renderPartialTicks);
         GL11.glPopMatrix();
      }

      framebuffer.unbindFramebuffer();
      MINECRAFT.getFramebuffer().bindFramebuffer(true);
      if (flag) {
         ScaledResolution scaledResolution = new ScaledResolution(MINECRAFT);
         GlStateManager.clear(256);
         GL11.glMatrixMode(5889);
         GL11.glLoadIdentity();
         GL11.glOrtho(0.0, scaledResolution.getScaledWidth_double(), scaledResolution.getScaledHeight_double(), 0.0, 1000.0, 3000.0);
         GL11.glMatrixMode(5888);
         GL11.glLoadIdentity();
         GL11.glTranslatef(0.0F, 0.0F, -2000.0F);
      }
   }

   public static int calculateNumber(Color color, Color color2, float f) {
      int n = (int)(color.getRed() + (color2.getRed() - color.getRed()) * f);
      int n2 = (int)(color.getGreen() + (color2.getGreen() - color.getGreen()) * f);
      int n3 = (int)(color.getBlue() + (color2.getBlue() - color.getBlue()) * f);
      int n4 = (int)(color.getAlpha() + (color2.getAlpha() - color.getAlpha()) * f);

      try {
         return new Color(n, n2, n3, n4).getRGB();
      } catch (Exception exception) {
         return -1;
      }
   }

   public static void handleAmount2(float f, float f2, float f3, float f4) {
      f3 -= f;
      f4 -= f2;
      ClickGUI module = Modules.CLICKGUI.getModule();
      int n = 80;
      ScaledResolution scaledResolution = new ScaledResolution(MINECRAFT);
      double appliedDpiScale = module.getAppliedDpiScale();
      double d = 1.0;
      if (MINECRAFT.gameSettings.guiScale == 1) {
         d = 2.0;
      } else if (MINECRAFT.gameSettings.guiScale == 3) {
         d = 0.6666666666666667;
      }

      d *= appliedDpiScale;
      f = (float)(f * d);
      f2 = (float)(f2 * d);
      f3 = (float)(f3 * d);
      f4 = (float)(f4 * d);
      int scaleFactor = scaledResolution.getScaleFactor();
      int n3 = (int)(f * scaleFactor);
      int n4 = (int)(MINECRAFT.displayHeight - f2 * scaleFactor - f4 * scaleFactor);
      int n5 = (int)(f3 * scaleFactor);
      int n6 = (int)(f4 * scaleFactor);
      GL11.glScissor(n3, n4, n5, n6);
   }
}
