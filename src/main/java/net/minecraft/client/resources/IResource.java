package net.minecraft.client.resources;

import java.io.InputStream;
import net.minecraft.client.resources.data.IMetadataSection;
import net.minecraft.util.ResourceLocation;

public interface IResource {
   boolean hasMetadata();

   String getResourcePackName();

   InputStream getInputStream();

   ResourceLocation getResourceLocation();

   <T extends IMetadataSection> T getMetadata(String string);
}
