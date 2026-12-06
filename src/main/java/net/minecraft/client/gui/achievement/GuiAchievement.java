package net.minecraft.client.gui.achievement;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.resources.I18n;
import net.minecraft.stats.Achievement;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.Sys;
import org.lwjgl.opengl.GL11;

public class GuiAchievement extends Gui {
   private static final ResourceLocation achievementBg = new ResourceLocation("textures/gui/achievement/achievement_background.png");
   private RenderItem renderItem;
   private String achievementDescription;
   private int height;
   private long notificationTime;
   private boolean permanentNotification;
   private Achievement theAchievement;
   private Minecraft mc;
   private String achievementTitle;
   private int width;

   public void updateAchievementWindow() {
      if (this.theAchievement != null && this.notificationTime != 0L && Minecraft.getMinecraft().thePlayer != null) {
         double d = (Sys.getTime() * 1000L / Sys.getTimerResolution() - this.notificationTime) / 3000.0;
         if (!this.permanentNotification) {
            if (d < 0.0 || d > 1.0) {
               this.notificationTime = 0L;
               return;
            }
         } else if (d > 0.5) {
            d = 0.5;
         }

         this.updateAchievementWindowScale();
         GlStateManager.disableDepth();
         GlStateManager.depthMask(false);
         double d2 = d * 2.0;
         if (d2 > 1.0) {
            d2 = 2.0 - d2;
         }

         d2 *= 4.0;
         d2 = 1.0 - d2;
         if (d2 < 0.0) {
            d2 = 0.0;
         }

         d2 *= d2;
         d2 *= d2;
         int n = this.width - 160;
         int n2 = 0 - (int)(d2 * 36.0);
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         GlStateManager.enableTexture2D();
         this.mc.getTextureManager().bindTexture(achievementBg);
         GlStateManager.disableLighting();
         this.drawTexturedModalRect(n, n2, 96, 202, 160, 32);
         if (this.permanentNotification) {
            this.mc.fontRendererObj.drawSplitString(this.achievementDescription, n + 30, n2 + 7, 120, -1);
         } else {
            this.mc.fontRendererObj.drawString(this.achievementTitle, n + 30, n2 + 7, -256);
            this.mc.fontRendererObj.drawString(this.achievementDescription, n + 30, n2 + 18, -1);
         }

         GL11.glPushMatrix();
         GL11.glRotatef(-30.0F, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(165.0F, 1.0F, 0.0F, 0.0F);
         RenderHelper.enableStandardItemLighting();
         GL11.glPopMatrix();
         GlStateManager.disableLighting();
         GlStateManager.enableRescaleNormal();
         GlStateManager.enableColorMaterial();
         GlStateManager.enableLighting();
         this.renderItem.handleItemStack(this.theAchievement.theItemStack, n + 8, n2 + 8);
         GlStateManager.disableLighting();
         GlStateManager.depthMask(true);
         GlStateManager.enableDepth();
      }
   }

   private void updateAchievementWindowScale() {
      GL11.glViewport(0, 0, this.mc.displayWidth, this.mc.displayHeight);
      GL11.glMatrixMode(5889);
      GL11.glLoadIdentity();
      GL11.glMatrixMode(5888);
      GL11.glLoadIdentity();
      this.width = this.mc.displayWidth;
      this.height = this.mc.displayHeight;
      ScaledResolution scaledResolution = new ScaledResolution(this.mc);
      this.width = scaledResolution.getScaledWidth();
      this.height = scaledResolution.getScaledHeight();
      GlStateManager.clear(256);
      GL11.glMatrixMode(5889);
      GL11.glLoadIdentity();
      GL11.glOrtho(0.0, this.width, this.height, 0.0, 1000.0, 3000.0);
      GL11.glMatrixMode(5888);
      GL11.glLoadIdentity();
      GL11.glTranslatef(0.0F, 0.0F, -2000.0F);
   }

   public GuiAchievement(Minecraft minecraft) {
      this.mc = minecraft;
      this.renderItem = minecraft.getRenderItem();
   }

   public void displayAchievement(Achievement achievement) {
      this.achievementTitle = I18n.format("achievement.get");
      this.achievementDescription = achievement.getStatName().getUnformattedText();
      this.notificationTime = Sys.getTime() * 1000L / Sys.getTimerResolution();
      this.theAchievement = achievement;
      this.permanentNotification = false;
   }

   public void clearAchievements() {
      this.theAchievement = null;
      this.notificationTime = 0L;
   }

   public void displayUnformattedAchievement(Achievement achievement) {
      this.achievementTitle = achievement.getStatName().getUnformattedText();
      this.achievementDescription = achievement.getDescription();
      this.notificationTime = Sys.getTime() * 1000L / Sys.getTimerResolution() + 2500L;
      this.theAchievement = achievement;
      this.permanentNotification = true;
   }
}
