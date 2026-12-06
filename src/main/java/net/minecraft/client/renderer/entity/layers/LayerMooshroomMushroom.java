package net.minecraft.client.renderer.entity.layers;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelQuadruped;
import net.minecraft.client.renderer.BlockRendererDispatcher;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderMooshroom;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.passive.EntityMooshroom;
import net.minecraft.init.Blocks;
import org.lwjgl.opengl.GL11;

public class LayerMooshroomMushroom implements LayerRenderer<EntityMooshroom> {
   private final RenderMooshroom mooshroomRenderer;

   public void doRenderLayer(EntityMooshroom entityMooshroom, float f, float f2, float f3, float f4, float f5, float f6, float f7) {
      if (!entityMooshroom.isChild() && !entityMooshroom.isInvisible()) {
         BlockRendererDispatcher blockRendererDispatcher = Minecraft.getMinecraft().getBlockRendererDispatcher();
         this.mooshroomRenderer.bindTexture(TextureMap.locationBlocksTexture);
         GlStateManager.enableCull();
         GlStateManager.cullFace(1028);
         GL11.glPushMatrix();
         GL11.glScalef(1.0F, -1.0F, 1.0F);
         GL11.glTranslatef(0.2F, 0.35F, 0.5F);
         GL11.glRotatef(42.0F, 0.0F, 1.0F, 0.0F);
         GL11.glPushMatrix();
         GL11.glTranslatef(-0.5F, -0.5F, 0.5F);
         blockRendererDispatcher.renderBlockBrightness(Blocks.red_mushroom.getDefaultState(), 1.0F);
         GL11.glPopMatrix();
         GL11.glPushMatrix();
         GL11.glTranslatef(0.1F, 0.0F, -0.6F);
         GL11.glRotatef(42.0F, 0.0F, 1.0F, 0.0F);
         GL11.glTranslatef(-0.5F, -0.5F, 0.5F);
         blockRendererDispatcher.renderBlockBrightness(Blocks.red_mushroom.getDefaultState(), 1.0F);
         GL11.glPopMatrix();
         GL11.glPopMatrix();
         GL11.glPushMatrix();
         ((ModelQuadruped)this.mooshroomRenderer.getMainModel()).head.postRender(0.0625F);
         GL11.glScalef(1.0F, -1.0F, 1.0F);
         GL11.glTranslatef(0.0F, 0.7F, -0.2F);
         GL11.glRotatef(12.0F, 0.0F, 1.0F, 0.0F);
         GL11.glTranslatef(-0.5F, -0.5F, 0.5F);
         blockRendererDispatcher.renderBlockBrightness(Blocks.red_mushroom.getDefaultState(), 1.0F);
         GL11.glPopMatrix();
         GlStateManager.cullFace(1029);
         GlStateManager.disableCull();
      }
   }

   public LayerMooshroomMushroom(RenderMooshroom mooshroomRenderer) {
      this.mooshroomRenderer = mooshroomRenderer;
   }

   @Override
   public boolean shouldCombineTextures() {
      return true;
   }
}
