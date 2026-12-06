package net.optifine.shaders;

import java.io.InputStream;

public interface IShaderPack {
   InputStream getResourceAsStream(String string);

   boolean hasDirectory(String string);

   String getName();

   void close();
}
