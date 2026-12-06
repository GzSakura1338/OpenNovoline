package ninja.leaping.configurate.loader;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.io.BufferedReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Optional;
import java.util.stream.Collectors;
import org.checkerframework.checker.nullness.qual.NonNull;
import ninja.leaping.configurate.loader.CommentHandler;
import cc.novoline.misc.Helper22;

public final class DelineatedCommentHandler implements CommentHandler {
   private final String text;
   private final String text2;
   private final String text3;

   @Override
   public @NonNull Collection<String> toComment(@NonNull Collection<String> collection) {
      if (collection.size() == 1) {
         return (Collection<String>)collection.stream()
            .map(string -> this.text + " " + string + " " + this.text2)
            .collect(Collectors.toCollection(ObjectArrayList::new));
      } else {
         ArrayList arrayList = new ArrayList();
         arrayList.add(this.text);
         arrayList.addAll((Collection)collection.stream().map(string2 -> " " + this.text3 + " " + string2).collect(Collectors.toCollection(ObjectArrayList::new)));
         arrayList.add(" " + this.text2);
         return arrayList;
      }
   }

   @Override
   public @NonNull Optional<String> extractHeader(@NonNull BufferedReader bufferedReader) throws IOException {
      StringBuilder stringBuilder = new StringBuilder();
      String string = bufferedReader.readLine();
      boolean flag = false;
      if (string == null) {
         return Optional.empty();
      } else if (!string.trim().startsWith(this.text)) {
         return Optional.empty();
      } else {
         string = string.substring(string.indexOf(this.text) + this.text.length());
         if (this.checkStringBuilder(stringBuilder, string)) {
            string = bufferedReader.readLine();

            while (string != null && this.checkStringBuilder(stringBuilder, string)) {
               string = bufferedReader.readLine();
            }
         }

         string = bufferedReader.readLine();
         if (string != null && !string.trim().isEmpty()) {
            return Optional.empty();
         } else {
            return stringBuilder.length() > 0 ? Optional.of(stringBuilder.toString()) : Optional.empty();
         }
      }
   }

   private DelineatedCommentHandler(String text, String text2, String text3) {
      this.text = text;
      this.text2 = text2;
      this.text3 = text3;
   }

   private boolean checkStringBuilder(StringBuilder stringBuilder, String string) {
      boolean flag = true;
      boolean flag2 = false;
      if (string.trim().endsWith(this.text2)) {
         string = string.substring(0, string.lastIndexOf(this.text2));
         if (string.endsWith(" ")) {
            string = string.substring(0, string.length() - 1);
         }

         flag = false;
         if (string.isEmpty()) {
            return false;
         }
      }

      if (string.trim().startsWith(this.text3)) {
         string = string.substring(string.indexOf(this.text3) + 1);
      }

      if (string.startsWith(" ")) {
         string = string.substring(1);
      }

      if (stringBuilder.length() > 0) {
         stringBuilder.append("\n");
      }

      stringBuilder.append(string.replace("\r", "").replace("\n", "").replace("\r\n", ""));
      return flag;
   }

   public DelineatedCommentHandler(String text, String text2, String text3, Helper22 helper22) {
      this(text, text2, text3);
   }
}
