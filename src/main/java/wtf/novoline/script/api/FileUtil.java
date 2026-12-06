package wtf.novoline.script.api;

import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Paths;
import org.apache.commons.io.IOUtils;
import wtf.novoline.Novoline;
import wtf.novoline.event.ScriptApi;

public class FileUtil {
   @ScriptApi
   public void writeFile(String string, String... stringArray) {
      String string2 = Novoline.getInstance().getDataDirectoryPath() + string;
      FileWriter fileWriter = null;
      boolean flag = false;
      if (Files.notExists(Paths.get(string2), new LinkOption[0])) {
         try {
            Files.createFile(Paths.get(string2));
         } catch (IOException ioException) {
            ioException.printStackTrace();
         }
      }

      try {
         fileWriter = new FileWriter(string2);
      } catch (IOException ioException2) {
         ioException2.printStackTrace();
      }

      if (fileWriter != null) {
         BufferedWriter bufferedWriter = new BufferedWriter(fileWriter);

         try {
            bufferedWriter.flush();

            for (String string3 : stringArray) {
               bufferedWriter.write(string3);
               bufferedWriter.newLine();
            }

            bufferedWriter.close();
         } catch (IOException ioException3) {
            ioException3.printStackTrace();
         }
      }
   }

   @ScriptApi
   public void createDirectory(String string) {
      String string2 = Novoline.getInstance().getDataDirectoryPath() + string;

      try {
         Files.createDirectory(Paths.get(string2));
      } catch (IOException ioException) {
         ioException.printStackTrace();
      }
   }

   @ScriptApi
   public String readFile(String string) {
      try {
         return IOUtils.toString(new FileReader(Novoline.getInstance().getDataDirectoryPath() + string));
      } catch (IOException ioException) {
         ioException.printStackTrace();
         return "CAN'T READ NIGGER";
      }
   }
}
