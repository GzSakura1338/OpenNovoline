package net.minecraft.client.renderer.texture;

import net.optifine.Mipmaps;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.IntBuffer;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.src.Config;
import net.minecraft.util.ResourceLocation;
import net.optifine.reflect.Reflector;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

public class TextureUtil {
   private static final Logger logger = LogManager.getLogger();
   private static final IntBuffer dataBuffer = ByteBuffer.allocateDirect(4194304 << 2).order(ByteOrder.nativeOrder()).asIntBuffer();
   public static final DynamicTexture missingTexture = new DynamicTexture(16, 16);
   public static final int[] missingTextureData = missingTexture.getTextureData();

   public static int[][] generateMipmapData(int n, int n2, int[][] nArrayArray) {
      int[][] nArrayArray2 = new int[n + 1][];
      nArrayArray2[0] = nArrayArray[0];
      if (n > 0) {
         boolean flag = false;

         for (int i = 0; i < nArrayArray.length; i++) {
            if (nArrayArray[0][i] >> 24 == 0) {
               flag = true;
               break;
            }
         }

         for (int j = 1; j <= n; j++) {
            if (nArrayArray[j] != null) {
               nArrayArray2[j] = nArrayArray[j];
            } else {
               int[] nArray = nArrayArray2[j - 1];
               int[] nArray2 = new int[nArray.length >> 2];
               int n3 = n2 >> j;
               int n4 = nArray2.length / n3;
               int n5 = n3 << 1;

               for (int k = 0; k < n3; k++) {
                  for (int l = 0; l < n4; l++) {
                     int n6 = 2 * (k + l * n5);
                     nArray2[k + l * n3] = blendColors(nArray[n6 + 0], nArray[n6 + 1], nArray[n6 + 0 + n5], nArray[n6 + 1 + n5], flag);
                  }
               }

               nArrayArray2[j] = nArray2;
            }
         }
      }

      return nArrayArray2;
   }

   public static int[] readImageData(IResourceManager iResourceManager, ResourceLocation resourceLocation) throws IOException {
      BufferedImage bufferedImage = readBufferedImage(iResourceManager.getResource(resourceLocation).getInputStream());
      if (bufferedImage == null) {
         return null;
      } else {
         int width = bufferedImage.getWidth();
         int height = bufferedImage.getHeight();
         int[] nArray = new int[width * height];
         bufferedImage.getRGB(0, 0, width, height, nArray, 0, width);
         return nArray;
      }
   }

   private static int blendColorComponent(int n, int n2, int n3, int n4, int n5) {
      float f = (float)Math.pow((n >> n5 & 0xFF) / 255.0F, 2.2);
      float f2 = (float)Math.pow((n2 >> n5 & 0xFF) / 255.0F, 2.2);
      float f3 = (float)Math.pow((n3 >> n5 & 0xFF) / 255.0F, 2.2);
      float f4 = (float)Math.pow((n4 >> n5 & 0xFF) / 255.0F, 2.2);
      float f5 = (float)Math.pow((f + f2 + f3 + f4) * 0.25, 0.45454545454545453);
      return (int)(f5 * 255.0);
   }

   public static int uploadTextureImageAllocate(int n, BufferedImage bufferedImage, boolean flag, boolean flag2) {
      allocateTexture(n, bufferedImage.getWidth(), bufferedImage.getHeight());
      return uploadTextureImageSub(n, bufferedImage, 0, 0, flag, flag2);
   }

   public static BufferedImage readBufferedImage(InputStream inputStream) throws IOException {
      if (inputStream == null) {
         return null;
      } else {
         BufferedImage bufferedImage;
         try {
            bufferedImage = ImageIO.read(inputStream);
         } finally {
            IOUtils.closeQuietly(inputStream);
         }

         return bufferedImage;
      }
   }

   public static int anaglyphColor(int n) {
      int n2 = n >> 24 & 0xFF;
      int n3 = n >> 16 & 0xFF;
      int n4 = n >> 8 & 0xFF;
      int n5 = n & 0xFF;
      int n6 = (n3 * 30 + n4 * 59 + n5 * 11) / 100;
      int n7 = (n3 * 30 + n4 * 70) / 100;
      int n8 = (n3 * 30 + n5 * 70) / 100;
      return n2 << 24 | n6 << 16 | n7 << 8 | n8;
   }

   private static int blendColors(int n, int n2, int n3, int n4, boolean flag) {
      return Mipmaps.alphaBlend(n, n2, n3, n4);
   }

   public static void uploadTexture(int n, int[] nArray, int n2, int n3) {
      GlStateManager.bindTexture(n);
      uploadTextureSub(0, nArray, n2, n3, 0, 0, false, false, false);
   }

   public static void setTextureClamped(boolean flag) {
      if (flag) {
         GL11.glTexParameteri(3553, 10242, 33071);
         GL11.glTexParameteri(3553, 10243, 33071);
      } else {
         GL11.glTexParameteri(3553, 10242, 10497);
         GL11.glTexParameteri(3553, 10243, 10497);
      }
   }

   private static void uploadTextureImageSubImpl(BufferedImage bufferedImage, int n, int n2, boolean flag, boolean flag2) {
      int width = bufferedImage.getWidth();
      int height = bufferedImage.getHeight();
      int n5 = 4194304 / width;
      int[] nArray = new int[n5 * width];
      setTextureBlurMipmap(flag, false);
      setTextureClamped(flag2);

      for (int i = 0; i < width * height; i += width * n5) {
         int n6 = i / width;
         int n7 = Math.min(n5, height - n6);
         int n8 = width * n7;
         bufferedImage.getRGB(0, n6, width, n7, nArray, 0, width);
         copyToBuffer(nArray, n8);
         GL11.glTexSubImage2D(3553, 0, n, n2 + n6, width, n7, 32993, 33639, dataBuffer);
      }
   }

   public static int uploadTextureImageSub(int n, BufferedImage bufferedImage, int n2, int n3, boolean flag, boolean flag2) {
      GlStateManager.bindTexture(n);
      uploadTextureImageSubImpl(bufferedImage, n2, n3, flag, flag2);
      return n;
   }

   private static void copyToBuffer(int[] nArray, int n) {
      copyToBufferPos(nArray, 0, n);
   }

   static {
      int[] nArray = new int[]{-524040, -524040, -524040, -524040, -524040, -524040, -524040, -524040};
      int[] nArray2 = new int[]{-16777216, -16777216, -16777216, -16777216, -16777216, -16777216, -16777216, -16777216};
      int n = nArray.length;

      for (int i = 0; i < 16; i++) {
         System.arraycopy(i < n ? nArray : nArray2, 0, missingTextureData, 16 * i, n);
         System.arraycopy(i < n ? nArray2 : nArray, 0, missingTextureData, 16 * i + n, n);
      }

      missingTexture.updateDynamicTexture();
   }

   public static void allocateTexture(int n, int n2, int n3) {
      allocateTextureImpl(n, 0, n2, n3);
   }

   public static void processPixelValues(int[] nArray, int n, int n2) {
      int[] nArray2 = new int[n];
      int n3 = n2 / 2;

      for (int i = 0; i < n3; i++) {
         System.arraycopy(nArray, i * n, nArray2, 0, n);
         System.arraycopy(nArray, (n2 - 1 - i) * n, nArray, i * n, n);
         System.arraycopy(nArray2, 0, nArray, (n2 - 1 - i) * n, n);
      }
   }

   public static void allocateTextureImpl(int n, int n2, int n3, int n4) {
      Class<TextureUtil> clazz = TextureUtil.class;
      if (Reflector.reflectorClass51.isActive()) {
         clazz = Reflector.reflectorClass51.getType();
      }

      synchronized (clazz) {
         GlStateManager.deleteTexture(n);
         GlStateManager.bindTexture(n);
      }

      if (n2 >= 0) {
         GL11.glTexParameteri(3553, 33085, n2);
         GL11.glTexParameterf(3553, 33082, 0.0F);
         GL11.glTexParameterf(3553, 33083, n2);
         GL11.glTexParameterf(3553, 34049, 0.0F);
      }

      for (int i = 0; i <= n2; i++) {
         GL11.glTexImage2D(3553, i, 6408, n3 >> i, n4 >> i, 0, 32993, 33639, (IntBuffer)null);
      }
   }

   private static void uploadTextureSub(int n, int[] nArray, int n2, int n3, int n4, int n5, boolean flag, boolean flag2, boolean flag3) {
      int n6 = 4194304 / n2;
      setTextureBlurMipmap(flag, flag3);
      setTextureClamped(flag2);
      int n7 = 0;

      while (n7 < n2 * n3) {
         int n8 = n7 / n2;
         int n9 = Math.min(n6, n3 - n8);
         int n10 = n2 * n9;
         copyToBufferPos(nArray, n7, n10);
         GL11.glTexSubImage2D(3553, n, n4, n5 + n8, n2, n9, 32993, 33639, dataBuffer);
         n7 += n2 * n9;
      }
   }

   public static int[] updateAnaglyph(int[] nArray) {
      int[] nArray2 = new int[nArray.length];

      for (int i = 0; i < nArray.length; i++) {
         nArray2[i] = anaglyphColor(nArray[i]);
      }

      return nArray2;
   }

   public static void uploadTextureMipmap(int[][] nArrayArray, int n, int n2, int n3, int n4, boolean flag, boolean flag2) {
      for (int i = 0; i < nArrayArray.length; i++) {
         int[] nArray = nArrayArray[i];
         uploadTextureSub(i, nArray, n >> i, n2 >> i, n3 >> i, n4 >> i, flag, flag2, nArrayArray.length > 1);
      }
   }

   private static void copyToBufferPos(int[] nArray, int n, int n2) {
      int[] nArray2 = nArray;
      if (Minecraft.getMinecraft().gameSettings.anaglyph) {
         nArray2 = updateAnaglyph(nArray);
      }

      dataBuffer.clear();
      dataBuffer.put(nArray2, n, n2);
      dataBuffer.position(0).limit(n2);
   }

   public static void setTextureBlurMipmap(boolean flag, boolean flag2) {
      if (flag) {
         GL11.glTexParameteri(3553, 10241, flag2 ? 9987 : 9729);
         GL11.glTexParameteri(3553, 10240, 9729);
      } else {
         int mipmapType = Config.getMipmapType();
         GL11.glTexParameteri(3553, 10241, flag2 ? mipmapType : 9728);
         GL11.glTexParameteri(3553, 10240, 9728);
      }
   }

   public static void handleText(String string, int n, int n2, int n3, int n4) {
      GlStateManager.bindTexture(n);
      GL11.glPixelStorei(3333, 1);
      GL11.glPixelStorei(3317, 1);

      for (int i = 0; i <= n2; i++) {
         File file = new File(string + "_" + i + ".png");
         int n5 = n3 >> i;
         int n6 = n4 >> i;
         int n7 = n5 * n6;
         IntBuffer intBuffer = BufferUtils.createIntBuffer(n7);
         int[] nArray = new int[n7];
         GL11.glGetTexImage(3553, i, 32993, 33639, intBuffer);
         intBuffer.get(nArray);
         BufferedImage bufferedImage = new BufferedImage(n5, n6, 2);
         bufferedImage.setRGB(0, 0, n5, n6, nArray, 0, n5);

         try {
            ImageIO.write(bufferedImage, "png", file);
            logger.debug("Exported png to: {}", file.getAbsolutePath());
         } catch (Exception exception) {
            logger.debug("Unable to write: ", exception);
         }
      }
   }
}
