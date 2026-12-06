package net.minecraft.util;

import java.io.File;
import java.nio.IntBuffer;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.shader.Framebuffer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

public final class ScreenShotHelper {
   private static final Logger logger = LogManager.getLogger();
   private static final DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd_HH.mm.ss");
   private static IntBuffer pixelBuffer;
   private static int[] pixelValues;

   public static void handleFile(File file, String string, int n, int n2, Framebuffer framebuffer) {
      try {
         File file2 = new File(file, "screenshots");
         file2.mkdir();
         if (OpenGlHelper.isFramebufferEnabled()) {
            n = framebuffer.framebufferTextureWidth;
            n2 = framebuffer.framebufferTextureHeight;
         }

         int n3 = n * n2;
         if (pixelBuffer == null || pixelBuffer.capacity() < n3) {
            pixelBuffer = BufferUtils.createIntBuffer(n3);
            pixelValues = new int[n3];
         }

         GL11.glPixelStorei(3333, 1);
         GL11.glPixelStorei(3317, 1);
         pixelBuffer.clear();
         if (OpenGlHelper.isFramebufferEnabled()) {
            GlStateManager.bindTexture(framebuffer.framebufferTexture);
            GL11.glGetTexImage(3553, 0, 32993, 33639, pixelBuffer);
         } else {
            GL11.glReadPixels(0, 0, framebuffer.framebufferWidth, framebuffer.framebufferHeight, 32993, 33639, pixelBuffer);
         }

         new ScreenshotSaveThread("ss", framebuffer, string, file2).start();
      } catch (Exception exception) {
         logger.warn("Couldn't save screenshot", exception);
      }
   }

   public static int[] getPixelValues() {
      return pixelValues;
   }

   public static IntBuffer getPixelBuffer() {
      return pixelBuffer;
   }

   public static void handleFile(File file, int n, int n2, Framebuffer framebuffer) {
      handleFile(file, null, n, n2, framebuffer);
   }

   public static File createFile(File file) {
      return getTimestampedPNGFileForDirectory(file);
   }

   private static File getTimestampedPNGFileForDirectory(File file) {
      String string = dateFormat.format(new Date());
      int n = 1;

      while (true) {
         File file2 = new File(file, string + (n == 1 ? "" : "_" + n) + ".png");
         if (!file2.exists()) {
            return file2;
         }

         n++;
      }
   }
}
