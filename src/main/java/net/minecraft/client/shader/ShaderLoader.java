package net.minecraft.client.shader;

import com.google.common.collect.Maps;
import java.io.BufferedInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.Map;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.util.JsonException;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.lwjgl.BufferUtils;

public class ShaderLoader {
   private int shaderAttachCount = 0;
   private final ShaderLoader.ShaderType shaderType;
   private final String shaderFilename;
   private int shader;

   public void attachShader(ShaderManager shaderManager) {
      this.shaderAttachCount++;
      OpenGlHelper.glAttachShader(shaderManager.getProgram(), this.shader);
   }

   public void deleteShader(ShaderManager shaderManager) {
      this.shaderAttachCount--;
      if (this.shaderAttachCount <= 0) {
         OpenGlHelper.glDeleteShader(this.shader);
         this.shaderType.getLoadedShaders().remove(this.shaderFilename);
      }
   }

   public String getShaderFilename() {
      return this.shaderFilename;
   }

   public static byte[] toByteArray(BufferedInputStream bufferedInputStream) throws IOException {
      byte[] bArray;
      try {
         bArray = IOUtils.toByteArray(bufferedInputStream);
      } finally {
         bufferedInputStream.close();
      }

      return bArray;
   }

   private ShaderLoader(ShaderLoader.ShaderType shaderType, int shader, String shaderFilename) {
      this.shaderType = shaderType;
      this.shader = shader;
      this.shaderFilename = shaderFilename;
   }

   public static ShaderLoader loadShader(IResourceManager iResourceManager, ShaderLoader.ShaderType shaderType, String string) throws IOException {
      ShaderLoader shaderLoader = (ShaderLoader)shaderType.getLoadedShaders().get(string);
      if (shaderLoader == null) {
         ResourceLocation resourceLocation = new ResourceLocation("shaders/program/" + string + shaderType.getShaderExtension());
         BufferedInputStream bufferedInputStream = new BufferedInputStream(iResourceManager.getResource(resourceLocation).getInputStream());
         byte[] bArray = toByteArray(bufferedInputStream);
         ByteBuffer byteBuffer = BufferUtils.createByteBuffer(bArray.length);
         byteBuffer.put(bArray);
         byteBuffer.position(0);
         int n = OpenGlHelper.glCreateShader(shaderType.getShaderMode());
         OpenGlHelper.glShaderSource(n, byteBuffer);
         OpenGlHelper.glCompileShader(n);
         if (OpenGlHelper.glGetShaderi(n, OpenGlHelper.GL_COMPILE_STATUS) == 0) {
            String string2 = StringUtils.trim(OpenGlHelper.glGetShaderInfoLog(n, 32768));
            JsonException jsonException = new JsonException("Couldn't compile " + shaderType.getShaderName() + " program: " + string2);
            jsonException.setFilename(resourceLocation.getResourcePath());
            throw jsonException;
         }

         shaderLoader = new ShaderLoader(shaderType, n, string);
         shaderType.getLoadedShaders().put(string, shaderLoader);
      }

      return shaderLoader;
   }

   public static enum ShaderType {
      VERTEX("vertex", ".vsh", OpenGlHelper.GL_VERTEX_SHADER),
      FRAGMENT("fragment", ".fsh", OpenGlHelper.GL_FRAGMENT_SHADER);

      private final int shaderMode;
      private final String shaderName;
      private final String shaderExtension;
      private final Map<String, ShaderLoader> loadedShaders = Maps.<String, ShaderLoader>newHashMap();

      public String getShaderName() {
         return this.shaderName;
      }

      public int getShaderMode() {
         return this.shaderMode;
      }

      public String getShaderExtension() {
         return this.shaderExtension;
      }

      private ShaderType(String shaderName, String shaderExtension, int shaderMode) {
         this.shaderName = shaderName;
         this.shaderExtension = shaderExtension;
         this.shaderMode = shaderMode;
      }

      public Map<String, ShaderLoader> getLoadedShaders() {
         return this.loadedShaders;
      }
   }
}
