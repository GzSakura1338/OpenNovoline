package net.minecraft.util;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import java.lang.reflect.Type;
import net.minecraft.event.ClickEvent;
import net.minecraft.event.HoverEvent;

public class ChatStyle {
   private static final ChatStyle rootStyle = new ChatStyle() {
      @Override
      public ChatStyle setChatClickEvent(ClickEvent clickEvent) {
         throw new UnsupportedOperationException();
      }

      @Override
      public ChatStyle setChatHoverEvent(HoverEvent hoverEvent) {
         throw new UnsupportedOperationException();
      }

      @Override
      public String toString() {
         return "Style.ROOT";
      }

      @Override
      public boolean getStrikethrough() {
         return false;
      }

      @Override
      public EnumChatFormatting getColor() {
         return null;
      }

      @Override
      public String getFormattingCode() {
         return "";
      }

      @Override
      public ChatStyle createShallowCopy() {
         return this;
      }

      @Override
      public HoverEvent getChatHoverEvent() {
         return null;
      }

      @Override
      public boolean getBold() {
         return false;
      }

      @Override
      public ChatStyle setUnderlined(Boolean booleanValue) {
         throw new UnsupportedOperationException();
      }

      @Override
      public ChatStyle setColor(EnumChatFormatting enumChatFormatting) {
         throw new UnsupportedOperationException();
      }

      @Override
      public ChatStyle setItalic(Boolean booleanValue2) {
         throw new UnsupportedOperationException();
      }

      @Override
      public boolean getItalic() {
         return false;
      }

      @Override
      public ChatStyle createDeepCopy() {
         return this;
      }

      @Override
      public ChatStyle setStrikethrough(Boolean booleanValue3) {
         throw new UnsupportedOperationException();
      }

      @Override
      public ClickEvent getChatClickEvent() {
         return null;
      }

      @Override
      public ChatStyle setParentStyle(ChatStyle chatStyle) {
         throw new UnsupportedOperationException();
      }

      @Override
      public String getInsertion() {
         return null;
      }

      @Override
      public ChatStyle setObfuscated(Boolean booleanValue4) {
         throw new UnsupportedOperationException();
      }

      @Override
      public boolean getObfuscated() {
         return false;
      }

      @Override
      public ChatStyle setBold(Boolean booleanValue5) {
         throw new UnsupportedOperationException();
      }

      @Override
      public boolean getUnderlined() {
         return false;
      }
   };
   private ChatStyle parentStyle;
   private Boolean bold;
   private HoverEvent chatHoverEvent;
   private Boolean obfuscated;
   private Boolean strikethrough;
   private EnumChatFormatting color;
   private Boolean underlined;
   private Boolean italic;
   private String insertion;
   private ClickEvent chatClickEvent;

   public ChatStyle createDeepCopy() {
      ChatStyle chatStyle = new ChatStyle();
      chatStyle.setBold(this.getBold());
      chatStyle.setItalic(this.getItalic());
      chatStyle.setStrikethrough(this.getStrikethrough());
      chatStyle.setUnderlined(this.getUnderlined());
      chatStyle.setObfuscated(this.getObfuscated());
      chatStyle.setColor(this.getColor());
      chatStyle.setChatClickEvent(this.getChatClickEvent());
      chatStyle.setChatHoverEvent(this.getChatHoverEvent());
      chatStyle.setInsertion(this.getInsertion());
      return chatStyle;
   }

   public ChatStyle setParentStyle(ChatStyle chatStyle) {
      this.parentStyle = chatStyle;
      return this;
   }

   public ChatStyle(EnumChatFormatting color) {
      this.color = color;
   }

   public ChatStyle createShallowCopy() {
      ChatStyle chatStyle = new ChatStyle();
      chatStyle.bold = this.bold;
      chatStyle.italic = this.italic;
      chatStyle.strikethrough = this.strikethrough;
      chatStyle.underlined = this.underlined;
      chatStyle.obfuscated = this.obfuscated;
      chatStyle.color = this.color;
      chatStyle.chatClickEvent = this.chatClickEvent;
      chatStyle.chatHoverEvent = this.chatHoverEvent;
      chatStyle.parentStyle = this.parentStyle;
      chatStyle.insertion = this.insertion;
      return chatStyle;
   }

   public String toString() {
      return "Style{hasParent="
         + (this.parentStyle != null)
         + ", color="
         + this.color
         + ", bold="
         + this.bold
         + ", italic="
         + this.italic
         + ", underlined="
         + this.underlined
         + ", obfuscated="
         + this.obfuscated
         + ", clickEvent="
         + this.getChatClickEvent()
         + ", hoverEvent="
         + this.getChatHoverEvent()
         + ", insertion="
         + this.getInsertion()
         + '}';
   }

   public ChatStyle setUnderlined(Boolean booleanValue) {
      this.underlined = booleanValue;
      return this;
   }

   public int hashCode() {
      int n = this.color.hashCode();
      n = 31 * n + this.bold.hashCode();
      n = 31 * n + this.italic.hashCode();
      n = 31 * n + this.underlined.hashCode();
      n = 31 * n + this.strikethrough.hashCode();
      n = 31 * n + this.obfuscated.hashCode();
      n = 31 * n + this.chatClickEvent.hashCode();
      n = 31 * n + this.chatHoverEvent.hashCode();
      return 31 * n + this.insertion.hashCode();
   }

   public boolean getItalic() {
      return this.italic == null ? this.getParent().getItalic() : this.italic;
   }

   public static Boolean createBoolean2(ChatStyle chatStyle, Boolean booleanValue) {
      return chatStyle.bold = booleanValue;
   }

   public static Boolean createBoolean3(ChatStyle chatStyle, Boolean booleanValue) {
      return chatStyle.italic = booleanValue;
   }

   public static EnumChatFormatting createEnumChatFormatting(ChatStyle chatStyle, EnumChatFormatting enumChatFormatting) {
      return chatStyle.color = enumChatFormatting;
   }

   public static Boolean createBoolean(ChatStyle chatStyle, Boolean booleanValue) {
      return chatStyle.obfuscated = booleanValue;
   }

   public ChatStyle setStrikethrough(Boolean booleanValue) {
      this.strikethrough = booleanValue;
      return this;
   }

   public ChatStyle setBold(Boolean booleanValue) {
      this.bold = booleanValue;
      return this;
   }

   public boolean isEmpty() {
      return this.bold == null
         && this.italic == null
         && this.strikethrough == null
         && this.underlined == null
         && this.obfuscated == null
         && this.color == null
         && this.chatClickEvent == null
         && this.chatHoverEvent == null;
   }

   public ChatStyle setColor(EnumChatFormatting enumChatFormatting) {
      this.color = enumChatFormatting;
      return this;
   }

   private ChatStyle getParent() {
      return this.parentStyle == null ? rootStyle : this.parentStyle;
   }

   public boolean getBold() {
      return this.bold == null ? this.getParent().getBold() : this.bold;
   }

   public ChatStyle setInsertion(String string) {
      this.insertion = string;
      return this;
   }

   public HoverEvent getChatHoverEvent() {
      return this.chatHoverEvent == null ? this.getParent().getChatHoverEvent() : this.chatHoverEvent;
   }

   public static String insertionOf(ChatStyle chatStyle) {
      return chatStyle.insertion;
   }

   public static Boolean obfuscatedOf(ChatStyle chatStyle) {
      return chatStyle.obfuscated;
   }

   public boolean equals(Object object) {
      if (this == object) {
         return true;
      } else if (!(object instanceof ChatStyle)) {
         return false;
      } else {
         ChatStyle chatStyle = (ChatStyle)object;
         return this.getBold() == chatStyle.getBold()
            && this.getColor() == chatStyle.getColor()
            && this.getItalic() == chatStyle.getItalic()
            && this.getObfuscated() == chatStyle.getObfuscated()
            && this.getStrikethrough() == chatStyle.getStrikethrough()
            && this.getUnderlined() == chatStyle.getUnderlined()
            && (this.getChatClickEvent() != null ? this.getChatClickEvent().equals(chatStyle.getChatClickEvent()) : chatStyle.getChatClickEvent() == null)
            && (this.getChatHoverEvent() != null ? this.getChatHoverEvent().equals(chatStyle.getChatHoverEvent()) : chatStyle.getChatHoverEvent() == null)
            && (this.getInsertion() != null ? this.getInsertion().equals(chatStyle.getInsertion()) : chatStyle.getInsertion() == null);
      }
   }

   public static HoverEvent chatHoverEventOf(ChatStyle chatStyle) {
      return chatStyle.chatHoverEvent;
   }

   public String getInsertion() {
      return this.insertion == null ? this.getParent().getInsertion() : this.insertion;
   }

   public static Boolean createBoolean4(ChatStyle chatStyle, Boolean booleanValue) {
      return chatStyle.strikethrough = booleanValue;
   }

   public static Boolean boldOf(ChatStyle chatStyle) {
      return chatStyle.bold;
   }

   public static Boolean createBoolean5(ChatStyle chatStyle, Boolean booleanValue) {
      return chatStyle.underlined = booleanValue;
   }

   public ChatStyle() {
   }

   public String getFormattingCode() {
      if (this.isEmpty()) {
         return this.parentStyle != null ? this.parentStyle.getFormattingCode() : "";
      } else {
         StringBuilder stringBuilder = new StringBuilder();
         if (this.getColor() != null) {
            stringBuilder.append(this.getColor());
         }

         if (this.getBold()) {
            stringBuilder.append(EnumChatFormatting.BOLD);
         }

         if (this.getItalic()) {
            stringBuilder.append(EnumChatFormatting.ITALIC);
         }

         if (this.getUnderlined()) {
            stringBuilder.append(EnumChatFormatting.UNDERLINE);
         }

         if (this.getObfuscated()) {
            stringBuilder.append(EnumChatFormatting.OBFUSCATED);
         }

         if (this.getStrikethrough()) {
            stringBuilder.append(EnumChatFormatting.STRIKETHROUGH);
         }

         return stringBuilder.toString();
      }
   }

   public ChatStyle setObfuscated(Boolean booleanValue) {
      this.obfuscated = booleanValue;
      return this;
   }

   public ChatStyle setItalic(Boolean booleanValue) {
      this.italic = booleanValue;
      return this;
   }

   public EnumChatFormatting getColor() {
      return this.color == null ? this.getParent().getColor() : this.color;
   }

   public static Boolean strikethroughOf(ChatStyle chatStyle) {
      return chatStyle.strikethrough;
   }

   public ClickEvent getChatClickEvent() {
      return this.chatClickEvent == null ? this.getParent().getChatClickEvent() : this.chatClickEvent;
   }

   public static HoverEvent createHoverEvent(ChatStyle chatStyle, HoverEvent hoverEvent) {
      return chatStyle.chatHoverEvent = hoverEvent;
   }

   public static ClickEvent chatClickEventOf(ChatStyle chatStyle) {
      return chatStyle.chatClickEvent;
   }

   public boolean getUnderlined() {
      return this.underlined == null ? this.getParent().getUnderlined() : this.underlined;
   }

   public ChatStyle setChatClickEvent(ClickEvent clickEvent) {
      this.chatClickEvent = clickEvent;
      return this;
   }

   public static Boolean italicOf(ChatStyle chatStyle) {
      return chatStyle.italic;
   }

   public boolean getObfuscated() {
      return this.obfuscated == null ? this.getParent().getObfuscated() : this.obfuscated;
   }

   public static EnumChatFormatting colorOf(ChatStyle chatStyle) {
      return chatStyle.color;
   }

   public ChatStyle setChatHoverEvent(HoverEvent hoverEvent) {
      this.chatHoverEvent = hoverEvent;
      return this;
   }

   public boolean getStrikethrough() {
      return this.strikethrough == null ? this.getParent().getStrikethrough() : this.strikethrough;
   }

   public static Boolean underlinedOf(ChatStyle chatStyle) {
      return chatStyle.underlined;
   }

   public static ClickEvent createClickEvent(ChatStyle chatStyle, ClickEvent clickEvent) {
      return chatStyle.chatClickEvent = clickEvent;
   }

   public static String createText(ChatStyle chatStyle, String string) {
      return chatStyle.insertion = string;
   }

   public static class Serializer implements JsonDeserializer<ChatStyle>, JsonSerializer<ChatStyle> {
      public JsonElement serialize(ChatStyle chatStyle, Type type, JsonSerializationContext jsonSerializationContext) {
         if (chatStyle.isEmpty()) {
            return null;
         } else {
            JsonObject jsonObject = new JsonObject();
            if (ChatStyle.boldOf(chatStyle) != null) {
               jsonObject.addProperty("bold", ChatStyle.boldOf(chatStyle));
            }

            if (ChatStyle.italicOf(chatStyle) != null) {
               jsonObject.addProperty("italic", ChatStyle.italicOf(chatStyle));
            }

            if (ChatStyle.underlinedOf(chatStyle) != null) {
               jsonObject.addProperty("underlined", ChatStyle.underlinedOf(chatStyle));
            }

            if (ChatStyle.strikethroughOf(chatStyle) != null) {
               jsonObject.addProperty("strikethrough", ChatStyle.strikethroughOf(chatStyle));
            }

            if (ChatStyle.obfuscatedOf(chatStyle) != null) {
               jsonObject.addProperty("obfuscated", ChatStyle.obfuscatedOf(chatStyle));
            }

            if (ChatStyle.colorOf(chatStyle) != null) {
               jsonObject.add("color", jsonSerializationContext.serialize(ChatStyle.colorOf(chatStyle)));
            }

            if (ChatStyle.insertionOf(chatStyle) != null) {
               jsonObject.add("insertion", jsonSerializationContext.serialize(ChatStyle.insertionOf(chatStyle)));
            }

            if (ChatStyle.chatClickEventOf(chatStyle) != null) {
               JsonObject jsonObject2 = new JsonObject();
               jsonObject2.addProperty("action", ChatStyle.chatClickEventOf(chatStyle).getAction().getCanonicalName());
               jsonObject2.addProperty("value", ChatStyle.chatClickEventOf(chatStyle).getValue());
               jsonObject.add("clickEvent", jsonObject2);
            }

            if (ChatStyle.chatHoverEventOf(chatStyle) != null) {
               JsonObject jsonObject3 = new JsonObject();
               jsonObject3.addProperty("action", ChatStyle.chatHoverEventOf(chatStyle).getAction().getCanonicalName());
               jsonObject3.add("value", jsonSerializationContext.serialize(ChatStyle.chatHoverEventOf(chatStyle).getValue()));
               jsonObject.add("hoverEvent", jsonObject3);
            }

            return jsonObject;
         }
      }

      public ChatStyle deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
         if (jsonElement.isJsonObject()) {
            ChatStyle chatStyle = new ChatStyle();
            JsonObject asJsonObject = jsonElement.getAsJsonObject();
            if (asJsonObject == null) {
               return null;
            } else {
               if (asJsonObject.has("bold")) {
                  ChatStyle.createBoolean2(chatStyle, asJsonObject.get("bold").getAsBoolean());
               }

               if (asJsonObject.has("italic")) {
                  ChatStyle.createBoolean3(chatStyle, asJsonObject.get("italic").getAsBoolean());
               }

               if (asJsonObject.has("underlined")) {
                  ChatStyle.createBoolean5(chatStyle, asJsonObject.get("underlined").getAsBoolean());
               }

               if (asJsonObject.has("strikethrough")) {
                  ChatStyle.createBoolean4(chatStyle, asJsonObject.get("strikethrough").getAsBoolean());
               }

               if (asJsonObject.has("obfuscated")) {
                  ChatStyle.createBoolean(chatStyle, asJsonObject.get("obfuscated").getAsBoolean());
               }

               if (asJsonObject.has("color")) {
                  ChatStyle.createEnumChatFormatting(chatStyle, jsonDeserializationContext.deserialize(asJsonObject.get("color"), EnumChatFormatting.class));
               }

               if (asJsonObject.has("insertion")) {
                  ChatStyle.createText(chatStyle, asJsonObject.get("insertion").getAsString());
               }

               if (asJsonObject.has("clickEvent")) {
                  JsonObject jsonObject2 = asJsonObject.getAsJsonObject("clickEvent");
                  if (jsonObject2 != null) {
                     JsonPrimitive jsonPrimitive = jsonObject2.getAsJsonPrimitive("action");
                     ClickEvent.Action action = jsonPrimitive == null ? null : ClickEvent.Action.getValueByCanonicalName(jsonPrimitive.getAsString());
                     JsonPrimitive jsonPrimitive2 = jsonObject2.getAsJsonPrimitive("value");
                     String string = jsonPrimitive2 == null ? null : jsonPrimitive2.getAsString();
                     if (action != null && string != null && action.shouldAllowInChat()) {
                        ChatStyle.createClickEvent(chatStyle, new ClickEvent(action, string));
                     }
                  }
               }

               if (asJsonObject.has("hoverEvent")) {
                  JsonObject jsonObject = asJsonObject.getAsJsonObject("hoverEvent");
                  if (jsonObject != null) {
                     JsonPrimitive jsonPrimitive3 = jsonObject.getAsJsonPrimitive("action");
                     HoverEvent.Action action2 = jsonPrimitive3 == null ? null : HoverEvent.Action.getValueByCanonicalName(jsonPrimitive3.getAsString());
                     IChatComponent iChatComponent = jsonDeserializationContext.deserialize(jsonObject.get("value"), IChatComponent.class);
                     if (action2 != null && iChatComponent != null && action2.shouldAllowInChat()) {
                        ChatStyle.createHoverEvent(chatStyle, new HoverEvent(action2, iChatComponent));
                     }
                  }
               }

               return chatStyle;
            }
         } else {
            return null;
         }
      }
   }
}
