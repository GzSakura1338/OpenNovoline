package net.minecraft.util;

import wtf.novoline.event.ScriptApi;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import java.lang.reflect.Type;
import java.util.List;
import java.util.Map.Entry;

public interface IChatComponent extends Iterable<IChatComponent> {
   List<IChatComponent> getSiblings();

   IChatComponent setChatStyle(ChatStyle chatStyle);

   String getUnformattedTextForChat();

   ChatStyle getChatStyle();

   IChatComponent createCopy();

   @ScriptApi
   String getUnformattedText();

   @ScriptApi
   String getFormattedText();

   IChatComponent appendSibling(IChatComponent iChatComponent);

   IChatComponent appendText(String string);

   public static class Serializer implements JsonDeserializer<IChatComponent>, JsonSerializer<IChatComponent> {
      private static final Gson GSON;

      private void serializeChatStyle(ChatStyle chatStyle, JsonObject jsonObject, JsonSerializationContext jsonSerializationContext) {
         JsonElement jsonElement = jsonSerializationContext.serialize(chatStyle);
         if (jsonElement.isJsonObject()) {
            JsonObject jsonObject2 = (JsonObject)jsonElement;

            for (Entry entry : jsonObject2.entrySet()) {
               jsonObject.add((String)entry.getKey(), (JsonElement)entry.getValue());
            }
         }
      }

      public JsonElement serialize(IChatComponent iChatComponent, Type type, JsonSerializationContext jsonSerializationContext) {
         if (iChatComponent instanceof ChatComponentText && iChatComponent.getChatStyle().isEmpty() && iChatComponent.getSiblings().isEmpty()) {
            return new JsonPrimitive(((ChatComponentText)iChatComponent).getText2());
         } else {
            JsonObject jsonObject = new JsonObject();
            if (!iChatComponent.getChatStyle().isEmpty()) {
               this.serializeChatStyle(iChatComponent.getChatStyle(), jsonObject, jsonSerializationContext);
            }

            if (!iChatComponent.getSiblings().isEmpty()) {
               JsonArray jsonArray = new JsonArray();

               for (IChatComponent iChatComponent2 : iChatComponent.getSiblings()) {
                  jsonArray.add(this.serialize(iChatComponent2, iChatComponent2.getClass(), jsonSerializationContext));
               }

               jsonObject.add("extra", jsonArray);
            }

            if (iChatComponent instanceof ChatComponentText) {
               jsonObject.addProperty("text", ((ChatComponentText)iChatComponent).getText2());
            } else if (iChatComponent instanceof ChatComponentTranslation) {
               ChatComponentTranslation chatComponentTranslation = (ChatComponentTranslation)iChatComponent;
               jsonObject.addProperty("translate", chatComponentTranslation.getKey());
               if (chatComponentTranslation.getFormatArgs() != null && chatComponentTranslation.getFormatArgs().length > 0) {
                  JsonArray jsonArray2 = new JsonArray();

                  for (Object object : chatComponentTranslation.getFormatArgs()) {
                     if (object instanceof IChatComponent) {
                        jsonArray2.add(this.serialize((IChatComponent)object, object.getClass(), jsonSerializationContext));
                     } else {
                        jsonArray2.add(new JsonPrimitive(String.valueOf(object)));
                     }
                  }

                  jsonObject.add("with", jsonArray2);
               }
            } else if (iChatComponent instanceof ChatComponentScore) {
               ChatComponentScore chatComponentScore = (ChatComponentScore)iChatComponent;
               JsonObject jsonObject2 = new JsonObject();
               jsonObject2.addProperty("name", chatComponentScore.getName());
               jsonObject2.addProperty("objective", chatComponentScore.getObjective());
               jsonObject2.addProperty("value", chatComponentScore.getUnformattedTextForChat());
               jsonObject.add("score", jsonObject2);
            } else {
               if (!(iChatComponent instanceof ChatComponentSelector)) {
                  throw new IllegalArgumentException("Don't know how to serialize " + iChatComponent + " as a Component");
               }

               ChatComponentSelector chatComponentSelector = (ChatComponentSelector)iChatComponent;
               jsonObject.addProperty("selector", chatComponentSelector.getSelector());
            }

            return jsonObject;
         }
      }

      public IChatComponent deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
         if (jsonElement.isJsonPrimitive()) {
            return new ChatComponentText(jsonElement.getAsString());
         } else if (!jsonElement.isJsonObject()) {
            if (jsonElement.isJsonArray()) {
               JsonArray asJsonArray = jsonElement.getAsJsonArray();
               IChatComponent iChatComponent = null;

               for (JsonElement jsonElement2 : asJsonArray) {
                  IChatComponent iChatComponent2 = this.deserialize(jsonElement2, jsonElement2.getClass(), jsonDeserializationContext);
                  if (iChatComponent == null) {
                     iChatComponent = iChatComponent2;
                  } else {
                     iChatComponent.appendSibling(iChatComponent2);
                  }
               }

               return iChatComponent;
            } else {
               throw new JsonParseException("Don't know how to turn " + jsonElement.toString() + " into a Component");
            }
         } else {
            JsonObject asJsonObject = jsonElement.getAsJsonObject();
            Object object;
            if (asJsonObject.has("text")) {
               object = new ChatComponentText(asJsonObject.get("text").getAsString());
            } else if (asJsonObject.has("translate")) {
               String asString = asJsonObject.get("translate").getAsString();
               if (asJsonObject.has("with")) {
                  JsonArray jsonArray = asJsonObject.getAsJsonArray("with");
                  Object[] objectArray = new Object[jsonArray.size()];

                  for (int i = 0; i < objectArray.length; i++) {
                     objectArray[i] = this.deserialize(jsonArray.get(i), type, jsonDeserializationContext);
                     if (objectArray[i] instanceof ChatComponentText) {
                        ChatComponentText chatComponentText = (ChatComponentText)objectArray[i];
                        if (chatComponentText.getChatStyle().isEmpty() && chatComponentText.getSiblings().isEmpty()) {
                           objectArray[i] = chatComponentText.getText2();
                        }
                     }
                  }

                  object = new ChatComponentTranslation(asString, objectArray);
               } else {
                  object = new ChatComponentTranslation(asString);
               }
            } else if (asJsonObject.has("score")) {
               JsonObject jsonObject = asJsonObject.getAsJsonObject("score");
               if (!jsonObject.has("name") || !jsonObject.has("objective")) {
                  throw new JsonParseException("A score component needs a least a name and an objective");
               }

               object = new ChatComponentScore(JsonUtils.getString(jsonObject, "name"), JsonUtils.getString(jsonObject, "objective"));
               if (jsonObject.has("value")) {
                  ((ChatComponentScore)object).setValue(JsonUtils.getString(jsonObject, "value"));
               }
            } else {
               if (!asJsonObject.has("selector")) {
                  throw new JsonParseException("Don't know how to turn " + jsonElement.toString() + " into a Component");
               }

               object = new ChatComponentSelector(JsonUtils.getString(asJsonObject, "selector"));
            }

            if (asJsonObject.has("extra")) {
               JsonArray jsonArray3 = asJsonObject.getAsJsonArray("extra");
               if (jsonArray3.size() <= 0) {
                  throw new JsonParseException("Unexpected empty array of components");
               }

               for (int j = 0; j < jsonArray3.size(); j++) {
                  ((IChatComponent)object).appendSibling(this.deserialize(jsonArray3.get(j), type, jsonDeserializationContext));
               }
            }

            ((IChatComponent)object).setChatStyle(jsonDeserializationContext.deserialize(jsonElement, ChatStyle.class));
            return (IChatComponent)object;
         }
      }

      public static String componentToJson(IChatComponent iChatComponent) {
         return GSON.toJson(iChatComponent);
      }

      static {
         GsonBuilder gsonBuilder = new GsonBuilder();
         gsonBuilder.registerTypeHierarchyAdapter(IChatComponent.class, new IChatComponent.Serializer());
         gsonBuilder.registerTypeHierarchyAdapter(ChatStyle.class, new ChatStyle.Serializer());
         gsonBuilder.registerTypeAdapterFactory(new EnumTypeAdapterFactory());
         GSON = gsonBuilder.create();
      }

      public static IChatComponent jsonToComponent(String string) {
         return GSON.fromJson(string, IChatComponent.class);
      }
   }
}
