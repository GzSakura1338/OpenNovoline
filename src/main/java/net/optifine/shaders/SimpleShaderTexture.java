package net.optifine.shaders;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.data.AnimationMetadataSection;
import net.minecraft.client.resources.data.AnimationMetadataSectionSerializer;
import net.minecraft.client.resources.data.FontMetadataSection;
import net.minecraft.client.resources.data.FontMetadataSectionSerializer;
import net.minecraft.client.resources.data.IMetadataSerializer;
import net.minecraft.client.resources.data.LanguageMetadataSection;
import net.minecraft.client.resources.data.LanguageMetadataSectionSerializer;
import net.minecraft.client.resources.data.PackMetadataSection;
import net.minecraft.client.resources.data.PackMetadataSectionSerializer;
import net.minecraft.client.resources.data.TextureMetadataSection;
import net.minecraft.client.resources.data.TextureMetadataSectionSerializer;
import org.apache.commons.io.IOUtils;

public class SimpleShaderTexture extends AbstractTexture {
   private static final IMetadataSerializer METADATA_SERIALIZER = makeMetadataSerializer();
   private String texturePath;

   private TextureMetadataSection getTextureMetadataSection() {
      String string = this.texturePath + ".mcmeta";
      String string2 = "texture";
      InputStream inputStream = Shaders.getShaderPackResourceStream(string);
      if (inputStream != null) {
         IMetadataSerializer iMetadataSerializer = METADATA_SERIALIZER;
         BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream));

         TextureMetadataSection textureMetadataSection;
         try {
            JsonObject asJsonObject = new JsonParser().parse(bufferedReader).getAsJsonObject();
            TextureMetadataSection textureMetadataSection2 = iMetadataSerializer.parseMetadataSection(string2, asJsonObject);
            if (textureMetadataSection2 != null) {
               return textureMetadataSection2;
            }

            textureMetadataSection = new TextureMetadataSection(false, false, new ArrayList());
         } catch (RuntimeException runtimeException) {
            SMCLog.warning("Error reading metadata: " + string);
            SMCLog.warning("" + runtimeException.getClass().getName() + ": " + runtimeException.getMessage());
            return new TextureMetadataSection(false, false, new ArrayList());
         } finally {
            IOUtils.closeQuietly(bufferedReader);
            IOUtils.closeQuietly(inputStream);
         }

         return textureMetadataSection;
      } else {
         return new TextureMetadataSection(false, false, new ArrayList());
      }
   }

   public SimpleShaderTexture(String texturePath) {
      this.texturePath = texturePath;
   }

   private static IMetadataSerializer makeMetadataSerializer() {
      IMetadataSerializer iMetadataSerializer = new IMetadataSerializer();
      iMetadataSerializer.registerMetadataSectionType(new TextureMetadataSectionSerializer(), TextureMetadataSection.class);
      iMetadataSerializer.registerMetadataSectionType(new FontMetadataSectionSerializer(), FontMetadataSection.class);
      iMetadataSerializer.registerMetadataSectionType(new AnimationMetadataSectionSerializer(), AnimationMetadataSection.class);
      iMetadataSerializer.registerMetadataSectionType(new PackMetadataSectionSerializer(), PackMetadataSection.class);
      iMetadataSerializer.registerMetadataSectionType(new LanguageMetadataSectionSerializer(), LanguageMetadataSection.class);
      return iMetadataSerializer;
   }

   @Override
   public void loadTexture(IResourceManager iResourceManager) throws IOException {
      this.deleteGlTexture();
      InputStream inputStream = Shaders.getShaderPackResourceStream(this.texturePath);
      if (inputStream == null) {
         throw new FileNotFoundException("Shader texture not found: " + this.texturePath);
      } else {
         try {
            BufferedImage bufferedImage = TextureUtil.readBufferedImage(inputStream);
            TextureMetadataSection textureMetadataSection = this.getTextureMetadataSection();
            TextureUtil.uploadTextureImageAllocate(this.getGlTextureId(), bufferedImage, textureMetadataSection.getTextureBlur(), textureMetadataSection.getTextureClamp());
         } finally {
            IOUtils.closeQuietly(inputStream);
         }
      }
   }
}
