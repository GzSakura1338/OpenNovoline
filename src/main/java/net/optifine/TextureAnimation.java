package net.optifine;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Properties;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.texture.ITextureObject;
import net.minecraft.src.Config;
import net.minecraft.util.ResourceLocation;
import net.optifine.util.TextureUtils;
import org.lwjgl.opengl.GL11;

public class TextureAnimation {
   private int intValue;
   public byte[] srcData;
   private int intValue2;
   private String srcTex = null;
   private String dstTex = null;
   public ResourceLocation dstTexLoc = null;
   private int currentFrameIndex;
   private ByteBuffer byteBuffer;
   private int intValue3;
   private TextureAnimationFrame[] frames;
   private int intValue4 = -1;
   private int intValue5;

   public String getDstTex() {
      return this.dstTex;
   }

   public ResourceLocation getDstTexLoc() {
      return this.dstTexLoc;
   }

   public String getSrcTex() {
      return this.srcTex;
   }

   public TextureAnimation(String srcTex, byte[] bArray, String dstTex, ResourceLocation dstTexLoc, int intValue, int intValue5, int n3, int n4, Properties properties, int n5) {
      this.intValue = 0;
      this.intValue5 = 0;
      this.intValue2 = 0;
      this.intValue3 = 0;
      this.frames = null;
      this.currentFrameIndex = 0;
      this.srcData = null;
      this.byteBuffer = null;
      this.srcTex = srcTex;
      this.dstTex = dstTex;
      this.dstTexLoc = dstTexLoc;
      this.intValue = intValue;
      this.intValue5 = intValue5;
      this.intValue2 = n3;
      this.intValue3 = n4;
      int n6 = n3 * n4 * 4;
      if (bArray.length % n6 != 0) {
         Config.warn("Invalid animated texture length: " + bArray.length + ", frameWidth: " + n3 + ", frameHeight: " + n4);
      }

      this.srcData = bArray;
      int n7 = bArray.length / n6;
      if (properties.get("tile.0") != null) {
         for (int i = 0; properties.get("tile." + i) != null; i++) {
            n7 = i + 1;
         }
      }

      String string = (String)properties.get("duration");
      int n = Config.parseInt(string, n5);
      this.frames = new TextureAnimationFrame[n7];

      for (int j = 0; j < this.frames.length; j++) {
         String string4 = (String)properties.get("tile." + j);
         int n9 = Config.parseInt(string4, j);
         String string5 = (String)properties.get("duration." + j);
         int n10 = Config.parseInt(string5, n);
         TextureAnimationFrame textureAnimationFrame = new TextureAnimationFrame(n9, n10);
         this.frames[j] = textureAnimationFrame;
      }
   }

   public int getNumber() {
      if (this.frames.length <= 0) {
         return 0;
      } else {
         if (this.currentFrameIndex >= this.frames.length) {
            this.currentFrameIndex = 0;
         }

         TextureAnimationFrame textureAnimationFrame = this.frames[this.currentFrameIndex];
         return textureAnimationFrame.index;
      }
   }

   public boolean isActive() {
      if (this.intValue4 < 0) {
         ITextureObject iTextureObject = TextureUtils.getTexture(this.dstTexLoc);
         if (iTextureObject == null) {
            return false;
         }

         this.intValue4 = iTextureObject.getGlTextureId();
      }

      if (this.byteBuffer == null) {
         this.byteBuffer = ByteBuffer.allocateDirect(this.srcData.length).order(ByteOrder.nativeOrder());
         this.byteBuffer.put(this.srcData);
         this.srcData = null;
      }

      if (!this.nextFrame()) {
         return false;
      } else {
         int n = this.intValue2 * this.intValue3 * 4;
         int n2 = this.getNumber();
         int n3 = n * n2;
         if (n3 + n > this.byteBuffer.capacity()) {
            return false;
         } else {
            this.byteBuffer.position(n3);
            GlStateManager.bindTexture(this.intValue4);
            GL11.glTexSubImage2D(3553, 0, this.intValue, this.intValue5, this.intValue2, this.intValue3, 6408, 5121, this.byteBuffer);
            return true;
         }
      }
   }

   public boolean nextFrame() {
      if (this.frames.length <= 0) {
         return false;
      } else {
         if (this.currentFrameIndex >= this.frames.length) {
            this.currentFrameIndex = 0;
         }

         TextureAnimationFrame textureAnimationFrame = this.frames[this.currentFrameIndex];
         textureAnimationFrame.counter++;
         if (textureAnimationFrame.counter < textureAnimationFrame.duration) {
            return false;
         } else {
            textureAnimationFrame.counter = 0;
            this.currentFrameIndex++;
            if (this.currentFrameIndex >= this.frames.length) {
               this.currentFrameIndex = 0;
            }

            return true;
         }
      }
   }

   public int getFrameCount() {
      return this.frames.length;
   }
}
