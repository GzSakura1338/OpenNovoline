package net.minecraft.client.resources;

import com.google.common.collect.Sets;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashSet;
import java.util.Set;
import org.apache.commons.io.filefilter.DirectoryFileFilter;

public class FolderResourcePack extends AbstractResourcePack {
   @Override
   public boolean hasResourceName(String string) {
      return new File(this.resourcePackFile, string).isFile();
   }

   @Override
   public InputStream getInputStreamByName(String string) throws IOException {
      return new BufferedInputStream(new FileInputStream(new File(this.resourcePackFile, string)));
   }

   @Override
   public Set<String> getResourceDomains() {
      HashSet hashSet = Sets.newHashSet();
      File file = new File(this.resourcePackFile, "assets/");
      if (file.isDirectory()) {
         for (File file2 : file.listFiles((java.io.FileFilter)DirectoryFileFilter.DIRECTORY)) {
            String string = AbstractResourcePack.getRelativeName(file, file2);
            if (!string.equals(string.toLowerCase())) {
               this.logNameNotLowercase(string);
            } else {
               hashSet.add(string.substring(0, string.length() - 1));
            }
         }
      }

      return hashSet;
   }

   public FolderResourcePack(File resourcePackFile) {
      super(resourcePackFile);
   }
}
