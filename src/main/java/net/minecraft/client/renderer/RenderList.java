package net.minecraft.client.renderer;

import net.minecraft.client.renderer.chunk.ListedRenderChunk;
import net.minecraft.client.renderer.chunk.RenderChunk;
import net.minecraft.src.Config;
import net.minecraft.util.EnumWorldBlockLayer;
import org.lwjgl.opengl.GL11;

public class RenderList extends ChunkRenderContainer {
   @Override
   public void renderChunkLayer(EnumWorldBlockLayer enumWorldBlockLayer) {
      if (this.initialized) {
         if (this.renderChunks.isEmpty()) {
            return;
         }

         for (RenderChunk renderChunk : this.renderChunks) {
            ListedRenderChunk listedRenderChunk = (ListedRenderChunk)renderChunk;
            GL11.glPushMatrix();
            this.preRenderChunk(renderChunk);
            GL11.glCallList(listedRenderChunk.getDisplayList(enumWorldBlockLayer, listedRenderChunk.getCompiledChunk()));
            GL11.glPopMatrix();
         }

         if (Config.isMultiTexture()) {
            GlStateManager.bindCurrentTexture();
         }

         GlStateManager.resetColor();
         this.renderChunks.clear();
      }
   }
}
