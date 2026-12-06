package net.optifine.render;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GLAllocation;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import org.lwjgl.opengl.GL11;

public class CloudRenderer {
   private Minecraft mc;
   public float partialTicks;
   private int glListClouds;
   private boolean updated = false;
   private boolean renderFancy = false;
   public int cloudTickCounter;
   private double updatePlayerX;
   private double updatePlayerY;
   private double updatePlayerZ;
   private int updateCloudTickCounter;

   public void handleState(boolean flag, int n, float f) {
      if (this.renderFancy != flag) {
         this.updated = false;
      }

      this.renderFancy = flag;
      this.cloudTickCounter = n;
      this.partialTicks = f;
   }

   public boolean shouldUpdateGlList() {
      if (!this.updated) {
         return true;
      } else if (this.cloudTickCounter >= this.updateCloudTickCounter + 20) {
         return true;
      } else {
         Entity renderViewEntity = this.mc.getRenderViewEntity();
         boolean flag = this.updatePlayerY + renderViewEntity.getEyeHeight() < 128.0 + this.mc.gameSettings.ofCloudsHeight * 128.0F;
         boolean flag2 = renderViewEntity.prevPosY + renderViewEntity.getEyeHeight() < 128.0 + this.mc.gameSettings.ofCloudsHeight * 128.0F;
         return flag2 != flag;
      }
   }

   public void startUpdateGlList() {
      GL11.glNewList(this.glListClouds, 4864);
   }

   public void endUpdateGlList() {
      GL11.glEndList();
      this.updateCloudTickCounter = this.cloudTickCounter;
      this.updatePlayerX = this.mc.getRenderViewEntity().prevPosX;
      this.updatePlayerY = this.mc.getRenderViewEntity().prevPosY;
      this.updatePlayerZ = this.mc.getRenderViewEntity().prevPosZ;
      this.updated = true;
      GlStateManager.resetColor();
   }

   public CloudRenderer(Minecraft mc) {
      this.glListClouds = -1;
      this.updateCloudTickCounter = 0;
      this.updatePlayerX = 0.0;
      this.updatePlayerY = 0.0;
      this.updatePlayerZ = 0.0;
      this.mc = mc;
      this.glListClouds = GLAllocation.generateDisplayLists(1);
   }

   public void reset() {
      this.updated = false;
   }

   public void renderGlList() {
      Entity renderViewEntity = this.mc.getRenderViewEntity();
      double d = renderViewEntity.prevPosX + (renderViewEntity.posX - renderViewEntity.prevPosX) * this.partialTicks;
      double d2 = renderViewEntity.prevPosY + (renderViewEntity.posY - renderViewEntity.prevPosY) * this.partialTicks;
      double d3 = renderViewEntity.prevPosZ + (renderViewEntity.posZ - renderViewEntity.prevPosZ) * this.partialTicks;
      double d4 = this.cloudTickCounter - this.updateCloudTickCounter + this.partialTicks;
      float f = (float)(d - this.updatePlayerX + d4 * 0.03);
      float f2 = (float)(d2 - this.updatePlayerY);
      float f3 = (float)(d3 - this.updatePlayerZ);
      GL11.glPushMatrix();
      if (this.renderFancy) {
         GL11.glTranslatef(-f / 12.0F, -f2, -f3 / 12.0F);
      } else {
         GL11.glTranslatef(-f, -f2, -f3);
      }

      GL11.glCallList(this.glListClouds);
      GL11.glPopMatrix();
      GlStateManager.resetColor();
   }
}
