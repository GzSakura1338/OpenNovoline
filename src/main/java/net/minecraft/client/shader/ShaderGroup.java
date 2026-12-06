package net.minecraft.client.shader;

import com.google.common.base.Charsets;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;
import net.minecraft.client.renderer.texture.ITextureObject;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.IResource;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.util.JsonException;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.io.IOUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.vector.Matrix4f;

public class ShaderGroup {
   private final Map<String, Framebuffer> mapFramebuffers;
   private final Framebuffer mainFramebuffer;
   private int mainFramebufferWidth;
   private final List<Framebuffer> listFramebuffers;
   private Matrix4f projectionMatrix;
   public final List<Shader> listShaders = Lists.<Shader>newArrayList();
   private final String shaderGroupName;
   private float accumulatedTime;
   private int mainFramebufferHeight;
   private final IResourceManager resourceManager;
   private float lastPartialTicks;

   public Shader addShader(String string, Framebuffer framebuffer, Framebuffer framebuffer2) throws IOException {
      Shader shader = new Shader(this.resourceManager, string, framebuffer, framebuffer2);
      this.listShaders.add(this.listShaders.size(), shader);
      return shader;
   }

   public void parsePass(TextureManager textureManager, JsonElement jsonElement) throws IOException {
      JsonObject jsonObject = JsonUtils.getJsonObject(jsonElement, "pass");
      String string = JsonUtils.getString(jsonObject, "name");
      String string2 = JsonUtils.getString(jsonObject, "intarget");
      String string3 = JsonUtils.getString(jsonObject, "outtarget");
      Framebuffer framebuffer = this.getFramebuffer(string2);
      Framebuffer framebuffer2 = this.getFramebuffer(string3);
      if (framebuffer == null) {
         throw new JsonException("Input target '" + string2 + "' does not exist");
      } else if (framebuffer2 == null) {
         throw new JsonException("Output target '" + string3 + "' does not exist");
      } else {
         Shader shader = this.addShader(string, framebuffer, framebuffer2);
         JsonArray jsonArray = JsonUtils.getJsonArray(jsonObject, "auxtargets", null);
         if (jsonArray != null) {
            int n = 0;

            for (JsonElement jsonElement2 : jsonArray) {
               try {
                  JsonObject jsonObject2 = JsonUtils.getJsonObject(jsonElement2, "auxtarget");
                  String string4 = JsonUtils.getString(jsonObject2, "name");
                  String string5 = JsonUtils.getString(jsonObject2, "id");
                  Framebuffer framebuffer3 = this.getFramebuffer(string5);
                  if (framebuffer3 == null) {
                     ResourceLocation resourceLocation = new ResourceLocation("textures/effect/" + string5 + ".png");

                     try {
                        this.resourceManager.getResource(resourceLocation);
                     } catch (FileNotFoundException fileNotFoundException) {
                        throw new JsonException("Render target or texture '" + string5 + "' does not exist");
                     }

                     textureManager.bindTexture(resourceLocation);
                     ITextureObject iTextureObject = textureManager.getTexture(resourceLocation);
                     int n2 = JsonUtils.getInt(jsonObject2, "width");
                     int n3 = JsonUtils.getInt(jsonObject2, "height");
                     boolean flag = JsonUtils.getBoolean(jsonObject2, "bilinear");
                     if (flag) {
                        GL11.glTexParameteri(3553, 10241, 9729);
                        GL11.glTexParameteri(3553, 10240, 9729);
                     } else {
                        GL11.glTexParameteri(3553, 10241, 9728);
                        GL11.glTexParameteri(3553, 10240, 9728);
                     }

                     shader.addAuxFramebuffer(string4, iTextureObject.getGlTextureId(), n2, n3);
                  } else {
                     shader.addAuxFramebuffer(string4, framebuffer3, framebuffer3.framebufferTextureWidth, framebuffer3.framebufferTextureHeight);
                  }
               } catch (Exception exception) {
                  JsonException jsonException = JsonException.forException(exception);
                  jsonException.prependJsonKey("auxtargets[" + n + "]");
                  throw jsonException;
               }

               n++;
            }
         }

         JsonArray jsonArray2 = JsonUtils.getJsonArray(jsonObject, "uniforms", null);
         if (jsonArray2 != null) {
            int n4 = 0;

            for (JsonElement jsonElement3 : jsonArray2) {
               try {
                  this.initUniform(jsonElement3);
               } catch (Exception exception2) {
                  JsonException jsonException2 = JsonException.forException(exception2);
                  jsonException2.prependJsonKey("uniforms[" + n4 + "]");
                  throw jsonException2;
               }

               n4++;
            }
         }
      }
   }

   private void resetProjectionMatrix() {
      this.projectionMatrix = new Matrix4f();
      this.projectionMatrix.setIdentity();
      this.projectionMatrix.m00 = 2.0F / this.mainFramebuffer.framebufferTextureWidth;
      this.projectionMatrix.m11 = 2.0F / -this.mainFramebuffer.framebufferTextureHeight;
      this.projectionMatrix.m22 = -0.0020001999F;
      this.projectionMatrix.m33 = 1.0F;
      this.projectionMatrix.m03 = -1.0F;
      this.projectionMatrix.m13 = 1.0F;
      this.projectionMatrix.m23 = -1.0001999F;
   }

   public void addFramebuffer(String string, int n, int n2) {
      Framebuffer framebuffer = new Framebuffer(n, n2, true);
      framebuffer.setFramebufferColor(0.0F, 0.0F, 0.0F, 0.0F);
      this.mapFramebuffers.put(string, framebuffer);
      if (n == this.mainFramebufferWidth && n2 == this.mainFramebufferHeight) {
         this.listFramebuffers.add(framebuffer);
      }
   }

   private Framebuffer getFramebuffer(String string) {
      return string == null ? null : (string.equals("minecraft:main") ? this.mainFramebuffer : (Framebuffer)this.mapFramebuffers.get(string));
   }

   public final String getShaderGroupName() {
      return this.shaderGroupName;
   }

   public ShaderGroup(TextureManager textureManager, IResourceManager resourceManager, Framebuffer framebuffer, ResourceLocation resourceLocation) throws IOException, JsonSyntaxException {
      this.mapFramebuffers = Maps.<String, Framebuffer>newHashMap();
      this.listFramebuffers = Lists.<Framebuffer>newArrayList();
      this.resourceManager = resourceManager;
      this.mainFramebuffer = framebuffer;
      this.accumulatedTime = 0.0F;
      this.lastPartialTicks = 0.0F;
      this.mainFramebufferWidth = framebuffer.framebufferWidth;
      this.mainFramebufferHeight = framebuffer.framebufferHeight;
      this.shaderGroupName = resourceLocation.toString();
      this.resetProjectionMatrix();
      this.parseGroup(textureManager, resourceLocation);
   }

   public void loadShaderGroup(float f) {
      if (f < this.lastPartialTicks) {
         this.accumulatedTime = this.accumulatedTime + (1.0F - this.lastPartialTicks);
         this.accumulatedTime += f;
      } else {
         this.accumulatedTime = this.accumulatedTime + (f - this.lastPartialTicks);
      }

      this.lastPartialTicks = f;

      while (this.accumulatedTime > 20.0F) {
         this.accumulatedTime -= 20.0F;
      }

      for (Shader shader : this.listShaders) {
         shader.loadShader(this.accumulatedTime / 20.0F);
      }
   }

   public void createBindFramebuffers(int n, int n2) {
      this.mainFramebufferWidth = this.mainFramebuffer.framebufferTextureWidth;
      this.mainFramebufferHeight = this.mainFramebuffer.framebufferTextureHeight;
      this.resetProjectionMatrix();

      for (Shader shader : this.listShaders) {
         shader.setProjectionMatrix(this.projectionMatrix);
      }

      for (Framebuffer framebuffer : this.listFramebuffers) {
         framebuffer.createBindFramebuffer(n, n2);
      }
   }

   public void initTarget(JsonElement jsonElement) throws JsonException {
      if (JsonUtils.isString(jsonElement)) {
         this.addFramebuffer(jsonElement.getAsString(), this.mainFramebufferWidth, this.mainFramebufferHeight);
      } else {
         JsonObject jsonObject = JsonUtils.getJsonObject(jsonElement, "target");
         String string = JsonUtils.getString(jsonObject, "name");
         int n = JsonUtils.getInt(jsonObject, "width", this.mainFramebufferWidth);
         int n2 = JsonUtils.getInt(jsonObject, "height", this.mainFramebufferHeight);
         if (this.mapFramebuffers.containsKey(string)) {
            throw new JsonException(string + " is already defined");
         }

         this.addFramebuffer(string, n, n2);
      }
   }

   private void initUniform(JsonElement jsonElement) throws JsonException {
      JsonObject jsonObject = JsonUtils.getJsonObject(jsonElement, "uniform");
      String string = JsonUtils.getString(jsonObject, "name");
      ShaderUniform shaderUniform = ((Shader)this.listShaders.get(this.listShaders.size() - 1)).getShaderManager().getShaderUniform(string);
      if (shaderUniform == null) {
         throw new JsonException("Uniform '" + string + "' does not exist");
      } else {
         float[] fArray = new float[4];
         int n = 0;

         for (JsonElement jsonElement2 : JsonUtils.getJsonArray(jsonObject, "values")) {
            try {
               fArray[n] = JsonUtils.getFloat(jsonElement2, "value");
            } catch (Exception exception) {
               JsonException jsonException = JsonException.forException(exception);
               jsonException.prependJsonKey("values[" + n + "]");
               throw jsonException;
            }

            n++;
         }

         switch (n) {
            case 0:
            default:
               break;
            case 1:
               shaderUniform.set(fArray[0]);
               break;
            case 2:
               shaderUniform.set(fArray[0], fArray[1]);
               break;
            case 3:
               shaderUniform.set(fArray[0], fArray[1], fArray[2]);
               break;
            case 4:
               shaderUniform.set(fArray[0], fArray[1], fArray[2], fArray[3]);
         }
      }
   }

   public void parseGroup(TextureManager textureManager, ResourceLocation resourceLocation) throws IOException, JsonSyntaxException {
      JsonParser jsonParser = new JsonParser();
      InputStream inputStream = null;

      try {
         IResource iResource = this.resourceManager.getResource(resourceLocation);
         inputStream = iResource.getInputStream();
         JsonObject asJsonObject = jsonParser.parse(IOUtils.toString(inputStream, Charsets.UTF_8)).getAsJsonObject();
         if (JsonUtils.isJsonArray(asJsonObject, "targets")) {
            JsonArray jsonArray = asJsonObject.getAsJsonArray("targets");
            int n = 0;

            for (JsonElement jsonElement : jsonArray) {
               try {
                  this.initTarget(jsonElement);
               } catch (Exception exception) {
                  JsonException jsonException = JsonException.forException(exception);
                  jsonException.prependJsonKey("targets[" + n + "]");
                  throw jsonException;
               }

               n++;
            }
         }

         if (JsonUtils.isJsonArray(asJsonObject, "passes")) {
            JsonArray jsonArray2 = asJsonObject.getAsJsonArray("passes");
            int n2 = 0;

            for (JsonElement jsonElement2 : jsonArray2) {
               try {
                  this.parsePass(textureManager, jsonElement2);
               } catch (Exception exception2) {
                  JsonException jsonException2 = JsonException.forException(exception2);
                  jsonException2.prependJsonKey("passes[" + n2 + "]");
                  throw jsonException2;
               }

               n2++;
            }
         }
      } catch (Exception exception3) {
         JsonException jsonException3 = JsonException.forException(exception3);
         jsonException3.setFilename(resourceLocation.getResourcePath());
         throw jsonException3;
      } finally {
         IOUtils.closeQuietly(inputStream);
      }
   }

   public void deleteShaderGroup() {
      for (Framebuffer framebuffer : this.mapFramebuffers.values()) {
         framebuffer.deleteFramebuffer();
      }

      for (Shader shader : this.listShaders) {
         shader.deleteShader();
      }

      this.listShaders.clear();
   }

   public Framebuffer getFramebufferRaw(String string) {
      return (Framebuffer)this.mapFramebuffers.get(string);
   }
}
