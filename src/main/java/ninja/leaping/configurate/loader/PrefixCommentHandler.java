package ninja.leaping.configurate.loader;

import com.google.common.collect.Collections2;
import java.io.BufferedReader;
import java.io.IOException;
import java.util.Collection;
import java.util.Optional;
import org.checkerframework.checker.nullness.qual.NonNull;
import ninja.leaping.configurate.loader.CommentHandler;

public final class PrefixCommentHandler implements CommentHandler {
   private final String text;

   public PrefixCommentHandler(String text) {
      this.text = text;
   }

   @Override
   public @NonNull Collection<String> toComment(@NonNull Collection<String> collection) {
      return Collections2.transform(collection, string -> string.startsWith(" ") ? this.text + string : this.text + " " + string);
   }

   @Override
   public @NonNull Optional<String> extractHeader(@NonNull BufferedReader bufferedReader) throws IOException {
      StringBuilder stringBuilder = new StringBuilder();
      String string = bufferedReader.readLine();

      for (boolean flag = false; string != null; string = bufferedReader.readLine()) {
         if (!string.trim().startsWith(this.text)) {
            if (!string.trim().isEmpty()) {
               return Optional.empty();
            }
            break;
         }

         string = string.substring(string.indexOf(this.text) + 1);
         if (string.startsWith(" ")) {
            string = string.substring(1);
         }

         if (stringBuilder.length() > 0) {
            stringBuilder.append("\n");
         }

         stringBuilder.append(string);
      }

      return stringBuilder.length() > 0 ? Optional.of(stringBuilder.toString()) : Optional.empty();
   }
}
