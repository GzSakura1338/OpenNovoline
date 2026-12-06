package ninja.leaping.configurate.loader;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Objects;
import java.util.concurrent.Callable;
import org.checkerframework.checker.nullness.qual.NonNull;

public final class AtomicFiles {
   public static @NonNull BufferedWriter createAtomicBufferedWriter(@NonNull Path path, @NonNull Charset charset) throws IOException {
      path = path.toAbsolutePath();
      Path path2 = getTemporaryPath(path.getParent(), path.getFileName().toString());
      int n = 70;
      if (Files.exists(path, new LinkOption[0])) {
         Files.copy(path, path2, StandardCopyOption.COPY_ATTRIBUTES, StandardCopyOption.REPLACE_EXISTING);
      }

      BufferedWriter bufferedWriter = Files.newBufferedWriter(path2, charset);
      return new BufferedWriter(new AtomicFileWriter(path2, path, bufferedWriter));
   }

   private AtomicFiles() {
   }

   public static @NonNull Callable<BufferedWriter> createAtomicWriterFactory(@NonNull Path path, @NonNull Charset charset) {
      Objects.requireNonNull(path, "path");
      return () -> createAtomicBufferedWriter(path, charset);
   }

   private static @NonNull Path getTemporaryPath(@NonNull Path path, @NonNull String string) {
      String string2 = System.nanoTime() + ((String)Objects.requireNonNull(string, "key")).replaceAll("\\\\|/|:", "-") + ".tmp";
      return path.resolve(string2);
   }
}
