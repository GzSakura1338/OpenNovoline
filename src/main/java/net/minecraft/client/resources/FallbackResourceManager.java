package net.minecraft.client.resources;

import com.google.common.collect.Lists;
import java.io.ByteArrayOutputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.client.resources.data.IMetadataSerializer;
import net.minecraft.util.ResourceLocation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class FallbackResourceManager implements IResourceManager {
   private static final Logger logger = LogManager.getLogger();
   public final List<IResourcePack> resourcePacks = Lists.<IResourcePack>newArrayList();
   private final IMetadataSerializer frmMetadataSerializer;

   public FallbackResourceManager(IMetadataSerializer frmMetadataSerializer) {
      this.frmMetadataSerializer = frmMetadataSerializer;
   }

   public void addResourcePack(IResourcePack iResourcePack) {
      this.resourcePacks.add(iResourcePack);
   }

   @Override
   public List<IResource> getAllResources(ResourceLocation resourceLocation) throws IOException {
      ArrayList arrayList = Lists.newArrayList();
      ResourceLocation resourceLocation2 = getLocationMcmeta(resourceLocation);

      for (IResourcePack iResourcePack : this.resourcePacks) {
         if (iResourcePack.resourceExists(resourceLocation)) {
            InputStream inputStream = iResourcePack.resourceExists(resourceLocation2) ? this.getInputStream(resourceLocation2, iResourcePack) : null;
            arrayList.add(new SimpleResource(iResourcePack.getPackName(), resourceLocation, this.getInputStream(resourceLocation, iResourcePack), inputStream, this.frmMetadataSerializer));
         }
      }

      if (arrayList.isEmpty()) {
         throw new FileNotFoundException(resourceLocation.toString());
      } else {
         return arrayList;
      }
   }

   public static Logger createLogger() {
      return logger;
   }

   @Override
   public Set<String> getResourceDomains() {
      return null;
   }

   public static ResourceLocation getLocationMcmeta(ResourceLocation resourceLocation) {
      return new ResourceLocation(resourceLocation.getResourceDomain(), resourceLocation.getResourcePath() + ".mcmeta");
   }

   public InputStream getInputStream(ResourceLocation resourceLocation, IResourcePack iResourcePack) throws IOException {
      InputStream inputStream = iResourcePack.getInputStream(resourceLocation);
      return (InputStream)(logger.isDebugEnabled() ? new FallbackResourceManager.InputStreamLeakedResourceLogger(inputStream, resourceLocation, iResourcePack.getPackName()) : inputStream);
   }

   @Override
   public IResource getResource(ResourceLocation resourceLocation) throws IOException {
      IResourcePack iResourcePack = null;
      ResourceLocation resourceLocation2 = getLocationMcmeta(resourceLocation);

      for (int i = this.resourcePacks.size() - 1; i >= 0; i--) {
         IResourcePack iResourcePack2 = (IResourcePack)this.resourcePacks.get(i);
         if (iResourcePack == null && iResourcePack2.resourceExists(resourceLocation2)) {
            iResourcePack = iResourcePack2;
         }

         if (iResourcePack2.resourceExists(resourceLocation)) {
            InputStream inputStream = null;
            if (iResourcePack != null) {
               inputStream = this.getInputStream(resourceLocation2, iResourcePack);
            }

            return new SimpleResource(iResourcePack2.getPackName(), resourceLocation, this.getInputStream(resourceLocation, iResourcePack2), inputStream, this.frmMetadataSerializer);
         }
      }

      throw new FileNotFoundException(resourceLocation.toString());
   }

   public static class InputStreamLeakedResourceLogger extends InputStream {
      private final InputStream inputStream;
      private boolean isClosed = false;
      private final String message;

      public int read() throws IOException {
         return this.inputStream.read();
      }

      public void close() throws IOException {
         this.inputStream.close();
         this.isClosed = true;
      }

      public void finalize() throws Throwable {
         if (!this.isClosed) {
            FallbackResourceManager.createLogger().warn(this.message);
         }

         super.finalize();
      }

      public InputStreamLeakedResourceLogger(InputStream inputStream, ResourceLocation resourceLocation, String string) {
         this.inputStream = inputStream;
         ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
         new Exception().printStackTrace(new PrintStream(byteArrayOutputStream));
         this.message = "Leaked resource: '" + resourceLocation + "' loaded from pack: '" + string + "'\n" + byteArrayOutputStream.toString();
      }
   }
}
