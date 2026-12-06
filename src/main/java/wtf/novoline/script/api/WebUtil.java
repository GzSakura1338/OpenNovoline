package wtf.novoline.script.api;

import java.nio.charset.StandardCharsets;
import org.apache.commons.io.IOUtils;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.json.JSONObject;
import wtf.novoline.event.ScriptApi;

public class WebUtil {
   @ScriptApi
   public JSONObject fetchJSON(String string) {
      try {
         CloseableHttpClient closeableHttpClient = HttpClients.createDefault();
         HttpGet httpGet = new HttpGet(string);
         CloseableHttpResponse closeableHttpResponse = closeableHttpClient.execute(httpGet);
         return new JSONObject(IOUtils.toString(closeableHttpResponse.getEntity().getContent(), StandardCharsets.UTF_8));
      } catch (Exception exception) {
         exception.printStackTrace();
         return null;
      }
   }
}
