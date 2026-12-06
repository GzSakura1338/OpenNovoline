package net.minecraft.client.renderer.block.model;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.JsonUtils;

public class BlockPartFace {
   public final BlockFaceUV blockFaceUV;
   public final int tintIndex;
   public final EnumFacing cullFace;
   public final String texture;

   public BlockPartFace(EnumFacing cullFace, int tintIndex, String texture, BlockFaceUV blockFaceUV) {
      this.cullFace = cullFace;
      this.tintIndex = tintIndex;
      this.texture = texture;
      this.blockFaceUV = blockFaceUV;
   }

   public static class Deserializer implements JsonDeserializer<BlockPartFace> {
      private String parseTexture(JsonObject jsonObject) {
         return JsonUtils.getString(jsonObject, "texture");
      }

      private EnumFacing parseCullFace(JsonObject jsonObject) {
         String string = JsonUtils.getString(jsonObject, "cullface", "");
         return EnumFacing.byName(string);
      }

      public BlockPartFace deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
         JsonObject asJsonObject = jsonElement.getAsJsonObject();
         EnumFacing enumFacing = this.parseCullFace(asJsonObject);
         int n = this.parseTintIndex(asJsonObject);
         String string = this.parseTexture(asJsonObject);
         BlockFaceUV blockFaceUV = jsonDeserializationContext.deserialize(asJsonObject, BlockFaceUV.class);
         return new BlockPartFace(enumFacing, n, string, blockFaceUV);
      }

      public int parseTintIndex(JsonObject jsonObject) {
         return JsonUtils.getInt(jsonObject, "tintindex", -1);
      }
   }
}
