package net.minecraft.client.renderer.block.model;

import cc.novoline.synthetic.ModelBlockAccess;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.io.Reader;
import java.io.StringReader;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ModelBlock {
   private static final Logger LOGGER = LogManager.getLogger();
   public static final Gson SERIALIZER = new GsonBuilder()
      .registerTypeAdapter(ModelBlock.class, new ModelBlock.Deserializer())
      .registerTypeAdapter(BlockPart.class, new BlockPart.Deserializer())
      .registerTypeAdapter(BlockPartFace.class, new BlockPartFace.Deserializer())
      .registerTypeAdapter(BlockFaceUV.class, new BlockFaceUV.Deserializer())
      .registerTypeAdapter(ItemTransformVec3f.class, new ItemTransformVec3f.Deserializer())
      .registerTypeAdapter(ItemCameraTransforms.class, new ItemCameraTransforms.Deserializer())
      .create();
   private final List<BlockPart> elements;
   public String name = "";
   public final Map<String, String> textures;
   private final boolean gui3d;
   public ResourceLocation parentLocation;
   public ModelBlock parent;
   private final ItemCameraTransforms cameraTransforms;
   private final boolean ambientOcclusion;

   public ModelBlock(List<BlockPart> elements, Map<String, String> textures, boolean ambientOcclusion, boolean gui3d, ItemCameraTransforms cameraTransforms) {
      this(null, elements, textures, ambientOcclusion, gui3d, cameraTransforms);
   }

   public static ModelBlock deserialize(String string) {
      return deserialize(new StringReader(string));
   }

   private ItemTransformVec3f getTransform(ItemCameraTransforms.TransformType transformType) {
      return this.parent != null && !this.cameraTransforms.hasTransform(transformType) ? this.parent.getTransform(transformType) : this.cameraTransforms.getTransform(transformType);
   }

   private boolean hasParent() {
      return this.parent != null;
   }

   public static ModelBlock deserialize(Reader reader) {
      return SERIALIZER.fromJson(reader, ModelBlock.class);
   }

   public boolean isAmbientOcclusion() {
      return this.hasParent() ? this.parent.isAmbientOcclusion() : this.ambientOcclusion;
   }

   public boolean isResolved() {
      return this.parentLocation == null || this.parent != null && this.parent.isResolved();
   }

   public ItemCameraTransforms getAllTransforms() {
      ItemTransformVec3f itemTransformVec3f = this.getTransform(ItemCameraTransforms.TransformType.THIRD_PERSON);
      ItemTransformVec3f itemTransformVec3f2 = this.getTransform(ItemCameraTransforms.TransformType.FIRST_PERSON);
      ItemTransformVec3f itemTransformVec3f3 = this.getTransform(ItemCameraTransforms.TransformType.HEAD);
      ItemTransformVec3f itemTransformVec3f4 = this.getTransform(ItemCameraTransforms.TransformType.GUI);
      ItemTransformVec3f itemTransformVec3f5 = this.getTransform(ItemCameraTransforms.TransformType.GROUND);
      ItemTransformVec3f itemTransformVec3f6 = this.getTransform(ItemCameraTransforms.TransformType.FIXED);
      return new ItemCameraTransforms(itemTransformVec3f, itemTransformVec3f2, itemTransformVec3f3, itemTransformVec3f4, itemTransformVec3f5, itemTransformVec3f6);
   }

   public ModelBlock(ResourceLocation parentLocation, Map<String, String> textures, boolean ambientOcclusion, boolean gui3d, ItemCameraTransforms cameraTransforms) {
      this(parentLocation, Collections.emptyList(), textures, ambientOcclusion, gui3d, cameraTransforms);
   }

   public ModelBlock getRootModel() {
      return this.hasParent() ? this.parent.getRootModel() : this;
   }

   private String resolveTextureName(String string, ModelBlock.Bookkeep bookkeep) {
      if (this.startsWithHash(string)) {
         if (this == bookkeep.modelExt) {
            LOGGER.warn("Unable to resolve texture due to upward reference: " + string + " in " + this.name);
            return "missingno";
         } else {
            String string2 = (String)this.textures.get(string.substring(1));
            if (string2 == null && this.hasParent()) {
               string2 = this.parent.resolveTextureName(string, bookkeep);
            }

            bookkeep.modelExt = this;
            if (string2 != null && this.startsWithHash(string2)) {
               string2 = bookkeep.model.resolveTextureName(string2, bookkeep);
            }

            return string2 != null && !this.startsWithHash(string2) ? string2 : "missingno";
         }
      } else {
         return string;
      }
   }

   public List<BlockPart> getElements() {
      return this.hasParent() ? this.parent.getElements() : this.elements;
   }

   public ResourceLocation getParentLocation() {
      return this.parentLocation;
   }

   public String resolveTextureName(String string) {
      if (!this.startsWithHash(string)) {
         string = '#' + string;
      }

      return this.resolveTextureName(string, new ModelBlock.Bookkeep(this, null));
   }

   public boolean isGui3d() {
      return this.gui3d;
   }

   public boolean isTexturePresent(String string) {
      return !"missingno".equals(this.resolveTextureName(string));
   }

   public static void checkModelHierarchy(Map<ResourceLocation, ModelBlock> map) {
      for (ModelBlock modelBlock : map.values()) {
         try {
            ModelBlock modelBlock2 = modelBlock.parent;

            for (ModelBlock modelBlock3 = modelBlock2.parent; modelBlock2 != modelBlock3; modelBlock3 = modelBlock3.parent.parent) {
               modelBlock2 = modelBlock2.parent;
            }

            throw new ModelBlock.LoopException();
         } catch (NullPointerException nullPointerException) {
         }
      }
   }

   private boolean startsWithHash(String string) {
      return string.charAt(0) == '#';
   }

   private ModelBlock(ResourceLocation parentLocation, List<BlockPart> elements, Map<String, String> textures, boolean ambientOcclusion, boolean gui3d, ItemCameraTransforms cameraTransforms) {
      this.elements = elements;
      this.ambientOcclusion = ambientOcclusion;
      this.gui3d = gui3d;
      this.textures = textures;
      this.parentLocation = parentLocation;
      this.cameraTransforms = cameraTransforms;
   }

   public void getParentFromMap(Map<ResourceLocation, ModelBlock> map) {
      if (this.parentLocation != null) {
         this.parent = (ModelBlock)map.get(this.parentLocation);
      }
   }

   public static final class Bookkeep {
      public final ModelBlock model;
      public ModelBlock modelExt;

      public Bookkeep(ModelBlock model, ModelBlockAccess modelBlockAccess) {
         this(model);
      }

      private Bookkeep(ModelBlock model) {
         this.model = model;
      }
   }

   public static class Deserializer implements JsonDeserializer<ModelBlock> {
      public ModelBlock deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
         JsonObject asJsonObject = jsonElement.getAsJsonObject();
         List list = this.getModelElements(jsonDeserializationContext, asJsonObject);
         String string = this.getParent(asJsonObject);
         boolean flag = StringUtils.isEmpty(string);
         boolean empty = list.isEmpty();
         if (empty && flag) {
            throw new JsonParseException("BlockModel requires either elements or parent, found neither");
         } else if (!flag && !empty) {
            throw new JsonParseException("BlockModel requires either elements or parent, found both");
         } else {
            Map map = this.getTextures(asJsonObject);
            boolean flag3 = this.getAmbientOcclusionEnabled(asJsonObject);
            ItemCameraTransforms itemCameraTransforms = ItemCameraTransforms.DEFAULT;
            if (asJsonObject.has("display")) {
               JsonObject jsonObject = JsonUtils.getJsonObject(asJsonObject, "display");
               itemCameraTransforms = jsonDeserializationContext.deserialize(jsonObject, ItemCameraTransforms.class);
            }

            return empty ? new ModelBlock(new ResourceLocation(string), map, flag3, true, itemCameraTransforms) : new ModelBlock(list, map, flag3, true, itemCameraTransforms);
         }
      }

      private String getParent(JsonObject jsonObject) {
         return JsonUtils.getString(jsonObject, "parent", "");
      }

      public List<BlockPart> getModelElements(JsonDeserializationContext jsonDeserializationContext, JsonObject jsonObject) {
         ArrayList arrayList = Lists.newArrayList();
         if (jsonObject.has("elements")) {
            for (JsonElement jsonElement : JsonUtils.getJsonArray(jsonObject, "elements")) {
               arrayList.add(jsonDeserializationContext.deserialize(jsonElement, BlockPart.class));
            }
         }

         return arrayList;
      }

      public boolean getAmbientOcclusionEnabled(JsonObject jsonObject) {
         return JsonUtils.getBoolean(jsonObject, "ambientocclusion", true);
      }

      private Map<String, String> getTextures(JsonObject jsonObject) {
         HashMap hashMap = Maps.newHashMap();
         if (jsonObject.has("textures")) {
            JsonObject jsonObject2 = jsonObject.getAsJsonObject("textures");

            for (Entry entry : jsonObject2.entrySet()) {
               hashMap.put(entry.getKey(), ((JsonElement)entry.getValue()).getAsString());
            }
         }

         return hashMap;
      }
   }

   public static class LoopException extends RuntimeException {
   }
}
