package net.minecraft.client.stream;

import com.google.common.base.Objects;
import com.google.common.collect.Maps;
import com.google.gson.Gson;
import java.util.Map;

public class Metadata {
   private static final Gson gson = new Gson();
   private final String text;
   private String text2;
   private Map<String, String> map;

   public void handleString(String string, String string2) {
      if (this.map == null) {
         this.map = Maps.<String, String>newHashMap();
      }

      if (this.map.size() > 50) {
         throw new IllegalArgumentException("Metadata payload is full, cannot add more to it!");
      } else if (string == null) {
         throw new IllegalArgumentException("Metadata payload key cannot be null!");
      } else if (string.length() > 255) {
         throw new IllegalArgumentException("Metadata payload key is too long!");
      } else if (string2 == null) {
         throw new IllegalArgumentException("Metadata payload value cannot be null!");
      } else if (string2.length() > 255) {
         throw new IllegalArgumentException("Metadata payload value is too long!");
      } else {
         this.map.put(string, string2);
      }
   }

   public void setText2(String string) {
      this.text2 = string;
   }

   public Metadata(String text) {
      this(text, (String)null);
   }

   public String getText() {
      return this.text;
   }

   public String toString() {
      return Objects.toStringHelper(this).add("name", this.text).add("description", this.text2).add("data", this.getString2()).toString();
   }

   public String getString2() {
      return this.map != null && !this.map.isEmpty() ? gson.toJson(this.map) : null;
   }

   public Metadata(String text, String text2) {
      this.text = text;
      this.text2 = text2;
   }

   public String getString() {
      return this.text2 == null ? this.text : this.text2;
   }
}
