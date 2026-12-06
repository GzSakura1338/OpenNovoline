package net.optifine.render;

import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.chunk.RenderChunk;
import net.minecraft.util.EnumFacing;

public class RenderInfoLazy {
   private RenderGlobal.ContainerLocalRenderInformation renderInfo;
   private RenderChunk renderChunk;

   public RenderGlobal.ContainerLocalRenderInformation getRenderInfo() {
      if (this.renderInfo == null) {
         this.renderInfo = new RenderGlobal.ContainerLocalRenderInformation(this.renderChunk, (EnumFacing)null, 0);
      }

      return this.renderInfo;
   }

   public void setRenderChunk(RenderChunk renderChunk) {
      this.renderChunk = renderChunk;
      this.renderInfo = null;
   }

   public RenderChunk getRenderChunk() {
      return this.renderChunk;
   }
}
