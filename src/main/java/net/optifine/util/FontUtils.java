package net.optifine.util;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import net.minecraft.src.Config;
import net.minecraft.util.ResourceLocation;

public class FontUtils {
   public static Properties readFontProperties(ResourceLocation resourceLocation) {
      String resourcePath = resourceLocation.getResourcePath();
      Properties properties = new Properties();
      String string2 = ".png";
      if (!resourcePath.endsWith(string2)) {
         return properties;
      } else {
         String string = resourcePath.substring(0, resourcePath.length() - string2.length()) + ".properties";

         try {
            ResourceLocation resourceLocation2 = new ResourceLocation(resourceLocation.getResourceDomain(), string);
            InputStream inputStream = Config.getResourceStream(Config.getResourceManager(), resourceLocation2);
            if (inputStream == null) {
               return properties;
            }

            Config.handleText("Loading " + string);
            properties.load(inputStream);
         } catch (FileNotFoundException fileNotFoundException) {
         } catch (IOException ioException) {
            ioException.printStackTrace();
         }

         return properties;
      }
   }

   public static float readFloat(Properties properties, String string, float f) {
      String string2 = properties.getProperty(string);
      if (string2 == null) {
         return f;
      } else {
         float f2 = Config.parseFloat(string2, Float.MIN_VALUE);
         if (f2 == Float.MIN_VALUE) {
            Config.warn("Invalid value for " + string + ": " + string2);
            return f;
         } else {
            return f2;
         }
      }
   }

   public static void readCustomCharWidths(Properties properties, float[] fArray) {
      for (Object object : properties.keySet()) {
         String string = (String)object;
         String string2 = "width.";
         if (string.startsWith(string2)) {
            String string3 = string.substring(string2.length());
            int n = Config.parseInt(string3, -1);
            if (n >= 0 && n < fArray.length) {
               String string4 = properties.getProperty(string);
               float f = Config.parseFloat(string4, -1.0F);
               if (f >= 0.0F) {
                  fArray[n] = f;
               }
            }
         }
      }
   }

   public static ResourceLocation getHdFontLocation(ResourceLocation resourceLocation) {
      if (!Config.isCustomFonts()) {
         return resourceLocation;
      } else if (resourceLocation == null) {
         return resourceLocation;
      } else {
         String resourcePath = resourceLocation.getResourcePath();
         String string = "textures/";
         String string3 = "mcpatcher/";
         if (!resourcePath.startsWith(string)) {
            return resourceLocation;
         } else {
            resourcePath = resourcePath.substring(string.length());
            resourcePath = string3 + resourcePath;
            ResourceLocation resourceLocation2 = new ResourceLocation(resourceLocation.getResourceDomain(), resourcePath);
            return Config.hasResource(Config.getResourceManager(), resourceLocation2) ? resourceLocation2 : resourceLocation;
         }
      }
   }
}
