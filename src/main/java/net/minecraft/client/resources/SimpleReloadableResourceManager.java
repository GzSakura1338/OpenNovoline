package net.minecraft.client.resources;

import com.google.common.base.Function;
import com.google.common.base.Joiner;
import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.resources.data.IMetadataSerializer;
import net.minecraft.util.ResourceLocation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class SimpleReloadableResourceManager implements IReloadableResourceManager {
   private static final Logger logger = LogManager.getLogger();
   private static final Joiner joinerResourcePacks = Joiner.on(", ");
   private final Map<String, FallbackResourceManager> domainResourceManagers = Maps.<String, FallbackResourceManager>newHashMap();
   private final IMetadataSerializer rmMetadataSerializer;
   private final List<IResourceManagerReloadListener> reloadListeners = Lists.<IResourceManagerReloadListener>newArrayList();
   private final Set<String> setResourceDomains = Sets.<String>newLinkedHashSet();

   public void reloadResourcePack(IResourcePack iResourcePack) {
      for (String string : iResourcePack.getResourceDomains()) {
         this.setResourceDomains.add(string);
         FallbackResourceManager fallbackResourceManager = (FallbackResourceManager)this.domainResourceManagers.get(string);
         if (fallbackResourceManager == null) {
            fallbackResourceManager = new FallbackResourceManager(this.rmMetadataSerializer);
            this.domainResourceManagers.put(string, fallbackResourceManager);
         }

         fallbackResourceManager.addResourcePack(iResourcePack);
      }
   }

   @Override
   public void reloadResources(List<IResourcePack> list) {
      this.clearResources();
      logger.info("Reloading ResourceManager: " + joinerResourcePacks.join(Iterables.transform(list, new Function<IResourcePack, String>() {
         public String apply(IResourcePack iResourcePack) {
            return iResourcePack.getPackName();
         }
      })));

      for (IResourcePack iResourcePack2 : list) {
         this.reloadResourcePack(iResourcePack2);
      }

      this.notifyReloadListeners();
   }

   @Override
   public IResource getResource(ResourceLocation resourceLocation) throws IOException {
      IResourceManager iResourceManager = (IResourceManager)this.domainResourceManagers.get(resourceLocation.getResourceDomain());
      if (iResourceManager != null) {
         return iResourceManager.getResource(resourceLocation);
      } else {
         throw new FileNotFoundException(resourceLocation.toString());
      }
   }

   private void notifyReloadListeners() {
      for (IResourceManagerReloadListener iResourceManagerReloadListener : this.reloadListeners) {
         iResourceManagerReloadListener.onResourceManagerReload(this);
      }
   }

   private void clearResources() {
      this.domainResourceManagers.clear();
      this.setResourceDomains.clear();
   }

   @Override
   public void registerReloadListener(IResourceManagerReloadListener iResourceManagerReloadListener) {
      this.reloadListeners.add(iResourceManagerReloadListener);
      iResourceManagerReloadListener.onResourceManagerReload(this);
   }

   public SimpleReloadableResourceManager(IMetadataSerializer rmMetadataSerializer) {
      this.rmMetadataSerializer = rmMetadataSerializer;
   }

   @Override
   public Set<String> getResourceDomains() {
      return this.setResourceDomains;
   }

   @Override
   public List<IResource> getAllResources(ResourceLocation resourceLocation) throws IOException {
      IResourceManager iResourceManager = (IResourceManager)this.domainResourceManagers.get(resourceLocation.getResourceDomain());
      if (iResourceManager != null) {
         return iResourceManager.getAllResources(resourceLocation);
      } else {
         throw new FileNotFoundException(resourceLocation.toString());
      }
   }
}
