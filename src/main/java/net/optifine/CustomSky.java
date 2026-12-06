package net.optifine;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Properties;
import net.minecraft.client.renderer.texture.ITextureObject;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.src.Config;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.optifine.render.Blender;
import net.optifine.util.TextureUtils;

public class CustomSky {
   private static CustomSkyLayer[][] worldSkyLayers = (CustomSkyLayer[][])null;

   public static void update() {
      reset();
      if (Config.isCustomSky()) {
         worldSkyLayers = readCustomSkies();
      }
   }

   public static boolean hasSkyLayers(World world) {
      if (worldSkyLayers == null) {
         return false;
      } else if (Config.getGameSettings().renderDistanceChunks < 8) {
         return false;
      } else {
         int dimensionId = world.provider.getDimensionId();
         if (dimensionId >= 0 && dimensionId < worldSkyLayers.length) {
            CustomSkyLayer[] customSkyLayerArray = worldSkyLayers[dimensionId];
            return customSkyLayerArray == null ? false : customSkyLayerArray.length > 0;
         } else {
            return false;
         }
      }
   }

   public static void reset() {
      worldSkyLayers = (CustomSkyLayer[][])null;
   }

   private static CustomSkyLayer[][] readCustomSkies() {
      CustomSkyLayer[][] customSkyLayerArrayArray = new CustomSkyLayer[10][0];
      String string = "mcpatcher/sky/world";
      int n = -1;

      for (int i = 0; i < customSkyLayerArrayArray.length; i++) {
         String string2 = string + i + "/sky";
         ArrayList arrayList = new ArrayList();

         for (int j = 1; j < 1000; j++) {
            String string3 = string2 + j + ".properties";

            try {
               ResourceLocation resourceLocation = new ResourceLocation(string3);
               InputStream inputStream = Config.getResourceStream(resourceLocation);
               if (inputStream == null) {
                  break;
               }

               Properties properties = new Properties();
               properties.load(inputStream);
               inputStream.close();
               Config.handleText("CustomSky properties: " + string3);
               String string4 = string2 + j + ".png";
               CustomSkyLayer customSkyLayer = new CustomSkyLayer(properties, string4);
               if (customSkyLayer.isValid(string3)) {
                  ResourceLocation resourceLocation2 = new ResourceLocation(customSkyLayer.source);
                  ITextureObject iTextureObject = TextureUtils.getTexture(resourceLocation2);
                  if (iTextureObject == null) {
                     Config.handleText("CustomSky: Texture not found: " + resourceLocation2);
                  } else {
                     customSkyLayer.textureId = iTextureObject.getGlTextureId();
                     arrayList.add(customSkyLayer);
                     inputStream.close();
                  }
               }
            } catch (FileNotFoundException fileNotFoundException) {
               break;
            } catch (IOException ioException) {
               ioException.printStackTrace();
            }
         }

         if (arrayList.size() > 0) {
            CustomSkyLayer[] customSkyLayerArray = (CustomSkyLayer[])arrayList.toArray(new CustomSkyLayer[arrayList.size()]);
            customSkyLayerArrayArray[i] = customSkyLayerArray;
            n = i;
         }
      }

      if (n < 0) {
         return (CustomSkyLayer[][])null;
      } else {
         int n2 = n + 1;
         CustomSkyLayer[][] customSkyLayerArrayArray2 = new CustomSkyLayer[n2][0];

         for (int k = 0; k < customSkyLayerArrayArray2.length; k++) {
            customSkyLayerArrayArray2[k] = customSkyLayerArrayArray[k];
         }

         return customSkyLayerArrayArray2;
      }
   }

   public static void handleWorld(World world, TextureManager textureManager, float f, float f2) {
      if (worldSkyLayers != null && Config.getGameSettings().renderDistanceChunks >= 8) {
         int dimensionId = world.provider.getDimensionId();
         if (dimensionId >= 0 && dimensionId < worldSkyLayers.length) {
            CustomSkyLayer[] customSkyLayerArray = worldSkyLayers[dimensionId];
            if (customSkyLayerArray != null) {
               long worldTime = world.getWorldTime();
               int n = (int)(worldTime % 24000L);

               for (int i = 0; i < customSkyLayerArray.length; i++) {
                  CustomSkyLayer customSkyLayer = customSkyLayerArray[i];
                  if (customSkyLayer.isActive(world, n)) {
                     customSkyLayer.handleNumber(n, f, f2);
                  }
               }

               Blender.clearBlend(f2);
            }
         }
      }
   }
}
