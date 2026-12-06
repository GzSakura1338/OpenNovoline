package net.optifine.shaders;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import net.optifine.util.StrUtils;

public class ShaderPackFolder implements IShaderPack {
   public File packFile;

   public ShaderPackFolder(String string, File packFile) {
      this.packFile = packFile;
   }

   @Override
   public String getName() {
      return this.packFile.getName();
   }

   @Override
   public void close() {
   }

   @Override
   public InputStream getResourceAsStream(String string) {
      try {
         String string2 = StrUtils.removePrefixSuffix(string, "/", "/");
         File file = new File(this.packFile, string2);
         return !file.exists() ? null : new BufferedInputStream(new FileInputStream(file));
      } catch (Exception exception) {
         return null;
      }
   }

   @Override
   public boolean hasDirectory(String string) {
      File file = new File(this.packFile, string.substring(1));
      boolean flag = false;
      return file.exists() && file.isDirectory();
   }
}
