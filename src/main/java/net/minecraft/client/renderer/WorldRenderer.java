package net.minecraft.client.renderer;

import wtf.novoline.utils.render.Colors;
import wtf.novoline.module.Modules;
import com.google.common.primitives.Floats;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.nio.ShortBuffer;
import java.util.Arrays;
import java.util.BitSet;
import java.util.Comparator;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.renderer.vertex.VertexFormat;
import net.minecraft.client.renderer.vertex.VertexFormatElement;
import net.minecraft.src.Config;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.util.MathHelper;
import net.optifine.shaders.SVertexBuilder;
import net.optifine.shaders.Shaders;
import net.optifine.util.TextureUtils;
import org.apache.logging.log4j.LogManager;
import org.lwjgl.opengl.GL11;
import wtf.novoline.module.visuals.XRay;

public class WorldRenderer {
   private TextureAtlasSprite[] quadSprites;
   public IntBuffer rawIntBuffer;
   private int vertexFormatIndex;
   private EnumWorldBlockLayer blockLayer = null;
   public SVertexBuilder sVertexBuilder;
   private boolean noColor;
   private boolean isDrawing;
   private double yOffset;
   public FloatBuffer rawFloatBuffer;
   private TextureAtlasSprite quadSprite;
   private double xOffset;
   private boolean[] drawnIcons = new boolean[256];
   private ByteBuffer byteBuffer;
   private VertexFormatElement vertexFormatElement;
   private ShortBuffer rawShortBuffer;
   private VertexFormat vertexFormat;
   private double zOffset;
   public int vertexCount;
   private TextureAtlasSprite[] quadSpritesPrev;
   public int drawMode;

   public void putColorRGBA(int n, int n2, int n3, int n4, int n5) {
      if (ByteOrder.nativeOrder() == ByteOrder.LITTLE_ENDIAN) {
         this.rawIntBuffer.put(n, n5 << 24 | n4 << 16 | n3 << 8 | n2);
      } else {
         this.rawIntBuffer.put(n, n2 << 24 | n3 << 16 | n4 << 8 | n5);
      }
   }

   private int drawForIcon(TextureAtlasSprite textureAtlasSprite, int n) {
      GL11.glBindTexture(3553, textureAtlasSprite.glSpriteTextureId);
      int n2 = -1;
      int n3 = -1;
      int n4 = this.vertexCount / 4;

      for (int i = n; i < n4; i++) {
         TextureAtlasSprite textureAtlasSprite2 = this.quadSprites[i];
         if (textureAtlasSprite2 == textureAtlasSprite) {
            if (n3 < 0) {
               n3 = i;
            }
         } else if (n3 >= 0) {
            this.draw(n3, i);
            if (this.blockLayer == EnumWorldBlockLayer.TRANSLUCENT) {
               return i;
            }

            n3 = -1;
            if (n2 < 0) {
               n2 = i;
            }
         }
      }

      if (n3 >= 0) {
         this.draw(n3, n4);
      }

      if (n2 < 0) {
         n2 = n4;
      }

      return n2;
   }

   public int getColorIndex(int n) {
      return ((this.vertexCount - n) * this.vertexFormat.getNextOffset() + this.vertexFormat.getColorOffset()) / 4;
   }

   public void putColor4(int n) {
      for (int i = 0; i < 4; i++) {
         this.putColor(n, i + 1);
      }
   }

   public void run() {
      this.growBuffer(this.vertexFormat.getIntegerSize());
   }

   // $VF: Unable to simplify switch on enum
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public WorldRenderer tex(double d, double d2) {
      if (this.quadSprite != null && this.quadSprites != null) {
         d = this.quadSprite.toSingleU((float)d);
         d2 = this.quadSprite.toSingleV((float)d2);
         this.quadSprites[this.vertexCount / 4] = this.quadSprite;
      }

      int n = this.vertexCount * this.vertexFormat.getNextOffset() + this.vertexFormat.getOffset(this.vertexFormatIndex);
      switch (this.vertexFormatElement.getType()) {
         case FLOAT:
            this.byteBuffer.putFloat(n, (float)d);
            this.byteBuffer.putFloat(n + 4, (float)d2);
            break;
         case UINT:
         case INT:
            this.byteBuffer.putInt(n, (int)d);
            this.byteBuffer.putInt(n + 4, (int)d2);
            break;
         case USHORT:
         case SHORT:
            this.byteBuffer.putShort(n, (short)d2);
            this.byteBuffer.putShort(n + 2, (short)d);
            break;
         case UBYTE:
         case BYTE:
            this.byteBuffer.put(n, (byte)d2);
            this.byteBuffer.put(n + 1, (byte)d);
      }

      this.nextVertexFormatIndex();
      return this;
   }

   private void nextVertexFormatIndex() {
      this.vertexFormatIndex++;
      this.vertexFormatIndex = this.vertexFormatIndex % this.vertexFormat.getElementCount();
      this.vertexFormatElement = this.vertexFormat.getElement(this.vertexFormatIndex);
      if (this.vertexFormatElement.getUsage() == VertexFormatElement.EnumUsage.PADDING) {
         this.nextVertexFormatIndex();
      }
   }

   public boolean isNoColor() {
      return this.noColor;
   }

   public void setSprite(TextureAtlasSprite textureAtlasSprite) {
      if (this.quadSprites != null) {
         this.quadSprite = textureAtlasSprite;
      }
   }

   public void setVertexState(WorldRenderer.State state) {
      this.rawIntBuffer.clear();
      this.growBuffer(state.getRawBuffer().length);
      this.rawIntBuffer.put(state.getRawBuffer());
      this.vertexCount = state.getVertexCount();
      this.vertexFormat = new VertexFormat(state.getVertexFormat());
      if (state.stateQuadSprites != null) {
         if (this.quadSprites == null) {
            this.quadSprites = this.quadSpritesPrev;
         }

         if (this.quadSprites == null || this.quadSprites.length < this.getBufferQuadSize()) {
            this.quadSprites = new TextureAtlasSprite[this.getBufferQuadSize()];
         }

         TextureAtlasSprite[] textureAtlasSpriteArray = state.stateQuadSprites;
         System.arraycopy(textureAtlasSpriteArray, 0, this.quadSprites, 0, textureAtlasSpriteArray.length);
      } else {
         if (this.quadSprites != null) {
            this.quadSpritesPrev = this.quadSprites;
         }

         this.quadSprites = null;
      }
   }

   private void growBuffer(int n) {
      if (Shaders.shaderPackLoaded) {
         n *= 2;
      }

      if (n > this.rawIntBuffer.remaining()) {
         int n2 = this.byteBuffer.capacity();
         int n3 = n2 % 2097152;
         int n4 = n3 + (((this.rawIntBuffer.position() + n) * 4 - n3) / 2097152 + 1) * 2097152;
         LogManager.getLogger().warn("Needed to grow BufferBuilder buffer: Old size " + n2 + " bytes, new size " + n4 + " bytes.");
         int n5 = this.rawIntBuffer.position();
         ByteBuffer byteBuffer = ByteBuffer.allocateDirect(n4).order(ByteOrder.nativeOrder());
         this.byteBuffer.position(0);
         byteBuffer.put(this.byteBuffer);
         byteBuffer.rewind();
         this.byteBuffer = byteBuffer;
         this.rawFloatBuffer = this.byteBuffer.asFloatBuffer();
         this.rawIntBuffer = this.byteBuffer.asIntBuffer();
         this.rawIntBuffer.position(n5);
         this.rawShortBuffer = this.byteBuffer.asShortBuffer();
         this.rawShortBuffer.position(n5 << 1);
         if (this.quadSprites != null) {
            TextureAtlasSprite[] textureAtlasSpriteArray = this.quadSprites;
            int bufferQuadSize = this.getBufferQuadSize();
            this.quadSprites = new TextureAtlasSprite[bufferQuadSize];
            System.arraycopy(textureAtlasSpriteArray, 0, this.quadSprites, 0, Math.min(textureAtlasSpriteArray.length, this.quadSprites.length));
            this.quadSpritesPrev = null;
         }
      }
   }

   public void sortVertexData(float f, float f2, float f3) {
      int n = this.vertexCount / 4;
      final float[] fArray = new float[n];

      for (int i = 0; i < n; i++) {
         fArray[i] = getDistanceSq(
            this.rawFloatBuffer,
            (float)(f + this.xOffset),
            (float)(f2 + this.yOffset),
            (float)(f3 + this.zOffset),
            this.vertexFormat.getIntegerSize(),
            i * this.vertexFormat.getNextOffset()
         );
      }

      Integer[] integerArray = new Integer[n];

      for (int j = 0; j < integerArray.length; j++) {
         integerArray[j] = j;
      }

      Arrays.sort(integerArray, new Comparator<Integer>() {
         public int compare(Integer integer, Integer integer2) {
            return Floats.compare(fArray[integer2], fArray[integer]);
         }
      });
      BitSet bitSet = new BitSet();
      int nextOffset = this.vertexFormat.getNextOffset();
      int[] nArray = new int[nextOffset];

      for (int k = 0; (k = bitSet.nextClearBit(k)) < integerArray.length; k++) {
         int n3 = integerArray[k];
         if (n3 != k) {
            this.rawIntBuffer.limit(n3 * nextOffset + nextOffset);
            this.rawIntBuffer.position(n3 * nextOffset);
            this.rawIntBuffer.get(nArray);
            int n4 = n3;

            for (int l = integerArray[n3]; n4 != k; l = integerArray[l]) {
               this.rawIntBuffer.limit(l * nextOffset + nextOffset);
               this.rawIntBuffer.position(l * nextOffset);
               IntBuffer intBuffer = this.rawIntBuffer.slice();
               this.rawIntBuffer.limit(n4 * nextOffset + nextOffset);
               this.rawIntBuffer.position(n4 * nextOffset);
               this.rawIntBuffer.put(intBuffer);
               bitSet.set(n4);
               n4 = l;
            }

            this.rawIntBuffer.limit(k * nextOffset + nextOffset);
            this.rawIntBuffer.position(k * nextOffset);
            this.rawIntBuffer.put(nArray);
         }

         bitSet.set(k);
      }

      this.rawIntBuffer.limit(this.rawIntBuffer.capacity());
      this.rawIntBuffer.position(this.getBufferSize());
      if (this.quadSprites != null) {
         TextureAtlasSprite[] textureAtlasSpriteArray = new TextureAtlasSprite[this.vertexCount / 4];
         int n5 = this.vertexFormat.getIntegerSize() / 4;

         for (int m = 0; m < integerArray.length; m++) {
            int n6 = integerArray[m];
            textureAtlasSpriteArray[m] = this.quadSprites[n6];
         }

         System.arraycopy(textureAtlasSpriteArray, 0, this.quadSprites, 0, textureAtlasSpriteArray.length);
      }
   }

   // $VF: Unable to simplify switch on enum
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public WorldRenderer lightmap(int n, int n2) {
      int n3 = this.vertexCount * this.vertexFormat.getNextOffset() + this.vertexFormat.getOffset(this.vertexFormatIndex);
      switch (this.vertexFormatElement.getType()) {
         case FLOAT:
            this.byteBuffer.putFloat(n3, n);
            this.byteBuffer.putFloat(n3 + 4, n2);
            break;
         case UINT:
         case INT:
            this.byteBuffer.putInt(n3, n);
            this.byteBuffer.putInt(n3 + 4, n2);
            break;
         case USHORT:
         case SHORT:
            this.byteBuffer.putShort(n3, (short)n2);
            this.byteBuffer.putShort(n3 + 2, (short)n);
            break;
         case UBYTE:
         case BYTE:
            this.byteBuffer.put(n3, (byte)n2);
            this.byteBuffer.put(n3 + 1, (byte)n);
      }

      this.nextVertexFormatIndex();
      return this;
   }

   public WorldRenderer(int n) {
      this.quadSprites = null;
      this.quadSpritesPrev = null;
      this.quadSprite = null;
      if (Shaders.shaderPackLoaded) {
         n *= 2;
      }

      this.byteBuffer = ByteBuffer.allocateDirect(n * 4).order(ByteOrder.nativeOrder());
      this.rawIntBuffer = this.byteBuffer.asIntBuffer();
      this.rawShortBuffer = this.byteBuffer.asShortBuffer();
      this.rawFloatBuffer = this.byteBuffer.asFloatBuffer();
      SVertexBuilder.initVertexBuilder(this);
   }

   public void reset() {
      this.vertexCount = 0;
      this.vertexFormatElement = null;
      this.vertexFormatIndex = 0;
      this.quadSprite = null;
   }

   public void putBrightness4(int n, int n2, int n3, int n4) {
      int n5 = (this.vertexCount - 4) * this.vertexFormat.getIntegerSize() + this.vertexFormat.getUvOffsetById(1) / 4;
      int n6 = this.vertexFormat.getNextOffset() >> 2;
      this.rawIntBuffer.put(n5, n);
      this.rawIntBuffer.put(n5 + n6, n2);
      this.rawIntBuffer.put(n5 + n6 * 2, n3);
      this.rawIntBuffer.put(n5 + n6 * 3, n4);
   }

   public void drawMultiTexture() {
      if (this.quadSprites != null) {
         int countRegisteredSprites = Config.getMinecraft().getTextureMapBlocks().getCountRegisteredSprites();
         if (this.drawnIcons.length <= countRegisteredSprites) {
            this.drawnIcons = new boolean[countRegisteredSprites + 1];
         }

         Arrays.fill(this.drawnIcons, false);
         int n2 = -1;
         int n = this.vertexCount / 4;

         for (int i = 0; i < n; i++) {
            TextureAtlasSprite textureAtlasSprite = this.quadSprites[i];
            if (textureAtlasSprite != null) {
               int indexInMap = textureAtlasSprite.getIndexInMap();
               if (!this.drawnIcons[indexInMap]) {
                  if (textureAtlasSprite == TextureUtils.iconGrassSideOverlay) {
                     if (n2 < 0) {
                        n2 = i;
                     }
                  } else {
                     i = this.drawForIcon(textureAtlasSprite, i) - 1;
                     if (this.blockLayer != EnumWorldBlockLayer.TRANSLUCENT) {
                        this.drawnIcons[indexInMap] = true;
                     }
                  }
               }
            }
         }

         if (n2 >= 0) {
            this.drawForIcon(TextureUtils.iconGrassSideOverlay, n2);
         }
      }
   }

   public int getDrawMode() {
      return this.drawMode;
   }

   public void setBlockLayer(EnumWorldBlockLayer enumWorldBlockLayer) {
      this.blockLayer = enumWorldBlockLayer;
      if (enumWorldBlockLayer == null) {
         if (this.quadSprites != null) {
            this.quadSpritesPrev = this.quadSprites;
         }

         this.quadSprites = null;
         this.quadSprite = null;
      }
   }

   private void putColor(int n, int n2) {
      int n3 = this.getColorIndex(n2);
      int n4 = n >> 16 & 0xFF;
      int n5 = n >> 8 & 0xFF;
      int n6 = n & 0xFF;
      int n7 = n >> 24 & 0xFF;
      this.putColorRGBA(n3, n4, n5, n6, n7);
   }

   public void addVertexData(int[] nArray) {
      if (Shaders.shaderPackLoaded) {
         SVertexBuilder.beginAddVertexData(this, nArray);
      }

      this.growBuffer(nArray.length);
      this.rawIntBuffer.position(this.getBufferSize());
      this.rawIntBuffer.put(nArray);
      this.vertexCount = this.vertexCount + nArray.length / this.vertexFormat.getIntegerSize();
      if (Shaders.shaderPackLoaded) {
         SVertexBuilder.endAddVertexData(this);
      }
   }

   private static float getDistanceSq(FloatBuffer floatBuffer, float f, float f2, float f3, int n, int n2) {
      float f4 = floatBuffer.get(n2);
      float f5 = floatBuffer.get(n2 + 1);
      float f6 = floatBuffer.get(n2 + 2);
      float f7 = floatBuffer.get(n2 + n);
      float f8 = floatBuffer.get(n2 + n + 1);
      float f9 = floatBuffer.get(n2 + n + 2);
      float f10 = floatBuffer.get(n2 + n * 2);
      float f11 = floatBuffer.get(n2 + n * 2 + 1);
      float f12 = floatBuffer.get(n2 + n * 2 + 2);
      float f13 = floatBuffer.get(n2 + n * 3);
      float f14 = floatBuffer.get(n2 + n * 3 + 1);
      float f15 = floatBuffer.get(n2 + n * 3 + 2);
      float f16 = (f4 + f7 + f10 + f13) * 0.25F - f;
      float f17 = (f5 + f8 + f11 + f14) * 0.25F - f2;
      float f18 = (f6 + f9 + f12 + f15) * 0.25F - f3;
      return f16 * f16 + f17 * f17 + f18 * f18;
   }

   public boolean isMultiTexture() {
      return this.quadSprites != null;
   }

   public void putSprite(TextureAtlasSprite textureAtlasSprite) {
      if (this.quadSprites != null) {
         int n = this.vertexCount / 4;
         this.quadSprites[n - 1] = textureAtlasSprite;
      }
   }

   public ByteBuffer getByteBuffer() {
      return this.byteBuffer;
   }

   private int getBufferQuadSize() {
      return this.rawIntBuffer.capacity() * 4 / (this.vertexFormat.getIntegerSize() * 4);
   }

   public void finishDrawing() {
      if (!this.isDrawing) {
         throw new IllegalStateException("Not building!");
      } else {
         this.isDrawing = false;
         this.byteBuffer.position(0);
         this.byteBuffer.limit(this.getBufferSize() * 4);
      }
   }

   public void putColorRGB_F(float f, float f2, float f3, int n) {
      int n2 = this.getColorIndex(n);
      int n3 = MathHelper.clamp_int((int)(f * 255.0F), 0, 255);
      int n4 = MathHelper.clamp_int((int)(f2 * 255.0F), 0, 255);
      int n5 = MathHelper.clamp_int((int)(f3 * 255.0F), 0, 255);
      this.putColorRGBA(n2, n3, n4, n5, 255);
   }

   private void draw(int n, int n2) {
      int n3 = n2 - n;
      if (n3 > 0) {
         int n4 = n * 4;
         int n5 = n3 * 4;
         GL11.glDrawArrays(this.drawMode, n4, n5);
      }
   }

   // $VF: Unable to simplify switch on enum
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public WorldRenderer normal(float f, float f2, float f3) {
      int n = this.vertexCount * this.vertexFormat.getNextOffset() + this.vertexFormat.getOffset(this.vertexFormatIndex);
      switch (this.vertexFormatElement.getType()) {
         case FLOAT:
            this.byteBuffer.putFloat(n, f);
            this.byteBuffer.putFloat(n + 4, f2);
            this.byteBuffer.putFloat(n + 8, f3);
            break;
         case UINT:
         case INT:
            this.byteBuffer.putInt(n, (int)f);
            this.byteBuffer.putInt(n + 4, (int)f2);
            this.byteBuffer.putInt(n + 8, (int)f3);
            break;
         case USHORT:
         case SHORT:
            this.byteBuffer.putShort(n, (short)((int)(f * 32767.0F) & 65535));
            this.byteBuffer.putShort(n + 2, (short)((int)(f2 * 32767.0F) & 65535));
            this.byteBuffer.putShort(n + 4, (short)((int)(f3 * 32767.0F) & 65535));
            break;
         case UBYTE:
         case BYTE:
            this.byteBuffer.put(n, (byte)((int)(f * 127.0F) & 0xFF));
            this.byteBuffer.put(n + 1, (byte)((int)(f2 * 127.0F) & 0xFF));
            this.byteBuffer.put(n + 2, (byte)((int)(f3 * 127.0F) & 0xFF));
      }

      this.nextVertexFormatIndex();
      return this;
   }

   public WorldRenderer.State getVertexState() {
      this.rawIntBuffer.rewind();
      int bufferSize = this.getBufferSize();
      this.rawIntBuffer.limit(bufferSize);
      int[] nArray = new int[bufferSize];
      this.rawIntBuffer.get(nArray);
      this.rawIntBuffer.limit(this.rawIntBuffer.capacity());
      this.rawIntBuffer.position(bufferSize);
      TextureAtlasSprite[] textureAtlasSpriteArray = null;
      if (this.quadSprites != null) {
         int n = this.vertexCount / 4;
         textureAtlasSpriteArray = new TextureAtlasSprite[n];
         System.arraycopy(this.quadSprites, 0, textureAtlasSpriteArray, 0, n);
      }

      return new WorldRenderer.State(nArray, new VertexFormat(this.vertexFormat), textureAtlasSpriteArray);
   }

   // $VF: Unable to simplify switch on enum
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public WorldRenderer pos(double d, double d2, double d3) {
      if (Shaders.shaderPackLoaded) {
         SVertexBuilder.beginAddVertex(this);
      }

      int n = this.vertexCount * this.vertexFormat.getNextOffset() + this.vertexFormat.getOffset(this.vertexFormatIndex);
      switch (this.vertexFormatElement.getType()) {
         case FLOAT:
            this.byteBuffer.putFloat(n, (float)(d + this.xOffset));
            this.byteBuffer.putFloat(n + 4, (float)(d2 + this.yOffset));
            this.byteBuffer.putFloat(n + 8, (float)(d3 + this.zOffset));
            break;
         case UINT:
         case INT:
            this.byteBuffer.putInt(n, Float.floatToRawIntBits((float)(d + this.xOffset)));
            this.byteBuffer.putInt(n + 4, Float.floatToRawIntBits((float)(d2 + this.yOffset)));
            this.byteBuffer.putInt(n + 8, Float.floatToRawIntBits((float)(d3 + this.zOffset)));
            break;
         case USHORT:
         case SHORT:
            this.byteBuffer.putShort(n, (short)(d + this.xOffset));
            this.byteBuffer.putShort(n + 2, (short)(d2 + this.yOffset));
            this.byteBuffer.putShort(n + 4, (short)(d3 + this.zOffset));
            break;
         case UBYTE:
         case BYTE:
            this.byteBuffer.put(n, (byte)(d + this.xOffset));
            this.byteBuffer.put(n + 1, (byte)(d2 + this.yOffset));
            this.byteBuffer.put(n + 2, (byte)(d3 + this.zOffset));
      }

      this.nextVertexFormatIndex();
      return this;
   }

   public int getVertexCount() {
      return this.vertexCount;
   }

   public WorldRenderer color(float f, float f2, float f3, float f4) {
      return this.color((int)(f * 255.0F), (int)(f2 * 255.0F), (int)(f3 * 255.0F), (int)(f4 * 255.0F));
   }

   public void noColor() {
      this.noColor = true;
   }

   public void begin(int n, VertexFormat vertexFormat) {
      if (this.isDrawing) {
         throw new IllegalStateException("Already building!");
      } else {
         this.isDrawing = true;
         this.reset();
         this.drawMode = n;
         this.vertexFormat = vertexFormat;
         this.vertexFormatElement = vertexFormat.getElement(this.vertexFormatIndex);
         this.noColor = false;
         this.byteBuffer.limit(this.byteBuffer.capacity());
         if (Shaders.shaderPackLoaded) {
            SVertexBuilder.endSetVertexFormat(this);
         }

         if (Config.isMultiTexture()) {
            if (this.blockLayer != null) {
               if (this.quadSprites == null) {
                  this.quadSprites = this.quadSpritesPrev;
               }

               if (this.quadSprites == null || this.quadSprites.length < this.getBufferQuadSize()) {
                  this.quadSprites = new TextureAtlasSprite[this.getBufferQuadSize()];
               }
            }
         } else {
            if (this.quadSprites != null) {
               this.quadSpritesPrev = this.quadSprites;
            }

            this.quadSprites = null;
         }
      }
   }

   public void putNormal(float f, float f2, float f3) {
      int n = (byte)(f * 127.0F) & 255;
      int n2 = (byte)(f2 * 127.0F) & 255;
      int n3 = (byte)(f3 * 127.0F) & 255;
      int n4 = n | n2 << 8 | n3 << 16;
      int n5 = this.vertexFormat.getNextOffset() >> 2;
      int n6 = (this.vertexCount - 4) * n5 + this.vertexFormat.getNormalOffset() / 4;
      this.rawIntBuffer.put(n6, n4);
      this.rawIntBuffer.put(n6 + n5, n4);
      this.rawIntBuffer.put(n6 + n5 * 2, n4);
      this.rawIntBuffer.put(n6 + n5 * 3, n4);
   }

   // $VF: Unable to simplify switch on enum
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public WorldRenderer color(int n, int n2, int n3, int n4) {
      if (!this.noColor) {
         int n5 = this.vertexCount * this.vertexFormat.getNextOffset() + this.vertexFormat.getOffset(this.vertexFormatIndex);
         switch (this.vertexFormatElement.getType()) {
            case FLOAT:
               this.byteBuffer.putFloat(n5, n / 255.0F);
               this.byteBuffer.putFloat(n5 + 4, n2 / 255.0F);
               this.byteBuffer.putFloat(n5 + 8, n3 / 255.0F);
               this.byteBuffer.putFloat(n5 + 12, n4 / 255.0F);
               break;
            case UINT:
            case INT:
               this.byteBuffer.putFloat(n5, n);
               this.byteBuffer.putFloat(n5 + 4, n2);
               this.byteBuffer.putFloat(n5 + 8, n3);
               this.byteBuffer.putFloat(n5 + 12, n4);
               break;
            case USHORT:
            case SHORT:
               this.byteBuffer.putShort(n5, (short)n);
               this.byteBuffer.putShort(n5 + 2, (short)n2);
               this.byteBuffer.putShort(n5 + 4, (short)n3);
               this.byteBuffer.putShort(n5 + 6, (short)n4);
               break;
            case UBYTE:
            case BYTE:
               if (ByteOrder.nativeOrder() == ByteOrder.LITTLE_ENDIAN) {
                  this.byteBuffer.put(n5, (byte)n);
                  this.byteBuffer.put(n5 + 1, (byte)n2);
                  this.byteBuffer.put(n5 + 2, (byte)n3);
                  this.byteBuffer.put(n5 + 3, (byte)n4);
               } else {
                  this.byteBuffer.put(n5, (byte)n4);
                  this.byteBuffer.put(n5 + 1, (byte)n3);
                  this.byteBuffer.put(n5 + 2, (byte)n2);
                  this.byteBuffer.put(n5 + 3, (byte)n);
               }
         }

         this.nextVertexFormatIndex();
      }

      return this;
   }

   public void quadsToTriangles() {
      this.begin(7, DefaultVertexFormats.POSITION_TEX);
   }

   public void setTranslation(double d, double d2, double d3) {
      this.xOffset = d;
      this.yOffset = d2;
      this.zOffset = d3;
   }

   public void endVertex() {
      this.vertexCount++;
      this.growBuffer(this.vertexFormat.getIntegerSize());
      this.vertexFormatIndex = 0;
      this.vertexFormatElement = this.vertexFormat.getElement(this.vertexFormatIndex);
      if (Shaders.shaderPackLoaded) {
         SVertexBuilder.endAddVertex(this);
      }
   }

   public int getBufferSize() {
      return this.vertexCount * this.vertexFormat.getIntegerSize();
   }

   public void putPosition(double d, double d2, double d3) {
      int integerSize = this.vertexFormat.getIntegerSize();
      int n = (this.vertexCount - 4) * integerSize;

      for (int i = 0; i < 4; i++) {
         int n3 = n + i * integerSize;
         int n4 = n3 + 1;
         int n5 = n4 + 1;
         this.rawIntBuffer.put(n3, Float.floatToRawIntBits((float)(d + this.xOffset) + Float.intBitsToFloat(this.rawIntBuffer.get(n3))));
         this.rawIntBuffer.put(n4, Float.floatToRawIntBits((float)(d2 + this.yOffset) + Float.intBitsToFloat(this.rawIntBuffer.get(n4))));
         this.rawIntBuffer.put(n5, Float.floatToRawIntBits((float)(d3 + this.zOffset) + Float.intBitsToFloat(this.rawIntBuffer.get(n5))));
      }
   }

   public void putColorMultiplier(float f, float f2, float f3, int n) {
      int n2 = this.getColorIndex(n);
      int n3 = -1;
      XRay module = Modules.XRAY.getModule();
      if (!this.noColor) {
         n3 = this.rawIntBuffer.get(n2);
         if (ByteOrder.nativeOrder() == ByteOrder.LITTLE_ENDIAN) {
            int n4 = (int)((n3 & 0xFF) * f);
            int n5 = (int)((n3 >> 8 & 0xFF) * f2);
            int n6 = (int)((n3 >> 16 & 0xFF) * f3);
            n3 &= -16777216;
            n3 = n3 | n6 << 16 | n5 << 8 | n4;
            if (module.isEnabled()) {
               n3 = Colors.rgba(n4, n5, n6, module.getOpacity().getValue());
            }

            if (!RenderGlobal.flag) {
               n3 = Colors.rgba(n4, n5, n6, 0);
            }
         } else {
            int n7 = (int)((n3 >> 24 & 0xFF) * f);
            int n8 = (int)((n3 >> 16 & 0xFF) * f2);
            int n9 = (int)((n3 >> 8 & 0xFF) * f3);
            n3 &= 255;
            n3 = n3 | n7 << 24 | n8 << 16 | n9 << 8;
            if (module.isEnabled()) {
               n3 = Colors.rgba(n7, n8, n9, module.getOpacity().getValue());
            }

            if (!RenderGlobal.flag) {
               n3 = Colors.rgba(n7, n8, n9, 0);
            }
         }
      }

      this.rawIntBuffer.put(n2, n3);
   }

   public void putColorRGB_F4(float f, float f2, float f3) {
      for (int i = 0; i < 4; i++) {
         this.putColorRGB_F(f, f2, f3, i + 1);
      }
   }

   public VertexFormat getVertexFormat() {
      return this.vertexFormat;
   }

   public static class State {
      private TextureAtlasSprite[] stateQuadSprites;
      private final VertexFormat stateVertexFormat;
      private final int[] stateRawBuffer;

      public State(int[] stateRawBuffer, VertexFormat stateVertexFormat, TextureAtlasSprite[] stateQuadSprites) {
         this.stateRawBuffer = stateRawBuffer;
         this.stateVertexFormat = stateVertexFormat;
         this.stateQuadSprites = stateQuadSprites;
      }

      public VertexFormat getVertexFormat() {
         return this.stateVertexFormat;
      }

      public State(int[] stateRawBuffer, VertexFormat stateVertexFormat) {
         this.stateRawBuffer = stateRawBuffer;
         this.stateVertexFormat = stateVertexFormat;
      }

      public int getVertexCount() {
         return this.stateRawBuffer.length / this.stateVertexFormat.getIntegerSize();
      }

      public int[] getRawBuffer() {
         return this.stateRawBuffer;
      }
   }
}
