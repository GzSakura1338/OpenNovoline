package net.minecraft.client.renderer.texture;

import com.google.common.collect.Lists;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.IResource;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.data.AnimationFrame;
import net.minecraft.client.resources.data.AnimationMetadataSection;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.src.Config;
import net.minecraft.util.ReportedException;
import net.minecraft.util.ResourceLocation;
import net.optifine.shaders.Shaders;
import net.optifine.util.TextureUtils;
import org.lwjgl.opengl.GL11;

public class TextureAtlasSprite {
   private static final String TEXT;
   private static String locationNameClock;
   private static String locationNameCompass;
   public int height;
   public int originX;
   public int[][] interpolatedFrameData;
   private float minV;
   public TextureAtlasSprite spriteSpecular;
   public TextureAtlasSprite spriteSingle;
   private int indexInMap;
   public int sheetWidth;
   private float maxU;
   public float baseV;
   private float minU;
   private float maxV;
   public int width;
   public int originY;
   public TextureAtlasSprite spriteNormal;
   public int sheetHeight;
   public boolean isShadersSprite;
   private AnimationMetadataSection animationMetadata;
   public boolean rotated;
   public int glSpriteTextureId;
   public int frameCounter;
   public float baseU;
   public int tickCounter;
   private final String iconName;
   public boolean isSpriteSingle;
   public int mipmapLevels;
   public List framesTextureData = Lists.newArrayList();

   public void setIconWidth(int n) {
      this.width = n;
      if (this.spriteSingle != null) {
         this.spriteSingle.setIconWidth(this.width);
      }
   }

   public void setIconHeight(int n) {
      this.height = n;
      if (this.spriteSingle != null) {
         this.spriteSingle.setIconHeight(this.height);
      }
   }

   public String getIconName() {
      return this.iconName;
   }

   public String toString() {
      return "TextureAtlasSprite{name='"
         + this.iconName
         + '\''
         + ", frameCount="
         + this.framesTextureData.size()
         + ", rotated="
         + this.rotated
         + ", x="
         + this.originX
         + ", y="
         + this.originY
         + ", height="
         + this.height
         + ", width="
         + this.width
         + ", u0="
         + this.minU
         + ", u1="
         + this.maxU
         + ", v0="
         + this.minV
         + ", v1="
         + this.maxV
         + '}';
   }

   public List<int[][]> getFramesTextureData() {
      ArrayList arrayList = new ArrayList();
      arrayList.addAll(this.framesTextureData);
      return arrayList;
   }

   private void resetSprite() {
      this.animationMetadata = null;
      this.setFramesTextureData(Lists.newArrayList());
      this.frameCounter = 0;
      this.tickCounter = 0;
      if (this.spriteSingle != null) {
         this.spriteSingle.resetSprite();
      }
   }

   public void setAnimationMetadata(AnimationMetadataSection animationMetadataSection) {
      this.animationMetadata = animationMetadataSection;
   }

   public boolean hasCustomLoader(IResourceManager iResourceManager, ResourceLocation resourceLocation) {
      return false;
   }

   public int getIndexInMap() {
      return this.indexInMap;
   }

   public int getOriginY() {
      return this.originY;
   }

   public int getOriginX() {
      return this.originX;
   }

   public boolean load(IResourceManager iResourceManager, ResourceLocation resourceLocation) {
      return true;
   }

   public void copyFrom(TextureAtlasSprite textureAtlasSprite) {
      this.originX = textureAtlasSprite.originX;
      this.originY = textureAtlasSprite.originY;
      this.width = textureAtlasSprite.width;
      this.height = textureAtlasSprite.height;
      this.rotated = textureAtlasSprite.rotated;
      this.minU = textureAtlasSprite.minU;
      this.maxU = textureAtlasSprite.maxU;
      this.minV = textureAtlasSprite.minV;
      this.maxV = textureAtlasSprite.maxV;
      if (this.spriteSingle != null) {
         this.spriteSingle.initSprite(this.width, this.height, 0, 0, false);
      }
   }

   public static void setLocationNameClock(String string) {
      locationNameClock = string;
   }

   public void updateAnimation() {
      if (this.animationMetadata != null) {
         this.tickCounter++;
         if (this.tickCounter >= this.animationMetadata.getFrameTimeSingle(this.frameCounter)) {
            int n = this.animationMetadata.getFrameIndex(this.frameCounter);
            int n2 = this.animationMetadata.getFrameCount() == 0 ? this.framesTextureData.size() : this.animationMetadata.getFrameCount();
            this.frameCounter = (this.frameCounter + 1) % n2;
            this.tickCounter = 0;
            int n3 = this.animationMetadata.getFrameIndex(this.frameCounter);
            boolean flag = false;
            boolean flag2 = this.isSpriteSingle;
            if (n != n3 && n3 >= 0 && n3 < this.framesTextureData.size()) {
               TextureUtil.uploadTextureMipmap((int[][])this.framesTextureData.get(n3), this.width, this.height, this.originX, this.originY, flag, flag2);
            }
         } else if (this.animationMetadata.isInterpolate()) {
            this.updateAnimationInterpolated();
         }
      }
   }

   public float getMinU() {
      return this.minU;
   }

   public float getMinV() {
      return this.minV;
   }

   public AnimationMetadataSection getAnimationMetadata() {
      return this.animationMetadata;
   }

   private void loadShadersSprites() {
      this.mipmapLevels = Config.getMinecraft().getTextureMapBlocks().getMipmapLevels();
      if (Shaders.configNormalMap) {
         String string = this.iconName + "_n";
         ResourceLocation resourceLocation = new ResourceLocation(string);
         resourceLocation = Config.getMinecraft().getTextureMapBlocks().completeResourceLocation(resourceLocation, 0);
         if (Config.hasResource(resourceLocation)) {
            try {
               TextureAtlasSprite textureAtlasSprite = new TextureAtlasSprite(string);
               textureAtlasSprite.isShadersSprite = true;
               textureAtlasSprite.copyFrom(this);
               textureAtlasSprite.handleResourceLocation(resourceLocation, this.mipmapLevels + 1);
               textureAtlasSprite.generateMipmaps(this.mipmapLevels);
               this.spriteNormal = textureAtlasSprite;
            } catch (IOException ioException) {
               Config.warn("Error loading normal texture: " + string);
               Config.warn(ioException.getClass().getName() + ": " + ioException.getMessage());
            }
         }
      }

      if (Shaders.configSpecularMap) {
         String string2 = this.iconName + "_s";
         ResourceLocation resourceLocation2 = new ResourceLocation(string2);
         resourceLocation2 = Config.getMinecraft().getTextureMapBlocks().completeResourceLocation(resourceLocation2, 0);
         if (Config.hasResource(resourceLocation2)) {
            try {
               TextureAtlasSprite textureAtlasSprite2 = new TextureAtlasSprite(string2);
               textureAtlasSprite2.isShadersSprite = true;
               textureAtlasSprite2.copyFrom(this);
               textureAtlasSprite2.handleResourceLocation(resourceLocation2, this.mipmapLevels + 1);
               textureAtlasSprite2.generateMipmaps(this.mipmapLevels);
               this.spriteSpecular = textureAtlasSprite2;
            } catch (IOException ioException2) {
               Config.warn("Error loading specular texture: " + string2);
               Config.warn(ioException2.getClass().getName() + ": " + ioException2.getMessage());
            }
         }
      }
   }

   public void loadSprite(BufferedImage[] bufferedImageArray, AnimationMetadataSection animationMetadataSection) throws IOException {
      this.resetSprite();
      int width = bufferedImageArray[0].getWidth();
      int height = bufferedImageArray[0].getHeight();
      this.width = width;
      this.height = height;
      int[][] nArrayArray = new int[bufferedImageArray.length][];

      for (int i = 0; i < bufferedImageArray.length; i++) {
         BufferedImage bufferedImage = bufferedImageArray[i];
         if (bufferedImage != null) {
            if (i > 0 && (bufferedImage.getWidth() != width >> i || bufferedImage.getHeight() != height >> i)) {
               throw new RuntimeException(
                  String.format(
                     "Unable to load miplevel: %d, image is size: %dx%d, expected %dx%d", i, bufferedImage.getWidth(), bufferedImage.getHeight(), width >> i, height >> i
                  )
               );
            }

            nArrayArray[i] = new int[bufferedImage.getWidth() * bufferedImage.getHeight()];
            bufferedImage.getRGB(0, 0, bufferedImage.getWidth(), bufferedImage.getHeight(), nArrayArray[i], 0, bufferedImage.getWidth());
         }
      }

      if (animationMetadataSection == null) {
         if (height != width) {
            throw new RuntimeException("broken aspect ratio and not an animation");
         }

         this.framesTextureData.add(nArrayArray);
      } else {
         int n3 = height / width;
         int n4 = width;
         int n5 = width;
         this.height = this.width;
         if (animationMetadataSection.getFrameCount() > 0) {
            for (int n : animationMetadataSection.getFrameIndexSet()) {
               if (n >= n3) {
                  throw new RuntimeException("invalid frameindex " + n);
               }

               this.allocateFrameTextureData(n);
               this.framesTextureData.set(n, getFrameTextureData(nArrayArray, n4, n5, n));
            }

            this.animationMetadata = animationMetadataSection;
         } else {
            ArrayList arrayList = Lists.newArrayList();

            for (int j = 0; j < n3; j++) {
               this.framesTextureData.add(getFrameTextureData(nArrayArray, n4, n5, j));
               arrayList.add(new AnimationFrame(j, -1));
            }

            this.animationMetadata = new AnimationMetadataSection(arrayList, this.width, this.height, animationMetadataSection.getFrameTime(), animationMetadataSection.isInterpolate());
         }
      }

      if (!this.isShadersSprite) {
         if (Shaders.shaderPackLoaded) {
            this.loadShadersSprites();
         }

         for (Object object : this.framesTextureData) {
            int[][] nArrayArray2 = (int[][])object;
            if (nArrayArray2 != null && !this.iconName.startsWith("minecraft:blocks/leaves_")) {
               for (int[] nArray : nArrayArray2) {
                  this.fixTransparentColor(nArray);
               }
            }
         }

         if (this.spriteSingle != null) {
            this.spriteSingle.loadSprite(bufferedImageArray, animationMetadataSection);
         }
      }
   }

   public float toSingleU(float f) {
      f -= this.baseU;
      float f2 = (float)this.sheetWidth / this.width;
      return f * f2;
   }

   public int getIconHeight() {
      return this.height;
   }

   private void allocateFrameTextureData(int n) {
      if (this.framesTextureData.size() <= n) {
         for (int i = this.framesTextureData.size(); i <= n; i++) {
            this.framesTextureData.add(null);
         }
      }

      if (this.spriteSingle != null) {
         this.spriteSingle.allocateFrameTextureData(n);
      }
   }

   public void handleResourceLocation(ResourceLocation resourceLocation, int n) throws IOException {
      IResource iResource = Config.getResource(resourceLocation);
      BufferedImage bufferedImage = TextureUtil.readBufferedImage(iResource.getInputStream());
      if (this.width != bufferedImage.getWidth()) {
         bufferedImage = TextureUtils.scaleImage(bufferedImage, this.width);
      }

      AnimationMetadataSection animationMetadataSection = iResource.getMetadata("animation");
      int[][] nArrayArray = new int[n][];
      nArrayArray[0] = new int[bufferedImage.getWidth() * bufferedImage.getHeight()];
      bufferedImage.getRGB(0, 0, bufferedImage.getWidth(), bufferedImage.getHeight(), nArrayArray[0], 0, bufferedImage.getWidth());
      if (animationMetadataSection == null) {
         this.framesTextureData.add(nArrayArray);
      } else {
         int n2 = bufferedImage.getHeight() / this.width;
         if (animationMetadataSection.getFrameCount() > 0) {
            for (int n3 : animationMetadataSection.getFrameIndexSet()) {
               if (n3 >= n2) {
                  throw new RuntimeException("invalid frameindex " + n3);
               }

               this.allocateFrameTextureData(n3);
               this.framesTextureData.set(n3, getFrameTextureData(nArrayArray, this.width, this.width, n3));
            }

            this.animationMetadata = animationMetadataSection;
         } else {
            ArrayList arrayList = Lists.newArrayList();

            for (int i = 0; i < n2; i++) {
               this.framesTextureData.add(getFrameTextureData(nArrayArray, this.width, this.width, i));
               arrayList.add(new AnimationFrame(i, -1));
            }

            this.animationMetadata = new AnimationMetadataSection(arrayList, this.width, this.height, animationMetadataSection.getFrameTime(), animationMetadataSection.isInterpolate());
         }
      }
   }

   public void clearFramesTextureData() {
      this.framesTextureData.clear();
      if (this.spriteSingle != null) {
         this.spriteSingle.clearFramesTextureData();
      }
   }

   private void updateAnimationInterpolated() {
      double d = 1.0 - (double)this.tickCounter / this.animationMetadata.getFrameTimeSingle(this.frameCounter);
      int n = this.animationMetadata.getFrameIndex(this.frameCounter);
      int n2 = this.animationMetadata.getFrameCount() == 0 ? this.framesTextureData.size() : this.animationMetadata.getFrameCount();
      int n3 = this.animationMetadata.getFrameIndex((this.frameCounter + 1) % n2);
      if (n != n3 && n3 >= 0 && n3 < this.framesTextureData.size()) {
         int[][] nArrayArray = (int[][])this.framesTextureData.get(n);
         int[][] nArrayArray2 = (int[][])this.framesTextureData.get(n3);
         if (this.interpolatedFrameData == null || this.interpolatedFrameData.length != nArrayArray.length) {
            this.interpolatedFrameData = new int[nArrayArray.length][];
         }

         for (int i = 0; i < nArrayArray.length; i++) {
            if (this.interpolatedFrameData[i] == null) {
               this.interpolatedFrameData[i] = new int[nArrayArray[i].length];
            }

            if (i < nArrayArray2.length && nArrayArray2[i].length == nArrayArray[i].length) {
               for (int j = 0; j < nArrayArray[i].length; j++) {
                  int n4 = nArrayArray[i][j];
                  int n5 = nArrayArray2[i][j];
                  int n6 = (int)(((n4 & 0xFF0000) >> 16) * d + ((n5 & 0xFF0000) >> 16) * (1.0 - d));
                  int n7 = (int)(((n4 & 0xFF00) >> 8) * d + ((n5 & 0xFF00) >> 8) * (1.0 - d));
                  int n8 = (int)((n4 & 0xFF) * d + (n5 & 0xFF) * (1.0 - d));
                  this.interpolatedFrameData[i][j] = n4 & 0xFF000000 | n6 << 16 | n7 << 8 | n8;
               }
            }
         }

         TextureUtil.uploadTextureMipmap(this.interpolatedFrameData, this.width, this.height, this.originX, this.originY, false, false);
      }
   }

   public int getFrameCount() {
      return this.framesTextureData.size();
   }

   public int getIconWidth() {
      return this.width;
   }

   public static TextureAtlasSprite makeAtlasSprite(ResourceLocation resourceLocation) {
      String string = resourceLocation.toString();
      return (TextureAtlasSprite)(locationNameClock.equals(string)
         ? new TextureClock(string)
         : (locationNameCompass.equals(string) ? new TextureCompass(string) : new TextureAtlasSprite(string)));
   }

   public double getSpriteU16(float f) {
      float f2 = this.maxU - this.minU;
      return (f - this.minU) / f2 * 16.0F;
   }

   private TextureAtlasSprite(TextureAtlasSprite textureAtlasSprite) {
      this.indexInMap = -1;
      this.glSpriteTextureId = -1;
      this.spriteSingle = null;
      this.isSpriteSingle = false;
      this.mipmapLevels = 0;
      this.spriteNormal = null;
      this.spriteSpecular = null;
      this.isShadersSprite = false;
      this.iconName = textureAtlasSprite.iconName;
      this.isSpriteSingle = true;
   }

   public float getMaxV() {
      return this.maxV;
   }

   public double getSpriteV16(float f) {
      float f2 = this.maxV - this.minV;
      return (f - this.minV) / f2 * 16.0F;
   }

   private static int[][] getFrameTextureData(int[][] nArrayArray, int n, int n2, int n3) {
      int[][] nArrayArray2 = new int[nArrayArray.length][];

      for (int i = 0; i < nArrayArray.length; i++) {
         int[] nArray = nArrayArray[i];
         if (nArray != null) {
            nArrayArray2[i] = new int[(n >> i) * (n2 >> i)];
            System.arraycopy(nArray, n3 * nArrayArray2[i].length, nArrayArray2[i], 0, nArrayArray2[i].length);
         }
      }

      return nArrayArray2;
   }

   public void initSprite(int n, int n2, int n3, int n4, boolean flag) {
      this.originX = n3;
      this.originY = n4;
      this.rotated = flag;
      float f = (float)(0.01F / n);
      float f2 = (float)(0.01F / n2);
      this.minU = n3 / (float)n + f;
      this.maxU = (n3 + this.width) / (float)n - f;
      this.minV = (float)n4 / n2 + f2;
      this.maxV = (float)(n4 + this.height) / n2 - f2;
      this.baseU = Math.min(this.minU, this.maxU);
      this.baseV = Math.min(this.minV, this.maxV);
      if (this.spriteSingle != null) {
         this.spriteSingle.initSprite(this.width, this.height, 0, 0, false);
      }

      if (this.spriteNormal != null) {
         this.spriteNormal.initSprite(n, n2, n3, n4, flag);
      }

      if (this.spriteSpecular != null) {
         this.spriteSpecular.initSprite(n, n2, n3, n4, flag);
      }
   }

   public float getMaxU() {
      return this.maxU;
   }

   // $VF: Irreducible bytecode was duplicated to produce valid code
   static {
      char[] cArray = "A`vmxa83\u001c\u001fo".toCharArray();
      int n = cArray.length;
      int n2 = 0;
      int n3 = 109;
      char[] cArray2 = cArray;
      int n4 = n;
      if (n <= 1) {
         char c = cArray[n2];
         byte b;
         switch (n2 % 7) {
            case 0:
               b = 111;
               break;
            case 1:
               b = 65;
               break;
            case 2:
               b = 68;
               break;
            case 3:
               b = 48;
               break;
            case 4:
               b = 37;
               break;
            case 5:
               b = 60;
               break;
            default:
               b = 101;
         }

         cArray[n2] = (char)(c ^ 109 ^ b);
         n2++;
      }

      while (n4 > n2) {
         char c2 = cArray2[n2];
         byte b2;
         switch (n2 % 7) {
            case 0:
               b2 = 111;
               break;
            case 1:
               b2 = 65;
               break;
            case 2:
               b2 = 68;
               break;
            case 3:
               b2 = 48;
               break;
            case 4:
               b2 = 37;
               break;
            case 5:
               b2 = 60;
               break;
            default:
               b2 = 101;
         }

         cArray2[n2] = (char)(c2 ^ n3 ^ b2);
         n2++;
      }

      String string = new String(cArray2).intern();
      int n5 = -1;
      TEXT = string;
      locationNameClock = "builtin/clock";
      locationNameCompass = "builtin/compass";
   }

   private void fixTransparentColor(int[] nArray) {
      if (nArray != null) {
         long l = 0L;
         long l2 = 0L;
         long l3 = 0L;
         long l4 = 0L;

         for (int n : nArray) {
            int n2 = n >> 24 & 0xFF;
            if (n2 >= 16) {
               int n3 = n >> 16 & 0xFF;
               int n4 = n >> 8 & 0xFF;
               int n5 = n & 0xFF;
               l += n3;
               l2 += n4;
               l3 += n5;
               l4++;
            }
         }

         if (l4 > 0L) {
            int n6 = (int)(l / l4);
            int n7 = (int)(l2 / l4);
            int n8 = (int)(l3 / l4);
            int n9 = n6 << 16 | n7 << 8 | n8;

            for (int i = 0; i < nArray.length; i++) {
               int n10 = nArray[i];
               int n11 = n10 >> 24 & 0xFF;
               if (n11 <= 16) {
                  nArray[i] = n9;
               }
            }
         }
      }
   }

   public float toSingleV(float f) {
      f -= this.baseV;
      float f2 = (float)this.sheetHeight / this.height;
      return f * f2;
   }

   public boolean hasAnimationMetadata() {
      return this.animationMetadata != null;
   }

   public static void setLocationNameCompass(String string) {
      locationNameCompass = string;
   }

   public void deleteSpriteTexture() {
      if (this.glSpriteTextureId >= 0) {
         GlStateManager.deleteTexture(this.glSpriteTextureId);
         this.glSpriteTextureId = -1;
      }
   }

   public int[][] getFrameTextureData(int n) {
      return (int[][])this.framesTextureData.get(n);
   }

   public TextureAtlasSprite(String iconName) {
      this.indexInMap = -1;
      this.glSpriteTextureId = -1;
      this.spriteSingle = null;
      this.isSpriteSingle = false;
      this.mipmapLevels = 0;
      this.spriteNormal = null;
      this.spriteSpecular = null;
      this.isShadersSprite = false;
      this.iconName = iconName;
      if (Config.isMultiTexture()) {
         this.spriteSingle = new TextureAtlasSprite(this);
      }
   }

   public void bindSpriteTexture() {
      if (this.glSpriteTextureId < 0) {
         this.glSpriteTextureId = GL11.glGenTextures();
         TextureUtil.allocateTextureImpl(this.glSpriteTextureId, this.mipmapLevels, this.width, this.height);
         TextureUtils.applyAnisotropicLevel();
      }

      GlStateManager.bindTexture(this.glSpriteTextureId);
   }

   public void setFramesTextureData(List list) {
      this.framesTextureData = list;
      if (this.spriteSingle != null) {
         this.spriteSingle.setFramesTextureData(list);
      }
   }

   public void generateMipmaps(int n) {
      ArrayList arrayList = Lists.newArrayList();

      for (int i = 0; i < this.framesTextureData.size(); i++) {
         int[][] nArrayArray = (int[][])this.framesTextureData.get(i);
         if (nArrayArray != null) {
            try {
               arrayList.add(TextureUtil.generateMipmapData(n, this.width, nArrayArray));
            } catch (Throwable throwable) {
               CrashReport crashReport = CrashReport.makeCrashReport(throwable, "Generating mipmaps for frame");
               CrashReportCategory crashReportCategory = crashReport.makeCategory("Frame being iterated");
               crashReportCategory.addCrashSection("Frame index", i);
               crashReportCategory.addCrashSectionCallable("Frame sizes", () -> {
                  StringBuilder stringBuilder = new StringBuilder();

                  for (int[] nArray : nArrayArray) {
                     if (stringBuilder.length() > 0) {
                        stringBuilder.append(", ");
                     }

                     stringBuilder.append(nArray == null ? "null" : nArray.length);
                  }

                  return stringBuilder.toString();
               });
               throw new ReportedException(crashReport);
            }
         }
      }

      this.setFramesTextureData(arrayList);
      if (this.spriteSingle != null) {
         this.spriteSingle.generateMipmaps(n);
      }
   }

   public float getInterpolatedV(double d) {
      float f = this.maxV - this.minV;
      return this.minV + f * ((float)d / 16.0F);
   }

   public void setIndexInMap(int n) {
      this.indexInMap = n;
   }

   public float getInterpolatedU(double d) {
      float f = this.maxU - this.minU;
      return this.minU + f * (float)d / 16.0F;
   }
}
