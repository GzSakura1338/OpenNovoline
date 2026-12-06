package ninja.leaping.configurate.loader;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.Collection;
import java.util.Optional;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

public enum CommentHandlers implements CommentHandler {
   HASH(new PrefixCommentHandler("#")),
   DOUBLE_SLASH(new PrefixCommentHandler("//")),
   SLASH_BLOCK(new DelineatedCommentHandler("/*", "*/", "*", null)),
   XML_STYLE(new DelineatedCommentHandler("<!--", "-->", "~", null));

   private final CommentHandler delegate;
   private static final int READAHEAD_LEN = 4096;

   @Override
   public @NonNull Collection<String> toComment(@NonNull Collection<String> collection) {
      return this.delegate.toComment(collection);
   }

   private CommentHandlers(CommentHandler delegate) {
      this.delegate = delegate;
   }

   @Override
   public @NonNull Optional<String> extractHeader(@NonNull BufferedReader bufferedReader) throws IOException {
      return this.delegate.extractHeader(bufferedReader);
   }

   public static @Nullable String extractComment(@NonNull BufferedReader bufferedReader, @NonNull CommentHandler... commentHandlerArray) throws IOException {
      bufferedReader.mark(4096);
      boolean flag = false;

      for (CommentHandler commentHandler : commentHandlerArray) {
         Optional optional = commentHandler.extractHeader(bufferedReader);
         if (optional.isPresent()) {
            return (String)optional.get();
         }

         bufferedReader.reset();
      }

      return null;
   }
}
