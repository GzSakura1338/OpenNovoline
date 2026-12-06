package net.minecraft.client.resources;

import cc.novoline.misc.Util202;
import com.google.common.base.Charsets;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.client.resources.data.IMetadataSection;
import net.minecraft.client.resources.data.IMetadataSerializer;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class AbstractResourcePack implements IResourcePack {
   private static final Logger resourceLog = LogManager.getLogger();
   public final File resourcePackFile;

   public abstract InputStream getInputStreamByName(String string) throws IOException;

   @Override
   public boolean resourceExists(ResourceLocation resourceLocation) {
      return this.hasResourceName(locationToName(resourceLocation));
   }

   public AbstractResourcePack(File resourcePackFile) {
      this.resourcePackFile = resourcePackFile;
   }

   public static IMetadataSection readMetadata(IMetadataSerializer iMetadataSerializer, InputStream inputStream, String string) {
      BufferedReader bufferedReader = null;

      JsonObject jsonObject;
      try {
         bufferedReader = new BufferedReader(new InputStreamReader(inputStream, Charsets.UTF_8));
         jsonObject = new JsonParser().parse(bufferedReader).getAsJsonObject();
      } catch (RuntimeException runtimeException) {
         throw new JsonParseException(runtimeException);
      } finally {
         IOUtils.closeQuietly(bufferedReader);
      }

      return iMetadataSerializer.parseMetadataSection(string, jsonObject);
   }

   public abstract boolean hasResourceName(String string);

   @Override
   public String getPackName() {
      return this.resourcePackFile.getName();
   }

   public void logNameNotLowercase(String string) {
      resourceLog.warn("ResourcePack: ignored non-lowercase namespace: {} in {}", string, this.resourcePackFile);
   }

   @Override
   public InputStream getInputStream(ResourceLocation resourceLocation) throws IOException {
      return this.getInputStreamByName(locationToName(resourceLocation));
   }

   @Override
   public BufferedImage getPackImage() throws IOException {
      return Util202.createBufferedImage(TextureUtil.readBufferedImage(this.getInputStreamByName("pack.png")));
   }

   private static String locationToName(ResourceLocation resourceLocation) {
      return String.format("%s/%s/%s", "assets", resourceLocation.getResourceDomain(), resourceLocation.getResourcePath());
   }

   public static String getRelativeName(File file, File file2) {
      return file.toURI().relativize(file2.toURI()).getPath();
   }

   @Override
   public IMetadataSection getPackMetadata(IMetadataSerializer iMetadataSerializer, String string) throws IOException {
      return readMetadata(iMetadataSerializer, this.getInputStreamByName("pack.mcmeta"), string);
   }
}
