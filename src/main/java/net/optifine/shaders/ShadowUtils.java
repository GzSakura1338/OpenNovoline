package net.optifine.shaders;

import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.renderer.ViewFrustum;
import net.minecraft.client.renderer.chunk.RenderChunk;
import net.minecraft.entity.Entity;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;

public class ShadowUtils {
   public static Iterator<RenderChunk> makeShadowChunkIterator(WorldClient worldClient, double d, Entity entity, int n, ViewFrustum viewFrustum) {
      float shadowRenderDistance = Shaders.getShadowRenderDistance();
      if (shadowRenderDistance > 0.0F && shadowRenderDistance < (n - 1) * 16) {
         int n2 = MathHelper.ceiling_float_int(shadowRenderDistance / 16.0F) + 1;
         float f2 = worldClient.getCelestialAngleRadians((float)d);
         float f3 = Shaders.sunPathRotation * (float) (Math.PI / 180.0);
         float f4 = f2 > (float) (Math.PI / 2) && f2 < (float) (Math.PI * 3.0 / 2.0) ? f2 + (float) Math.PI : f2;
         float f = -MathHelper.sin(f4);
         float f6 = MathHelper.cos(f4) * MathHelper.cos(f3);
         float f7 = -MathHelper.cos(f4) * MathHelper.sin(f3);
         BlockPos blockPos = new BlockPos(
            MathHelper.floor_double(entity.posX) >> 4, MathHelper.floor_double(entity.posY) >> 4, MathHelper.floor_double(entity.posZ) >> 4
         );
         BlockPos blockPos2 = blockPos.add((double)(-f * n2), (double)(-f6 * n2), (double)(-f7 * n2));
         BlockPos blockPos3 = blockPos.add((double)(f * n), (double)(f6 * n), (double)(f7 * n));
         return new IteratorRenderChunks(viewFrustum, blockPos2, blockPos3, n2, n2);
      } else {
         List list = Arrays.asList(viewFrustum.renderChunks);
         return list.iterator();
      }
   }
}
