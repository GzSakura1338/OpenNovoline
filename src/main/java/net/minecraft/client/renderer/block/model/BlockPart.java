package net.minecraft.client.renderer.block.model;

import com.google.common.collect.Maps;
import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;
import java.util.EnumMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.MathHelper;
import org.lwjgl.util.vector.Vector3f;

public class BlockPart {
   public final Vector3f positionTo;
   public final BlockPartRotation partRotation;
   public final Vector3f positionFrom;
   public final Map<EnumFacing, BlockPartFace> mapFaces;
   public final boolean shade;

   private void setDefaultUvs() {
      for (Entry entry : this.mapFaces.entrySet()) {
         float[] fArray = this.getFaceUvs((EnumFacing)entry.getKey());
         ((BlockPartFace)entry.getValue()).blockFaceUV.setUvs(fArray);
      }
   }

   private float[] getFaceUvs(EnumFacing enumFacing) {
      float[] fArray;
      switch (enumFacing) {
         case DOWN:
         case UP:
            fArray = new float[]{this.positionFrom.x, this.positionFrom.z, this.positionTo.x, this.positionTo.z};
            break;
         case NORTH:
         case SOUTH:
            fArray = new float[]{this.positionFrom.x, 16.0F - this.positionTo.y, this.positionTo.x, 16.0F - this.positionFrom.y};
            break;
         case WEST:
         case EAST:
            fArray = new float[]{this.positionFrom.z, 16.0F - this.positionTo.y, this.positionTo.z, 16.0F - this.positionFrom.y};
            break;
         default:
            throw new NullPointerException();
      }

      return fArray;
   }

   public BlockPart(Vector3f positionFrom, Vector3f positionTo, Map<EnumFacing, BlockPartFace> mapFaces, BlockPartRotation partRotation, boolean shade) {
      this.positionFrom = positionFrom;
      this.positionTo = positionTo;
      this.mapFaces = mapFaces;
      this.partRotation = partRotation;
      this.shade = shade;
      this.setDefaultUvs();
   }

   public static class Deserializer implements JsonDeserializer<BlockPart> {
      private Map<EnumFacing, BlockPartFace> parseFaces(JsonDeserializationContext jsonDeserializationContext, JsonObject jsonObject) {
         EnumMap enumMap = Maps.newEnumMap(EnumFacing.class);
         JsonObject jsonObject2 = JsonUtils.getJsonObject(jsonObject, "faces");

         for (Entry entry : jsonObject2.entrySet()) {
            EnumFacing enumFacing = this.parseEnumFacing((String)entry.getKey());
            enumMap.put(enumFacing, (BlockPartFace)jsonDeserializationContext.deserialize((JsonElement)entry.getValue(), BlockPartFace.class));
         }

         return enumMap;
      }

      private Map<EnumFacing, BlockPartFace> parseFacesCheck(JsonDeserializationContext jsonDeserializationContext, JsonObject jsonObject) {
         Map map = this.parseFaces(jsonDeserializationContext, jsonObject);
         if (map.isEmpty()) {
            throw new JsonParseException("Expected between 1 and 6 unique faces, got 0");
         } else {
            return map;
         }
      }

      public BlockPart deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
         JsonObject asJsonObject = jsonElement.getAsJsonObject();
         Vector3f vector3f = this.parsePositionFrom(asJsonObject);
         Vector3f vector3f2 = this.parsePositionTo(asJsonObject);
         BlockPartRotation blockPartRotation = this.parseRotation(asJsonObject);
         Map map = this.parseFacesCheck(jsonDeserializationContext, asJsonObject);
         if (asJsonObject.has("shade") && !JsonUtils.isBoolean(asJsonObject, "shade")) {
            throw new JsonParseException("Expected shade to be a Boolean");
         } else {
            boolean flag = JsonUtils.getBoolean(asJsonObject, "shade", true);
            return new BlockPart(vector3f, vector3f2, map, blockPartRotation, flag);
         }
      }

      private EnumFacing.Axis parseAxis(JsonObject jsonObject) {
         String string = JsonUtils.getString(jsonObject, "axis");
         EnumFacing.Axis axis = EnumFacing.Axis.byName(string.toLowerCase());
         if (axis == null) {
            throw new JsonParseException("Invalid rotation axis: " + string);
         } else {
            return axis;
         }
      }

      private EnumFacing parseEnumFacing(String string) {
         EnumFacing enumFacing = EnumFacing.byName(string);
         if (enumFacing == null) {
            throw new JsonParseException("Unknown facing: " + string);
         } else {
            return enumFacing;
         }
      }

      private Vector3f parsePositionFrom(JsonObject jsonObject) {
         Vector3f vector3f = this.parsePosition(jsonObject, "from");
         if (vector3f.x >= -16.0F && vector3f.y >= -16.0F && vector3f.z >= -16.0F && vector3f.x <= 32.0F && vector3f.y <= 32.0F && vector3f.z <= 32.0F) {
            return vector3f;
         } else {
            throw new JsonParseException("'from' specifier exceeds the allowed boundaries: " + vector3f);
         }
      }

      private Vector3f parsePosition(JsonObject jsonObject, String string) {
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

      private BlockPartRotation parseRotation(JsonObject jsonObject) {
         BlockPartRotation blockPartRotation = null;
         if (jsonObject.has("rotation")) {
            JsonObject jsonObject2 = JsonUtils.getJsonObject(jsonObject, "rotation");
            Vector3f vector3f = this.parsePosition(jsonObject2, "origin");
            vector3f.scale(0.0625F);
            EnumFacing.Axis axis = this.parseAxis(jsonObject2);
            float f = this.parseAngle(jsonObject2);
            boolean flag = JsonUtils.getBoolean(jsonObject2, "rescale", false);
            blockPartRotation = new BlockPartRotation(vector3f, axis, f, flag);
         }

         return blockPartRotation;
      }

      private float parseAngle(JsonObject jsonObject) {
         float f = JsonUtils.getFloat(jsonObject, "angle");
         if (f != 0.0F && MathHelper.abs(f) != 22.5F && MathHelper.abs(f) != 45.0F) {
            throw new JsonParseException("Invalid rotation " + f + " found, only -45/-22.5/0/22.5/45 allowed");
         } else {
            return f;
         }
      }

      private Vector3f parsePositionTo(JsonObject jsonObject) {
         Vector3f vector3f = this.parsePosition(jsonObject, "to");
         if (vector3f.x >= -16.0F && vector3f.y >= -16.0F && vector3f.z >= -16.0F && vector3f.x <= 32.0F && vector3f.y <= 32.0F && vector3f.z <= 32.0F) {
            return vector3f;
         } else {
            throw new JsonParseException("'to' specifier exceeds the allowed boundaries: " + vector3f);
         }
      }
   }
}
