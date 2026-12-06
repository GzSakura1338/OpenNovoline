package net.minecraft.client.renderer.entity.layers;

import net.minecraft.client.model.ModelWither;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderWither;
import net.minecraft.entity.boss.EntityWither;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class LayerWitherAura implements LayerRenderer<EntityWither> {
   private static final ResourceLocation WITHER_ARMOR = new ResourceLocation("textures/entity/wither/wither_armor.png");
   private final ModelWither witherModel = new ModelWither(0.5F);
   private final RenderWither witherRenderer;

   public LayerWitherAura(RenderWither witherRenderer) {
      this.witherRenderer = witherRenderer;
   }

   @Override
   public boolean shouldCombineTextures() {
      return false;
   }

   public void doRenderLayer(EntityWither entityWither, float f, float f2, float f3, float f4, float f5, float f6, float f7) {
      if (entityWither.isArmored()) {
         GlStateManager.depthMask(!entityWither.isInvisible());
         this.witherRenderer.bindTexture(WITHER_ARMOR);
         GL11.glMatrixMode(5890);
         GL11.glLoadIdentity();
         float f8 = entityWither.ticksExisted + f3;
         float f9 = MathHelper.cos(f8 * 0.02F) * 3.0F;
         float f10 = f8 * 0.01F;
         GL11.glTranslatef(f9, f10, 0.0F);
         GL11.glMatrixMode(5888);
         GlStateManager.enableBlend();
         float f11 = 0.5F;
         GlStateManager.color(f11, f11, f11, 1.0F);
         GlStateManager.disableLighting();
         GlStateManager.blendFunc(1, 1);
         this.witherModel.setLivingAnimations(entityWither, f, f2, f3);
         this.witherModel.setModelAttributes(this.witherRenderer.getMainModel());
         this.witherModel.render(entityWither, f, f2, f4, f5, f6, f7);
         GL11.glMatrixMode(5890);
         GL11.glLoadIdentity();
         GL11.glMatrixMode(5888);
         GlStateManager.enableLighting();
         GlStateManager.disableBlend();
      }
   }
}
