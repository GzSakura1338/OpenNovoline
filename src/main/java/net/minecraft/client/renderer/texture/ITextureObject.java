package net.minecraft.client.renderer.texture;

import java.io.IOException;
import net.minecraft.client.resources.IResourceManager;
import net.optifine.shaders.MultiTexID;

public interface ITextureObject {
   int getGlTextureId();

   void loadTexture(IResourceManager iResourceManager) throws IOException;

   MultiTexID getMultiTexID();

   void restoreLastBlurMipmap();

   void setBlurMipmap(boolean flag, boolean flag2);
}
