package net.optifine.util;

import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.awt.image.ImageObserver;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.IntBuffer;
import java.util.Iterator;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.texture.ITextureObject;
import net.minecraft.client.renderer.texture.ITickableTextureObject;
import net.minecraft.client.renderer.texture.SimpleTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.resources.IReloadableResourceManager;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.IResourceManagerReloadListener;
import net.minecraft.src.Config;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.optifine.BetterGrass;
import net.optifine.BetterSnow;
import net.optifine.CustomColors;
import net.optifine.CustomItems;
import net.optifine.CustomSky;
import net.optifine.Lang;
import net.optifine.NaturalTextures;
import net.optifine.RandomEntities;
import net.optifine.SmartLeaves;
import net.optifine.TextureAnimations;
import net.optifine.shaders.MultiTexID;
import net.optifine.shaders.Shaders;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GLContext;

public class TextureUtils {
   private static IntBuffer staticBuffer = ByteBuffer.allocateDirect(256 << 2).order(ByteOrder.nativeOrder()).asIntBuffer();
   public static TextureAtlasSprite iconCompass;
   public static TextureAtlasSprite iconGrassTop;
   public static TextureAtlasSprite iconLavaFlow;
   public static TextureAtlasSprite iconWaterStill;
   public static TextureAtlasSprite iconMyceliumTop;
   public static TextureAtlasSprite iconFireLayer0;
   public static TextureAtlasSprite iconGrassSide;
   public static TextureAtlasSprite iconWaterFlow;
   public static TextureAtlasSprite iconFireLayer1;
   public static TextureAtlasSprite iconPortal;
   public static TextureAtlasSprite iconGlass;
   public static TextureAtlasSprite iconGrassSideOverlay;
   public static TextureAtlasSprite iconGlassPaneTop;
   public static TextureAtlasSprite iconGrassSideSnowed;
   public static TextureAtlasSprite iconSnow;
   public static TextureAtlasSprite iconMyceliumSide;
   public static TextureAtlasSprite iconClock;
   public static TextureAtlasSprite iconLavaStill;

   public static ITextureObject getTexture(ResourceLocation resourceLocation) {
      ITextureObject iTextureObject = Config.getTextureManager().getTexture(resourceLocation);
      if (iTextureObject != null) {
         return iTextureObject;
      } else if (!Config.hasResource(resourceLocation)) {
         return null;
      } else {
         SimpleTexture simpleTexture = new SimpleTexture(resourceLocation);
         Config.getTextureManager().loadTexture(resourceLocation, simpleTexture);
         return simpleTexture;
      }
   }

   public static void registerResourceListener() {
      IResourceManager resourceManager = Config.getResourceManager();
      if (resourceManager instanceof IReloadableResourceManager) {
         IReloadableResourceManager iReloadableResourceManager = (IReloadableResourceManager)resourceManager;
         IResourceManagerReloadListener iResourceManagerReloadListener = new IResourceManagerReloadListener() {
            @Override
            public void onResourceManagerReload(IResourceManager iResourceManager) {
               TextureUtils.resourcesReloaded(iResourceManager);
            }
         };
         iReloadableResourceManager.registerReloadListener(iResourceManagerReloadListener);
      }

      ITickableTextureObject iTickableTextureObject = new ITickableTextureObject() {
         @Override
         public void tick() {
            TextureAnimations.run();
         }

         @Override
         public int getGlTextureId() {
            return 0;
         }

         @Override
         public void restoreLastBlurMipmap() {
         }

         @Override
         public MultiTexID getMultiTexID() {
            return null;
         }

         @Override
         public void setBlurMipmap(boolean flag, boolean flag2) {
         }

         @Override
         public void loadTexture(IResourceManager iResourceManager3) throws IOException {
         }
      };
      ResourceLocation resourceLocation = new ResourceLocation("optifine/TickableTextures");
      Config.getTextureManager().loadTickableTexture(resourceLocation, iTickableTextureObject);
   }

   public static void update() {
      TextureMap textureMapBlocks = Minecraft.getMinecraft().getTextureMapBlocks();
      if (textureMapBlocks != null) {
         String string = "minecraft:blocks/";
         iconGrassTop = textureMapBlocks.getSpriteSafe(string + "grass_top");
         iconGrassSide = textureMapBlocks.getSpriteSafe(string + "grass_side");
         iconGrassSideOverlay = textureMapBlocks.getSpriteSafe(string + "grass_side_overlay");
         iconSnow = textureMapBlocks.getSpriteSafe(string + "snow");
         iconGrassSideSnowed = textureMapBlocks.getSpriteSafe(string + "grass_side_snowed");
         iconMyceliumSide = textureMapBlocks.getSpriteSafe(string + "mycelium_side");
         iconMyceliumTop = textureMapBlocks.getSpriteSafe(string + "mycelium_top");
         iconWaterStill = textureMapBlocks.getSpriteSafe(string + "water_still");
         iconWaterFlow = textureMapBlocks.getSpriteSafe(string + "water_flow");
         iconLavaStill = textureMapBlocks.getSpriteSafe(string + "lava_still");
         iconLavaFlow = textureMapBlocks.getSpriteSafe(string + "lava_flow");
         iconFireLayer0 = textureMapBlocks.getSpriteSafe(string + "fire_layer_0");
         iconFireLayer1 = textureMapBlocks.getSpriteSafe(string + "fire_layer_1");
         iconPortal = textureMapBlocks.getSpriteSafe(string + "portal");
         iconGlass = textureMapBlocks.getSpriteSafe(string + "glass");
         iconGlassPaneTop = textureMapBlocks.getSpriteSafe(string + "glass_pane_top");
         String string2 = "minecraft:items/";
         iconCompass = textureMapBlocks.getSpriteSafe(string2 + "compass");
         iconClock = textureMapBlocks.getSpriteSafe(string2 + "clock");
      }
   }

   public static void dbgMipmaps(TextureAtlasSprite textureAtlasSprite) {
      int[][] nArrayArray = textureAtlasSprite.getFrameTextureData(0);

      for (int i = 0; i < nArrayArray.length; i++) {
         int[] nArray = nArrayArray[i];
         if (nArray == null) {
            Config.handleText("" + i + ": " + nArray);
         } else {
            Config.handleText("" + i + ": " + nArray.length);
         }
      }
   }

   public static int calculateNumber(int n) {
      int n2 = 1;

      while (n2 < n) {
         n2 *= 2;
      }

      return n2;
   }

   public static BufferedImage createBufferedImage(BufferedImage bufferedImage, int n) {
      if (bufferedImage == null) {
         return bufferedImage;
      } else {
         int width = bufferedImage.getWidth();
         int height = bufferedImage.getHeight();
         int n4 = Math.max(width, n);
         n4 = MathHelper.roundUpToPowerOfTwo(n4);
         if (n4 == width) {
            return bufferedImage;
         } else {
            int n5 = height * n4 / width;
            BufferedImage bufferedImage2 = new BufferedImage(n4, n5, 2);
            Graphics2D graphics2D = bufferedImage2.createGraphics();
            Object object = RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR;
            if (n4 % width != 0) {
               object = RenderingHints.VALUE_INTERPOLATION_BILINEAR;
            }

            graphics2D.setRenderingHint(RenderingHints.KEY_INTERPOLATION, object);
            graphics2D.drawImage(bufferedImage, 0, 0, n4, n5, (ImageObserver)null);
            return bufferedImage2;
         }
      }
   }

   public static int calculateNumber2(int n) {
      int n2 = 1;

      for (int i = 0; i < n; i++) {
         n2 *= 2;
      }

      return n2;
   }

   public static void applyAnisotropicLevel() {
      if (GLContext.getCapabilities().GL_EXT_texture_filter_anisotropic) {
         float f = GL11.glGetFloat(34047);
         float anisotropicFilterLevel = Config.getAnisotropicFilterLevel();
         anisotropicFilterLevel = Math.min(anisotropicFilterLevel, f);
         GL11.glTexParameterf(3553, 34046, anisotropicFilterLevel);
      }
   }

   public static BufferedImage fixTextureDimensions(String string, BufferedImage bufferedImage) {
      if (string.startsWith("/mob/zombie") || string.startsWith("/mob/pigzombie")) {
         int width = bufferedImage.getWidth();
         int height = bufferedImage.getHeight();
         if (width == height * 2) {
            BufferedImage bufferedImage2 = new BufferedImage(width, height * 2, 2);
            Graphics2D graphics2D = bufferedImage2.createGraphics();
            graphics2D.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            graphics2D.drawImage(bufferedImage, 0, 0, width, height, (ImageObserver)null);
            return bufferedImage2;
         }
      }

      return bufferedImage;
   }

   public static boolean isPowerOfTwo(int n) {
      int n2 = MathHelper.roundUpToPowerOfTwo(n);
      return n2 == n;
   }

   public static String getBasePath(String string) {
      int n = string.lastIndexOf(47);
      return n < 0 ? "" : string.substring(0, n);
   }

   public static BufferedImage scaleImage(BufferedImage bufferedImage, int n) {
      int width = bufferedImage.getWidth();
      int height = bufferedImage.getHeight();
      int n4 = height * n / width;
      BufferedImage bufferedImage2 = new BufferedImage(n, n4, 2);
      Graphics2D graphics2D = bufferedImage2.createGraphics();
      Object object = RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR;
      if (n < width || n % width != 0) {
         object = RenderingHints.VALUE_INTERPOLATION_BILINEAR;
      }

      graphics2D.setRenderingHint(RenderingHints.KEY_INTERPOLATION, object);
      graphics2D.drawImage(bufferedImage, 0, 0, n, n4, (ImageObserver)null);
      return bufferedImage2;
   }

   public static Dimension getImageSize(InputStream inputStream, String string) {
      Iterator iterator = ImageIO.getImageReadersBySuffix(string);

      while (iterator.hasNext()) {
         ImageReader imageReader = (ImageReader)iterator.next();

         Dimension dimension;
         try {
            ImageInputStream imageInputStream = ImageIO.createImageInputStream(inputStream);
            imageReader.setInput(imageInputStream);
            int n = imageReader.getWidth(imageReader.getMinIndex());
            int n2 = imageReader.getHeight(imageReader.getMinIndex());
            dimension = new Dimension(n, n2);
         } catch (IOException ioException) {
            continue;
         } finally {
            imageReader.dispose();
         }

         return dimension;
      }

      return null;
   }

   public static void resourcesReloaded(IResourceManager iResourceManager) {
      if (Minecraft.getMinecraft().getTextureMapBlocks() != null) {
         Config.handleText("*** Reloading custom textures ***");
         CustomSky.reset();
         TextureAnimations.reset();
         update();
         NaturalTextures.update();
         BetterGrass.update();
         BetterSnow.update();
         TextureAnimations.update();
         CustomColors.update();
         CustomSky.update();
         RandomEntities.update();
         CustomItems.updateModels();
         Shaders.endLeash();
         Lang.resourcesReloaded();
         Config.updateTexturePackClouds();
         SmartLeaves.updateLeavesModels();
         Config.getTextureManager().tick();
      }
   }

   public static void saveGlTexture(String string, int n, int n2, int n3, int n4) {
      GlStateManager.bindTexture(n);
      GL11.glPixelStorei(3333, 1);
      GL11.glPixelStorei(3317, 1);
      File file = new File(string);
      File parentFile = file.getParentFile();
      if (parentFile != null) {
         parentFile.mkdirs();
      }

      for (int i = 0; i < 16; i++) {
         File file3 = new File(string + "_" + i + ".png");
         file3.delete();
      }

      for (int j = 0; j <= n2; j++) {
         File file4 = new File(string + "_" + j + ".png");
         int n5 = n3 >> j;
         int n6 = n4 >> j;
         int n7 = n5 * n6;
         IntBuffer intBuffer = BufferUtils.createIntBuffer(n7);
         int[] nArray = new int[n7];
         GL11.glGetTexImage(3553, j, 32993, 33639, intBuffer);
         intBuffer.get(nArray);
         BufferedImage bufferedImage = new BufferedImage(n5, n6, 2);
         bufferedImage.setRGB(0, 0, n5, n6, nArray, 0, n5);

         try {
            ImageIO.write(bufferedImage, "png", file4);
            Config.handleText("Exported: " + file4);
         } catch (Exception exception) {
            Config.warn("Error writing: " + file4);
            Config.warn("" + exception.getClass().getName() + ": " + exception.getMessage());
         }
      }
   }

   public static String fixResourcePath(String string, String string2) {
      String string3 = "assets/minecraft/";
      if (string.startsWith(string3)) {
         return string.substring(string3.length());
      } else if (string.startsWith("./")) {
         string = string.substring(2);
         if (!string2.endsWith("/")) {
            string2 = string2 + "/";
         }

         return string2 + string;
      } else {
         if (string.startsWith("/~")) {
            string = string.substring(1);
         }

         String string4 = "mcpatcher/";
         if (string.startsWith("~/")) {
            string = string.substring(2);
            return string4 + string;
         } else {
            return string.startsWith("/") ? string4 + string.substring(1) : string;
         }
      }
   }

   public static BufferedImage createBufferedImage2(BufferedImage bufferedImage, int n) {
      if (bufferedImage == null) {
         return bufferedImage;
      } else {
         int width = bufferedImage.getWidth();
         int height = bufferedImage.getHeight();
         if (width >= n) {
            return bufferedImage;
         } else {
            int n4 = width;

            while (n4 < n) {
               n4 *= 2;
            }

            int n5 = height * n4 / width;
            BufferedImage bufferedImage2 = new BufferedImage(n4, n5, 2);
            Graphics2D graphics2D = bufferedImage2.createGraphics();
            Object object = RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR;
            graphics2D.setRenderingHint(RenderingHints.KEY_INTERPOLATION, object);
            graphics2D.drawImage(bufferedImage, 0, 0, n4, n5, (ImageObserver)null);
            return bufferedImage2;
         }
      }
   }

   public static int calculateNumber3(int n) {
      int n2 = 1;

      int n3;
      for (n3 = 0; n2 < n; n3++) {
         n2 *= 2;
      }

      return n3;
   }

   public static int getGLMaximumTextureSize() {
      for (int i = 65536; i > 0; i >>= 1) {
         GL11.glTexImage2D(32868, 0, 6408, i, i, 0, 6408, 5121, (IntBuffer)null);
         int n = GL11.glGetError();
         int n2 = GL11.glGetTexLevelParameteri(32868, 0, 4096);
         if (n2 != 0) {
            return i;
         }
      }

      return -1;
   }
}
