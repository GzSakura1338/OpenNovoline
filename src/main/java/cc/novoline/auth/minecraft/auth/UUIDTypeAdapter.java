package cc.novoline.auth.minecraft.auth;

import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import java.io.IOException;
import java.util.UUID;

public class UUIDTypeAdapter extends TypeAdapter {
   public void write(JsonWriter out, UUID value) throws IOException {
      out.value(toUUID(value.toString()));
   }

   @Override
   public void write(JsonWriter out, Object value) throws IOException {
   }

   public UUID read(JsonReader in) throws IOException {
      return UUID.fromString(in.nextString().replaceFirst("(\\w{8})(\\w{4})(\\w{4})(\\w{4})(\\w{12})", "$1-$2-$3-$4-$5"));
   }

   public static String toUUID(String value) {
      return value == null ? null : value.replace("-", "");
   }
}
