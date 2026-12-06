package net.minecraft.client.renderer.entity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockRendererDispatcher;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.item.EntityTNTPrimed;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderTNTPrimed extends Render<EntityTNTPrimed> {
   public ResourceLocation getEntityTexture(EntityTNTPrimed entityTNTPrimed) {
      return TextureMap.locationBlocksTexture;
   }

   public void doRender(EntityTNTPrimed entityTNTPrimed, double d, double d2, double d3, float f, float f2) {
      BlockRendererDispatcher blockRendererDispatcher = Minecraft.getMinecraft().getBlockRendererDispatcher();
      GL11.glPushMatrix();
      GL11.glTranslatef((float)d, (float)d2 + 0.5F, (float)d3);
      if (entityTNTPrimed.fuse - f2 + 1.0F < 10.0F) {
         float f3 = 1.0F - (entityTNTPrimed.fuse - f2 + 1.0F) / 10.0F;
         f3 = MathHelper.clamp_float(f3, 0.0F, 1.0F);
         f3 *= f3;
         f3 *= f3;
         float f4 = 1.0F + f3 * 0.3F;
         GL11.glScalef(f4, f4, f4);
      }

      float f5 = (1.0F - (entityTNTPrimed.fuse - f2 + 1.0F) / 100.0F) * 0.8F;
      this.bindEntityTexture(entityTNTPrimed);
      GL11.glTranslatef(-0.5F, -0.5F, 0.5F);
      blockRendererDispatcher.renderBlockBrightness(Blocks.tnt.getDefaultState(), entityTNTPrimed.getBrightness(f2));
      GL11.glTranslatef(0.0F, 0.0F, 1.0F);
      if (entityTNTPrimed.fuse / 5 % 2 == 0) {
         GlStateManager.disableTexture2D();
         GlStateManager.disableLighting();
         GlStateManager.enableBlend();
         GlStateManager.blendFunc(770, 772);
         GlStateManager.color(1.0F, 1.0F, 1.0F, f5);
         GlStateManager.doPolygonOffset(-3.0F, -3.0F);
         GlStateManager.enablePolygonOffset();
         blockRendererDispatcher.renderBlockBrightness(Blocks.tnt.getDefaultState(), 1.0F);
         GlStateManager.doPolygonOffset(0.0F, 0.0F);
         GlStateManager.disablePolygonOffset();
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         GlStateManager.disableBlend();
         GlStateManager.enableLighting();
         GlStateManager.enableTexture2D();
      }

      GL11.glPopMatrix();
      super.doRender(entityTNTPrimed, d, d2, d3, f, f2);
   }

   public RenderTNTPrimed(RenderManager renderManager) {
      super(renderManager);
      this.shadowSize = 0.5F;
   }
}
