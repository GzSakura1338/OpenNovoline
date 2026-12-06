package wtf.novoline.utils;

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

public class NativeUtils {
   private static File temporaryDir;
   private static final int CONSTANT_3 = 3;

   // $VF: Could not verify finally blocks. A semaphore variable has been added to preserve control flow.
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public static void loadLibraryFromJar(String string) throws IOException {
      String[] stringArray = string.split("/");
      boolean flag = false;
      String string2 = stringArray.length > 1 ? stringArray[stringArray.length - 1] : null;
      if (temporaryDir == null) {
         temporaryDir = createTempDirectory();
         temporaryDir.deleteOnExit();
      }

      assert string2 != null;

      File file = uniqueFile(new File(temporaryDir, string2));

      try {
         InputStream inputStream = NativeUtils.class.getResourceAsStream(string);
         Throwable throwable = null;
         boolean flag2 = false /* VF: Semaphore variable */;

         try {
            flag2 = true;
            Files.copy(inputStream, file.toPath(), new CopyOption[]{StandardCopyOption.REPLACE_EXISTING});
            flag2 = false;
         } catch (Throwable throwable2) {
            throwable = throwable2;
            throw throwable2;
         } finally {
            if (flag2) {
               if (inputStream != null) {
                  if (throwable != null) {
                     try {
                        inputStream.close();
                     } catch (Throwable throwable3) {
                        throwable.addSuppressed(throwable3);
                     }
                  } else {
                     inputStream.close();
                  }
               }
            }
         }

         if (inputStream != null) {
            inputStream.close();
         }
      } catch (IOException ioException) {
         FileUtils.deleteQuietly(file);
         throw ioException;
      } catch (NullPointerException nullPointerException) {
         FileUtils.deleteQuietly(file);
         throw new FileNotFoundException("File " + string + " was not found inside JAR.");
      }

      try {
         System.load(file.getAbsolutePath());
      } finally {
         if (isPosixCompliant()) {
            FileUtils.deleteQuietly(file);
         } else {
            file.deleteOnExit();
         }
      }
   }

   private static File createTempDirectory() {
      String string = System.getProperty("java.io.tmpdir");
      File file = new File(string, "novoline-temp");
      file.mkdir();
      return file;
   }

   private static File uniqueFile(File file) {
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
}
