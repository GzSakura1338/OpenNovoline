package net.minecraft.client.resources;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.Set;
import net.minecraft.client.resources.data.IMetadataSection;
import net.minecraft.client.resources.data.IMetadataSerializer;
import net.minecraft.util.ResourceLocation;

public interface IResourcePack {
   BufferedImage getPackImage() throws IOException;

   Set<String> getResourceDomains();

   String getPackName();

   InputStream getInputStream(ResourceLocation resourceLocation) throws IOException;

   boolean resourceExists(ResourceLocation resourceLocation);

   <T extends IMetadataSection> T getPackMetadata(IMetadataSerializer iMetadataSerializer, String string) throws IOException;
}
