package net.optifine.shaders;

import java.util.Iterator;
import net.minecraft.client.renderer.ViewFrustum;
import net.minecraft.client.renderer.chunk.RenderChunk;
import net.minecraft.util.BlockPos;
import net.optifine.BlockPosM;

public class IteratorRenderChunks implements Iterator<RenderChunk> {
   private BlockPosM posBlock = new BlockPosM(0, 0, 0);
   private ViewFrustum viewFrustum;
   private Iterator3d Iterator3d;

   public IteratorRenderChunks(ViewFrustum viewFrustum, BlockPos blockPos, BlockPos blockPos2, int n, int n2) {
      this.viewFrustum = viewFrustum;
      this.Iterator3d = new Iterator3d(blockPos, blockPos2, n, n2);
   }

   public boolean hasNext() {
      return this.Iterator3d.hasNext();
   }

   public void remove() {
      throw new RuntimeException("Not implemented");
   }

   public RenderChunk next() {
      BlockPos blockPos = this.Iterator3d.next();
      this.posBlock.setXyz(blockPos.getX() << 4, blockPos.getY() << 4, blockPos.getZ() << 4);
      return this.viewFrustum.getRenderChunk(this.posBlock);
   }
}
