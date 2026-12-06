package net.optifine.http;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.src.Config;

public class HttpUtils {
   public static String post(String string, Map map, byte[] bArray) throws IOException {
      HttpURLConnection httpURLConnection = null;

      String string2;
      try {
         URL url = new URL(string);
         httpURLConnection = (HttpURLConnection)url.openConnection(Minecraft.getMinecraft().getProxy());
         httpURLConnection.setRequestMethod("POST");
         if (map != null) {
            for (Object object : map.keySet()) {
               String string3 = "" + map.get(object);
               httpURLConnection.setRequestProperty((String)object, string3);
            }
         }

         httpURLConnection.setRequestProperty("Content-Type", "text/plain");
         httpURLConnection.setRequestProperty("Content-Length", "" + bArray.length);
         httpURLConnection.setRequestProperty("Content-Language", "en-US");
         httpURLConnection.setUseCaches(false);
         httpURLConnection.setDoInput(true);
         httpURLConnection.setDoOutput(true);
         OutputStream outputStream = httpURLConnection.getOutputStream();
         outputStream.write(bArray);
         outputStream.flush();
         outputStream.close();
         InputStream inputStream = httpURLConnection.getInputStream();
         InputStreamReader inputStreamReader = new InputStreamReader(inputStream, "ASCII");
         BufferedReader bufferedReader = new BufferedReader(inputStreamReader);
         StringBuffer stringBuffer = new StringBuffer();

         String string4;
         while ((string4 = bufferedReader.readLine()) != null) {
            stringBuffer.append(string4);
            stringBuffer.append('\r');
         }

         bufferedReader.close();
         string2 = stringBuffer.toString();
      } finally {
         if (httpURLConnection != null) {
            httpURLConnection.disconnect();
         }
      }

      return string2;
   }

   public static byte[] get(String string) throws IOException {
      HttpURLConnection httpURLConnection = null;

      byte[] bArray;
      try {
         URL url = new URL(string);
         httpURLConnection = (HttpURLConnection)url.openConnection(Minecraft.getMinecraft().getProxy());
         httpURLConnection.setDoInput(true);
         httpURLConnection.setDoOutput(false);
         httpURLConnection.connect();
         if (httpURLConnection.getResponseCode() / 100 != 2) {
            if (httpURLConnection.getErrorStream() != null) {
               Config.handleInputStream(httpURLConnection.getErrorStream());
            }

            throw new IOException("HTTP response: " + httpURLConnection.getResponseCode());
         }

         InputStream inputStream = httpURLConnection.getInputStream();
         byte[] bArray2 = new byte[httpURLConnection.getContentLength()];
         int n = 0;

         do {
            int n2 = inputStream.read(bArray2, n, bArray2.length - n);
            if (n2 < 0) {
               throw new IOException("Input stream closed: " + string);
            }

            n += n2;
         } while (n < bArray2.length);

         bArray = bArray2;
      } finally {
         if (httpURLConnection != null) {
            httpURLConnection.disconnect();
         }
      }

      return bArray;
   }
}
