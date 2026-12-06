package net.minecraft.client.renderer.entity.layers;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.entity.RenderSnowMan;
import net.minecraft.entity.monster.EntitySnowman;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;

public class LayerSnowmanHead implements LayerRenderer<EntitySnowman> {
   private final RenderSnowMan snowManRenderer;

   public void doRenderLayer(EntitySnowman entitySnowman, float f, float f2, float f3, float f4, float f5, float f6, float f7) {
      if (!entitySnowman.isInvisible()) {
         GL11.glPushMatrix();
         this.snowManRenderer.getMainModel().head.postRender(0.0625F);
         float f8 = 0.625F;
         GL11.glTranslatef(0.0F, -0.34375F, 0.0F);
         GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
         GL11.glScalef(f8, -f8, -f8);
         Minecraft.getMinecraft().getItemRenderer().renderItem(entitySnowman, new ItemStack(Blocks.pumpkin, 1), ItemCameraTransforms.TransformType.HEAD);
         GL11.glPopMatrix();
      }
   }

   @Override
   public boolean shouldCombineTextures() {
      return true;
   }

   public LayerSnowmanHead(RenderSnowMan snowManRenderer) {
      this.snowManRenderer = snowManRenderer;
   }
}
