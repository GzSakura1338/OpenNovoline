package net.optifine.shaders;

import java.io.InputStream;

public class ShaderPackNone implements IShaderPack {
   @Override
   public void close() {
   }

   @Override
   public boolean hasDirectory(String string) {
      return false;
   }

   @Override
   public InputStream getResourceAsStream(String string) {
      return null;
   }

   @Override
   public String getName() {
      return Shaders.text;
   }
}
