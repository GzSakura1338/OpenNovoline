package wtf.novoline.utils;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.Charset;
import org.apache.commons.io.IOUtils;
import org.json.JSONObject;

public class HttpJson {
   public static int createNumber() {
      return 58;
   }

   public static JSONObject get(String string) {
      try {
         URL url = new URL(string);
         HttpURLConnection httpURLConnection = (HttpURLConnection)url.openConnection();
         httpURLConnection.setRequestMethod("GET");
         httpURLConnection.addRequestProperty("User-Agent", "Mozilla/4.76 (Sk1er-UHCStars V1.0)");
         InputStream inputStream = httpURLConnection.getInputStream();
         return new JSONObject(IOUtils.toString(inputStream, Charset.defaultCharset()));
      } catch (Exception exception) {
         exception.printStackTrace();
         return new JSONObject().put("succcess", false).put("cause", "API_DOWN");
      }
   }
}
