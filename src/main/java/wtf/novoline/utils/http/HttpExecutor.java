package wtf.novoline.utils.http;

import wtf.novoline.utils.Checks;
import com.google.gson.FieldNamingPolicy;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.function.Consumer;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

public final class HttpExecutor {
   private static final JsonParser JSON_PARSER = new JsonParser();
   private static final Gson gson = new GsonBuilder()
      .disableHtmlEscaping()
      .serializeNulls()
      .excludeFieldsWithoutExposeAnnotation()
      .setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
      .create();

   public static <T extends JsonElement> @Nullable T createJsonElement(
      @NonNull HttpURLConnection httpURLConnection, @Nullable Consumer<? super HttpURLConnection> consumer, @NonNull Class<T> clazz
   ) throws IOException {
      httpURLConnection.connect();

      JsonElement jsonElement;
      try {
         if (httpURLConnection.getResponseCode() < 200 || httpURLConnection.getResponseCode() > 299) {
            if (consumer != null) {
               consumer.accept(httpURLConnection);
            }

            return null;
         }

         jsonElement = JSON_PARSER.parse(new InputStreamReader(httpURLConnection.getInputStream()));
      } finally {
         httpURLConnection.disconnect();
      }

      if (!clazz.isInstance(jsonElement)) {
         throw new RuntimeException("API schema has been changed!");
      } else {
         return (T)jsonElement;
      }
   }

   private HttpExecutor() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }

   public static @NonNull HttpURLConnection createHttpURLConnection(String string) throws IOException {
      Checks.notBlank(string, "URL");
      HttpURLConnection httpURLConnection = (HttpURLConnection)new URL(string).openConnection();
      httpURLConnection.setRequestProperty(
         "User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/78.0.3904.108 Safari/537.36 OPR/65.0.3467.62"
      );
      httpURLConnection.setRequestProperty("Content-Type", "application/json");
      httpURLConnection.setConnectTimeout(15000);
      httpURLConnection.setRequestMethod("GET");
      httpURLConnection.setDoOutput(true);
      return httpURLConnection;
   }

   public static Gson createGson() {
      return gson;
   }
}
