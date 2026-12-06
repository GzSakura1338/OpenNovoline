package net.minecraft.client.resources;

import com.google.common.collect.ImmutableSet;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.client.resources.data.IMetadataSection;
import net.minecraft.client.resources.data.IMetadataSerializer;
import net.minecraft.util.ResourceLocation;
import net.optifine.reflect.ReflectorForge;

public class DefaultResourcePack implements IResourcePack {
   public static final Set defaultResourceDomains = ImmutableSet.of("minecraft", "realms");
   private final Map mapAssets;

   public DefaultResourcePack(Map mapAssets) {
      this.mapAssets = mapAssets;
   }

   @Override
   public String getPackName() {
      return "Default";
   }

   public InputStream getInputStreamAssets(ResourceLocation resourceLocation) throws IOException, FileNotFoundException {
      File file = (File)this.mapAssets.get(resourceLocation.toString());
      return file != null && file.isFile() ? new FileInputStream(file) : null;
   }

   @Override
   public Set getResourceDomains() {
      return defaultResourceDomains;
   }

   @Override
   public IMetadataSection getPackMetadata(IMetadataSerializer iMetadataSerializer, String string) throws IOException {
      try {
         FileInputStream fileInputStream = new FileInputStream((File)this.mapAssets.get("pack.mcmeta"));
         return AbstractResourcePack.readMetadata(iMetadataSerializer, fileInputStream, string);
      } catch (RuntimeException runtimeException) {
         return null;
      } catch (FileNotFoundException fileNotFoundException) {
         return null;
      }
   }

   @Override
   public InputStream getInputStream(ResourceLocation resourceLocation) throws IOException {
      InputStream inputStream = this.getResourceStream(resourceLocation);
      if (inputStream != null) {
         return inputStream;
      } else {
         InputStream inputStream2 = this.getInputStreamAssets(resourceLocation);
         if (inputStream2 != null) {
            return inputStream2;
         } else {
            throw new FileNotFoundException(resourceLocation.getResourcePath());
         }
      }
   }

   @Override
   public boolean resourceExists(ResourceLocation resourceLocation) {
      return this.getResourceStream(resourceLocation) != null || this.mapAssets.containsKey(resourceLocation.toString());
   }

   @Override
   public BufferedImage getPackImage() throws IOException {
      return TextureUtil.readBufferedImage(DefaultResourcePack.class.getResourceAsStream("/" + new ResourceLocation("pack.png").getResourcePath()));
   }

   private InputStream getResourceStream(ResourceLocation resourceLocation) {
      String string = "/assets/" + resourceLocation.getResourceDomain() + "/" + resourceLocation.getResourcePath();
      InputStream inputStream = ReflectorForge.createInputStream(string);
      return inputStream != null ? inputStream : DefaultResourcePack.class.getResourceAsStream("/assets/" + resourceLocation.getResourceDomain() + "/" + resourceLocation.getResourcePath());
   }
}
