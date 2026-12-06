package net.optifine.shaders;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import net.optifine.util.StrUtils;

public class ShaderPackZip implements IShaderPack {
   public ZipFile packZipFile;
   public File packFile;

   @Override
   public void close() {
      if (this.packZipFile != null) {
         try {
            this.packZipFile.close();
         } catch (Exception exception) {
         }

         this.packZipFile = null;
      }
   }

   public ShaderPackZip(String string, File packFile) {
      this.packFile = packFile;
      this.packZipFile = null;
   }

   @Override
   public String getName() {
      return this.packFile.getName();
   }

   @Override
   public boolean hasDirectory(String string) {
      try {
         if (this.packZipFile == null) {
            this.packZipFile = new ZipFile(this.packFile);
         }

         String string2 = StrUtils.removePrefix(string, "/");
         ZipEntry zipEntry = this.packZipFile.getEntry(string2);
         return zipEntry != null;
      } catch (IOException ioException) {
         return false;
      }
   }

   @Override
   public InputStream getResourceAsStream(String string) {
      try {
         if (this.packZipFile == null) {
            this.packZipFile = new ZipFile(this.packFile);
         }

         String string2 = StrUtils.removePrefix(string, "/");
         ZipEntry zipEntry = this.packZipFile.getEntry(string2);
         return zipEntry == null ? null : this.packZipFile.getInputStream(zipEntry);
      } catch (Exception exception) {
         return null;
      }
   }
}
