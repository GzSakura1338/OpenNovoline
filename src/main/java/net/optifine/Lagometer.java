package net.optifine;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.profiler.Profiler;
import net.minecraft.src.Config;
import org.lwjgl.opengl.GL11;

public class Lagometer {
   public static boolean active = false;
   public static Lagometer.TimerNano timerTick = new Lagometer.TimerNano();
   public static Lagometer.TimerNano timerScheduledExecutables = new Lagometer.TimerNano();
   public static Lagometer.TimerNano timerChunkUpload = new Lagometer.TimerNano();
   public static Lagometer.TimerNano timerChunkUpdate = new Lagometer.TimerNano();
   public static Lagometer.TimerNano timerVisibility = new Lagometer.TimerNano();
   public static Lagometer.TimerNano timerTerrain = new Lagometer.TimerNano();
   public static Lagometer.TimerNano timerServer = new Lagometer.TimerNano();
   private static long[] timesFrame = new long[512];
   private static long[] timesTick = new long[512];
   private static long[] timesScheduledExecutables = new long[512];
   private static long[] timesChunkUpload = new long[512];
   private static long[] timesChunkUpdate = new long[512];
   private static long[] timesVisibility = new long[512];
   private static long[] timesTerrain = new long[512];
   private static long[] timesServer = new long[512];
   private static boolean[] gcs = new boolean[512];
   private static int numRecordedFrameTimes = 0;
   private static long prevFrameTimeNano = -1L;
   private static long renderTimeNano = 0L;
   private static long longValue = System.currentTimeMillis();
   private static long longValue4 = createNumber();
   private static long longValue6 = longValue;
   private static long longValue2 = longValue4;
   private static long longValue3 = 1L;
   private static long longValue5 = 0L;
   private static int intValue = 0;
   private static Profiler profiler;
   private static Minecraft mc;
   private static GameSettings gameSettings;

   private static long renderTime(int n, long l, int n2, int n3, int n4, float f, WorldRenderer worldRenderer) {
      long l2 = l / 200000L;
      if (l2 < 3L) {
         return 0L;
      } else {
         worldRenderer.pos(n + 0.5F, f - (float)l2 + 0.5F, 0.0).color(n2, n3, n4, 255).endVertex();
         worldRenderer.pos(n + 0.5F, f + 0.5F, 0.0).color(n2, n3, n4, 255).endVertex();
         return l2;
      }
   }

   public static void updateLagometer() {
      if (mc == null) {
         mc = Minecraft.getMinecraft();
         gameSettings = mc.gameSettings;
         profiler = mc.mcProfiler;
      }

      if (gameSettings.showDebugInfo && (gameSettings.ofLagometer || gameSettings.showLagometer)) {
         active = true;
         long l = System.nanoTime();
         if (prevFrameTimeNano == -1L) {
            prevFrameTimeNano = l;
         } else {
            int n = numRecordedFrameTimes & timesFrame.length - 1;
            numRecordedFrameTimes++;
            boolean flag = isActive();
            timesFrame[n] = l - prevFrameTimeNano - renderTimeNano;
            timesTick[n] = timerTick.timeNano;
            timesScheduledExecutables[n] = timerScheduledExecutables.timeNano;
            timesChunkUpload[n] = timerChunkUpload.timeNano;
            timesChunkUpdate[n] = timerChunkUpdate.timeNano;
            timesVisibility[n] = timerVisibility.timeNano;
            timesTerrain[n] = timerTerrain.timeNano;
            timesServer[n] = timerServer.timeNano;
            gcs[n] = flag;
            timerTick.reset();
            timerScheduledExecutables.reset();
            timerVisibility.reset();
            timerChunkUpdate.reset();
            timerChunkUpload.reset();
            timerTerrain.reset();
            timerServer.reset();
            prevFrameTimeNano = System.nanoTime();
         }
      } else {
         active = false;
         prevFrameTimeNano = -1L;
      }
   }

   private static long createNumber() {
      Runtime runtime = Runtime.getRuntime();
      return runtime.totalMemory() - runtime.freeMemory();
   }

   private static long renderTimeDivider(int n, int n2, long l, int n3, int n4, int n5, float f, WorldRenderer worldRenderer) {
      long l2 = l / 200000L;
      if (l2 < 3L) {
         return 0L;
      } else {
         worldRenderer.pos(n + 0.5F, f - (float)l2 + 0.5F, 0.0).color(n3, n4, n5, 255).endVertex();
         worldRenderer.pos(n2 + 0.5F, f - (float)l2 + 0.5F, 0.0).color(n3, n4, n5, 255).endVertex();
         return l2;
      }
   }

   public static boolean isActive() {
      long l = System.currentTimeMillis();
      long l2 = createNumber();
      boolean flag = false;
      if (l2 < longValue2) {
         double d = longValue5 / 1000000.0;
         double d2 = longValue3 / 1000.0;
         int n = (int)(d / d2);
         if (n > 0) {
            intValue = n;
         }

         longValue = l;
         longValue4 = l2;
         longValue3 = 0L;
         longValue5 = 0L;
         flag = true;
      } else {
         longValue3 = l - longValue;
         longValue5 = l2 - longValue4;
      }

      longValue6 = l;
      longValue2 = l2;
      return flag;
   }

   public static void showLagometer(ScaledResolution scaledResolution) {
      if (gameSettings != null && (gameSettings.ofLagometer || gameSettings.showLagometer)) {
         long l = System.nanoTime();
         GlStateManager.clear(256);
         GL11.glMatrixMode(5889);
         GL11.glPushMatrix();
         GlStateManager.enableColorMaterial();
         GL11.glLoadIdentity();
         GL11.glOrtho(0.0, mc.displayWidth, mc.displayHeight, 0.0, 1000.0, 3000.0);
         GL11.glMatrixMode(5888);
         GL11.glPushMatrix();
         GL11.glLoadIdentity();
         GL11.glTranslatef(0.0F, 0.0F, -2000.0F);
         GL11.glLineWidth(1.0F);
         GlStateManager.disableTexture2D();
         Tessellator tessellator = Tessellator.getInstance();
         WorldRenderer worldRenderer = tessellator.getWorldRenderer();
         worldRenderer.begin(1, DefaultVertexFormats.POSITION_COLOR);

         for (int i = 0; i < timesFrame.length; i++) {
            int n = (i - numRecordedFrameTimes & timesFrame.length - 1) * 100 / timesFrame.length;
            n += 155;
            float f = mc.displayHeight;
            if (gcs[i]) {
               renderTime(i, timesFrame[i], n, n / 2, 0, f, worldRenderer);
            } else {
               renderTime(i, timesFrame[i], n, n, n, f, worldRenderer);
               f -= (float)renderTime(i, timesServer[i], n / 2, n / 2, n / 2, f, worldRenderer);
               f -= (float)renderTime(i, timesTerrain[i], 0, n, 0, f, worldRenderer);
               f -= (float)renderTime(i, timesVisibility[i], n, n, 0, f, worldRenderer);
               f -= (float)renderTime(i, timesChunkUpdate[i], n, 0, 0, f, worldRenderer);
               f -= (float)renderTime(i, timesChunkUpload[i], n, 0, n, f, worldRenderer);
               f -= (float)renderTime(i, timesScheduledExecutables[i], 0, 0, n, f, worldRenderer);
               renderTime(i, timesTick[i], 0, n, n, f, worldRenderer);
            }
         }

         renderTimeDivider(0, timesFrame.length, 33333333L, 196, 196, 196, mc.displayHeight, worldRenderer);
         renderTimeDivider(0, timesFrame.length, 16666666L, 196, 196, 196, mc.displayHeight, worldRenderer);
         tessellator.draw();
         GlStateManager.enableTexture2D();
         int n2 = mc.displayHeight - 80;
         int n3 = mc.displayHeight - 160;
         mc.fontRendererObj.drawString("30", 2.0F, n3 + 1, -8947849);
         mc.fontRendererObj.drawString("30", 1.0F, n3, -3881788);
         mc.fontRendererObj.drawString("60", 2.0F, n2 + 1, -8947849);
         mc.fontRendererObj.drawString("60", 1.0F, n2, -3881788);
         GL11.glMatrixMode(5889);
         GL11.glPopMatrix();
         GL11.glMatrixMode(5888);
         GL11.glPopMatrix();
         GlStateManager.enableTexture2D();
         float f2 = 1.0F - (float)((System.currentTimeMillis() - longValue) / 1000.0);
         f2 = Config.limit(f2, 0.0F, 1.0F);
         int n4 = (int)(170.0F + f2 * 85.0F);
         int n5 = (int)(100.0F + f2 * 55.0F);
         int n6 = (int)(10.0F + f2 * 10.0F);
         int n7 = n4 << 16 | n5 << 8 | n6;
         int n8 = 512 / scaledResolution.getScaleFactor() + 2;
         int n9 = mc.displayHeight / scaledResolution.getScaleFactor() - 8;
         mc.ingameGUI.handleNumber(n8 - 1, n9 - 1, n8 + 50, n9 + 10, -1605349296);
         mc.fontRendererObj.drawString(" " + intValue + " MB/s", n8, n9, n7);
         renderTimeNano = System.nanoTime() - l;
      }
   }

   public static class TimerNano {
      public long timeStartNano = 0L;
      public long timeNano = 0L;

      public void start() {
         if (Lagometer.active && this.timeStartNano == 0L) {
            this.timeStartNano = System.nanoTime();
         }
      }

      public void end() {
         if (Lagometer.active && this.timeStartNano != 0L) {
            this.timeNano = this.timeNano + (System.nanoTime() - this.timeStartNano);
            this.timeStartNano = 0L;
         }
      }

      private void reset() {
         this.timeNano = 0L;
         this.timeStartNano = 0L;
      }
   }
}
