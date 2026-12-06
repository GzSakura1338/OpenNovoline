package ninja.leaping.configurate.loader;

import java.io.FilterWriter;
import java.io.IOException;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public class AtomicFileWriter extends FilterWriter {
   private final Path path;
   private final Path path2;

   public AtomicFileWriter(Path path, Path path2, Writer arg0) {
      super(arg0);
      this.path = path;
      this.path2 = path2;
   }

   public void close() throws IOException {
      super.close();
      boolean flag = false;
      Files.createDirectories(this.path2.getParent());
      Files.move(this.path, this.path2, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
   }
}
