package net.minecraft.client.util;

import cc.novoline.synthetic.JsonExceptionAccess;
import com.google.common.collect.Lists;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.List;
import org.apache.commons.lang3.StringUtils;

public class JsonException extends IOException {
   private final String exceptionMessage;
   private final List<JsonException.Entry> entries = Lists.<JsonException.Entry>newArrayList();

   public static JsonException forException(Exception exception) {
      if (exception instanceof JsonException) {
         return (JsonException)exception;
      } else {
         String message = exception.getMessage();
         if (exception instanceof FileNotFoundException) {
            message = "File not found";
         }

         return new JsonException(message, exception);
      }
   }

   public void prependJsonKey(String string) {
      ((JsonException.Entry)this.entries.get(0)).prependJsonKey(string);
   }

   public String getMessage() {
      return "Invalid " + ((JsonException.Entry)this.entries.get(this.entries.size() - 1)).toString() + ": " + this.exceptionMessage;
   }

   public void setFilename(String string) {
      ((JsonException.Entry)this.entries.get(0)).filename = string;
      this.entries.add(0, new JsonException.Entry(null));
   }

   public JsonException(String exceptionMessage) {
      this.entries.add(new JsonException.Entry(null));
      this.exceptionMessage = exceptionMessage;
   }

   public JsonException(String exceptionMessage, Throwable arg0) {
      super(arg0);
      this.entries.add(new JsonException.Entry(null));
      this.exceptionMessage = exceptionMessage;
   }

   public static class Entry {
      private String filename = null;
      private final List<String> jsonKeys = Lists.<String>newArrayList();

      public String toString() {
         return this.filename != null
            ? (!this.jsonKeys.isEmpty() ? this.filename + " " + this.getJsonPath() : this.filename)
            : (!this.jsonKeys.isEmpty() ? "(Unknown file) " + this.getJsonPath() : "(Unknown file)");
      }

      public Entry(JsonExceptionAccess jsonExceptionAccess) {
         this();
      }

      private void prependJsonKey(String string) {
         this.jsonKeys.add(0, string);
      }

      private Entry() {
      }

      public String getJsonPath() {
         return StringUtils.join(this.jsonKeys, "->");
      }
   }
}
