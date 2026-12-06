package net.minecraft.client.renderer.entity;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.src.Config;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.optifine.CustomColors;
import org.lwjgl.opengl.GL11;

public class RenderXPOrb extends Render<EntityXPOrb> {
   private static final ResourceLocation experienceOrbTextures = new ResourceLocation("textures/entity/experience_orb.png");

   public ResourceLocation getEntityTexture(EntityXPOrb entityXPOrb) {
      return experienceOrbTextures;
   }

   public void doRender(EntityXPOrb entityXPOrb, double d, double d2, double d3, float f, float f2) {
      GL11.glPushMatrix();
      GL11.glTranslatef((float)d, (float)d2, (float)d3);
      this.bindEntityTexture(entityXPOrb);
      int textureByXP = entityXPOrb.getTextureByXP();
      float f3 = (textureByXP % 4 * 16 + 0) / 64.0F;
      float f4 = (textureByXP % 4 * 16 + 16) / 64.0F;
      float f5 = (textureByXP / 4 * 16 + 0) / 64.0F;
      float f6 = (textureByXP / 4 * 16 + 16) / 64.0F;
      float f7 = 1.0F;
      float f8 = 0.5F;
      float f9 = 0.25F;
      int n2 = entityXPOrb.getBrightnessForRender(f2);
      int n3 = n2 % 65536;
      int n4 = n2 / 65536;
      OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, n3 / 1.0F, n4 / 1.0F);
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      float f10 = (entityXPOrb.xpColor + f2) / 2.0F;
      n4 = (int)((MathHelper.sin(f10 + 0.0F) + 1.0F) * 0.5F * 255.0F);
      int n5 = (int)((MathHelper.sin(f10 + (float) (Math.PI * 4.0 / 3.0)) + 1.0F) * 0.1F * 255.0F);
      GL11.glRotatef(180.0F - this.renderManager.playerViewY, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(-this.renderManager.playerViewX, 1.0F, 0.0F, 0.0F);
      GL11.glScalef(0.3F, 0.3F, 0.3F);
      Tessellator tessellator = Tessellator.getInstance();
      WorldRenderer worldRenderer = tessellator.getWorldRenderer();
      worldRenderer.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR_NORMAL);
      int n6 = n4;
      int n7 = 255;
      int n8 = n5;
      if (Config.isCustomColors()) {
         int n = CustomColors.getXpOrbColor(f10);
         if (n >= 0) {
            n6 = n >> 16 & 0xFF;
            n7 = n >> 8 & 0xFF;
            n8 = n >> 0 & 0xFF;
         }
      }

      worldRenderer.pos(0.0F - f8, 0.0F - f9, 0.0).tex(f3, f6).color(n6, n7, n8, 128).normal(0.0F, 1.0F, 0.0F).endVertex();
      worldRenderer.pos(f7 - f8, 0.0F - f9, 0.0).tex(f4, f6).color(n6, n7, n8, 128).normal(0.0F, 1.0F, 0.0F).endVertex();
      worldRenderer.pos(f7 - f8, 1.0F - f9, 0.0).tex(f4, f5).color(n6, n7, n8, 128).normal(0.0F, 1.0F, 0.0F).endVertex();
      worldRenderer.pos(0.0F - f8, 1.0F - f9, 0.0).tex(f3, f5).color(n6, n7, n8, 128).normal(0.0F, 1.0F, 0.0F).endVertex();
      tessellator.draw();
      GlStateManager.disableBlend();
      GlStateManager.disableRescaleNormal();
      GL11.glPopMatrix();
      super.doRender(entityXPOrb, d, d2, d3, f, f2);
   }

   public RenderXPOrb(RenderManager renderManager) {
      super(renderManager);
      this.shadowSize = 0.15F;
      this.shadowOpaque = 0.75F;
   }
}
