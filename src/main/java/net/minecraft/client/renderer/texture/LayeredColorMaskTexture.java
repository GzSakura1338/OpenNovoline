package net.minecraft.client.renderer.texture;

import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import net.minecraft.block.material.MapColor;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class LayeredColorMaskTexture extends AbstractTexture {
   private static final Logger LOG = LogManager.getLogger();
   private final ResourceLocation textureLocation;
   private final List<String> layeredTextureNames;
   private final List<EnumDyeColor> dyeColors;

   public LayeredColorMaskTexture(ResourceLocation textureLocation, List<String> layeredTextureNames, List<EnumDyeColor> dyeColors) {
      this.textureLocation = textureLocation;
      this.layeredTextureNames = layeredTextureNames;
      this.dyeColors = dyeColors;
   }

   @Override
   public void loadTexture(IResourceManager iResourceManager) throws IOException {
      this.deleteGlTexture();

      BufferedImage bufferedImage;
      try {
         BufferedImage bufferedImage2 = TextureUtil.readBufferedImage(iResourceManager.getResource(this.textureLocation).getInputStream());
         int type = bufferedImage2.getType();
         if (type == 0) {
            type = 6;
         }

         bufferedImage = new BufferedImage(bufferedImage2.getWidth(), bufferedImage2.getHeight(), type);
         Graphics graphics = bufferedImage.getGraphics();
         graphics.drawImage(bufferedImage2, 0, 0, null);

         for (int i = 0; i < 17 && i < this.layeredTextureNames.size() && i < this.dyeColors.size(); i++) {
            String string = (String)this.layeredTextureNames.get(i);
            MapColor mapColor = ((EnumDyeColor)this.dyeColors.get(i)).getMapColor();
            if (string != null) {
               InputStream inputStream = iResourceManager.getResource(new ResourceLocation(string)).getInputStream();
               BufferedImage bufferedImage3 = TextureUtil.readBufferedImage(inputStream);
               if (bufferedImage3.getWidth() == bufferedImage.getWidth() && bufferedImage3.getHeight() == bufferedImage.getHeight() && bufferedImage3.getType() == 6) {
                  for (int j = 0; j < bufferedImage3.getHeight(); j++) {
                     for (int k = 0; k < bufferedImage3.getWidth(); k++) {
                        int n2 = bufferedImage3.getRGB(k, j);
                        if ((n2 & 0xFF000000) != 0) {
                           int n3 = (n2 & 0xFF0000) << 8 & 0xFF000000;
                           int n4 = bufferedImage2.getRGB(k, j);
                           int n = MathHelper.multiplyColor(n4, mapColor.colorValue) & 16777215;
                           bufferedImage3.setRGB(k, j, n3 | n);
                        }
                     }
                  }

                  bufferedImage.getGraphics().drawImage(bufferedImage3, 0, 0, null);
               }
            }
         }
      } catch (IOException ioException) {
         LOG.error("Couldn't load layered image", ioException);
         return;
      }

      TextureUtil.uploadTextureImageAllocate(this.getGlTextureId(), bufferedImage, false, false);
   }
}
