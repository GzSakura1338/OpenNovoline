package net.optifine.shaders;

import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockStateBase;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.VertexFormat;
import net.minecraft.util.BlockPos;
import net.minecraft.world.IBlockAccess;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;

public class SVertexBuilder {
   public int offsetUVCenter;
   public boolean hasNormal;
   public boolean hasTangent;
   public int offsetNormal;
   public int vertexSize;
   public boolean hasUV;
   public int entityDataIndex;
   public boolean hasUVCenter;
   public int offsetUV;
   public long[] entityData = new long[10];

   public static void beginAddVertex(WorldRenderer worldRenderer) {
      if (worldRenderer.vertexCount == 0) {
         endSetVertexFormat(worldRenderer);
      }
   }

   public static void drawArrays(int n, int n2, int n3, WorldRenderer worldRenderer) {
      if (n3 != 0) {
         VertexFormat vertexFormat = worldRenderer.getVertexFormat();
         int nextOffset = vertexFormat.getNextOffset();
         if (nextOffset == 56) {
            ByteBuffer byteBuffer = worldRenderer.getByteBuffer();
            byteBuffer.position(32);
            GL20.glVertexAttribPointer(Shaders.midTexCoordAttrib, 2, 5126, false, nextOffset, byteBuffer);
            byteBuffer.position(40);
            GL20.glVertexAttribPointer(Shaders.tangentAttrib, 4, 5122, false, nextOffset, byteBuffer);
            byteBuffer.position(48);
            GL20.glVertexAttribPointer(Shaders.entityAttrib, 3, 5122, false, nextOffset, byteBuffer);
            byteBuffer.position(0);
            GL20.glEnableVertexAttribArray(Shaders.midTexCoordAttrib);
            GL20.glEnableVertexAttribArray(Shaders.tangentAttrib);
            GL20.glEnableVertexAttribArray(Shaders.entityAttrib);
            GL11.glDrawArrays(n, n2, n3);
            GL20.glDisableVertexAttribArray(Shaders.midTexCoordAttrib);
            GL20.glDisableVertexAttribArray(Shaders.tangentAttrib);
            GL20.glDisableVertexAttribArray(Shaders.entityAttrib);
         } else {
            GL11.glDrawArrays(n, n2, n3);
         }
      }
   }

   public void popEntity() {
      this.entityData[this.entityDataIndex] = 0L;
      this.entityDataIndex--;
   }

   public SVertexBuilder() {
      this.entityDataIndex = 0;
      this.entityData[this.entityDataIndex] = 0L;
   }

   public static void initVertexBuilder(WorldRenderer worldRenderer) {
      worldRenderer.sVertexBuilder = new SVertexBuilder();
   }

   public static boolean popEntity(boolean flag, WorldRenderer worldRenderer) {
      worldRenderer.sVertexBuilder.popEntity();
      return flag;
   }

   public void pushEntity(long l) {
      this.entityDataIndex++;
      this.entityData[this.entityDataIndex] = l;
   }

   public static void pushEntity(IBlockState iBlockState, BlockPos blockPos, IBlockAccess iBlockAccess, WorldRenderer worldRenderer) {
      Block block = iBlockState.getBlock();
      int n;
      int n2;
      if (iBlockState instanceof BlockStateBase) {
         BlockStateBase blockStateBase = (BlockStateBase)iBlockState;
         n = blockStateBase.getBlockId();
         n2 = blockStateBase.getMetadata();
      } else {
         n = Block.getIdFromBlock(block);
         n2 = block.getMetaFromState(iBlockState);
      }

      n = BlockAliases.getBlockAliasId(n, n2);
      int renderType = block.getRenderType();
      int n4 = ((renderType & 65535) << 16) + (n & 65535);
      int n5 = n2 & 65535;
      worldRenderer.sVertexBuilder.pushEntity(((long)n5 << 32) + n4);
   }

   public static void endSetVertexFormat(WorldRenderer worldRenderer) {
      SVertexBuilder sVertexBuilder = worldRenderer.sVertexBuilder;
      VertexFormat vertexFormat = worldRenderer.getVertexFormat();
      boolean flag = true;
      sVertexBuilder.vertexSize = vertexFormat.getNextOffset() / 4;
      sVertexBuilder.hasNormal = vertexFormat.hasNormal();
      sVertexBuilder.hasTangent = sVertexBuilder.hasNormal;
      sVertexBuilder.hasUV = vertexFormat.hasUvOffset(0);
      sVertexBuilder.offsetNormal = sVertexBuilder.hasNormal ? vertexFormat.getNormalOffset() / 4 : 0;
      sVertexBuilder.offsetUV = sVertexBuilder.hasUV ? vertexFormat.getUvOffsetById(0) / 4 : 0;
      sVertexBuilder.offsetUVCenter = 8;
   }

   public static void endAddVertexData(WorldRenderer worldRenderer) {
      SVertexBuilder sVertexBuilder = worldRenderer.sVertexBuilder;
      if (sVertexBuilder.vertexSize == 14 && worldRenderer.drawMode == 7 && worldRenderer.vertexCount % 4 == 0) {
         sVertexBuilder.calcNormal(worldRenderer, worldRenderer.getBufferSize() - 4 * sVertexBuilder.vertexSize);
      }
   }

   public static void calcNormalChunkLayer(WorldRenderer worldRenderer) {
      if (worldRenderer.getVertexFormat().hasNormal() && worldRenderer.drawMode == 7 && worldRenderer.vertexCount % 4 == 0) {
         SVertexBuilder sVertexBuilder = worldRenderer.sVertexBuilder;
         endSetVertexFormat(worldRenderer);
         int n = worldRenderer.vertexCount * sVertexBuilder.vertexSize;

         for (int i = 0; i < n; i += sVertexBuilder.vertexSize * 4) {
            sVertexBuilder.calcNormal(worldRenderer, i);
         }
      }
   }

   public static void beginAddVertexData(WorldRenderer worldRenderer, int[] nArray) {
      if (worldRenderer.vertexCount == 0) {
         endSetVertexFormat(worldRenderer);
      }

      SVertexBuilder sVertexBuilder = worldRenderer.sVertexBuilder;
      if (sVertexBuilder.vertexSize == 14) {
         long l = sVertexBuilder.entityData[sVertexBuilder.entityDataIndex];

         for (int i = 12; i + 1 < nArray.length; i += 14) {
            nArray[i] = (int)l;
            nArray[i + 1] = (int)(l >> 32);
         }
      }
   }

   public void calcNormal(WorldRenderer worldRenderer, int n) {
      FloatBuffer floatBuffer = worldRenderer.rawFloatBuffer;
      IntBuffer intBuffer = worldRenderer.rawIntBuffer;
      worldRenderer.getBufferSize();
      float f = floatBuffer.get(n + 0 * this.vertexSize);
      float f2 = floatBuffer.get(n + 0 * this.vertexSize + 1);
      float f3 = floatBuffer.get(n + 0 * this.vertexSize + 2);
      float f4 = floatBuffer.get(n + 0 * this.vertexSize + this.offsetUV);
      float f5 = floatBuffer.get(n + 0 * this.vertexSize + this.offsetUV + 1);
      float f6 = floatBuffer.get(n + 1 * this.vertexSize);
      float f7 = floatBuffer.get(n + 1 * this.vertexSize + 1);
      float f8 = floatBuffer.get(n + 1 * this.vertexSize + 2);
      float f9 = floatBuffer.get(n + 1 * this.vertexSize + this.offsetUV);
      float f10 = floatBuffer.get(n + 1 * this.vertexSize + this.offsetUV + 1);
      float f11 = floatBuffer.get(n + 2 * this.vertexSize);
      float f12 = floatBuffer.get(n + 2 * this.vertexSize + 1);
      float f13 = floatBuffer.get(n + 2 * this.vertexSize + 2);
      float f14 = floatBuffer.get(n + 2 * this.vertexSize + this.offsetUV);
      float f15 = floatBuffer.get(n + 2 * this.vertexSize + this.offsetUV + 1);
      float f16 = floatBuffer.get(n + 3 * this.vertexSize);
      float f17 = floatBuffer.get(n + 3 * this.vertexSize + 1);
      float f18 = floatBuffer.get(n + 3 * this.vertexSize + 2);
      float f19 = floatBuffer.get(n + 3 * this.vertexSize + this.offsetUV);
      float f20 = floatBuffer.get(n + 3 * this.vertexSize + this.offsetUV + 1);
      float f21 = f11 - f;
      float f22 = f12 - f2;
      float f23 = f13 - f3;
      float f24 = f16 - f6;
      float f25 = f17 - f7;
      float f26 = f18 - f8;
      float f27 = f22 * f26 - f25 * f23;
      float f28 = f23 * f24 - f26 * f21;
      float f29 = f21 * f25 - f24 * f22;
      float f30 = f27 * f27 + f28 * f28 + f29 * f29;
      float f31 = f30 != 0.0 ? (float)(1.0 / Math.sqrt(f30)) : 1.0F;
      f27 *= f31;
      f28 *= f31;
      f29 *= f31;
      f21 = f6 - f;
      f22 = f7 - f2;
      f23 = f8 - f3;
      float f32 = f9 - f4;
      float f33 = f10 - f5;
      f24 = f11 - f;
      f25 = f12 - f2;
      f26 = f13 - f3;
      float f34 = f14 - f4;
      float f35 = f15 - f5;
      float f36 = f32 * f35 - f34 * f33;
      float f37 = f36 != 0.0F ? 1.0F / f36 : 1.0F;
      float f38 = (f35 * f21 - f33 * f24) * f37;
      float f39 = (f35 * f22 - f33 * f25) * f37;
      float f40 = (f35 * f23 - f33 * f26) * f37;
      float f41 = (f32 * f24 - f34 * f21) * f37;
      float f42 = (f32 * f25 - f34 * f22) * f37;
      float f43 = (f32 * f26 - f34 * f23) * f37;
      f30 = f38 * f38 + f39 * f39 + f40 * f40;
      f31 = f30 != 0.0 ? (float)(1.0 / Math.sqrt(f30)) : 1.0F;
      f38 *= f31;
      f39 *= f31;
      f40 *= f31;
      f30 = f41 * f41 + f42 * f42 + f43 * f43;
      f31 = f30 != 0.0 ? (float)(1.0 / Math.sqrt(f30)) : 1.0F;
      f41 *= f31;
      f42 *= f31;
      f43 *= f31;
      float f44 = f29 * f39 - f28 * f40;
      float f45 = f27 * f40 - f29 * f38;
      float f46 = f28 * f38 - f27 * f39;
      float f47 = f41 * f44 + f42 * f45 + f43 * f46 < 0.0F ? -1.0F : 1.0F;
      int n2 = (int)(f27 * 127.0F) & 0xFF;
      int n3 = (int)(f28 * 127.0F) & 0xFF;
      int n4 = (int)(f29 * 127.0F) & 0xFF;
      int n5 = (n4 << 16) + (n3 << 8) + n2;
      intBuffer.put(n + 0 * this.vertexSize + this.offsetNormal, n5);
      intBuffer.put(n + 1 * this.vertexSize + this.offsetNormal, n5);
      intBuffer.put(n + 2 * this.vertexSize + this.offsetNormal, n5);
      intBuffer.put(n + 3 * this.vertexSize + this.offsetNormal, n5);
      int n6 = ((int)(f38 * 32767.0F) & 65535) + (((int)(f39 * 32767.0F) & 65535) << 16);
      int n7 = ((int)(f40 * 32767.0F) & 65535) + (((int)(f47 * 32767.0F) & 65535) << 16);
      intBuffer.put(n + 0 * this.vertexSize + 10, n6);
      intBuffer.put(n + 0 * this.vertexSize + 10 + 1, n7);
      intBuffer.put(n + 1 * this.vertexSize + 10, n6);
      intBuffer.put(n + 1 * this.vertexSize + 10 + 1, n7);
      intBuffer.put(n + 2 * this.vertexSize + 10, n6);
      intBuffer.put(n + 2 * this.vertexSize + 10 + 1, n7);
      intBuffer.put(n + 3 * this.vertexSize + 10, n6);
      intBuffer.put(n + 3 * this.vertexSize + 10 + 1, n7);
      float f48 = (f4 + f9 + f14 + f19) / 4.0F;
      float f49 = (f5 + f10 + f15 + f20) / 4.0F;
      floatBuffer.put(n + 0 * this.vertexSize + 8, f48);
      floatBuffer.put(n + 0 * this.vertexSize + 8 + 1, f49);
      floatBuffer.put(n + 1 * this.vertexSize + 8, f48);
      floatBuffer.put(n + 1 * this.vertexSize + 8 + 1, f49);
      floatBuffer.put(n + 2 * this.vertexSize + 8, f48);
      floatBuffer.put(n + 2 * this.vertexSize + 8 + 1, f49);
      floatBuffer.put(n + 3 * this.vertexSize + 8, f48);
      floatBuffer.put(n + 3 * this.vertexSize + 8 + 1, f49);
   }

   public static void endAddVertex(WorldRenderer worldRenderer) {
      SVertexBuilder sVertexBuilder = worldRenderer.sVertexBuilder;
      if (sVertexBuilder.vertexSize == 14) {
         if (worldRenderer.drawMode == 7 && worldRenderer.vertexCount % 4 == 0) {
            sVertexBuilder.calcNormal(worldRenderer, worldRenderer.getBufferSize() - 4 * sVertexBuilder.vertexSize);
         }

         long l = sVertexBuilder.entityData[sVertexBuilder.entityDataIndex];
         int n = worldRenderer.getBufferSize() - 14 + 12;
         worldRenderer.rawIntBuffer.put(n, (int)l);
         worldRenderer.rawIntBuffer.put(n + 1, (int)(l >> 32));
      }
   }
}
