package novoline0;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.CopyOption;
import java.nio.file.FileSystemNotFoundException;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.ProviderNotFoundException;
import java.nio.file.StandardCopyOption;
import java.util.Random;
import org.apache.commons.io.FileUtils;

public class NativeLoader {
   private static final int MIN_PREFIX_LENGTH = 3;
   public static final String NATIVE_FOLDER_PATH_PREFIX = "novoline-temp";
   private static File temporaryDir;

   // $VF: Could not verify finally blocks. A semaphore variable has been added to preserve control flow.
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public static void loadLibraryFromJar(String path) throws IOException {
      String[] parts = path.split("/");
      String filename = parts.length > 1 ? parts[parts.length - 1] : null;
      if (temporaryDir == null) {
         temporaryDir = createTempDirectory();
         temporaryDir.deleteOnExit();
      }

      assert filename != null;

      File temp = appendNonceToFile(new File(temporaryDir, filename));

      try {
         InputStream is = NativeLoader.class.getResourceAsStream(path);
         Throwable throwable = null;
         boolean flag = false /* VF: Semaphore variable */;

         try {
            flag = true;
            Files.copy(is, temp.toPath(), new CopyOption[]{StandardCopyOption.REPLACE_EXISTING});
            flag = false;
         } catch (Throwable throwable2) {
            throwable = throwable2;
            throw throwable2;
         } finally {
            if (flag) {
               if (is != null) {
                  if (throwable != null) {
                     try {
                        is.close();
                     } catch (Throwable throwable3) {
                        throwable.addSuppressed(throwable3);
                     }
                  } else {
                     is.close();
                  }
               }
            }
         }

         if (is != null) {
            is.close();
         }
      } catch (IOException ioException) {
         FileUtils.deleteQuietly(temp);
         throw ioException;
      } catch (NullPointerException nullPointerException) {
         FileUtils.deleteQuietly(temp);
         throw new FileNotFoundException("File " + path + " was not found inside JAR.");
      }

      try {
         System.load(temp.getAbsolutePath());
      } finally {
         if (isPosixCompliant()) {
            FileUtils.deleteQuietly(temp);
         } else {
            temp.deleteOnExit();
         }
      }
   }

   private static File appendNonceToFile(File file) {
      return new File(
         file.getParent(),
         file.getName().substring(0, file.getName().lastIndexOf(46)) + "-" + new Random().nextInt() + file.getName().substring(file.getName().lastIndexOf(46))
      );
   }

   private static boolean isPosixCompliant() {
      try {
         return FileSystems.getDefault().supportedFileAttributeViews().contains("posix");
      } catch (ProviderNotFoundException | SecurityException | FileSystemNotFoundException object) {
         return false;
      }
   }

   private static File createTempDirectory() {
      String tempDir = System.getProperty("java.io.tmpdir");
      File generatedDir = new File(tempDir, "novoline-temp");
      generatedDir.mkdir();
      return generatedDir;
   }
}
