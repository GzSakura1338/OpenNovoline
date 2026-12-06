package net.minecraft.client.renderer.texture;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.awt.Dimension;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import java.util.Map.Entry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.StitcherException;
import net.minecraft.client.resources.IResource;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.data.AnimationMetadataSection;
import net.minecraft.client.resources.data.TextureMetadataSection;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.src.Config;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ReportedException;
import net.minecraft.util.ResourceLocation;
import net.optifine.ConnectedTextures;
import net.optifine.reflect.Reflector;
import net.optifine.shaders.Shaders;
import net.optifine.shaders.ShadersTex;
import net.optifine.util.TextureUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class TextureMap extends AbstractTexture implements ITickableTextureObject {
   private static final Logger logger = LogManager.getLogger();
   private static final boolean ENABLE_SKIP = Boolean.parseBoolean(System.getProperty("fml.skipFirstTextureLoad", "true"));
   public static final ResourceLocation LOCATION_MISSING_TEXTURE = new ResourceLocation("missingno");
   public static final ResourceLocation locationBlocksTexture = new ResourceLocation("textures/atlas/blocks.png");
   private final IIconCreator iconCreator;
   private final TextureAtlasSprite missingImage;
   public int atlasWidth;
   private final int iconGridSize;
   private int mipmapLevels;
   private final Map<String, TextureAtlasSprite> mapUploadedSprites;
   private final String basePath;
   public int atlasHeight;
   private int intValue;
   private final List<TextureAtlasSprite> listAnimatedSprites;
   private TextureAtlasSprite[] iconGrid = null;
   private double iconGridSizeU;
   private final Map<String, TextureAtlasSprite> mapRegisteredSprites;
   private double iconGridSizeV;
   private int iconGridCountX;
   private int iconGridCountY;

   private boolean isAbsoluteLocation(ResourceLocation resourceLocation) {
      String resourcePath = resourceLocation.getResourcePath();
      return this.isAbsoluteLocationPath(resourcePath);
   }

   public TextureAtlasSprite getSpriteSafe(String string) {
      ResourceLocation resourceLocation = new ResourceLocation(string);
      return (TextureAtlasSprite)this.mapRegisteredSprites.get(resourceLocation.toString());
   }

   private void updateIconGrid(int n, int n2) {
      this.iconGridCountX = -1;
      this.iconGridCountY = -1;
      this.iconGrid = null;
      if (this.iconGridSize > 0) {
         this.iconGridCountX = n / this.iconGridSize;
         this.iconGridCountY = n2 / this.iconGridSize;
         this.iconGrid = new TextureAtlasSprite[this.iconGridCountX * this.iconGridCountY];
         this.iconGridSizeU = 1.0 / this.iconGridCountX;
         this.iconGridSizeV = 1.0 / this.iconGridCountY;

         for (Object object : this.mapUploadedSprites.values()) {
            TextureAtlasSprite textureAtlasSprite = (TextureAtlasSprite)object;
            double d = 0.5 / n;
            double d2 = 0.5 / n2;
            double d3 = Math.min(textureAtlasSprite.getMinU(), textureAtlasSprite.getMaxU()) + d;
            double d4 = Math.min(textureAtlasSprite.getMinV(), textureAtlasSprite.getMaxV()) + d2;
            double d5 = Math.max(textureAtlasSprite.getMinU(), textureAtlasSprite.getMaxU()) - d;
            double d6 = Math.max(textureAtlasSprite.getMinV(), textureAtlasSprite.getMaxV()) - d2;
            int n3 = (int)(d3 / this.iconGridSizeU);
            int n4 = (int)(d4 / this.iconGridSizeV);
            int n5 = (int)(d5 / this.iconGridSizeU);
            int n6 = (int)(d6 / this.iconGridSizeV);

            for (int i = n3; i <= n5; i++) {
               if (i >= 0 && i < this.iconGridCountX) {
                  for (int j = n4; j <= n6; j++) {
                     if (j >= 0 && j < this.iconGridCountX) {
                        int n7 = j * this.iconGridCountX + i;
                        this.iconGrid[n7] = textureAtlasSprite;
                     } else {
                        Config.warn("Invalid grid V: " + j + ", icon: " + textureAtlasSprite.getIconName());
                     }
                  }
               } else {
                  Config.warn("Invalid grid U: " + i + ", icon: " + textureAtlasSprite.getIconName());
               }
            }
         }
      }
   }

   public TextureMap(String basePath, boolean flag) {
      this(basePath, null, flag);
   }

   private int detectMaxMipmapLevel(Map map, IResourceManager iResourceManager) {
      int n = this.detectMinimumSpriteSize(map, iResourceManager, 20);
      if (n < 16) {
         n = 16;
      }

      n = MathHelper.roundUpToPowerOfTwo(n);
      if (n > 16) {
         Config.handleText("Sprite size: " + n);
      }

      int n2 = MathHelper.calculateLogBaseTwo(n);
      if (n2 < 4) {
         n2 = 4;
      }

      return n2;
   }

   public void setMipmapLevels(int n) {
      this.mipmapLevels = n;
   }

   public void loadSprites(IResourceManager iResourceManager, IIconCreator iIconCreator) {
      this.mapRegisteredSprites.clear();
      this.intValue = 0;
      iIconCreator.registerSprites(this);
      if (this.mipmapLevels >= 4) {
         this.mipmapLevels = this.detectMaxMipmapLevel(this.mapRegisteredSprites, iResourceManager);
         Config.handleText("Mipmap levels: " + this.mipmapLevels);
      }

      this.initMissingImage();
      this.deleteGlTexture();
      this.loadTextureAtlas(iResourceManager);
   }

   public boolean setTextureEntry(TextureAtlasSprite textureAtlasSprite) {
      return this.setTextureEntry(textureAtlasSprite.getIconName(), textureAtlasSprite);
   }

   public String getBasePath() {
      return this.basePath;
   }

   public TextureAtlasSprite getIconByUV(double d, double d2) {
      if (this.iconGrid == null) {
         return null;
      } else {
         int n = (int)(d / this.iconGridSizeU);
         int n2 = (int)(d2 / this.iconGridSizeV);
         int n3 = n2 * this.iconGridCountX + n;
         return n3 >= 0 && n3 <= this.iconGrid.length ? this.iconGrid[n3] : null;
      }
   }

   private boolean isAbsoluteLocationPath(String string) {
      String string2 = string.toLowerCase();
      return string2.startsWith("mcpatcher/") || string2.startsWith("optifine/");
   }

   public boolean setTextureEntry(String string, TextureAtlasSprite textureAtlasSprite) {
      if (!this.mapRegisteredSprites.containsKey(string)) {
         this.mapRegisteredSprites.put(string, textureAtlasSprite);
         if (textureAtlasSprite.getIndexInMap() < 0) {
            textureAtlasSprite.setIndexInMap(this.intValue++);
         }

         return true;
      } else {
         return false;
      }
   }

   public TextureAtlasSprite getAtlasSprite(String string) {
      TextureAtlasSprite textureAtlasSprite = (TextureAtlasSprite)this.mapUploadedSprites.get(string);
      if (textureAtlasSprite == null) {
         textureAtlasSprite = this.missingImage;
      }

      return textureAtlasSprite;
   }

   public boolean isTextureBound() {
      int boundTexture = GlStateManager.getBoundTexture();
      int glTextureId = this.getGlTextureId();
      return boundTexture == glTextureId;
   }

   private boolean isTerrainAnimationActive(TextureAtlasSprite textureAtlasSprite) {
      return textureAtlasSprite == TextureUtils.iconWaterStill || textureAtlasSprite == TextureUtils.iconWaterFlow
         ? Config.isAnimatedWater()
         : (
            textureAtlasSprite == TextureUtils.iconLavaStill || textureAtlasSprite == TextureUtils.iconLavaFlow
               ? Config.isAnimatedLava()
               : (
                  textureAtlasSprite == TextureUtils.iconFireLayer0 || textureAtlasSprite == TextureUtils.iconFireLayer1
                     ? Config.isAnimatedFire()
                     : (
                        textureAtlasSprite == TextureUtils.iconPortal
                           ? Config.isAnimatedPortal()
                           : textureAtlasSprite == TextureUtils.iconClock || textureAtlasSprite == TextureUtils.iconCompass || Config.isAnimatedTerrain()
                     )
               )
         );
   }

   public void updateAnimations() {
      if (Shaders.shaderPackLoaded) {
         ShadersTex.multiTexID2 = this.getMultiTexID();
      }

      boolean flag = false;
      boolean flag2 = false;
      GlStateManager.bindTexture(this.getGlTextureId());

      for (Object object : this.listAnimatedSprites) {
         TextureAtlasSprite textureAtlasSprite = (TextureAtlasSprite)object;
         if (this.isTerrainAnimationActive(textureAtlasSprite)) {
            textureAtlasSprite.updateAnimation();
            if (textureAtlasSprite.spriteNormal != null) {
               flag = true;
            }

            if (textureAtlasSprite.spriteSpecular != null) {
               flag2 = true;
            }
         }
      }

      if (Config.isMultiTexture()) {
         for (Object object2 : this.listAnimatedSprites) {
            TextureAtlasSprite textureAtlasSprite2 = (TextureAtlasSprite)object2;
            if (this.isTerrainAnimationActive(textureAtlasSprite2)) {
               TextureAtlasSprite textureAtlasSprite3 = textureAtlasSprite2.spriteSingle;
               if (textureAtlasSprite3 != null) {
                  if (textureAtlasSprite2 == TextureUtils.iconClock || textureAtlasSprite2 == TextureUtils.iconCompass) {
                     textureAtlasSprite3.frameCounter = textureAtlasSprite2.frameCounter;
                  }

                  textureAtlasSprite2.bindSpriteTexture();
                  textureAtlasSprite3.updateAnimation();
               }
            }
         }

         GlStateManager.bindTexture(this.getGlTextureId());
      }

      if (Shaders.shaderPackLoaded) {
         if (flag) {
            GlStateManager.bindTexture(this.getMultiTexID().norm);

            for (Object object3 : this.listAnimatedSprites) {
               TextureAtlasSprite textureAtlasSprite4 = (TextureAtlasSprite)object3;
               if (textureAtlasSprite4.spriteNormal != null && this.isTerrainAnimationActive(textureAtlasSprite4)) {
                  if (textureAtlasSprite4 == TextureUtils.iconClock || textureAtlasSprite4 == TextureUtils.iconCompass) {
                     textureAtlasSprite4.spriteNormal.frameCounter = textureAtlasSprite4.frameCounter;
                  }

                  textureAtlasSprite4.spriteNormal.updateAnimation();
               }
            }
         }

         if (flag2) {
            GlStateManager.bindTexture(this.getMultiTexID().spec);

            for (Object object4 : this.listAnimatedSprites) {
               TextureAtlasSprite textureAtlasSprite5 = (TextureAtlasSprite)object4;
               if (textureAtlasSprite5.spriteSpecular != null && this.isTerrainAnimationActive(textureAtlasSprite5)) {
                  if (textureAtlasSprite5 == TextureUtils.iconClock || textureAtlasSprite5 == TextureUtils.iconCompass) {
                     textureAtlasSprite5.spriteNormal.frameCounter = textureAtlasSprite5.frameCounter;
                  }

                  textureAtlasSprite5.spriteSpecular.updateAnimation();
               }
            }
         }

         if (flag || flag2) {
            GlStateManager.bindTexture(this.getGlTextureId());
         }
      }

      if (Shaders.shaderPackLoaded) {
         ShadersTex.multiTexID2 = null;
      }
   }

   public void loadTextureAtlas(IResourceManager iResourceManager) {
      Config.handleText("Multitexture: " + Config.isMultiTexture());
      if (Config.isMultiTexture()) {
         for (Object object : this.mapUploadedSprites.values()) {
            ((TextureAtlasSprite)object).deleteSpriteTexture();
         }
      }

      ConnectedTextures.updateIcons(this);
      int glMaximumTextureSize = Minecraft.getGLMaximumTextureSize();
      Stitcher stitcher = new Stitcher(glMaximumTextureSize, glMaximumTextureSize, true, 0, this.mipmapLevels);
      this.mapUploadedSprites.clear();
      this.listAnimatedSprites.clear();
      int n2 = Integer.MAX_VALUE;
      Reflector.handleReflectorMethod(Reflector.reflectorMethod66, this);
      int minSpriteSize = this.getMinSpriteSize();
      int n4 = 1 << this.mipmapLevels;

      for (Object object2 : this.mapRegisteredSprites.entrySet()) {
         TextureAtlasSprite textureAtlasSprite = (TextureAtlasSprite)((Entry)object2).getValue();
         ResourceLocation resourceLocation = new ResourceLocation(textureAtlasSprite.getIconName());
         ResourceLocation resourceLocation2 = this.completeResourceLocation(resourceLocation, 0);
         if (!textureAtlasSprite.hasCustomLoader(iResourceManager, resourceLocation)) {
            try {
               IResource iResource = iResourceManager.getResource(resourceLocation2);
               BufferedImage[] bufferedImageArray = new BufferedImage[1 + this.mipmapLevels];
               bufferedImageArray[0] = TextureUtil.readBufferedImage(iResource.getInputStream());
               if (this.mipmapLevels > 0) {
                  int n5 = bufferedImageArray[0].getWidth();
                  bufferedImageArray[0] = TextureUtils.createBufferedImage(bufferedImageArray[0], minSpriteSize);
                  int width = bufferedImageArray[0].getWidth();
                  if (!TextureUtils.isPowerOfTwo(n5)) {
                     Config.handleText("Scaled non power of 2: " + textureAtlasSprite.getIconName() + ", " + n5 + " -> " + width);
                  }
               }

               TextureMetadataSection textureMetadataSection = iResource.getMetadata("texture");
               if (textureMetadataSection != null) {
                  List listMipmaps = textureMetadataSection.getListMipmaps();
                  if (!listMipmaps.isEmpty()) {
                     int n7 = bufferedImageArray[0].getWidth();
                     int height = bufferedImageArray[0].getHeight();
                     if (MathHelper.roundUpToPowerOfTwo(n7) != n7 || MathHelper.roundUpToPowerOfTwo(height) != height) {
                        throw new RuntimeException("Unable to load extra miplevels, source-texture is not power of two");
                     }
                  }

                  for (Object object3 : listMipmaps) {
                     int n9 = (Integer)object3;
                     if (n9 > 0 && n9 < bufferedImageArray.length - 1 && bufferedImageArray[n9] == null) {
                        ResourceLocation resourceLocation3 = this.completeResourceLocation(resourceLocation, n9);

                        try {
                           bufferedImageArray[n9] = TextureUtil.readBufferedImage(iResourceManager.getResource(resourceLocation3).getInputStream());
                        } catch (IOException ioException) {
                           logger.error("Unable to load mip-level {} from: {}", n9, resourceLocation3, ioException);
                        }
                     }
                  }
               }

               AnimationMetadataSection animationMetadataSection = iResource.getMetadata("animation");
               textureAtlasSprite.loadSprite(bufferedImageArray, animationMetadataSection);
            } catch (RuntimeException runtimeException) {
               logger.error("Unable to parse metadata from " + resourceLocation2, runtimeException);
               continue;
            } catch (IOException ioException2) {
               logger.error("Using missing texture, unable to load " + resourceLocation2 + ", " + ioException2.getClass().getName());
               continue;
            }

            n2 = Math.min(n2, Math.min(textureAtlasSprite.getIconWidth(), textureAtlasSprite.getIconHeight()));
            int n10 = Math.min(Integer.lowestOneBit(textureAtlasSprite.getIconWidth()), Integer.lowestOneBit(textureAtlasSprite.getIconHeight()));
            if (n10 < n4) {
               logger.warn(
                  "Texture {} with size {}x{} limits mip level from {} to {}",
                  resourceLocation2,
                  textureAtlasSprite.getIconWidth(),
                  textureAtlasSprite.getIconHeight(),
                  MathHelper.calculateLogBaseTwo(n4),
                  MathHelper.calculateLogBaseTwo(n10)
               );
               n4 = n10;
            }

            stitcher.addSprite(textureAtlasSprite);
         } else if (!textureAtlasSprite.load(iResourceManager, resourceLocation)) {
            n2 = Math.min(n2, Math.min(textureAtlasSprite.getIconWidth(), textureAtlasSprite.getIconHeight()));
            stitcher.addSprite(textureAtlasSprite);
         }
      }

      int n11 = Math.min(n2, n4);
      int n = MathHelper.calculateLogBaseTwo(n11);
      if (n < 0) {
         n = 0;
      }

      if (n < this.mipmapLevels) {
         logger.info("{}: dropping miplevel from {} to {}, because of minimum power of two: {}", this.basePath, this.mipmapLevels, n, n11);
         this.mipmapLevels = n;
      }

      for (Object object4 : this.mapRegisteredSprites.values()) {
         TextureAtlasSprite textureAtlasSprite2 = (TextureAtlasSprite)object4;

         try {
            textureAtlasSprite2.generateMipmaps(this.mipmapLevels);
         } catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.makeCrashReport(throwable, "Applying mipmap");
            CrashReportCategory crashReportCategory = crashReport.makeCategory("Sprite being mipmapped");
            crashReportCategory.addCrashSectionCallable("Sprite name", textureAtlasSprite2::getIconName);
            crashReportCategory.addCrashSectionCallable("Sprite size", () -> textureAtlasSprite2.getIconWidth() + " x " + textureAtlasSprite2.getIconHeight());
            crashReportCategory.addCrashSectionCallable("Sprite frames", () -> textureAtlasSprite2.getFrameCount() + " frames");
            crashReportCategory.addCrashSection("Mipmap levels", this.mipmapLevels);
            throw new ReportedException(crashReport);
         }
      }

      this.missingImage.generateMipmaps(this.mipmapLevels);
      stitcher.addSprite(this.missingImage);

      try {
         stitcher.doStitch();
      } catch (StitcherException stitcherException) {
         throw stitcherException;
      }

      logger.info("Created: {}x{} {}-atlas", stitcher.getCurrentWidth(), stitcher.getCurrentHeight(), this.basePath);
      TextureUtil.allocateTextureImpl(this.getGlTextureId(), this.mipmapLevels, stitcher.getCurrentWidth(), stitcher.getCurrentHeight());
      HashMap hashMap = Maps.newHashMap(this.mapRegisteredSprites);

      for (Object object5 : stitcher.getStichSlots()) {
         TextureAtlasSprite textureAtlasSprite3 = (TextureAtlasSprite)object5;
         String iconName = textureAtlasSprite3.getIconName();
         hashMap.remove(iconName);
         this.mapUploadedSprites.put(iconName, textureAtlasSprite3);

         try {
            TextureUtil.uploadTextureMipmap(
               textureAtlasSprite3.getFrameTextureData(0), textureAtlasSprite3.getIconWidth(), textureAtlasSprite3.getIconHeight(), textureAtlasSprite3.getOriginX(), textureAtlasSprite3.getOriginY(), false, false
            );
         } catch (Throwable throwable2) {
            CrashReport crashReport2 = CrashReport.makeCrashReport(throwable2, "Stitching texture atlas");
            CrashReportCategory crashReportCategory2 = crashReport2.makeCategory("Texture being stitched together");
            crashReportCategory2.addCrashSection("Atlas path", this.basePath);
            crashReportCategory2.addCrashSection("Sprite", textureAtlasSprite3);
            throw new ReportedException(crashReport2);
         }

         if (textureAtlasSprite3.hasAnimationMetadata()) {
            this.listAnimatedSprites.add(textureAtlasSprite3);
         }
      }

      for (Object object6 : hashMap.values()) {
         ((TextureAtlasSprite)object6).copyFrom(this.missingImage);
      }

      if (Config.isMultiTexture()) {
         int currentWidth = stitcher.getCurrentWidth();
         int currentHeight = stitcher.getCurrentHeight();

         for (Object object7 : stitcher.getStichSlots()) {
            TextureAtlasSprite textureAtlasSprite4 = (TextureAtlasSprite)object7;
            textureAtlasSprite4.sheetWidth = currentWidth;
            textureAtlasSprite4.sheetHeight = currentHeight;
            textureAtlasSprite4.mipmapLevels = this.mipmapLevels;
            TextureAtlasSprite textureAtlasSprite5 = textureAtlasSprite4.spriteSingle;
            if (textureAtlasSprite5 != null) {
               textureAtlasSprite5.sheetWidth = currentWidth;
               textureAtlasSprite5.sheetHeight = currentHeight;
               textureAtlasSprite5.mipmapLevels = this.mipmapLevels;
               textureAtlasSprite4.bindSpriteTexture();
               TextureUtil.uploadTextureMipmap(
                  textureAtlasSprite5.getFrameTextureData(0), textureAtlasSprite5.getIconWidth(), textureAtlasSprite5.getIconHeight(), textureAtlasSprite5.getOriginX(), textureAtlasSprite5.getOriginY(), false, true
               );
            }
         }

         Config.getMinecraft().getTextureManager().bindTexture(locationBlocksTexture);
      }

      Reflector.handleReflectorMethod(Reflector.reflectorMethod67, this);
      if (Objects.equals(System.getProperty("saveTextureMap"), "true")) {
         TextureUtil.handleText(this.basePath.replaceAll("/", "_"), this.getGlTextureId(), this.mipmapLevels, stitcher.getCurrentWidth(), stitcher.getCurrentHeight());
      }
   }

   public int getCountRegisteredSprites() {
      return this.intValue;
   }

   public TextureMap(String basePath, IIconCreator iconCreator) {
      this(basePath, iconCreator, false);
   }

   public ResourceLocation completeResourceLocation(ResourceLocation resourceLocation, int n) {
      return this.isAbsoluteLocation(resourceLocation)
         ? (
            n == 0
               ? new ResourceLocation(resourceLocation.getResourceDomain(), resourceLocation.getResourcePath() + ".png")
               : new ResourceLocation(resourceLocation.getResourceDomain(), resourceLocation.getResourcePath() + "mipmap" + n + ".png")
         )
         : (
            n == 0
               ? new ResourceLocation(resourceLocation.getResourceDomain(), String.format("%s/%s%s", this.basePath, resourceLocation.getResourcePath(), ".png"))
               : new ResourceLocation(resourceLocation.getResourceDomain(), String.format("%s/mipmaps/%s.%d%s", this.basePath, resourceLocation.getResourcePath(), n, ".png"))
         );
   }

   private int getMinSpriteSize() {
      int n = 1 << this.mipmapLevels;
      if (n < 8) {
         n = 8;
      }

      return n;
   }

   public TextureAtlasSprite registerSprite(ResourceLocation resourceLocation) {
      if (resourceLocation == null) {
         throw new IllegalArgumentException("Location cannot be null!");
      } else {
         TextureAtlasSprite textureAtlasSprite = (TextureAtlasSprite)this.mapRegisteredSprites.get(resourceLocation.toString());
         if (textureAtlasSprite == null) {
            textureAtlasSprite = TextureAtlasSprite.makeAtlasSprite(resourceLocation);
            this.mapRegisteredSprites.put(resourceLocation.toString(), textureAtlasSprite);
            if (textureAtlasSprite.getIndexInMap() < 0) {
               textureAtlasSprite.setIndexInMap(this.intValue++);
            }
         }

         return textureAtlasSprite;
      }
   }

   public TextureMap(String basePath, IIconCreator iconCreator, boolean flag) {
      this.iconGridSize = -1;
      this.iconGridCountX = -1;
      this.iconGridCountY = -1;
      this.iconGridSizeU = -1.0;
      this.iconGridSizeV = -1.0;
      this.intValue = 0;
      this.atlasWidth = 0;
      this.atlasHeight = 0;
      this.listAnimatedSprites = Lists.<TextureAtlasSprite>newArrayList();
      this.mapRegisteredSprites = Maps.<String, TextureAtlasSprite>newHashMap();
      this.mapUploadedSprites = Maps.<String, TextureAtlasSprite>newHashMap();
      this.missingImage = new TextureAtlasSprite("missingno");
      this.basePath = basePath;
      this.iconCreator = iconCreator;
   }

   @Override
   public void loadTexture(IResourceManager iResourceManager) throws IOException {
      ShadersTex.iResourceManager = iResourceManager;
      if (this.iconCreator != null) {
         this.loadSprites(iResourceManager, this.iconCreator);
      }
   }

   public int getMipmapLevels() {
      return this.mipmapLevels;
   }

   private void initMissingImage() {
      int minSpriteSize = this.getMinSpriteSize();
      int[] nArray = this.getMissingImageData(minSpriteSize);
      this.missingImage.setIconWidth(minSpriteSize);
      this.missingImage.setIconHeight(minSpriteSize);
      int[][] nArrayArray = new int[this.mipmapLevels + 1][];
      nArrayArray[0] = nArray;
      this.missingImage.setFramesTextureData(Lists.<int[][]>newArrayList(nArrayArray));
      this.missingImage.setIndexInMap(this.intValue++);
   }

   private int detectMinimumSpriteSize(Map map, IResourceManager iResourceManager, int n) {
      HashMap hashMap = new HashMap();

      for (Object object : map.entrySet()) {
         TextureAtlasSprite textureAtlasSprite = (TextureAtlasSprite)((Entry)object).getValue();
         ResourceLocation resourceLocation = new ResourceLocation(textureAtlasSprite.getIconName());
         ResourceLocation resourceLocation2 = this.completeResourceLocation(resourceLocation, 0);
         if (!textureAtlasSprite.hasCustomLoader(iResourceManager, resourceLocation)) {
            try {
               IResource iResource = iResourceManager.getResource(resourceLocation2);
               if (iResource != null) {
                  InputStream inputStream = iResource.getInputStream();
                  if (inputStream != null) {
                     Dimension dimension = TextureUtils.getImageSize(inputStream, "png");
                     if (dimension != null) {
                        int n2 = dimension.width;
                        int n3 = MathHelper.roundUpToPowerOfTwo(n2);
                        if (!hashMap.containsKey(n3)) {
                           hashMap.put(n3, 1);
                        } else {
                           int n4 = (Integer)hashMap.get(n3);
                           hashMap.put(n3, n4 + 1);
                        }
                     }
                  }
               }
            } catch (Exception exception) {
            }
         }
      }

      int n5 = 0;
      Set set = hashMap.keySet();
      TreeSet treeSet = new TreeSet(set);

      for (int n6 : (Iterable<Integer>) (treeSet)) {
         int n7 = (Integer)hashMap.get(n6);
         n5 += n7;
      }

      int n8 = 16;
      int n9 = 0;
      int n10 = n5 * n / 100;

      for (Object object2 : treeSet) {
         int n11 = (Integer)object2;
         int n12 = (Integer)hashMap.get(n11);
         n9 += n12;
         if (n11 > n8) {
            n8 = n11;
         }

         if (n9 > n10) {
            return n8;
         }
      }

      return n8;
   }

   public TextureAtlasSprite getTextureExtry(String string) {
      ResourceLocation resourceLocation = new ResourceLocation(string);
      return (TextureAtlasSprite)this.mapRegisteredSprites.get(resourceLocation.toString());
   }

   private int[] getMissingImageData(int n) {
      BufferedImage bufferedImage = new BufferedImage(16, 16, 2);
      bufferedImage.setRGB(0, 0, 16, 16, TextureUtil.missingTextureData, 0, 16);
      BufferedImage bufferedImage2 = TextureUtils.createBufferedImage(bufferedImage, n);
      int[] nArray = new int[n * n];
      bufferedImage2.getRGB(0, 0, n, n, nArray, 0, n);
      return nArray;
   }

   public TextureMap(String basePath) {
      this(basePath, null);
   }

   @Override
   public void tick() {
      this.updateAnimations();
   }

   public TextureAtlasSprite getMissingSprite() {
      return this.missingImage;
   }
}
