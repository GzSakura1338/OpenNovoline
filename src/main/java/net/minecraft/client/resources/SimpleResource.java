package net.minecraft.client.resources;

import com.google.common.collect.Maps;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.Map;
import net.minecraft.client.resources.data.IMetadataSection;
import net.minecraft.client.resources.data.IMetadataSerializer;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.io.IOUtils;

public class SimpleResource implements IResource {
   private final String resourcePackName;
   private final InputStream resourceInputStream;
   private final Map<String, IMetadataSection> mapMetadataSections = Maps.<String, IMetadataSection>newHashMap();
   private boolean mcmetaJsonChecked;
   private JsonObject mcmetaJson;
   private final ResourceLocation srResourceLocation;
   private final IMetadataSerializer srMetadataSerializer;
   private final InputStream mcmetaInputStream;

   @Override
   public <T extends IMetadataSection> T getMetadata(String string) {
      if (!this.hasMetadata()) {
         return null;
      } else {
         if (this.mcmetaJson == null && !this.mcmetaJsonChecked) {
            this.mcmetaJsonChecked = true;
            BufferedReader bufferedReader = null;

            try {
               bufferedReader = new BufferedReader(new InputStreamReader(this.mcmetaInputStream));
               this.mcmetaJson = new JsonParser().parse(bufferedReader).getAsJsonObject();
            } finally {
               IOUtils.closeQuietly(bufferedReader);
            }
         }

         IMetadataSection iMetadataSection = (IMetadataSection)this.mapMetadataSections.get(string);
         if (iMetadataSection == null) {
            iMetadataSection = this.srMetadataSerializer.parseMetadataSection(string, this.mcmetaJson);
         }

         return (T)iMetadataSection;
      }
   }

   public int hashCode() {
      int n = this.resourcePackName != null ? this.resourcePackName.hashCode() : 0;
      return 31 * n + (this.srResourceLocation != null ? this.srResourceLocation.hashCode() : 0);
   }

   public SimpleResource(String resourcePackName, ResourceLocation srResourceLocation, InputStream resourceInputStream, InputStream mcmetaInputStream, IMetadataSerializer srMetadataSerializer) {
      this.resourcePackName = resourcePackName;
      this.srResourceLocation = srResourceLocation;
      this.resourceInputStream = resourceInputStream;
      this.mcmetaInputStream = mcmetaInputStream;
      this.srMetadataSerializer = srMetadataSerializer;
   }

   @Override
   public boolean hasMetadata() {
      return this.mcmetaInputStream != null;
   }

   @Override
   public InputStream getInputStream() {
      return this.resourceInputStream;
   }

   public boolean equals(Object object) {
      if (this == object) {
         return true;
      } else if (!(object instanceof SimpleResource)) {
         return false;
      } else {
         SimpleResource simpleResource = (SimpleResource)object;
         if (this.srResourceLocation != null) {
            if (!this.srResourceLocation.equals(simpleResource.srResourceLocation)) {
               return false;
            }
         } else if (simpleResource.srResourceLocation != null) {
            return false;
         }

         return this.resourcePackName != null ? this.resourcePackName.equals(simpleResource.resourcePackName) : simpleResource.resourcePackName == null;
      }
   }

   @Override
   public ResourceLocation getResourceLocation() {
      return this.srResourceLocation;
   }

   @Override
   public String getResourcePackName() {
      return this.resourcePackName;
   }
}
