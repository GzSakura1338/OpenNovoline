package net.minecraft.client.renderer;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.client.renderer.chunk.RenderChunk;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumWorldBlockLayer;
import org.lwjgl.opengl.GL11;

public abstract class ChunkRenderContainer {
   private double viewEntityX;
   public List<RenderChunk> renderChunks = Lists.<RenderChunk>newArrayListWithCapacity(17424);
   private double viewEntityY;
   private double viewEntityZ;
   public boolean initialized;

   public abstract void renderChunkLayer(EnumWorldBlockLayer enumWorldBlockLayer);

   public void addRenderChunk(RenderChunk renderChunk, EnumWorldBlockLayer enumWorldBlockLayer) {
      this.renderChunks.add(renderChunk);
   }

   public void preRenderChunk(RenderChunk renderChunk) {
      BlockPos position = renderChunk.getPosition();
      GL11.glTranslatef((float)(position.getX() - this.viewEntityX), (float)(position.getY() - this.viewEntityY), (float)(position.getZ() - this.viewEntityZ));
   }

   public void initialize(double d, double d2, double d3) {
      this.initialized = true;
      this.renderChunks.clear();
      this.viewEntityX = d;
      this.viewEntityY = d2;
      this.viewEntityZ = d3;
   }
}
