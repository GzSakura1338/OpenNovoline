package net.minecraft.client.renderer.entity.layers;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.entity.RenderSpider;
import net.minecraft.entity.monster.EntitySpider;
import net.minecraft.util.ResourceLocation;
import net.optifine.shaders.Shaders;

public class LayerSpiderEyes implements LayerRenderer<EntitySpider> {
   private static final ResourceLocation SPIDER_EYES = new ResourceLocation("textures/entity/spider_eyes.png");
   private final RenderSpider spiderRenderer;

   @Override
   public boolean shouldCombineTextures() {
      return false;
   }

   public LayerSpiderEyes(RenderSpider spiderRenderer) {
      this.spiderRenderer = spiderRenderer;
   }

   public void doRenderLayer(EntitySpider entitySpider, float f, float f2, float f3, float f4, float f5, float f6, float f7) {
      this.spiderRenderer.bindTexture(SPIDER_EYES);
      GlStateManager.enableBlend();
      GlStateManager.disableAlpha();
      GlStateManager.blendFunc(1, 1);
      if (entitySpider.isInvisible()) {
         GlStateManager.depthMask(false);
      } else {
         GlStateManager.depthMask(true);
      }

      char c = '\uf0f0';
      int n = c % 65536;
      int n2 = c / 65536;
      OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, n / 1.0F, n2 / 1.0F);
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      if (Shaders.shaderPackLoaded) {
         Shaders.beginSpiderEyes();
      }

      this.spiderRenderer.getMainModel().render(entitySpider, f, f2, f4, f5, f6, f7);
      int n3 = entitySpider.getBrightnessForRender(f3);
      n = n3 % 65536;
      n2 = n3 / 65536;
      OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, n / 1.0F, n2 / 1.0F);
      this.spiderRenderer.setLightmap(entitySpider, f3);
      GlStateManager.disableBlend();
      GlStateManager.enableAlpha();
   }
}
