package cc.novoline.misc;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;

public class Util89 {
   public static String createText(File file) {
      StringBuilder stringBuilder = new StringBuilder();
      int n = 80;

      try {
         FileInputStream fileInputStream = new FileInputStream(file);
         BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(fileInputStream));

         String string;
         while ((string = bufferedReader.readLine()) != null) {
            stringBuilder.append(string).append('\n');
         }
      } catch (Exception exception) {
         exception.printStackTrace();
      }

      return stringBuilder.toString();
   }

   public static String createText(InputStream inputStream) {
      StringBuilder stringBuilder = new StringBuilder();
      int n = 80;

      try {
         BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream));

         String string;
         while ((string = bufferedReader.readLine()) != null) {
            stringBuilder.append(string).append('\n');
         }
      } catch (Exception exception) {
         exception.printStackTrace();
      }

      return stringBuilder.toString();
   }
}
