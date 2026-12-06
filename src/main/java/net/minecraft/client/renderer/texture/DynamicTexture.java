package net.minecraft.client.renderer.texture;

import java.awt.image.BufferedImage;
import net.minecraft.client.resources.IResourceManager;
import net.optifine.shaders.Shaders;
import net.optifine.shaders.ShadersTex;

public class DynamicTexture extends AbstractTexture {
   private final int width;
   private final int[] dynamicTextureData;
   private final int height;
   private boolean flag = false;

   public DynamicTexture(BufferedImage bufferedImage) {
      this(bufferedImage.getWidth(), bufferedImage.getHeight());
      bufferedImage.getRGB(0, 0, bufferedImage.getWidth(), bufferedImage.getHeight(), this.dynamicTextureData, 0, bufferedImage.getWidth());
      this.updateDynamicTexture();
   }

   @Override
   public void loadTexture(IResourceManager iResourceManager) {
   }

   public DynamicTexture(int n, int n2) {
      this.width = n;
      this.height = n2;
      this.dynamicTextureData = new int[n * n2 * 3];
      if (Shaders.shaderPackLoaded) {
         ShadersTex.initDynamicTexture(this.getGlTextureId(), n, n2, this);
         this.flag = true;
      } else {
         TextureUtil.allocateTexture(this.getGlTextureId(), n, n2);
      }
   }

   public int[] getTextureData() {
      return this.dynamicTextureData;
   }

   public void updateDynamicTexture() {
      if (Shaders.shaderPackLoaded) {
         if (!this.flag) {
            ShadersTex.initDynamicTexture(this.getGlTextureId(), this.width, this.height, this);
            this.flag = true;
         }

         ShadersTex.updateDynamicTexture(this.getGlTextureId(), this.dynamicTextureData, this.width, this.height, this);
      } else {
         TextureUtil.uploadTexture(this.getGlTextureId(), this.dynamicTextureData, this.width, this.height);
      }
   }
}
