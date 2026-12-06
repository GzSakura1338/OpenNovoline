package net.optifine;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.awt.image.ImageObserver;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Properties;
import javax.imageio.ImageIO;
import net.minecraft.client.resources.IResourcePack;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.src.Config;
import net.minecraft.util.ResourceLocation;
import net.optifine.util.ResUtils;
import net.optifine.util.TextureUtils;

public class TextureAnimations {
   private static TextureAnimation[] textureAnimations = null;

   public static void updateAnimations() {
      if (textureAnimations != null) {
         for (int i = 0; i < textureAnimations.length; i++) {
            TextureAnimation textureAnimation = textureAnimations[i];
            textureAnimation.isActive();
         }
      }
   }

   public static void reset() {
      textureAnimations = null;
   }

   public static TextureAnimation[] getTextureAnimations(IResourcePack iResourcePack) {
      String[] stringArray = ResUtils.collectFiles(iResourcePack, "mcpatcher/anim", ".properties", (String[])null);
      if (stringArray.length <= 0) {
         return null;
      } else {
         ArrayList arrayList = new ArrayList();

         for (int i = 0; i < stringArray.length; i++) {
            String string = stringArray[i];
            Config.handleText("Texture animation: " + string);

            try {
               ResourceLocation resourceLocation = new ResourceLocation(string);
               InputStream inputStream = iResourcePack.getInputStream(resourceLocation);
               Properties properties = new Properties();
               properties.load(inputStream);
               TextureAnimation textureAnimation = makeTextureAnimation(properties, resourceLocation);
               if (textureAnimation != null) {
                  ResourceLocation resourceLocation2 = new ResourceLocation(textureAnimation.getDstTex());
                  if (Config.getDefiningResourcePack(resourceLocation2) != iResourcePack) {
                     Config.handleText("Skipped: " + string + ", target texture not loaded from same resource pack");
                  } else {
                     arrayList.add(textureAnimation);
                  }
               }
            } catch (FileNotFoundException fileNotFoundException) {
               Config.warn("File not found: " + fileNotFoundException.getMessage());
            } catch (IOException ioException) {
               ioException.printStackTrace();
            }
         }

         return (TextureAnimation[])arrayList.toArray(new TextureAnimation[arrayList.size()]);
      }
   }

   private static BufferedImage readTextureImage(InputStream inputStream) throws IOException {
      BufferedImage bufferedImage = ImageIO.read(inputStream);
      inputStream.close();
      return bufferedImage;
   }

   public static byte[] getCustomTextureData(String string, int n) {
      byte[] bArray = loadImage(string, n);
      if (bArray == null) {
         bArray = loadImage("/anim" + string, n);
      }

      return bArray;
   }

   public static BufferedImage scaleBufferedImage(BufferedImage bufferedImage, int n, int n2) {
      BufferedImage bufferedImage2 = new BufferedImage(n, n2, 2);
      Graphics2D graphics2D = bufferedImage2.createGraphics();
      graphics2D.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
      graphics2D.drawImage(bufferedImage, 0, 0, n, n2, (ImageObserver)null);
      return bufferedImage2;
   }

   public static TextureAnimation makeTextureAnimation(Properties properties, ResourceLocation resourceLocation) {
      String string = properties.getProperty("from");
      String string2 = properties.getProperty("to");
      int n = Config.parseInt(properties.getProperty("x"), -1);
      int n2 = Config.parseInt(properties.getProperty("y"), -1);
      int n3 = Config.parseInt(properties.getProperty("w"), -1);
      int n4 = Config.parseInt(properties.getProperty("h"), -1);
      if (string == null || string2 == null) {
         Config.warn("TextureAnimation: Source or target texture not specified");
         return null;
      } else if (n >= 0 && n2 >= 0 && n3 >= 0 && n4 >= 0) {
         string = string.trim();
         string2 = string2.trim();
         String string3 = TextureUtils.getBasePath(resourceLocation.getResourcePath());
         string = TextureUtils.fixResourcePath(string, string3);
         string2 = TextureUtils.fixResourcePath(string2, string3);
         byte[] bArray = getCustomTextureData(string, n3);
         if (bArray == null) {
            Config.warn("TextureAnimation: Source texture not found: " + string2);
            return null;
         } else {
            ResourceLocation resourceLocation2 = new ResourceLocation(string2);
            if (!Config.hasResource(resourceLocation2)) {
               Config.warn("TextureAnimation: Target texture not found: " + string2);
               return null;
            } else {
               return new TextureAnimation(string, bArray, string2, resourceLocation2, n, n2, n3, n4, properties, 1);
            }
         }
      } else {
         Config.warn("TextureAnimation: Invalid coordinates");
         return null;
      }
   }

   public static void update() {
      textureAnimations = null;
      IResourcePack[] resourcePacks = Config.getResourcePacks();
      textureAnimations = getTextureAnimations(resourcePacks);
      if (Config.isAnimatedTextures()) {
         updateAnimations();
      }
   }

   public static TextureAnimation[] getTextureAnimations(IResourcePack[] iResourcePackArray) {
      ArrayList arrayList = new ArrayList();

      for (int i = 0; i < iResourcePackArray.length; i++) {
         IResourcePack iResourcePack = iResourcePackArray[i];
         TextureAnimation[] textureAnimationArray = getTextureAnimations(iResourcePack);
         if (textureAnimationArray != null) {
            arrayList.addAll(Arrays.asList(textureAnimationArray));
         }
      }

      return (TextureAnimation[])arrayList.toArray(new TextureAnimation[arrayList.size()]);
   }

   public static void run() {
      if (textureAnimations != null && Config.isAnimatedTextures()) {
         updateAnimations();
      }
   }

   private static byte[] loadImage(String string, int n) {
      GameSettings gameSettings = Config.getGameSettings();

      try {
         ResourceLocation resourceLocation = new ResourceLocation(string);
         InputStream inputStream = Config.getResourceStream(resourceLocation);
         if (inputStream == null) {
            return null;
         } else {
            BufferedImage bufferedImage = readTextureImage(inputStream);
            inputStream.close();
            if (bufferedImage == null) {
               return null;
            } else {
               if (n > 0 && bufferedImage.getWidth() != n) {
                  double d = bufferedImage.getHeight() / bufferedImage.getWidth();
                  int n2 = (int)(n * d);
                  bufferedImage = scaleBufferedImage(bufferedImage, n, n2);
               }

               int width = bufferedImage.getWidth();
               int height = bufferedImage.getHeight();
               int[] nArray = new int[width * height];
               byte[] bArray = new byte[width * height * 4];
               bufferedImage.getRGB(0, 0, width, height, nArray, 0, width);

               for (int i = 0; i < nArray.length; i++) {
                  int n5 = nArray[i] >> 24 & 0xFF;
                  int n6 = nArray[i] >> 16 & 0xFF;
                  int n7 = nArray[i] >> 8 & 0xFF;
                  int n8 = nArray[i] & 0xFF;
                  if (gameSettings != null && gameSettings.anaglyph) {
                     int n9 = (n6 * 30 + n7 * 59 + n8 * 11) / 100;
                     int n10 = (n6 * 30 + n7 * 70) / 100;
                     int n11 = (n6 * 30 + n8 * 70) / 100;
                     n6 = n9;
                     n7 = n10;
                     n8 = n11;
                  }

                  bArray[i * 4 + 0] = (byte)n6;
                  bArray[i * 4 + 1] = (byte)n7;
                  bArray[i * 4 + 2] = (byte)n8;
                  bArray[i * 4 + 3] = (byte)n5;
               }

               return bArray;
            }
         }
      } catch (FileNotFoundException fileNotFoundException) {
         return null;
      } catch (Exception exception) {
         exception.printStackTrace();
         return null;
      }
   }
}
