package net.minecraft.client.renderer.texture;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import net.minecraft.client.resources.IResource;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.data.TextureMetadataSection;
import net.minecraft.util.ResourceLocation;
import net.optifine.shaders.Shaders;
import net.optifine.shaders.ShadersTex;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class SimpleTexture extends AbstractTexture {
   private static final Logger logger2 = LogManager.getLogger();
   public final ResourceLocation textureLocation;

   public SimpleTexture(ResourceLocation textureLocation) {
      this.textureLocation = textureLocation;
   }

   @Override
   public void loadTexture(IResourceManager iResourceManager) throws IOException {
      this.deleteGlTexture();
      InputStream inputStream = null;

      try {
         IResource iResource = iResourceManager.getResource(this.textureLocation);
         inputStream = iResource.getInputStream();
         BufferedImage bufferedImage = TextureUtil.readBufferedImage(inputStream);
         boolean flag = false;
         boolean flag2 = false;
         if (iResource.hasMetadata()) {
            try {
               TextureMetadataSection textureMetadataSection = iResource.getMetadata("texture");
               if (textureMetadataSection != null) {
                  flag = textureMetadataSection.getTextureBlur();
                  flag2 = textureMetadataSection.getTextureClamp();
               }
            } catch (RuntimeException runtimeException) {
               logger2.warn("Failed reading metadata of: " + this.textureLocation, runtimeException);
            }
         }

         if (Shaders.shaderPackLoaded) {
            ShadersTex.loadSimpleTexture(this.getGlTextureId(), bufferedImage, flag, flag2, iResourceManager, this.textureLocation, this.getMultiTexID());
         } else {
            TextureUtil.uploadTextureImageAllocate(this.getGlTextureId(), bufferedImage, flag, flag2);
         }
      } finally {
         if (inputStream != null) {
            inputStream.close();
         }
      }
   }
}
