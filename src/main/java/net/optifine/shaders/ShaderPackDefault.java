package net.optifine.shaders;

import java.io.InputStream;

public class ShaderPackDefault implements IShaderPack {
   @Override
   public String getName() {
      return Shaders.text4;
   }

   @Override
   public boolean hasDirectory(String string) {
      return false;
   }

   @Override
   public void close() {
   }

   @Override
   public InputStream getResourceAsStream(String string) {
      return ShaderPackDefault.class.getResourceAsStream(string);
   }
}
