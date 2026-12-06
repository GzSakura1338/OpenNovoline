package wtf.novoline.font;

import java.awt.Font;
import java.awt.FontFormatException;
import java.io.IOException;
import java.io.InputStream;
import java.util.EnumMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.IResource;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.util.ResourceLocation;
import cc.novoline.synthetic.FontFamilyCacheAccess;
import wtf.novoline.utils.Exceptions;

public final class FontFamilyCache extends EnumMap<FontType, FontFamily> {
   // $VF: Could not verify finally blocks. A semaphore variable has been added to preserve control flow.
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   private static Font loadFont(FontType fontType) throws IOException {
      IResourceManager resourceManager = Minecraft.getMinecraft().getResourceManager();
      ResourceLocation resourceLocation = new ResourceLocation("novoline/fonts/" + fontType.getAssetKey());

      IResource iResource;
      try {
         iResource = resourceManager.getResource(resourceLocation);
      } catch (IOException ioException) {
         throw new IOException("Couldn't find resource: " + resourceLocation, ioException);
      }

      InputStream inputStream = iResource.getInputStream();
      Throwable throwable = null;
      boolean flag = false /* VF: Semaphore variable */;

      Font font;
      try {
         flag = true;
         font = createFont(inputStream);
         flag = false;
      } catch (Throwable throwable2) {
         throwable = throwable2;
         throw throwable2;
      } finally {
         if (flag) {
            if (inputStream != null) {
               if (throwable != null) {
                  try {
                     inputStream.close();
                  } catch (Throwable throwable3) {
                     throwable.addSuppressed(throwable3);
                  }
               } else {
                  inputStream.close();
               }
            }
         }
      }

      if (inputStream != null) {
         inputStream.close();
      }

      return font;
   }

   private FontFamily getOrLoad(FontType fontType) {
      return (FontFamily)this.computeIfAbsent(fontType, fontType2 -> {
         try {
            return SizedFontFamily.create(fontType, loadFont(fontType));
         } catch (IOException ioException) {
            throw Exceptions.rethrow(ioException);
         }
      });
   }

   public static FontFamily getOrLoad(FontFamilyCache fontFamilyCache, FontType fontType) {
      return fontFamilyCache.getOrLoad(fontType);
   }

   private static Font createFont(InputStream inputStream) {
      try {
         return Font.createFont(0, inputStream);
      } catch (FontFormatException fontFormatException) {
         throw new RuntimeException("Resource does not contain the required font tables for the specified format", fontFormatException);
      } catch (IOException ioException) {
         throw new RuntimeException("Couldn't completely read font resource", ioException);
      }
   }

   public FontFamilyCache(FontFamilyCacheAccess fontFamilyCacheAccess) {
      this();
   }

   private FontFamilyCache() {
      super(FontType.class);
   }
}
