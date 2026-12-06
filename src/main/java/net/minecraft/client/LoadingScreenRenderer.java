package net.minecraft.client;

import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.shader.Framebuffer;
import net.minecraft.util.IProgressUpdate;
import net.minecraft.util.MinecraftError;
import org.lwjgl.Sys;
import org.lwjgl.opengl.GL11;

public class LoadingScreenRenderer implements IProgressUpdate {
   private ScaledResolution scaledResolution;
   private String currentlyDisplayedText;
   private String message = "";
   private boolean loadingSuccess;
   private Minecraft mc;
   private long systemTime;
   private Framebuffer framebuffer;

   @Override
   public void resetProgressAndMessage(String string) {
      this.loadingSuccess = false;
      this.displayString(string);
   }

   public LoadingScreenRenderer(Minecraft minecraft) {
      this.currentlyDisplayedText = "";
      this.systemTime = Sys.getTime() * 1000L / Sys.getTimerResolution();
      this.mc = minecraft;
      this.scaledResolution = new ScaledResolution(minecraft);
      this.framebuffer = new Framebuffer(minecraft.displayWidth, minecraft.displayHeight, false);
      this.framebuffer.setFramebufferFilter(9728);
   }

   @Override
   public void setLoadingProgress(int n) {
      if (!this.mc.gameRunning) {
         if (!this.loadingSuccess) {
            throw new MinecraftError();
         }
      } else {
         long l = Sys.getTime() * 1000L / Sys.getTimerResolution();
         if (l - this.systemTime >= 100L) {
            this.systemTime = l;
            ScaledResolution scaledResolution = new ScaledResolution(this.mc);
            int scaleFactor = scaledResolution.getScaleFactor();
            int scaledWidth = scaledResolution.getScaledWidth();
            int scaledHeight = scaledResolution.getScaledHeight();
            if (OpenGlHelper.isFramebufferEnabled()) {
               this.framebuffer.framebufferClear();
            } else {
               GlStateManager.clear(256);
            }

            this.framebuffer.bindFramebuffer(false);
            GL11.glMatrixMode(5889);
            GL11.glLoadIdentity();
            GL11.glOrtho(0.0, scaledResolution.getScaledWidth_double(), scaledResolution.getScaledHeight_double(), 0.0, 100.0, 300.0);
            GL11.glMatrixMode(5888);
            GL11.glLoadIdentity();
            GL11.glTranslatef(0.0F, 0.0F, -200.0F);
            if (!OpenGlHelper.isFramebufferEnabled()) {
               GlStateManager.clear(16640);
            }

            Tessellator tessellator = Tessellator.getInstance();
            WorldRenderer worldRenderer = tessellator.getWorldRenderer();
            this.mc.getTextureManager().bindTexture(Gui.optionsBackground);
            float f = 32.0F;
            worldRenderer.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
            worldRenderer.pos(0.0, scaledHeight, 0.0).tex(0.0, scaledHeight / f).color(64, 64, 64, 255).endVertex();
            worldRenderer.pos(scaledWidth, scaledHeight, 0.0).tex(scaledWidth / f, scaledHeight / f).color(64, 64, 64, 255).endVertex();
            worldRenderer.pos(scaledWidth, 0.0, 0.0).tex(scaledWidth / f, 0.0).color(64, 64, 64, 255).endVertex();
            worldRenderer.pos(0.0, 0.0, 0.0).tex(0.0, 0.0).color(64, 64, 64, 255).endVertex();
            tessellator.draw();
            if (n >= 0) {
               int n5 = 100;
               int n6 = 2;
               int n7 = scaledWidth / 2 - n5 / 2;
               int n8 = scaledHeight / 2 + 16;
               GlStateManager.disableTexture2D();
               worldRenderer.begin(7, DefaultVertexFormats.POSITION_COLOR);
               worldRenderer.pos(n7, n8, 0.0).color(128, 128, 128, 255).endVertex();
               worldRenderer.pos(n7, n8 + n6, 0.0).color(128, 128, 128, 255).endVertex();
               worldRenderer.pos(n7 + n5, n8 + n6, 0.0).color(128, 128, 128, 255).endVertex();
               worldRenderer.pos(n7 + n5, n8, 0.0).color(128, 128, 128, 255).endVertex();
               worldRenderer.pos(n7, n8, 0.0).color(128, 255, 128, 255).endVertex();
               worldRenderer.pos(n7, n8 + n6, 0.0).color(128, 255, 128, 255).endVertex();
               worldRenderer.pos(n7 + n, n8 + n6, 0.0).color(128, 255, 128, 255).endVertex();
               worldRenderer.pos(n7 + n, n8, 0.0).color(128, 255, 128, 255).endVertex();
               tessellator.draw();
               GlStateManager.enableTexture2D();
            }

            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
            this.mc
               .fontRendererObj
               .drawStringWithShadow(
                  this.currentlyDisplayedText, (scaledWidth - this.mc.fontRendererObj.calculateNumber(this.currentlyDisplayedText)) / 2, scaledHeight / 2 - 4 - 16, 16777215
               );
            this.mc
               .fontRendererObj
               .drawStringWithShadow(this.message, (scaledWidth - this.mc.fontRendererObj.calculateNumber(this.message)) / 2, scaledHeight / 2 - 4 + 8, 16777215);
            this.framebuffer.unbindFramebuffer();
            if (OpenGlHelper.isFramebufferEnabled()) {
               this.framebuffer.framebufferRender(scaledWidth * scaleFactor, scaledHeight * scaleFactor);
            }

            this.mc.updateDisplay();

            try {
               Thread.yield();
            } catch (Exception exception) {
            }
         }
      }
   }

   private void displayString(String string) {
      this.currentlyDisplayedText = string;
      if (this.mc.gameRunning) {
         GlStateManager.clear(256);
         GL11.glMatrixMode(5889);
         GL11.glLoadIdentity();
         if (OpenGlHelper.isFramebufferEnabled()) {
            int scaleFactor = this.scaledResolution.getScaleFactor();
            GL11.glOrtho(0.0, this.scaledResolution.getScaledWidth() * scaleFactor, this.scaledResolution.getScaledHeight() * scaleFactor, 0.0, 100.0, 300.0);
         } else {
            ScaledResolution scaledResolution = new ScaledResolution(this.mc);
            GL11.glOrtho(0.0, scaledResolution.getScaledWidth_double(), scaledResolution.getScaledHeight_double(), 0.0, 100.0, 300.0);
         }

         GL11.glMatrixMode(5888);
         GL11.glLoadIdentity();
         GL11.glTranslatef(0.0F, 0.0F, -200.0F);
      } else if (!this.loadingSuccess) {
         throw new MinecraftError();
      }
   }

   @Override
   public void setDoneWorking() {
   }

   @Override
   public void displayLoadingString(String string) {
      if (!this.mc.gameRunning) {
         if (!this.loadingSuccess) {
            throw new MinecraftError();
         }
      } else {
         this.systemTime = 0L;
         this.message = string;
         this.setLoadingProgress(-1);
         this.systemTime = 0L;
      }
   }

   @Override
   public void displaySavingString(String string) {
      this.loadingSuccess = true;
      this.displayString(string);
   }
}
