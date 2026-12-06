package ninja.leaping.configurate.loader;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.Collection;
import java.util.Optional;
import org.jetbrains.annotations.NotNull;

public interface CommentHandler {
   @NotNull
   Optional<String> extractHeader(@NotNull BufferedReader bufferedReader) throws IOException;

   @NotNull
   Collection<String> toComment(@NotNull Collection<String> collection);
}
