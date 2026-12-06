package net.optifine;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import net.minecraft.src.Config;

public class VersionCheckThread extends Thread {
   public void run() {
      try {
         Config.handleText("Checking for new version");
         URL url = new URL("http://optifine.net/version/1.8.8/HD_U.txt");
         HttpURLConnection httpURLConnection = (HttpURLConnection)url.openConnection();
         if (Config.getGameSettings().snooperEnabled) {
            httpURLConnection.setRequestProperty("OF-MC-Version", "1.8.8");
            httpURLConnection.setRequestProperty("OF-MC-Brand", "" + "vanilla");
            httpURLConnection.setRequestProperty("OF-Edition", "HD_U");
            httpURLConnection.setRequestProperty("OF-Release", "H8");
            httpURLConnection.setRequestProperty("OF-Java-Version", "" + System.getProperty("java.version"));
            httpURLConnection.setRequestProperty("OF-CpuCount", "" + Config.getAvailableProcessors());
            httpURLConnection.setRequestProperty("OF-OpenGL-Version", "" + Config.openGlVersion);
            httpURLConnection.setRequestProperty("OF-OpenGL-Vendor", "" + Config.openGlVendor);
         }

         httpURLConnection.setDoInput(true);
         httpURLConnection.setDoOutput(false);
         httpURLConnection.connect();

         try {
            InputStream inputStream = httpURLConnection.getInputStream();
            String string = Config.readInputStream(inputStream, "ASCII");
            inputStream.close();
            String[] stringArray = Config.tokenize(string, "\n\r");
            if (stringArray.length < 1) {
               return;
            }

            String string2 = stringArray[0].trim();
            Config.handleText("Version found: " + string2);
            if (Config.compareRelease(string2, "H8") > 0) {
               Config.setNewRelease(string2);
               return;
            }
         } finally {
            if (httpURLConnection != null) {
               httpURLConnection.disconnect();
            }
         }
      } catch (Exception exception) {
         Config.handleText(exception.getClass().getName() + ": " + exception.getMessage());
      }
   }
}
