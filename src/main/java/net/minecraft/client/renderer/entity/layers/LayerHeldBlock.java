package net.minecraft.client.renderer.entity.layers;

import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockRendererDispatcher;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.entity.RenderEnderman;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.monster.EntityEnderman;
import org.lwjgl.opengl.GL11;

public class LayerHeldBlock implements LayerRenderer<EntityEnderman> {
   private final RenderEnderman endermanRenderer;

   @Override
   public boolean shouldCombineTextures() {
      return false;
   }

   public LayerHeldBlock(RenderEnderman endermanRenderer) {
      this.endermanRenderer = endermanRenderer;
   }

   public void doRenderLayer(EntityEnderman entityEnderman, float f, float f2, float f3, float f4, float f5, float f6, float f7) {
      IBlockState heldBlockState = entityEnderman.getHeldBlockState();
      if (heldBlockState.getBlock().getMaterial() != Material.air) {
         BlockRendererDispatcher blockRendererDispatcher = Minecraft.getMinecraft().getBlockRendererDispatcher();
         GlStateManager.enableRescaleNormal();
         GL11.glPushMatrix();
         GL11.glTranslatef(0.0F, 0.6875F, -0.75F);
         GL11.glRotatef(20.0F, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
         GL11.glTranslatef(0.25F, 0.1875F, 0.25F);
         float f8 = 0.5F;
         GL11.glScalef(-f8, -f8, f8);
         int n = entityEnderman.getBrightnessForRender(f3);
         int n2 = n % 65536;
         int n3 = n / 65536;
         OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, n2 / 1.0F, n3 / 1.0F);
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         this.endermanRenderer.bindTexture(TextureMap.locationBlocksTexture);
         blockRendererDispatcher.renderBlockBrightness(heldBlockState, 1.0F);
         GL11.glPopMatrix();
         GlStateManager.disableRescaleNormal();
      }
   }
}
