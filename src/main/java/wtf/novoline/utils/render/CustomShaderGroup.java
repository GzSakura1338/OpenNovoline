package wtf.novoline.utils.render;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import java.io.IOException;
import java.util.Locale;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.shader.Framebuffer;
import net.minecraft.client.shader.ShaderGroup;
import net.minecraft.client.util.JsonException;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.ResourceLocation;

public class CustomShaderGroup extends ShaderGroup {
   @Override
   public void parseGroup(TextureManager textureManager, ResourceLocation resourceLocation) throws IOException, JsonSyntaxException {
      JsonObject jsonObject = this.getJsonObject();
      int n = 67;
      if (JsonUtils.isJsonArray(jsonObject, "targets")) {
         JsonArray jsonArray = jsonObject.getAsJsonArray("targets");
         int n2 = 0;

         for (JsonElement jsonElement : jsonArray) {
            try {
               super.initTarget(jsonElement);
            } catch (Exception exception) {
               JsonException jsonException = JsonException.forException(exception);
               jsonException.prependJsonKey("targets[" + n2 + "]");
               throw jsonException;
            }

            n2++;
         }
      }

      if (JsonUtils.isJsonArray(jsonObject, "passes")) {
         JsonArray jsonArray2 = jsonObject.getAsJsonArray("passes");
         int n3 = 0;

         for (JsonElement jsonElement2 : jsonArray2) {
            try {
               super.parsePass(textureManager, jsonElement2);
            } catch (Exception exception2) {
               JsonException jsonException2 = JsonException.forException(exception2);
               jsonException2.prependJsonKey("passes[" + n3 + "]");
               throw jsonException2;
            }

            n3++;
         }
      }
   }

   public JsonObject getJsonObject() {
      String string = "{\"targets\":[\"swap\",\"previous\"],\"passes\":[{\"name\":\"phosphor\",\"intarget\":\"minecraft:main\",\"outtarget\":\"swap\",\"auxtargets\":[{\"name\":\"PrevSampler\",\"id\":\"previous\"}],\"uniforms\":[{\"name\":\"Phosphor\",\"values\":[%.2f, %.2f, %.2f]}]},{\"name\":\"blit\",\"intarget\":\"swap\",\"outtarget\":\"previous\"},{\"name\":\"blit\",\"intarget\":\"swap\",\"outtarget\":\"minecraft:main\"}]}";
      boolean flag = false;
      double d = 3.6900000000000004;
      return new JsonParser().parse(String.format(Locale.ENGLISH, string, d, d, d)).getAsJsonObject();
   }

   public CustomShaderGroup(TextureManager textureManager, IResourceManager resourceManager, Framebuffer framebuffer, ResourceLocation resourceLocation) throws IOException, JsonSyntaxException {
      super(textureManager, resourceManager, framebuffer, resourceLocation);
   }
}
