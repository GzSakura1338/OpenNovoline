package net.minecraft.client.renderer.block.model;

import cc.novoline.misc.HasValue6;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.EnumFacing;
import net.optifine.reflect.Reflector;
import net.optifine.shaders.Shaders;
import wtf.novoline.api.IBakedQuadBuilder;

public class BakedQuad implements HasValue6 {
   public int[] vertexData;
   private TextureAtlasSprite sprite = null;
   public final EnumFacing face;
   public final int tintIndex;
   private int[] vertexDataSingle = null;

   public EnumFacing getFace() {
      return this.face;
   }

   public int getTintIndex() {
      return this.tintIndex;
   }

   public int[] getVertexDataSingle() {
      if (this.vertexDataSingle == null) {
         this.vertexDataSingle = makeVertexDataSingle(this.getVertexData(), this.getSprite());
      }

      return this.vertexDataSingle;
   }

   private static int[] compactVertexData(int[] nArray) {
      int n = nArray.length / 4;
      int n2 = n / 2;
      int[] nArray2 = new int[n2 * 4];

      for (int i = 0; i < 4; i++) {
         System.arraycopy(nArray, i * n, nArray2, i * n2, n2);
      }

      return nArray2;
   }

   @Override
   public void setIBakedQuadBuilder(IBakedQuadBuilder iBakedQuadBuilder) {
      Reflector.handleReflectorMethod(Reflector.reflectorField15, iBakedQuadBuilder, this);
   }

   public String toString() {
      return "vertex: " + this.vertexData.length / 7 + ", tint: " + this.tintIndex + ", facing: " + this.face + ", sprite: " + this.sprite;
   }

   private static TextureAtlasSprite getSpriteByUv(int[] nArray) {
      float f = 1.0F;
      float f2 = 1.0F;
      float f3 = 0.0F;
      float f4 = 0.0F;
      int n = nArray.length / 4;

      for (int i = 0; i < 4; i++) {
         int n2 = i * n;
         float f5 = Float.intBitsToFloat(nArray[n2 + 4]);
         float f6 = Float.intBitsToFloat(nArray[n2 + 4 + 1]);
         f = Math.min(f, f5);
         f2 = Math.min(f2, f6);
         f3 = Math.max(f3, f5);
         f4 = Math.max(f4, f6);
      }

      float f7 = (f + f3) / 2.0F;
      float f8 = (f2 + f4) / 2.0F;
      return Minecraft.getMinecraft().getTextureMapBlocks().getIconByUV(f7, f8);
   }

   private static int[] expandVertexData(int[] nArray) {
      int n = nArray.length / 4;
      int n2 = n * 2;
      int[] nArray2 = new int[n2 * 4];

      for (int i = 0; i < 4; i++) {
         System.arraycopy(nArray, i * n, nArray2, i * n2, n);
      }

      return nArray2;
   }

   private static int[] makeVertexDataSingle(int[] nArray, TextureAtlasSprite textureAtlasSprite) {
      int[] nArray2 = (int[])nArray.clone();
      int n = textureAtlasSprite.sheetWidth / textureAtlasSprite.getIconWidth();
      int n2 = textureAtlasSprite.sheetHeight / textureAtlasSprite.getIconHeight();
      int n3 = nArray2.length / 4;

      for (int i = 0; i < 4; i++) {
         int n4 = i * n3;
         float f = Float.intBitsToFloat(nArray2[n4 + 4]);
         float f2 = Float.intBitsToFloat(nArray2[n4 + 4 + 1]);
         float f3 = textureAtlasSprite.toSingleU(f);
         float f4 = textureAtlasSprite.toSingleV(f2);
         nArray2[n4 + 4] = Float.floatToRawIntBits(f3);
         nArray2[n4 + 4 + 1] = Float.floatToRawIntBits(f4);
      }

      return nArray2;
   }

   public TextureAtlasSprite getSprite() {
      if (this.sprite == null) {
         this.sprite = getSpriteByUv(this.getVertexData());
      }

      return this.sprite;
   }

   public BakedQuad(int[] vertexData, int tintIndex, EnumFacing face, TextureAtlasSprite sprite) {
      this.vertexData = vertexData;
      this.tintIndex = tintIndex;
      this.face = face;
      this.sprite = sprite;
      this.fixVertexData();
   }

   public boolean hasTintIndex() {
      return this.tintIndex != -1;
   }

   public BakedQuad(int[] vertexData, int tintIndex, EnumFacing face) {
      this.vertexData = vertexData;
      this.tintIndex = tintIndex;
      this.face = face;
      this.fixVertexData();
   }

   private void fixVertexData() {
      if (Shaders.shaderPackLoaded) {
         if (this.vertexData.length == 28) {
            this.vertexData = expandVertexData(this.vertexData);
         }
      } else if (this.vertexData.length == 56) {
         this.vertexData = compactVertexData(this.vertexData);
      }
   }

   public int[] getVertexData() {
      this.fixVertexData();
      return this.vertexData;
   }
}
