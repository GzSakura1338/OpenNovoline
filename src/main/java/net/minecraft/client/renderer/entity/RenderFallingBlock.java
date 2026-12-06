package net.minecraft.client.renderer.entity;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockRendererDispatcher;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.resources.model.IBakedModel;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

public class RenderFallingBlock extends Render<EntityFallingBlock> {
   public ResourceLocation getEntityTexture(EntityFallingBlock entityFallingBlock) {
      return TextureMap.locationBlocksTexture;
   }

   public void doRender(EntityFallingBlock entityFallingBlock, double d, double d2, double d3, float f, float f2) {
      if (entityFallingBlock.getBlock() != null) {
         this.bindTexture(TextureMap.locationBlocksTexture);
         IBlockState iBlockState = entityFallingBlock.getBlock();
         Block block = iBlockState.getBlock();
         BlockPos blockPos = new BlockPos(entityFallingBlock);
         World worldObj = entityFallingBlock.getWorldObj();
         if (iBlockState != worldObj.getBlockState(blockPos) && block.getRenderType() != -1 && block.getRenderType() == 3) {
            GL11.glPushMatrix();
            GL11.glTranslatef((float)d, (float)d2, (float)d3);
            GlStateManager.disableLighting();
            Tessellator tessellator = Tessellator.getInstance();
            WorldRenderer worldRenderer = tessellator.getWorldRenderer();
            worldRenderer.begin(7, DefaultVertexFormats.BLOCK);
            int n = blockPos.getX();
            int n2 = blockPos.getY();
            int n3 = blockPos.getZ();
            worldRenderer.setTranslation(-n - 0.5F, -n2, -n3 - 0.5F);
            BlockRendererDispatcher blockRendererDispatcher = Minecraft.getMinecraft().getBlockRendererDispatcher();
            IBakedModel iBakedModel = blockRendererDispatcher.getModelFromBlockState(iBlockState, worldObj, (BlockPos)null);
            blockRendererDispatcher.getBlockModelRenderer().renderModel(worldObj, iBakedModel, iBlockState, blockPos, worldRenderer, false);
            worldRenderer.setTranslation(0.0, 0.0, 0.0);
            tessellator.draw();
            GlStateManager.enableLighting();
            GL11.glPopMatrix();
            super.doRender(entityFallingBlock, d, d2, d3, f, f2);
         }
      }
   }

   public RenderFallingBlock(RenderManager renderManager) {
      super(renderManager);
      this.shadowSize = 0.5F;
   }
}
