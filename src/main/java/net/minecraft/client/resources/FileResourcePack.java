package net.minecraft.client.resources;

import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.io.Closeable;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public class FileResourcePack extends AbstractResourcePack implements Closeable {
   public static final Splitter entryNameSplitter = Splitter.on('/').omitEmptyStrings().limit(3);
   private ZipFile resourcePackZipFile;

   public void finalize() throws Throwable {
      this.close();
      super.finalize();
   }

   private ZipFile getResourcePackZipFile() throws IOException {
      if (this.resourcePackZipFile == null) {
         this.resourcePackZipFile = new ZipFile(this.resourcePackFile);
      }

      return this.resourcePackZipFile;
   }

   public void close() throws IOException {
      if (this.resourcePackZipFile != null) {
         this.resourcePackZipFile.close();
         this.resourcePackZipFile = null;
      }
   }

   @Override
   public InputStream getInputStreamByName(String string) throws IOException {
      ZipFile resourcePackZipFile = this.getResourcePackZipFile();
      ZipEntry zipEntry = resourcePackZipFile.getEntry(string);
      if (zipEntry == null) {
         throw new ResourcePackFileNotFoundException(this.resourcePackFile, string);
      } else {
         return resourcePackZipFile.getInputStream(zipEntry);
      }
   }

   @Override
   public Set<String> getResourceDomains() {
      ZipFile zipFile;
      try {
         zipFile = this.getResourcePackZipFile();
      } catch (IOException ioException) {
         return Collections.emptySet();
      }

      Enumeration enumeration = zipFile.entries();
      HashSet hashSet = Sets.newHashSet();

      while (enumeration.hasMoreElements()) {
         ZipEntry zipEntry = (ZipEntry)enumeration.nextElement();
         String name = zipEntry.getName();
         if (name.startsWith("assets/")) {
            ArrayList arrayList = Lists.newArrayList(entryNameSplitter.split(name));
            if (arrayList.size() > 1) {
               String string = (String)arrayList.get(1);
               if (!string.equals(string.toLowerCase())) {
                  this.logNameNotLowercase(string);
               } else {
                  hashSet.add(string);
               }
            }
         }
      }

      return hashSet;
   }

   public FileResourcePack(File resourcePackFile) {
      super(resourcePackFile);
   }

   @Override
   public boolean hasResourceName(String string) {
      try {
         return this.getResourcePackZipFile().getEntry(string) != null;
      } catch (IOException ioException) {
         return false;
      }
   }
}
