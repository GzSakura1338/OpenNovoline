package net.minecraft.client.renderer;

import net.minecraft.client.renderer.chunk.RenderChunk;
import net.minecraft.client.renderer.vertex.VertexBuffer;
import net.minecraft.util.EnumWorldBlockLayer;
import net.optifine.shaders.Shaders;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;

public class VboRenderList extends ChunkRenderContainer {
   private void setupArrayPointers() {
      if (Shaders.shaderPackLoaded) {
         GL11.glVertexPointer(3, 5126, 56, 0L);
         GL11.glColorPointer(4, 5121, 56, 12L);
         GL11.glTexCoordPointer(2, 5126, 56, 16L);
         OpenGlHelper.setClientActiveTexture(OpenGlHelper.lightmapTexUnit);
         GL11.glTexCoordPointer(2, 5122, 56, 24L);
         OpenGlHelper.setClientActiveTexture(OpenGlHelper.defaultTexUnit);
         GL11.glNormalPointer(5120, 56, 28L);
         GL20.glVertexAttribPointer(Shaders.midTexCoordAttrib, 2, 5126, false, 56, 32L);
         GL20.glVertexAttribPointer(Shaders.tangentAttrib, 4, 5122, false, 56, 40L);
         GL20.glVertexAttribPointer(Shaders.entityAttrib, 3, 5122, false, 56, 48L);
      } else {
         GL11.glVertexPointer(3, 5126, 28, 0L);
         GL11.glColorPointer(4, 5121, 28, 12L);
         GL11.glTexCoordPointer(2, 5126, 28, 16L);
         OpenGlHelper.setClientActiveTexture(OpenGlHelper.lightmapTexUnit);
         GL11.glTexCoordPointer(2, 5122, 28, 24L);
         OpenGlHelper.setClientActiveTexture(OpenGlHelper.defaultTexUnit);
      }
   }

   @Override
   public void renderChunkLayer(EnumWorldBlockLayer enumWorldBlockLayer) {
      if (this.initialized) {
         for (RenderChunk renderChunk : this.renderChunks) {
            VertexBuffer vertexBuffer = renderChunk.getVertexBufferByLayer(enumWorldBlockLayer.ordinal());
            GL11.glPushMatrix();
            this.preRenderChunk(renderChunk);
            renderChunk.multModelviewMatrix();
            vertexBuffer.bindBuffer();
            this.setupArrayPointers();
            vertexBuffer.drawArrays(7);
            GL11.glPopMatrix();
         }

         OpenGlHelper.glBindBuffer(OpenGlHelper.GL_ARRAY_BUFFER, 0);
         GlStateManager.resetColor();
         this.renderChunks.clear();
      }
   }
}
