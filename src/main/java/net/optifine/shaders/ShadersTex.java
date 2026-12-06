package net.optifine.shaders;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.ITextureObject;
import net.minecraft.client.renderer.texture.LayeredTexture;
import net.minecraft.client.renderer.texture.Stitcher;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.client.resources.IResource;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.src.Config;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

public class ShadersTex {
   public static ByteBuffer byteBuffer = BufferUtils.createByteBuffer(4194304);
   public static IntBuffer intBuffer = byteBuffer.asIntBuffer();
   public static int[] intArray = new int[1048576];
   public static Map<Integer, MultiTexID> multiTexMap = new HashMap();
   public static TextureMap textureMap = null;
   public static TextureAtlasSprite textureAtlasSprite = null;
   public static MultiTexID multiTexID2 = null;
   public static MultiTexID multiTexID = null;
   public static String text = null;
   public static IResourceManager iResourceManager = null;
   public static ResourceLocation resourceLocation = null;
   public static int intValue2 = 0;
   public static final int initialBufferSize = 1048576;
   public static final int defNormTexColor = -8421377;
   public static final int CONSTANT_0 = 0;
   public static final int CONSTANT_02 = 0;

   public static void updateTextureMinMagFilter() {
      TextureManager textureManager = Minecraft.getMinecraft().getTextureManager();
      ITextureObject iTextureObject = textureManager.getTexture(TextureMap.locationBlocksTexture);
      if (iTextureObject != null) {
         MultiTexID multiTexID = iTextureObject.getMultiTexID();
         GlStateManager.bindTexture(multiTexID.base);
         GL11.glTexParameteri(3553, 10241, Shaders.texMinFilValue[Shaders.configTexMinFilB]);
         GL11.glTexParameteri(3553, 10240, Shaders.texMagFilValue[Shaders.configTexMagFilB]);
         GlStateManager.bindTexture(multiTexID.norm);
         GL11.glTexParameteri(3553, 10241, Shaders.texMinFilValue[Shaders.configTexMinFilN]);
         GL11.glTexParameteri(3553, 10240, Shaders.texMagFilValue[Shaders.configTexMagFilN]);
         GlStateManager.bindTexture(multiTexID.spec);
         GL11.glTexParameteri(3553, 10241, Shaders.texMinFilValue[Shaders.configTexMinFilS]);
         GL11.glTexParameteri(3553, 10240, Shaders.texMagFilValue[Shaders.configTexMagFilS]);
         GlStateManager.bindTexture(0);
      }
   }

   public static ResourceLocation getNSMapLocation(ResourceLocation resourceLocation, String string) {
      String resourcePath = resourceLocation.getResourcePath();
      String[] stringArray = resourcePath.split(".png");
      String string3 = stringArray[0];
      return new ResourceLocation(resourceLocation.getResourceDomain(), string3 + "_" + string + ".png");
   }

   public static void bindTexture(ITextureObject iTextureObject) {
      int glTextureId = iTextureObject.getGlTextureId();
      boolean flag = true;
      if (iTextureObject instanceof TextureMap) {
         Shaders.atlasSizeX = ((TextureMap)iTextureObject).atlasWidth;
         Shaders.atlasSizeY = ((TextureMap)iTextureObject).atlasHeight;
      } else {
         Shaders.atlasSizeX = 0;
         Shaders.atlasSizeY = 0;
      }

      bindTextures(iTextureObject.getMultiTexID());
   }

   public static void bindTextures(int n) {
      MultiTexID multiTexID = (MultiTexID)multiTexMap.get(n);
      bindTextures(multiTexID);
   }

   public static void loadNSMap1(IResourceManager iResourceManager, ResourceLocation resourceLocation, int n, int n2, int[] nArray, int n3, int n4) {
      boolean flag = false;
      boolean flag2 = false;

      try {
         IResource iResource = iResourceManager.getResource(resourceLocation);
         BufferedImage bufferedImage = ImageIO.read(iResource.getInputStream());
         if (bufferedImage != null && bufferedImage.getWidth() == n && bufferedImage.getHeight() == n2) {
            bufferedImage.getRGB(0, 0, n, n2, nArray, n3, n);
            flag = true;
         }
      } catch (IOException ioException) {
      }

      if (!flag) {
         Arrays.fill(nArray, n3, n3 + n * n2, n4);
      }
   }

   public static void updateSubTex1(int[] nArray, int n, int n2, int n3, int n4) {
      int n5 = 0;
      int n6 = n;
      int n7 = n2;
      int n8 = n3;

      for (int i = n4; n6 > 0 && n7 > 0; i /= 2) {
         GL11.glCopyTexSubImage2D(3553, n5, n8, i, 0, 0, n6, n7);
         n5++;
         n6 /= 2;
         n7 /= 2;
         n8 /= 2;
      }
   }

   public static void bindNSTextures(MultiTexID multiTexID) {
      bindNSTextures(multiTexID.norm, multiTexID.spec);
   }

   public static BufferedImage readImage(ResourceLocation resourceLocation) {
      try {
         if (!Config.hasResource(resourceLocation)) {
            return null;
         } else {
            InputStream inputStream = Config.getResourceStream(resourceLocation);
            if (inputStream == null) {
               return null;
            } else {
               BufferedImage bufferedImage = ImageIO.read(inputStream);
               inputStream.close();
               return bufferedImage;
            }
         }
      } catch (IOException ioException) {
         return null;
      }
   }

   public static void handleNumberArray2(int[][] nArrayArray, int n, int n2, int n3, int n4, boolean flag, boolean flag2) {
      TextureUtil.uploadTextureMipmap(nArrayArray, n, n2, n3, n4, flag, flag2);
      if (Shaders.configNormalMap || Shaders.configSpecularMap) {
         if (Shaders.configNormalMap) {
            GlStateManager.bindTexture(multiTexID2.norm);
            uploadTexSub1(nArrayArray, n, n2, n3, n4, 1);
         }

         if (Shaders.configSpecularMap) {
            GlStateManager.bindTexture(multiTexID2.spec);
            uploadTexSub1(nArrayArray, n, n2, n3, n4, 2);
         }

         GlStateManager.bindTexture(multiTexID2.base);
      }
   }

   public static boolean isSemiTransparent(int[] nArray, int n, int n2) {
      int n3 = n * n2;
      if (nArray[0] >>> 24 == 255 && nArray[n3 - 1] == 0) {
         return true;
      } else {
         for (int i = 0; i < n3; i++) {
            int n4 = nArray[i] >>> 24;
            if (n4 != 0 && n4 != 255) {
               return true;
            }
         }

         return false;
      }
   }

   public static int blendColor(int n, int n2, int n3) {
      int n4 = 255 - n3;
      return ((n >>> 24 & 0xFF) * n3 + (n2 >>> 24 & 0xFF) * n4) / 255 << 24
         | ((n >>> 16 & 0xFF) * n3 + (n2 >>> 16 & 0xFF) * n4) / 255 << 16
         | ((n >>> 8 & 0xFF) * n3 + (n2 >>> 8 & 0xFF) * n4) / 255 << 8
         | ((n >>> 0 & 0xFF) * n3 + (n2 >>> 0 & 0xFF) * n4) / 255 << 0;
   }

   public static void loadNSMap(IResourceManager iResourceManager, ResourceLocation resourceLocation, int n, int n2, int[] nArray) {
      if (Shaders.configNormalMap) {
         loadNSMap1(iResourceManager, getNSMapLocation(resourceLocation, "n"), n, n2, nArray, n * n2, -8421377);
      }

      if (Shaders.configSpecularMap) {
         loadNSMap1(iResourceManager, getNSMapLocation(resourceLocation, "s"), n, n2, nArray, n * n2 * 2, 0);
      }
   }

   public static int blend4Alpha(int n, int n2, int n3, int n4) {
      int n5 = n >>> 24 & 0xFF;
      int n6 = n2 >>> 24 & 0xFF;
      int n7 = n3 >>> 24 & 0xFF;
      int n8 = n4 >>> 24 & 0xFF;
      int n9 = n5 + n6 + n7 + n8;
      int n10 = (n9 + 2) / 4;
      int n11;
      if (n9 != 0) {
         n11 = n9;
      } else {
         n11 = 4;
         n5 = 1;
         n6 = 1;
         n7 = 1;
         n8 = 1;
      }

      int n12 = (n11 + 1) / 2;
      return n10 << 24
         | ((n >>> 16 & 0xFF) * n5 + (n2 >>> 16 & 0xFF) * n6 + (n3 >>> 16 & 0xFF) * n7 + (n4 >>> 16 & 0xFF) * n8 + n12) / n11 << 16
         | ((n >>> 8 & 0xFF) * n5 + (n2 >>> 8 & 0xFF) * n6 + (n3 >>> 8 & 0xFF) * n7 + (n4 >>> 8 & 0xFF) * n8 + n12) / n11 << 8
         | ((n >>> 0 & 0xFF) * n5 + (n2 >>> 0 & 0xFF) * n6 + (n3 >>> 0 & 0xFF) * n7 + (n4 >>> 0 & 0xFF) * n8 + n12) / n11 << 0;
   }

   public static int[][] createNumberArray(String string, int n, int n2, int n3, int n4) {
      int[][] nArrayArray = new int[n3][];
      int[] nArray;
      nArrayArray[0] = nArray = new int[n * n2];
      boolean flag = false;
      BufferedImage bufferedImage = readImage(textureMap.completeResourceLocation(new ResourceLocation(string), 0));
      if (bufferedImage != null) {
         int width = bufferedImage.getWidth();
         bufferedImage.getHeight();
         if (width + 0 == n) {
            flag = true;
            bufferedImage.getRGB(0, 0, width, width, nArray, 0, width);
         }
      }

      if (!flag) {
         Arrays.fill(nArray, n4);
      }

      GlStateManager.bindTexture(multiTexID2.spec);
      return genMipmapsSimple(nArrayArray.length - 1, n, nArrayArray);
   }

   public static void handleNumberArray(int[] nArray) {
   }

   public static MultiTexID getMultiTexID(AbstractTexture abstractTexture) {
      MultiTexID multiTexID = abstractTexture.multiTex;
      if (multiTexID == null) {
         int glTextureId = abstractTexture.getGlTextureId();
         multiTexID = (MultiTexID)multiTexMap.get(glTextureId);
         if (multiTexID == null) {
            multiTexID = new MultiTexID(glTextureId, GL11.glGenTextures(), GL11.glGenTextures());
            multiTexMap.put(glTextureId, multiTexID);
         }

         abstractTexture.multiTex = multiTexID;
      }

      return multiTexID;
   }

   public static String createText(String string) {
      text = string;
      return string;
   }

   public static void fixTransparentColor(TextureAtlasSprite textureAtlasSprite, int[] nArray) {
   }

   public static int[] createAIntImage(int n, int n2) {
      int[] nArray = new int[n * 3];
      Arrays.fill(nArray, 0, n, n2);
      Arrays.fill(nArray, n, n * 2, -8421377);
      Arrays.fill(nArray, n * 2, n * 3, 0);
      return nArray;
   }

   public static int blend4Simple(int n, int n2, int n3, int n4) {
      return ((n >>> 24 & 0xFF) + (n2 >>> 24 & 0xFF) + (n3 >>> 24 & 0xFF) + (n4 >>> 24 & 0xFF) + 2) / 4 << 24
         | ((n >>> 16 & 0xFF) + (n2 >>> 16 & 0xFF) + (n3 >>> 16 & 0xFF) + (n4 >>> 16 & 0xFF) + 2) / 4 << 16
         | ((n >>> 8 & 0xFF) + (n2 >>> 8 & 0xFF) + (n3 >>> 8 & 0xFF) + (n4 >>> 8 & 0xFF) + 2) / 4 << 8
         | ((n >>> 0 & 0xFF) + (n2 >>> 0 & 0xFF) + (n3 >>> 0 & 0xFF) + (n4 >>> 0 & 0xFF) + 2) / 4 << 0;
   }

   public static void loadLayeredTexture(LayeredTexture layeredTexture, IResourceManager iResourceManager, List list) {
      int n = 0;
      int n2 = 0;
      int n3 = 0;
      int[] nArray = null;

      for (Object object : list) {
         if (object != null) {
            try {
               ResourceLocation resourceLocation = new ResourceLocation((String)object);
               InputStream inputStream = iResourceManager.getResource(resourceLocation).getInputStream();
               BufferedImage bufferedImage = ImageIO.read(inputStream);
               if (n3 == 0) {
                  n = bufferedImage.getWidth();
                  n2 = bufferedImage.getHeight();
                  n3 = n * n2;
                  nArray = createAIntImage(n3, 0);
               }

               int[] nArray2 = getIntArray(n3 * 3);
               bufferedImage.getRGB(0, 0, n, n2, nArray2, 0, n);
               loadNSMap(iResourceManager, resourceLocation, n, n2, nArray2);

               for (int i = 0; i < n3; i++) {
                  int n4 = nArray2[i] >>> 24 & 0xFF;
                  nArray[n3 * 0 + i] = blendColor(nArray2[n3 * 0 + i], nArray[n3 * 0 + i], n4);
                  nArray[n3 * 1 + i] = blendColor(nArray2[n3 * 1 + i], nArray[n3 * 1 + i], n4);
                  nArray[n3 * 2 + i] = blendColor(nArray2[n3 * 2 + i], nArray[n3 * 2 + i], n4);
               }
            } catch (IOException ioException) {
               ioException.printStackTrace();
            }
         }
      }

      setupTexture(layeredTexture.getMultiTexID(), nArray, n, n2, false, false);
   }

   public static void updateDynamicTexture(int n, int[] nArray, int n2, int n3, DynamicTexture dynamicTexture) {
      MultiTexID multiTexID = dynamicTexture.getMultiTexID();
      GlStateManager.bindTexture(multiTexID.base);
      updateDynTexSubImage1(nArray, n2, n3, 0, 0, 0);
      GlStateManager.bindTexture(multiTexID.norm);
      updateDynTexSubImage1(nArray, n2, n3, 0, 0, 1);
      GlStateManager.bindTexture(multiTexID.spec);
      updateDynTexSubImage1(nArray, n2, n3, 0, 0, 2);
      GlStateManager.bindTexture(multiTexID.base);
   }

   public static IntBuffer getIntBuffer(int n) {
      if (intBuffer.capacity() < n) {
         int n2 = roundUpPOT(n);
         byteBuffer = BufferUtils.createByteBuffer(n2 * 4);
         intBuffer = byteBuffer.asIntBuffer();
      }

      return intBuffer;
   }

   public static int[] createAIntImage(int n) {
      int[] nArray = new int[n * 3];
      Arrays.fill(nArray, 0, n, 0);
      Arrays.fill(nArray, n, n * 2, -8421377);
      Arrays.fill(nArray, n * 2, n * 3, 0);
      return nArray;
   }

   public static TextureAtlasSprite createTextureAtlasSprite(TextureAtlasSprite textureAtlasSprite2) {
      textureAtlasSprite = textureAtlasSprite2;
      return textureAtlasSprite2;
   }

   public static void initDynamicTexture(int n, int n2, int n3, DynamicTexture dynamicTexture) {
      MultiTexID multiTexID = dynamicTexture.getMultiTexID();
      int[] textureData = dynamicTexture.getTextureData();
      int n4 = n2 * n3;
      Arrays.fill(textureData, n4, n4 * 2, -8421377);
      Arrays.fill(textureData, n4 * 2, n4 * 3, 0);
      TextureUtil.allocateTexture(multiTexID.base, n2, n3);
      TextureUtil.setTextureBlurMipmap(false, false);
      TextureUtil.setTextureClamped(false);
      TextureUtil.allocateTexture(multiTexID.norm, n2, n3);
      TextureUtil.setTextureBlurMipmap(false, false);
      TextureUtil.setTextureClamped(false);
      TextureUtil.allocateTexture(multiTexID.spec, n2, n3);
      TextureUtil.setTextureBlurMipmap(false, false);
      TextureUtil.setTextureClamped(false);
      GlStateManager.bindTexture(multiTexID.base);
   }

   public static void uploadTexSub1(int[][] nArrayArray, int n, int n2, int n3, int n4, int n5) {
      int n6 = n * n2;
      IntBuffer intBuffer = getIntBuffer(n6);
      int n7 = nArrayArray.length;
      int n8 = 0;
      int n9 = n;
      int n10 = n2;
      int n11 = n3;

      for (int i = n4; n9 > 0 && n10 > 0 && n8 < n7; n8++) {
         int n12 = n9 * n10;
         int[] nArray = nArrayArray[n8];
         intBuffer.clear();
         if (nArray.length >= n12 * (n5 + 1)) {
            intBuffer.put(nArray, n12 * n5, n12).position(0).limit(n12);
            GL11.glTexSubImage2D(3553, n8, n11, i, n9, n10, 32993, 33639, intBuffer);
         }

         n9 >>= 1;
         n10 >>= 1;
         n11 >>= 1;
         i >>= 1;
      }

      intBuffer.clear();
   }

   public static ITextureObject createDefaultTexture() {
      DynamicTexture dynamicTexture = new DynamicTexture(1, 1);
      dynamicTexture.getTextureData()[0] = -1;
      dynamicTexture.updateDynamicTexture();
      return dynamicTexture;
   }

   public static int[] getIntArray(int n) {
      if (intArray == null) {
         intArray = new int[1048576];
      }

      if (intArray.length < n) {
         intArray = new int[roundUpPOT(n)];
      }

      return intArray;
   }

   public static void allocateTextureMap(int n, int n2, int n3, int n4, Stitcher stitcher, TextureMap textureMap2) {
      SMCLog.info("allocateTextureMap " + n2 + " " + n3 + " " + n4 + " ");
      textureMap = textureMap2;
      textureMap2.atlasWidth = n3;
      textureMap2.atlasHeight = n4;
      MultiTexID multiTexID = getMultiTexID(textureMap2);
      multiTexID2 = multiTexID;
      TextureUtil.allocateTextureImpl(multiTexID.base, n2, n3, n4);
      if (Shaders.configNormalMap) {
         TextureUtil.allocateTextureImpl(multiTexID.norm, n2, n3, n4);
      }

      if (Shaders.configSpecularMap) {
         TextureUtil.allocateTextureImpl(multiTexID.spec, n2, n3, n4);
      }

      GlStateManager.bindTexture(n);
   }

   public static int roundUpPOT(int n) {
      int n2 = n - 1;
      n2 |= n2 >> 1;
      n2 |= n2 >> 2;
      n2 |= n2 >> 4;
      n2 |= n2 >> 8;
      n2 |= n2 >> 16;
      return n2 + 1;
   }

   public static void genMipmapSimple(int[] nArray, int n, int n2, int n3) {
      Math.min(n2, n3);
      int n4 = n;
      int n5 = n2;
      int n6 = n3;
      int n7 = 0;
      int n8 = 0;

      int n9;
      for (n9 = 0; n5 > 1 && n6 > 1; n4 = n7) {
         n7 = n4 + n5 * n6;
         n8 = n5 / 2;
         int n10 = n6 / 2;

         for (int i = 0; i < n10; i++) {
            int n11 = n7 + i * n8;
            int n12 = n4 + i * 2 * n5;

            for (int j = 0; j < n8; j++) {
               nArray[n11 + j] = blend4Simple(
                  nArray[n12 + j * 2], nArray[n12 + j * 2 + 1], nArray[n12 + n5 + j * 2], nArray[n12 + n5 + j * 2 + 1]
               );
            }
         }

         n9++;
         n5 = n8;
         n6 = n10;
      }

      while (n9 > 0) {
         n5 = n2 >> --n9;
         n6 = n3 >> n9;
         n4 = n7 - n5 * n6;
         int n13 = n4;

         for (int k = 0; k < n6; k++) {
            for (int l = 0; l < n5; l++) {
               if (nArray[n13] == 0) {
                  nArray[n13] = nArray[n7 + k / 2 * n8 + l / 2] & 16777215;
               }

               n13++;
            }
         }

         n7 = n4;
         n8 = n5;
      }
   }

   public static void setupTexture(MultiTexID multiTexID, int[] nArray, int n, int n2, boolean flag, boolean flag2) {
      int n3 = flag ? 9729 : 9728;
      int n4 = flag2 ? 10496 : 10497;
      int n5 = n * n2;
      IntBuffer intBuffer = getIntBuffer(n5);
      intBuffer.clear();
      intBuffer.put(nArray, 0, n5).position(0).limit(n5);
      GlStateManager.bindTexture(multiTexID.base);
      GL11.glTexImage2D(3553, 0, 6408, n, n2, 0, 32993, 33639, intBuffer);
      GL11.glTexParameteri(3553, 10241, n3);
      GL11.glTexParameteri(3553, 10240, n3);
      GL11.glTexParameteri(3553, 10242, n4);
      GL11.glTexParameteri(3553, 10243, n4);
      intBuffer.put(nArray, n5, n5).position(0).limit(n5);
      GlStateManager.bindTexture(multiTexID.norm);
      GL11.glTexImage2D(3553, 0, 6408, n, n2, 0, 32993, 33639, intBuffer);
      GL11.glTexParameteri(3553, 10241, n3);
      GL11.glTexParameteri(3553, 10240, n3);
      GL11.glTexParameteri(3553, 10242, n4);
      GL11.glTexParameteri(3553, 10243, n4);
      intBuffer.put(nArray, n5 * 2, n5).position(0).limit(n5);
      GlStateManager.bindTexture(multiTexID.spec);
      GL11.glTexImage2D(3553, 0, 6408, n, n2, 0, 32993, 33639, intBuffer);
      GL11.glTexParameteri(3553, 10241, n3);
      GL11.glTexParameteri(3553, 10240, n3);
      GL11.glTexParameteri(3553, 10242, n4);
      GL11.glTexParameteri(3553, 10243, n4);
      GlStateManager.bindTexture(multiTexID.base);
   }

   public static void updateDynTexSubImage1(int[] nArray, int n, int n2, int n3, int n4, int n5) {
      int n6 = n * n2;
      IntBuffer intBuffer = getIntBuffer(n6);
      intBuffer.clear();
      int n7 = n5 * n6;
      if (nArray.length >= n7 + n6) {
         intBuffer.put(nArray, n7, n6).position(0).limit(n6);
         GL11.glTexSubImage2D(3553, 0, n3, n4, n, n2, 32993, 33639, intBuffer);
         intBuffer.clear();
      }
   }

   public static int[][] getFrameTexData(int[][] nArrayArray, int n, int n2, int n3) {
      int n4 = nArrayArray.length;
      int[][] nArrayArray2 = new int[n4][];

      for (int i = 0; i < n4; i++) {
         int[] nArray = nArrayArray[i];
         if (nArray != null) {
            int n5 = (n >> i) * (n2 >> i);
            int[] nArray2 = new int[n5 * 3];
            nArrayArray2[i] = nArray2;
            int n6 = nArray.length / 3;
            int n7 = n5 * n3;
            int n8 = 0;
            System.arraycopy(nArray, n7, nArray2, n8, n5);
            n7 += n6;
            n8 += n5;
            System.arraycopy(nArray, n7, nArray2, n8, n5);
            n7 += n6;
            n8 += n5;
            System.arraycopy(nArray, n7, nArray2, n8, n5);
         }
      }

      return nArrayArray2;
   }

   public static void bindTextures(int n, int n2, int n3) {
      if (Shaders.isRenderingWorld && GlStateManager.getActiveTextureUnit() == 33984) {
         GlStateManager.setActiveTexture(33986);
         GlStateManager.bindTexture(n2);
         GlStateManager.setActiveTexture(33987);
         GlStateManager.bindTexture(n3);
         GlStateManager.setActiveTexture(33984);
      }

      GlStateManager.bindTexture(n);
   }

   public static void genMipmapAlpha(int[] nArray, int n, int n2, int n3) {
      Math.min(n2, n3);
      int n4 = n;
      int n5 = n2;
      int n6 = n3;
      int n7 = 0;
      int n8 = 0;

      int n9;
      for (n9 = 0; n5 > 1 && n6 > 1; n4 = n7) {
         n7 = n4 + n5 * n6;
         n8 = n5 / 2;
         int n10 = n6 / 2;

         for (int i = 0; i < n10; i++) {
            int n11 = n7 + i * n8;
            int n12 = n4 + i * 2 * n5;

            for (int j = 0; j < n8; j++) {
               nArray[n11 + j] = blend4Alpha(
                  nArray[n12 + j * 2], nArray[n12 + j * 2 + 1], nArray[n12 + n5 + j * 2], nArray[n12 + n5 + j * 2 + 1]
               );
            }
         }

         n9++;
         n5 = n8;
         n6 = n10;
      }

      while (n9 > 0) {
         n5 = n2 >> --n9;
         n6 = n3 >> n9;
         n4 = n7 - n5 * n6;
         int n13 = n4;

         for (int k = 0; k < n6; k++) {
            for (int l = 0; l < n5; l++) {
               if (nArray[n13] == 0) {
                  nArray[n13] = nArray[n7 + k / 2 * n8 + l / 2] & 16777215;
               }

               n13++;
            }
         }

         n7 = n4;
         n8 = n5;
      }
   }

   public static int[][] genMipmapsSimple(int n, int n2, int[][] nArrayArray) {
      for (int i = 1; i <= n; i++) {
         if (nArrayArray[i] == null) {
            int n3 = n2 >> i;
            int n4 = n3 * 2;
            int[] nArray = nArrayArray[i - 1];
            int[] nArray2 = nArrayArray[i] = new int[n3 * n3];

            for (int j = 0; j < n3; j++) {
               for (int k = 0; k < n3; k++) {
                  int n5 = j * 2 * n4 + k * 2;
                  nArray2[j * n3 + k] = blend4Simple(nArray[n5], nArray[n5 + 1], nArray[n5 + n4], nArray[n5 + n4 + 1]);
               }
            }
         }
      }

      return nArrayArray;
   }

   public static void handleMultiTexID(MultiTexID multiTexID, int[] nArray, int n, int n2, int n3, int n4) {
      int n5 = n * n2;
      IntBuffer intBuffer = getIntBuffer(n5);
      intBuffer.clear();
      intBuffer.put(nArray, 0, n5);
      intBuffer.position(0).limit(n5);
      GlStateManager.bindTexture(multiTexID.base);
      GL11.glTexParameteri(3553, 10241, 9728);
      GL11.glTexParameteri(3553, 10240, 9728);
      GL11.glTexParameteri(3553, 10242, 10497);
      GL11.glTexParameteri(3553, 10243, 10497);
      GL11.glTexSubImage2D(3553, 0, n3, n4, n, n2, 32993, 33639, intBuffer);
      if (nArray.length == n5 * 3) {
         intBuffer.clear();
         intBuffer.put(nArray, n5, n5).position(0);
         intBuffer.position(0).limit(n5);
      }

      GlStateManager.bindTexture(multiTexID.norm);
      GL11.glTexParameteri(3553, 10241, 9728);
      GL11.glTexParameteri(3553, 10240, 9728);
      GL11.glTexParameteri(3553, 10242, 10497);
      GL11.glTexParameteri(3553, 10243, 10497);
      GL11.glTexSubImage2D(3553, 0, n3, n4, n, n2, 32993, 33639, intBuffer);
      if (nArray.length == n5 * 3) {
         intBuffer.clear();
         intBuffer.put(nArray, n5 * 2, n5);
         intBuffer.position(0).limit(n5);
      }

      GlStateManager.bindTexture(multiTexID.spec);
      GL11.glTexParameteri(3553, 10241, 9728);
      GL11.glTexParameteri(3553, 10240, 9728);
      GL11.glTexParameteri(3553, 10242, 10497);
      GL11.glTexParameteri(3553, 10243, 10497);
      GL11.glTexSubImage2D(3553, 0, n3, n4, n, n2, 32993, 33639, intBuffer);
      GlStateManager.setActiveTexture(33984);
   }

   public static void deleteTextures(AbstractTexture abstractTexture, int n) {
      MultiTexID multiTexID = abstractTexture.multiTex;
      if (multiTexID != null) {
         abstractTexture.multiTex = null;
         multiTexMap.remove(multiTexID.base);
         GlStateManager.deleteTexture(multiTexID.norm);
         GlStateManager.deleteTexture(multiTexID.spec);
         if (multiTexID.base != n) {
            SMCLog.warning("Error : MultiTexID.base mismatch: " + multiTexID.base + ", texid: " + n);
            GlStateManager.deleteTexture(multiTexID.base);
         }
      }
   }

   public static int log2(int n) {
      int n2 = 0;
      if ((n & -65536) != 0) {
         n2 += 16;
         n >>= 16;
      }

      if ((n & 0xFF00) != 0) {
         n2 += 8;
         n >>= 8;
      }

      if ((n & 240) != 0) {
         n2 += 4;
         n >>= 4;
      }

      if ((n & 6) != 0) {
         n2 += 2;
         n >>= 2;
      }

      if ((n & 2) != 0) {
         n2++;
      }

      return n2;
   }

   public static void bindTextures(MultiTexID multiTexID3) {
      multiTexID = multiTexID3;
      if (Shaders.isRenderingWorld && GlStateManager.getActiveTextureUnit() == 33984) {
         if (Shaders.configNormalMap) {
            GlStateManager.setActiveTexture(33986);
            GlStateManager.bindTexture(multiTexID3.norm);
         }

         if (Shaders.configSpecularMap) {
            GlStateManager.setActiveTexture(33987);
            GlStateManager.bindTexture(multiTexID3.spec);
         }

         GlStateManager.setActiveTexture(33984);
      }

      GlStateManager.bindTexture(multiTexID3.base);
   }

   public static int loadSimpleTexture(int n, BufferedImage bufferedImage, boolean flag, boolean flag2, IResourceManager iResourceManager, ResourceLocation resourceLocation, MultiTexID multiTexID) {
      int width = bufferedImage.getWidth();
      int height = bufferedImage.getHeight();
      int n4 = width * height;
      int[] nArray = getIntArray(n4 * 3);
      bufferedImage.getRGB(0, 0, width, height, nArray, 0, width);
      loadNSMap(iResourceManager, resourceLocation, width, height, nArray);
      setupTexture(multiTexID, nArray, width, height, flag, flag2);
      return n;
   }

   public static IResource createIResource(IResourceManager iResourceManager2, ResourceLocation resourceLocation2) throws IOException {
      iResourceManager = iResourceManager2;
      resourceLocation = resourceLocation2;
      return iResourceManager2.getResource(resourceLocation2);
   }

   public static void handleTextureManager(TextureManager textureManager, ResourceLocation resourceLocation) {
      TextureMap textureMap = (TextureMap)textureManager.getTexture(resourceLocation);
      Shaders.atlasSizeX = textureMap.atlasWidth;
      Shaders.atlasSizeY = textureMap.atlasHeight;
      bindTextures(multiTexID2 = textureMap.getMultiTexID());
   }

   public static IntBuffer fillIntBuffer(int n, int n2) {
      getIntArray(n);
      getIntBuffer(n);
      Arrays.fill(intArray, 0, n, n2);
      intBuffer.put(intArray, 0, n);
      return intBuffer;
   }

   public static void bindNSTextures(int n, int n2) {
      if (Shaders.isRenderingWorld && GlStateManager.getActiveTextureUnit() == 33984) {
         GlStateManager.setActiveTexture(33986);
         GlStateManager.bindTexture(n);
         GlStateManager.setActiveTexture(33987);
         GlStateManager.bindTexture(n2);
         GlStateManager.setActiveTexture(33984);
      }
   }

   public static int[][] createNumberArray(TextureAtlasSprite textureAtlasSprite, int[][] nArrayArray) {
      return nArrayArray;
   }

   public static int[] createNumberArray(BufferedImage bufferedImage, int n, int n2, int n3, int n4, int[] nArray, int n5, int n6) {
      intValue2 = n3 * n4;
      bufferedImage.getRGB(n, n2, n3, n4, nArray, n5, n6);
      loadNSMap(iResourceManager, resourceLocation, n3, n4, nArray);
      return nArray;
   }

   public static void handleNumberArray(int[][] nArrayArray, int n, int n2, int n3, int n4, boolean flag, boolean flag2) {
      TextureUtil.uploadTextureMipmap(nArrayArray, n, n2, n3, n4, flag, flag2);
      if (Shaders.configNormalMap) {
         int[][] nArrayArray2 = createNumberArray(text + "_n", n, n2, nArrayArray.length, -8421377);
         GlStateManager.bindTexture(multiTexID2.norm);
         TextureUtil.uploadTextureMipmap(nArrayArray2, n, n2, n3, n4, flag, flag2);
      }

      if (Shaders.configSpecularMap) {
         int[][] nArrayArray3 = createNumberArray(text + "_s", n, n2, nArrayArray.length, 0);
         GlStateManager.bindTexture(multiTexID2.spec);
         TextureUtil.uploadTextureMipmap(nArrayArray3, n, n2, n3, n4, flag, flag2);
      }

      GlStateManager.bindTexture(multiTexID2.base);
   }
}
