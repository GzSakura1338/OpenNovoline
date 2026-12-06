package net.minecraft.client.renderer;

import net.minecraft.client.renderer.chunk.IRenderChunkFactory;
import net.minecraft.client.renderer.chunk.RenderChunk;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class ViewFrustum {
   public RenderChunk[] renderChunks;
   public int countChunksY;
   public int countChunksX;
   public int countChunksZ;
   public final RenderGlobal renderGlobal;
   public final World world;

   public void deleteGlResources() {
      for (RenderChunk renderChunk : this.renderChunks) {
         renderChunk.deleteGlResources();
      }
   }

   private int getBaseCoordinate(int n, int n2, int n3) {
      int n4 = n3 * 16;
      int n5 = n4 - n + n2 / 2;
      if (n5 < 0) {
         n5 -= n2 - 1;
      }

      return n4 - n5 / n2 * n2;
   }

   public ViewFrustum(World world, int n, RenderGlobal renderGlobal, IRenderChunkFactory iRenderChunkFactory) {
      this.renderGlobal = renderGlobal;
      this.world = world;
      this.setCountChunksXYZ(n);
      this.createRenderChunks(iRenderChunkFactory);
   }

   public void createRenderChunks(IRenderChunkFactory iRenderChunkFactory) {
      int n = this.countChunksX * this.countChunksY * this.countChunksZ;
      this.renderChunks = new RenderChunk[n];
      int n2 = 0;

      for (int i = 0; i < this.countChunksX; i++) {
         for (int j = 0; j < this.countChunksY; j++) {
            for (int k = 0; k < this.countChunksZ; k++) {
               int n3 = (k * this.countChunksY + j) * this.countChunksX + i;
               BlockPos blockPos = new BlockPos(i * 16, j * 16, k * 16);
               this.renderChunks[n3] = iRenderChunkFactory.makeRenderChunk(this.world, this.renderGlobal, blockPos, n2++);
            }
         }
      }
   }

   public RenderChunk getRenderChunk(BlockPos blockPos) {
      int n = blockPos.getX() >> 4;
      int n2 = blockPos.getY() >> 4;
      int n3 = blockPos.getZ() >> 4;
      if (n2 >= 0 && n2 < this.countChunksY) {
         n %= this.countChunksX;
         if (n < 0) {
            n += this.countChunksX;
         }

         n3 %= this.countChunksZ;
         if (n3 < 0) {
            n3 += this.countChunksZ;
         }

         int n4 = (n3 * this.countChunksY + n2) * this.countChunksX + n;
         return this.renderChunks[n4];
      } else {
         return null;
      }
   }

   public void markBlocksForUpdate(int n, int n2, int n3, int n4, int n5, int n6) {
      int n7 = MathHelper.bucketInt(n, 16);
      int n8 = MathHelper.bucketInt(n2, 16);
      int n9 = MathHelper.bucketInt(n3, 16);
      int n10 = MathHelper.bucketInt(n4, 16);
      int n11 = MathHelper.bucketInt(n5, 16);
      int n12 = MathHelper.bucketInt(n6, 16);

      for (int i = n7; i <= n10; i++) {
         int n13 = i % this.countChunksX;
         if (n13 < 0) {
            n13 += this.countChunksX;
         }

         for (int j = n8; j <= n11; j++) {
            int n14 = j % this.countChunksY;
            if (n14 < 0) {
               n14 += this.countChunksY;
            }

            for (int k = n9; k <= n12; k++) {
               int n15 = k % this.countChunksZ;
               if (n15 < 0) {
                  n15 += this.countChunksZ;
               }

               int n16 = (n15 * this.countChunksY + n14) * this.countChunksX + n13;
               RenderChunk renderChunk = this.renderChunks[n16];
               renderChunk.setNeedsUpdate(true);
            }
         }
      }
   }

   public void updateChunkPositions(double d, double d2) {
      int n = MathHelper.floor_double(d) - 8;
      int n2 = MathHelper.floor_double(d2) - 8;
      int n3 = this.countChunksX * 16;

      for (int i = 0; i < this.countChunksX; i++) {
         int n4 = this.getBaseCoordinate(n, n3, i);

         for (int j = 0; j < this.countChunksZ; j++) {
            int n5 = this.getBaseCoordinate(n2, n3, j);

            for (int k = 0; k < this.countChunksY; k++) {
               int n6 = k * 16;
               RenderChunk renderChunk = this.renderChunks[(j * this.countChunksY + k) * this.countChunksX + i];
               BlockPos position = renderChunk.getPosition();
               if (position.getX() != n4 || position.getY() != n6 || position.getZ() != n5) {
                  BlockPos blockPos = new BlockPos(n4, n6, n5);
                  if (!blockPos.equals(renderChunk.getPosition())) {
                     renderChunk.setPosition(blockPos);
                  }
               }
            }
         }
      }
   }

   public void setCountChunksXYZ(int n) {
      int n2 = n * 2 + 1;
      this.countChunksX = n2;
      this.countChunksY = 16;
      this.countChunksZ = n2;
   }
}
