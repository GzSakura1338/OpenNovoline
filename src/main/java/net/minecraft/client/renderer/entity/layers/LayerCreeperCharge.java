package net.minecraft.client.renderer.entity.layers;

import net.minecraft.client.model.ModelCreeper;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderCreeper;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class LayerCreeperCharge implements LayerRenderer<EntityCreeper> {
   private static final ResourceLocation LIGHTNING_TEXTURE = new ResourceLocation("textures/entity/creeper/creeper_armor.png");
   private final ModelCreeper creeperModel = new ModelCreeper(2.0F);
   private final RenderCreeper creeperRenderer;

   public void doRenderLayer(EntityCreeper entityCreeper, float f, float f2, float f3, float f4, float f5, float f6, float f7) {
      if (entityCreeper.getPowered()) {
         boolean invisible = entityCreeper.isInvisible();
         GlStateManager.depthMask(!invisible);
         this.creeperRenderer.bindTexture(LIGHTNING_TEXTURE);
         GL11.glMatrixMode(5890);
         GL11.glLoadIdentity();
         float f8 = entityCreeper.ticksExisted + f3;
         GL11.glTranslatef(f8 * 0.01F, f8 * 0.01F, 0.0F);
         GL11.glMatrixMode(5888);
         GlStateManager.enableBlend();
         float f9 = 0.5F;
         GlStateManager.color(f9, f9, f9, 1.0F);
         GlStateManager.disableLighting();
         GlStateManager.blendFunc(1, 1);
         this.creeperModel.setModelAttributes(this.creeperRenderer.getMainModel());
         this.creeperModel.render(entityCreeper, f, f2, f4, f5, f6, f7);
         GL11.glMatrixMode(5890);
         GL11.glLoadIdentity();
         GL11.glMatrixMode(5888);
         GlStateManager.enableLighting();
         GlStateManager.disableBlend();
         GlStateManager.depthMask(invisible);
      }
   }

   public LayerCreeperCharge(RenderCreeper creeperRenderer) {
      this.creeperRenderer = creeperRenderer;
   }

   @Override
   public boolean shouldCombineTextures() {
      return false;
   }
}
