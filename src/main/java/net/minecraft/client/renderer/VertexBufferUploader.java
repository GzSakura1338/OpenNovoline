package net.minecraft.client.renderer;

import net.minecraft.client.renderer.vertex.VertexBuffer;

public class VertexBufferUploader extends WorldVertexBufferUploader {
   private VertexBuffer vertexBuffer = null;

   public void setVertexBuffer(VertexBuffer vertexBuffer) {
      this.vertexBuffer = vertexBuffer;
   }

   @Override
   public void draw(WorldRenderer worldRenderer) {
      worldRenderer.reset();
      this.vertexBuffer.bufferData(worldRenderer.getByteBuffer());
   }
}
