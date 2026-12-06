package net.minecraft.client.shader;

import com.google.common.base.Charsets;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.texture.ITextureObject;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.util.JsonBlendingMode;
import net.minecraft.client.util.JsonException;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ShaderManager {
   private static final Logger logger = LogManager.getLogger();
   private static final ShaderDefault defaultShaderUniform = new ShaderDefault();
   private static ShaderManager staticShaderManager = null;
   private static int currentProgram = -1;
   private static boolean shaderStateDirty = true;
   private final ShaderLoader vertexShaderLoader;
   private final List<String> samplerNames;
   private final Map<String, Object> shaderSamplers = Maps.<String, Object>newHashMap();
   private final boolean useFaceCulling;
   private final List<Integer> shaderUniformLocations;
   private final List<Integer> shaderSamplerLocations;
   private final List<Integer> attribLocations;
   private boolean isDirty;
   private final List<ShaderUniform> shaderUniforms;
   private final JsonBlendingMode blendingMode;
   private final Map<String, ShaderUniform> mappedShaderUniforms;
   private final ShaderLoader fragmentShaderLoader;
   private final int program;
   private final String programFilename;
   private final List<String> attributes;

   public void deleteShader() {
      ShaderLinkHelper.getStaticShaderLinkHelper().deleteShader(this);
   }

   public void addSamplerTexture(String string, Object object) {
      this.shaderSamplers.remove(string);
      this.shaderSamplers.put(string, object);
      this.markDirty();
   }

   private void parseSampler(JsonElement jsonElement) throws JsonException {
      JsonObject jsonObject = JsonUtils.getJsonObject(jsonElement, "sampler");
      String string = JsonUtils.getString(jsonObject, "name");
      if (!JsonUtils.isString(jsonObject, "file")) {
         this.shaderSamplers.put(string, null);
         this.samplerNames.add(string);
      } else {
         this.samplerNames.add(string);
      }
   }

   public ShaderManager(IResourceManager iResourceManager, String string) throws IOException {
      this.samplerNames = Lists.<String>newArrayList();
      this.shaderSamplerLocations = Lists.<Integer>newArrayList();
      this.shaderUniforms = Lists.<ShaderUniform>newArrayList();
      this.shaderUniformLocations = Lists.<Integer>newArrayList();
      this.mappedShaderUniforms = Maps.<String, ShaderUniform>newHashMap();
      JsonParser jsonParser = new JsonParser();
      ResourceLocation resourceLocation = new ResourceLocation("shaders/program/" + string + ".json");
      this.programFilename = string;
      InputStream inputStream = null;

      try {
         inputStream = iResourceManager.getResource(resourceLocation).getInputStream();
         JsonObject asJsonObject = jsonParser.parse(IOUtils.toString(inputStream, Charsets.UTF_8)).getAsJsonObject();
         String string2 = JsonUtils.getString(asJsonObject, "vertex");
         String string3 = JsonUtils.getString(asJsonObject, "fragment");
         JsonArray jsonArray = JsonUtils.getJsonArray(asJsonObject, "samplers", null);
         if (jsonArray != null) {
            int n = 0;

            for (JsonElement jsonElement : jsonArray) {
               try {
                  this.parseSampler(jsonElement);
               } catch (Exception exception) {
                  JsonException jsonException = JsonException.forException(exception);
                  jsonException.prependJsonKey("samplers[" + n + "]");
                  throw jsonException;
               }

               n++;
            }
         }

         JsonArray jsonArray2 = JsonUtils.getJsonArray(asJsonObject, "attributes", null);
         if (jsonArray2 != null) {
            int n2 = 0;
            this.attribLocations = Lists.<Integer>newArrayListWithCapacity(jsonArray2.size());
            this.attributes = Lists.<String>newArrayListWithCapacity(jsonArray2.size());

            for (JsonElement jsonElement2 : jsonArray2) {
               try {
                  this.attributes.add(JsonUtils.getString(jsonElement2, "attribute"));
               } catch (Exception exception2) {
                  JsonException jsonException2 = JsonException.forException(exception2);
                  jsonException2.prependJsonKey("attributes[" + n2 + "]");
                  throw jsonException2;
               }

               n2++;
            }
         } else {
            this.attribLocations = null;
            this.attributes = null;
         }

         JsonArray jsonArray3 = JsonUtils.getJsonArray(asJsonObject, "uniforms", null);
         if (jsonArray3 != null) {
            int n3 = 0;

            for (JsonElement jsonElement3 : jsonArray3) {
               try {
                  this.parseUniform(jsonElement3);
               } catch (Exception exception3) {
                  JsonException jsonException3 = JsonException.forException(exception3);
                  jsonException3.prependJsonKey("uniforms[" + n3 + "]");
                  throw jsonException3;
               }

               n3++;
            }
         }

         this.blendingMode = JsonBlendingMode.fromJson(JsonUtils.getJsonObject(asJsonObject, "blend", null));
         this.useFaceCulling = JsonUtils.getBoolean(asJsonObject, "cull", true);
         this.vertexShaderLoader = ShaderLoader.loadShader(iResourceManager, ShaderLoader.ShaderType.VERTEX, string2);
         this.fragmentShaderLoader = ShaderLoader.loadShader(iResourceManager, ShaderLoader.ShaderType.FRAGMENT, string3);
         this.program = ShaderLinkHelper.getStaticShaderLinkHelper().createProgram();
         ShaderLinkHelper.getStaticShaderLinkHelper().linkProgram(this);
         this.setupUniforms();
         if (this.attributes != null) {
            for (String string4 : this.attributes) {
               int n4 = OpenGlHelper.glGetAttribLocation(this.program, string4);
               this.attribLocations.add(n4);
            }
         }
      } catch (Exception exception4) {
         JsonException jsonException4 = JsonException.forException(exception4);
         jsonException4.setFilename(resourceLocation.getResourcePath());
         throw jsonException4;
      } finally {
         IOUtils.closeQuietly(inputStream);
      }

      this.markDirty();
   }

   private void parseUniform(JsonElement jsonElement) throws JsonException {
      JsonObject jsonObject = JsonUtils.getJsonObject(jsonElement, "uniform");
      String string = JsonUtils.getString(jsonObject, "name");
      int n = ShaderUniform.parseType(JsonUtils.getString(jsonObject, "type"));
      int n2 = JsonUtils.getInt(jsonObject, "count");
      float[] fArray = new float[Math.max(n2, 16)];
      JsonArray jsonArray = JsonUtils.getJsonArray(jsonObject, "values");
      if (jsonArray.size() != n2 && jsonArray.size() > 1) {
         throw new JsonException("Invalid amount of values specified (expected " + n2 + ", found " + jsonArray.size() + ")");
      } else {
         int n3 = 0;

         for (JsonElement jsonElement2 : jsonArray) {
            try {
               fArray[n3] = JsonUtils.getFloat(jsonElement2, "value");
            } catch (Exception exception) {
               JsonException jsonException = JsonException.forException(exception);
               jsonException.prependJsonKey("values[" + n3 + "]");
               throw jsonException;
            }

            n3++;
         }

         if (n2 > 1 && jsonArray.size() == 1) {
            while (n3 < n2) {
               fArray[n3] = fArray[0];
               n3++;
            }
         }

         int n4 = n2 > 1 && n2 <= 4 && n < 8 ? n2 - 1 : 0;
         ShaderUniform shaderUniform = new ShaderUniform(string, n + n4, n2, this);
         if (n <= 3) {
            shaderUniform.set((int)fArray[0], (int)fArray[1], (int)fArray[2], (int)fArray[3]);
         } else if (n <= 7) {
            shaderUniform.setFloatComponents(fArray[0], fArray[1], fArray[2], fArray[3]);
         } else {
            shaderUniform.set(fArray);
         }

         this.shaderUniforms.add(shaderUniform);
      }
   }

   public void markDirty() {
      this.isDirty = true;
   }

   public ShaderLoader getVertexShaderLoader() {
      return this.vertexShaderLoader;
   }

   public void endShader() {
      OpenGlHelper.glUseProgram(0);
      currentProgram = -1;
      staticShaderManager = null;
      shaderStateDirty = true;

      for (int i = 0; i < this.shaderSamplerLocations.size(); i++) {
         if (this.shaderSamplers.get(this.samplerNames.get(i)) != null) {
            GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit + i);
            GlStateManager.bindTexture(0);
         }
      }
   }

   public void useShader() {
      this.isDirty = false;
      staticShaderManager = this;
      this.blendingMode.apply();
      if (this.program != currentProgram) {
         OpenGlHelper.glUseProgram(this.program);
         currentProgram = this.program;
      }

      if (this.useFaceCulling) {
         GlStateManager.enableCull();
      } else {
         GlStateManager.disableCull();
      }

      for (int i = 0; i < this.shaderSamplerLocations.size(); i++) {
         if (this.shaderSamplers.get(this.samplerNames.get(i)) != null) {
            GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit + i);
            GlStateManager.enableTexture2D();
            Object object = this.shaderSamplers.get(this.samplerNames.get(i));
            int n = -1;
            if (object instanceof Framebuffer) {
               n = ((Framebuffer)object).framebufferTexture;
            } else if (object instanceof ITextureObject) {
               n = ((ITextureObject)object).getGlTextureId();
            } else if (object instanceof Integer) {
               n = (Integer)object;
            }

            if (n != -1) {
               GlStateManager.bindTexture(n);
               OpenGlHelper.glUniform1i(OpenGlHelper.glGetUniformLocation(this.program, (CharSequence)this.samplerNames.get(i)), i);
            }
         }
      }

      for (ShaderUniform shaderUniform : this.shaderUniforms) {
         shaderUniform.upload();
      }
   }

   private void setupUniforms() {
      int n = 0;

      for (int i = 0; n < this.samplerNames.size(); i++) {
         String string = (String)this.samplerNames.get(n);
         int n2 = OpenGlHelper.glGetUniformLocation(this.program, string);
         if (n2 == -1) {
            logger.warn("Shader " + this.programFilename + "could not find sampler named " + string + " in the specified shader program.");
            this.shaderSamplers.remove(string);
            this.samplerNames.remove(i);
            i--;
         } else {
            this.shaderSamplerLocations.add(n2);
         }

         n++;
      }

      for (ShaderUniform shaderUniform : this.shaderUniforms) {
         String shaderName = shaderUniform.getShaderName();
         int n3 = OpenGlHelper.glGetUniformLocation(this.program, shaderName);
         if (n3 == -1) {
            logger.warn("Could not find uniform named " + shaderName + " in the specified shader program.");
         } else {
            this.shaderUniformLocations.add(n3);
            shaderUniform.setUniformLocation(n3);
            this.mappedShaderUniforms.put(shaderName, shaderUniform);
         }
      }
   }

   public int getProgram() {
      return this.program;
   }

   public ShaderLoader getFragmentShaderLoader() {
      return this.fragmentShaderLoader;
   }

   public ShaderUniform getShaderUniform(String string) {
      return (ShaderUniform)this.mappedShaderUniforms.getOrDefault(string, null);
   }

   public ShaderUniform getShaderUniformOrDefault(String string) {
      return (ShaderUniform)this.mappedShaderUniforms.getOrDefault(string, defaultShaderUniform);
   }
}
