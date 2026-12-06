package net.minecraft.client.renderer.block.model;

import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.MathHelper;
import org.lwjgl.util.vector.Vector3f;

public class ItemTransformVec3f {
   public static final ItemTransformVec3f DEFAULT = new ItemTransformVec3f(new Vector3f(), new Vector3f(), new Vector3f(1.0F, 1.0F, 1.0F));
   public final Vector3f scale;
   public final Vector3f rotation;
   public final Vector3f translation;

   public boolean equals(Object object) {
      if (this == object) {
         return true;
      } else if (this.getClass() != object.getClass()) {
         return false;
      } else {
         ItemTransformVec3f itemTransformVec3f = (ItemTransformVec3f)object;
         return this.rotation.equals(itemTransformVec3f.rotation) && this.scale.equals(itemTransformVec3f.scale) && this.translation.equals(itemTransformVec3f.translation);
      }
   }

   public ItemTransformVec3f(Vector3f vector3f, Vector3f vector3f2, Vector3f vector3f3) {
      this.rotation = new Vector3f(vector3f);
      this.translation = new Vector3f(vector3f2);
      this.scale = new Vector3f(vector3f3);
   }

   public int hashCode() {
      int n = this.rotation.hashCode();
      n = 31 * n + this.translation.hashCode();
      return 31 * n + this.scale.hashCode();
   }

   public static class Deserializer implements JsonDeserializer<ItemTransformVec3f> {
      private static final Vector3f ROTATION_DEFAULT = new Vector3f(0.0F, 0.0F, 0.0F);
      private static final Vector3f TRANSLATION_DEFAULT = new Vector3f(0.0F, 0.0F, 0.0F);
      private static final Vector3f SCALE_DEFAULT = new Vector3f(1.0F, 1.0F, 1.0F);

      public ItemTransformVec3f deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
         JsonObject asJsonObject = jsonElement.getAsJsonObject();
         Vector3f vector3f = this.parseVector3f(asJsonObject, "rotation", ROTATION_DEFAULT);
         Vector3f vector3f2 = this.parseVector3f(asJsonObject, "translation", TRANSLATION_DEFAULT);
         vector3f2.scale(0.0625F);
         vector3f2.x = MathHelper.clamp_float(vector3f2.x, -1.5F, 1.5F);
         vector3f2.y = MathHelper.clamp_float(vector3f2.y, -1.5F, 1.5F);
         vector3f2.z = MathHelper.clamp_float(vector3f2.z, -1.5F, 1.5F);
         Vector3f vector3f3 = this.parseVector3f(asJsonObject, "scale", SCALE_DEFAULT);
         vector3f3.x = MathHelper.clamp_float(vector3f3.x, -4.0F, 4.0F);
         vector3f3.y = MathHelper.clamp_float(vector3f3.y, -4.0F, 4.0F);
         vector3f3.z = MathHelper.clamp_float(vector3f3.z, -4.0F, 4.0F);
         return new ItemTransformVec3f(vector3f, vector3f2, vector3f3);
      }

      private Vector3f parseVector3f(JsonObject jsonObject, String string, Vector3f vector3f) {
         if (!jsonObject.has(string)) {
            return vector3f;
         } else {
            JsonArray jsonArray = JsonUtils.getJsonArray(jsonObject, string);
            if (jsonArray.size() != 3) {
               throw new JsonParseException("Expected 3 " + string + " values, found: " + jsonArray.size());
            } else {
               float[] fArray = new float[3];

               for (int i = 0; i < fArray.length; i++) {
                  fArray[i] = JsonUtils.getFloat(jsonArray.get(i), string + "[" + i + "]");
               }

               return new Vector3f(fArray[0], fArray[1], fArray[2]);
            }
         }
      }
   }
}
