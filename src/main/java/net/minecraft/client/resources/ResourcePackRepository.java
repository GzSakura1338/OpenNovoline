package net.minecraft.client.resources;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.google.common.hash.Hashing;
import com.google.common.io.Files;
import com.google.common.util.concurrent.FutureCallback;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.common.util.concurrent.SettableFuture;
import java.awt.image.BufferedImage;
import java.io.Closeable;
import java.io.File;
import java.io.FileFilter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreenWorking;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.data.IMetadataSerializer;
import net.minecraft.client.resources.data.PackMetadataSection;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.HttpUtil;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.io.comparator.LastModifiedFileComparator;
import org.apache.commons.io.filefilter.TrueFileFilter;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ResourcePackRepository {
   private static final Logger logger = LogManager.getLogger();
   private static final FileFilter resourcePackFilter = file -> file.isFile() && file.getName().endsWith(".zip")
      || file.isDirectory() && new File(file, "pack.mcmeta").isFile();
   private IResourcePack resourcePackInstance;
   private final List<ResourcePackRepository.Entry> repositoryEntries;
   public final IMetadataSerializer rprMetadataSerializer;
   private final ReentrantLock lock = new ReentrantLock();
   private ListenableFuture<Object> downloadingPacks;
   private List<ResourcePackRepository.Entry> repositoryEntriesAll = Lists.<ResourcePackRepository.Entry>newArrayList();
   public final IResourcePack rprDefaultResourcePack;
   private final File dirServerResourcepacks;
   private final File dirResourcepacks;

   public void clearResourcePack() {
      this.lock.lock();

      try {
         if (this.downloadingPacks != null) {
            this.downloadingPacks.cancel(true);
         }

         this.downloadingPacks = null;
         if (this.resourcePackInstance != null) {
            this.resourcePackInstance = null;
            Minecraft.getMinecraft().scheduleResourcesRefresh();
         }
      } finally {
         this.lock.unlock();
      }
   }

   public File getDirResourcepacks() {
      return this.dirResourcepacks;
   }

   public void setRepositories(List<ResourcePackRepository.Entry> list) {
      this.repositoryEntries.clear();
      this.repositoryEntries.addAll(list);
   }

   private List<File> getResourcePackFiles() {
      return this.dirResourcepacks.isDirectory() ? Arrays.asList(this.dirResourcepacks.listFiles(resourcePackFilter)) : Collections.emptyList();
   }

   private void deleteOldServerResourcesPacks() {
      ArrayList arrayList = Lists.newArrayList(FileUtils.listFiles(this.dirServerResourcepacks, TrueFileFilter.TRUE, null));
      arrayList.sort(LastModifiedFileComparator.LASTMODIFIED_REVERSE);
      int n = 0;

      for (File file : (Iterable<File>) (arrayList)) {
         if (n++ >= 10) {
            logger.info("Deleting old server resource pack " + file.getName());
            FileUtils.deleteQuietly(file);
         }
      }
   }

   public void updateRepositoryEntriesAll() {
      ArrayList arrayList = Lists.newArrayList();

      for (File file : this.getResourcePackFiles()) {
         ResourcePackRepository.Entry entry = new ResourcePackRepository.Entry(file, null);
         if (!this.repositoryEntriesAll.contains(entry)) {
            try {
               entry.updateResourcePack();
               arrayList.add(entry);
            } catch (Exception exception) {
               arrayList.remove(entry);
            }
         } else {
            int n = this.repositoryEntriesAll.indexOf(entry);
            if (n > -1 && n < this.repositoryEntriesAll.size()) {
               arrayList.add(this.repositoryEntriesAll.get(n));
            }
         }
      }

      this.repositoryEntriesAll.removeAll(arrayList);

      for (ResourcePackRepository.Entry entry2 : this.repositoryEntriesAll) {
         entry2.closeResourcePack();
      }

      this.repositoryEntriesAll = arrayList;
   }

   public IResourcePack getResourcePackInstance() {
      return this.resourcePackInstance;
   }

   public ResourcePackRepository(File dirResourcepacks, File dirServerResourcepacks, IResourcePack rprDefaultResourcePack, IMetadataSerializer rprMetadataSerializer, GameSettings gameSettings) {
      this.repositoryEntries = Lists.<ResourcePackRepository.Entry>newArrayList();
      this.dirResourcepacks = dirResourcepacks;
      this.dirServerResourcepacks = dirServerResourcepacks;
      this.rprDefaultResourcePack = rprDefaultResourcePack;
      this.rprMetadataSerializer = rprMetadataSerializer;
      this.fixDirResourcepacks();
      this.updateRepositoryEntriesAll();
      Iterator iterator = gameSettings.resourcePacks.iterator();

      while (iterator.hasNext()) {
         String string = (String)iterator.next();

         for (ResourcePackRepository.Entry entry : this.repositoryEntriesAll) {
            if (entry.getResourcePackName().equals(string)) {
               if (entry.getCompatibility() == 1 || gameSettings.incompatibleResourcePacks.contains(entry.getResourcePackName())) {
                  this.repositoryEntries.add(entry);
                  break;
               }

               iterator.remove();
               logger.warn("Removed selected resource pack {} because it's no longer compatible", entry.getResourcePackName());
            }
         }
      }
   }

   public ListenableFuture<Object> setResourcePackInstance(File file) {
      this.resourcePackInstance = new FileResourcePack(file);
      return Minecraft.getMinecraft().scheduleResourcesRefresh();
   }

   public List<ResourcePackRepository.Entry> getRepositoryEntriesAll() {
      return ImmutableList.copyOf(this.repositoryEntriesAll);
   }

   public ListenableFuture<Object> downloadResourcePack(String string, String string2) {
      String string3;
      if (string2.matches("^[a-f0-9]{40}$")) {
         string3 = string2;
      } else {
         string3 = "legacy";
      }

      File file = new File(this.dirServerResourcepacks, string3);
      this.lock.lock();

      try {
         this.clearResourcePack();
         if (file.exists() && string2.length() == 40) {
            try {
               String string4 = Hashing.sha1().hashBytes(Files.toByteArray(file)).toString();
               if (string4.equals(string2)) {
                  return this.setResourcePackInstance(file);
               }

               logger.warn("File " + file + " had wrong hash (expected " + string2 + ", found " + string4 + "). Deleting it.");
               FileUtils.deleteQuietly(file);
            } catch (IOException ioException) {
               logger.warn("File " + file + " couldn't be hashed. Deleting it.", ioException);
               FileUtils.deleteQuietly(file);
            }
         }

         this.deleteOldServerResourcesPacks();
         GuiScreenWorking guiScreenWorking = new GuiScreenWorking();
         Map sessionInfo = Minecraft.getSessionInfo();
         Minecraft minecraft = Minecraft.getMinecraft();
         Futures.getUnchecked(minecraft.addScheduledTask((Runnable)(() -> minecraft.displayGuiScreen(guiScreenWorking))));
         SettableFuture settableFuture = SettableFuture.create();
         this.downloadingPacks = HttpUtil.downloadResourcePack(file, string, sessionInfo, 52428800, guiScreenWorking, minecraft.getProxy());
         Futures.addCallback(this.downloadingPacks, new ResourcePackRepository.Anon3(this, file, settableFuture));
         return this.downloadingPacks;
      } finally {
         this.lock.unlock();
      }
   }

   private void fixDirResourcepacks() {
      if (this.dirResourcepacks.exists()) {
         if (!this.dirResourcepacks.isDirectory() && (!this.dirResourcepacks.delete() || !this.dirResourcepacks.mkdirs())) {
            logger.warn("Unable to recreate resourcepack folder, it exists but is not a directory: " + this.dirResourcepacks);
         }
      } else if (!this.dirResourcepacks.mkdirs()) {
         logger.warn("Unable to create resourcepack folder: " + this.dirResourcepacks);
      }
   }

   public List<ResourcePackRepository.Entry> getRepositoryEntries() {
      return ImmutableList.copyOf(this.repositoryEntries);
   }

   public static class Anon3 implements FutureCallback<Object> {
      public final ResourcePackRepository this$0;
      public final SettableFuture val$settableFuture;
      public final File val$file;

      @Override
      public void onSuccess(Object object) {
         this.this$0.setResourcePackInstance(this.val$file);
         this.val$settableFuture.set(null);
      }

      @Override
      public void onFailure(Throwable throwable) {
         this.val$settableFuture.setException(throwable);
      }

      public Anon3(ResourcePackRepository this$0, File val$file, SettableFuture val$settableFuture) {
         this.this$0 = this$0;
         this.val$file = val$file;
         this.val$settableFuture = val$settableFuture;
      }
   }

   public class Entry {
      private BufferedImage texturePackIcon;
      private ResourceLocation locationTexturePackIcon;
      private final File resourcePackFile;
      private PackMetadataSection rePackMetadataSection;
      private IResourcePack reResourcePack;

      public String getTexturePackDescription() {
         return this.rePackMetadataSection == null
            ? EnumChatFormatting.RED + "Invalid pack.mcmeta (or missing 'pack' section)"
            : this.rePackMetadataSection.getPackDescription().getFormattedText();
      }

      public boolean equals(Object object) {
         return this == object || object instanceof ResourcePackRepository.Entry && this.toString().equals(object.toString());
      }

      public void closeResourcePack() {
         if (this.reResourcePack instanceof Closeable) {
            IOUtils.closeQuietly((Closeable)this.reResourcePack);
         }
      }

      public void updateResourcePack() throws IOException {
         this.reResourcePack = (IResourcePack)(this.resourcePackFile.isDirectory()
            ? new FolderResourcePack(this.resourcePackFile)
            : new FileResourcePack(this.resourcePackFile));
         this.rePackMetadataSection = this.reResourcePack.getPackMetadata(ResourcePackRepository.this.rprMetadataSerializer, "pack");

         try {
            this.texturePackIcon = this.reResourcePack.getPackImage();
         } catch (IOException ioException) {
         }

         if (this.texturePackIcon == null) {
            this.texturePackIcon = ResourcePackRepository.this.rprDefaultResourcePack.getPackImage();
         }

         this.closeResourcePack();
      }

      public int getCompatibility() {
         return this.rePackMetadataSection.getPackFormat();
      }

      public String getResourcePackName() {
         return this.reResourcePack.getPackName();
      }

      private Entry(File resourcePackFile) {
         this.resourcePackFile = resourcePackFile;
      }

      public int hashCode() {
         return this.toString().hashCode();
      }

      public IResourcePack getResourcePack() {
         return this.reResourcePack;
      }

      public void bindTexturePackIcon(TextureManager textureManager) {
         if (this.locationTexturePackIcon == null) {
            this.locationTexturePackIcon = textureManager.getDynamicTextureLocation("texturepackicon", new DynamicTexture(this.texturePackIcon));
         }

         textureManager.bindTexture(this.locationTexturePackIcon);
      }

      public Entry(File resourcePackFile, ResourcePackRepository.Anon3 anon3) {
         this(resourcePackFile);
      }

      public String toString() {
         return String.format(
            "%s:%s:%d", this.resourcePackFile.getName(), this.resourcePackFile.isDirectory() ? "folder" : "zip", this.resourcePackFile.lastModified()
         );
      }
   }
}
