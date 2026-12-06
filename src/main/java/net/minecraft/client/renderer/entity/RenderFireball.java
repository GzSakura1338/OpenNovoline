package net.minecraft.client.renderer.entity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.init.Items;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderFireball extends Render<EntityFireball> {
   private float scale;

   public ResourceLocation getEntityTexture(EntityFireball entityFireball) {
      return TextureMap.locationBlocksTexture;
   }

   public void doRender(EntityFireball entityFireball, double d, double d2, double d3, float f, float f2) {
      GL11.glPushMatrix();
      this.bindEntityTexture(entityFireball);
      GL11.glTranslatef((float)d, (float)d2, (float)d3);
      GlStateManager.enableRescaleNormal();
      GL11.glScalef(this.scale, this.scale, this.scale);
      TextureAtlasSprite textureAtlasSprite = Minecraft.getMinecraft().getRenderItem().getItemModelMesher().getParticleIcon(Items.fire_charge);
      Tessellator tessellator = Tessellator.getInstance();
      WorldRenderer worldRenderer = tessellator.getWorldRenderer();
      float minU = textureAtlasSprite.getMinU();
      float maxU = textureAtlasSprite.getMaxU();
      float minV = textureAtlasSprite.getMinV();
      float maxV = textureAtlasSprite.getMaxV();
      GL11.glRotatef(180.0F - this.renderManager.playerViewY, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(-this.renderManager.playerViewX, 1.0F, 0.0F, 0.0F);
      worldRenderer.begin(7, DefaultVertexFormats.POSITION_TEX_NORMAL);
      worldRenderer.pos(-0.5, -0.25, 0.0).tex(minU, maxV).normal(0.0F, 1.0F, 0.0F).endVertex();
      worldRenderer.pos(0.5, -0.25, 0.0).tex(maxU, maxV).normal(0.0F, 1.0F, 0.0F).endVertex();
      worldRenderer.pos(0.5, 0.75, 0.0).tex(maxU, minV).normal(0.0F, 1.0F, 0.0F).endVertex();
      worldRenderer.pos(-0.5, 0.75, 0.0).tex(minU, minV).normal(0.0F, 1.0F, 0.0F).endVertex();
      tessellator.draw();
      GlStateManager.disableRescaleNormal();
      GL11.glPopMatrix();
      super.doRender(entityFireball, d, d2, d3, f, f2);
   }

   public RenderFireball(RenderManager renderManager, float scale) {
      super(renderManager);
      this.scale = scale;
   }
}
