package net.minecraft.client.renderer.block.model;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;
import org.lwjgl.opengl.GL11;

public class ItemCameraTransforms {
   public static final ItemCameraTransforms DEFAULT = new ItemCameraTransforms();
   public static float translationOffsetX = 0.0F;
   public static float translationOffsetY = 0.0F;
   public static float translationOffsetZ = 0.0F;
   public static float rotationOffsetX = 0.0F;
   public static float rotationOffsetY = 0.0F;
   public static float rotationOffsetZ = 0.0F;
   public static float scaleOffsetX = 0.0F;
   public static float scaleOffsetY = 0.0F;
   public static float scaleOffsetZ = 0.0F;
   public final ItemTransformVec3f firstPerson;
   public final ItemTransformVec3f gui;
   public final ItemTransformVec3f thirdPerson;
   public final ItemTransformVec3f ground;
   public final ItemTransformVec3f fixed;
   public final ItemTransformVec3f head;

   public boolean hasTransform(ItemCameraTransforms.TransformType transformType) {
      return !this.getTransform(transformType).equals(ItemTransformVec3f.DEFAULT);
   }

   private ItemCameraTransforms() {
      this(
         ItemTransformVec3f.DEFAULT,
         ItemTransformVec3f.DEFAULT,
         ItemTransformVec3f.DEFAULT,
         ItemTransformVec3f.DEFAULT,
         ItemTransformVec3f.DEFAULT,
         ItemTransformVec3f.DEFAULT
      );
   }

   public void applyTransform(ItemCameraTransforms.TransformType transformType) {
      ItemTransformVec3f itemTransformVec3f = this.getTransform(transformType);
      if (itemTransformVec3f != ItemTransformVec3f.DEFAULT) {
         GL11.glTranslatef(itemTransformVec3f.translation.x + translationOffsetX, itemTransformVec3f.translation.y + translationOffsetY, itemTransformVec3f.translation.z + translationOffsetZ);
         GL11.glRotatef(itemTransformVec3f.rotation.y + rotationOffsetY, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(itemTransformVec3f.rotation.x + rotationOffsetX, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(itemTransformVec3f.rotation.z + rotationOffsetZ, 0.0F, 0.0F, 1.0F);
         GL11.glScalef(itemTransformVec3f.scale.x + scaleOffsetX, itemTransformVec3f.scale.y + scaleOffsetY, itemTransformVec3f.scale.z + scaleOffsetZ);
      }
   }

   public ItemTransformVec3f getTransform(ItemCameraTransforms.TransformType transformType) {
      switch (transformType) {
         case THIRD_PERSON:
            return this.thirdPerson;
         case FIRST_PERSON:
            return this.firstPerson;
         case HEAD:
            return this.head;
         case GUI:
            return this.gui;
         case GROUND:
            return this.ground;
         case FIXED:
            return this.fixed;
         default:
            return ItemTransformVec3f.DEFAULT;
      }
   }

   public ItemCameraTransforms(ItemCameraTransforms itemCameraTransforms) {
      this.thirdPerson = itemCameraTransforms.thirdPerson;
      this.firstPerson = itemCameraTransforms.firstPerson;
      this.head = itemCameraTransforms.head;
      this.gui = itemCameraTransforms.gui;
      this.ground = itemCameraTransforms.ground;
      this.fixed = itemCameraTransforms.fixed;
   }

   public ItemCameraTransforms(
      ItemTransformVec3f thirdPerson, ItemTransformVec3f firstPerson, ItemTransformVec3f head, ItemTransformVec3f gui, ItemTransformVec3f ground, ItemTransformVec3f fixed
   ) {
      this.thirdPerson = thirdPerson;
      this.firstPerson = firstPerson;
      this.head = head;
      this.gui = gui;
      this.ground = ground;
      this.fixed = fixed;
   }

   public static class Deserializer implements JsonDeserializer<ItemCameraTransforms> {
      public ItemCameraTransforms deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
         JsonObject asJsonObject = jsonElement.getAsJsonObject();
         ItemTransformVec3f itemTransformVec3f = this.getTransformFromJson(jsonDeserializationContext, asJsonObject, "thirdperson");
         ItemTransformVec3f itemTransformVec3f2 = this.getTransformFromJson(jsonDeserializationContext, asJsonObject, "firstperson");
         ItemTransformVec3f itemTransformVec3f3 = this.getTransformFromJson(jsonDeserializationContext, asJsonObject, "head");
         ItemTransformVec3f itemTransformVec3f4 = this.getTransformFromJson(jsonDeserializationContext, asJsonObject, "gui");
         ItemTransformVec3f itemTransformVec3f5 = this.getTransformFromJson(jsonDeserializationContext, asJsonObject, "ground");
         ItemTransformVec3f itemTransformVec3f6 = this.getTransformFromJson(jsonDeserializationContext, asJsonObject, "fixed");
         return new ItemCameraTransforms(itemTransformVec3f, itemTransformVec3f2, itemTransformVec3f3, itemTransformVec3f4, itemTransformVec3f5, itemTransformVec3f6);
      }

      private ItemTransformVec3f getTransformFromJson(JsonDeserializationContext jsonDeserializationContext, JsonObject jsonObject, String string) {
         return jsonObject.has(string) ? jsonDeserializationContext.deserialize(jsonObject.get(string), ItemTransformVec3f.class) : ItemTransformVec3f.DEFAULT;
      }
   }

   public static enum TransformType {
      NONE,
      THIRD_PERSON,
      FIRST_PERSON,
      HEAD,
      GUI,
      GROUND,
      FIXED;
   }
}
