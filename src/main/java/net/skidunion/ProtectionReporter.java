package net.skidunion;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import org.apache.commons.io.IOUtils;
import org.apache.http.Header;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;

public class ProtectionReporter {
   public static void reportBan(long l) throws Throwable {
      CloseableHttpClient closeableHttpClient = HttpClients.createDefault();
      HttpGet httpGet = new HttpGet("http://huesos.space/stats/ban");
      String string = UserInfo.username + ":" + UserInfo.rank + ":" + l;
      httpGet.setHeader("User-Agent", "NovoProtect/1.0 " + UserInfo.text8);
      httpGet.setHeader("param", AesCbcCipher.encrypt(string, "aM4}PpLfn/KG&+8+", "6Y<_kNMv3_av?{]H"));
      CloseableHttpResponse closeableHttpResponse = closeableHttpClient.execute(httpGet);
      IOUtils.toString(closeableHttpResponse.getEntity().getContent(), StandardCharsets.UTF_8);
   }

   public static void reportAuthError() throws IOException {
      CloseableHttpClient closeableHttpClient = HttpClients.createDefault();
      HttpGet httpGet = new HttpGet("http://huesos.space/auth/error");
      String string = UserInfo.stringBuilder.toString();
      httpGet.setHeader("User-Agent", "NovoProtect/1.0 " + UserInfo.text8);
      httpGet.setHeader("param", AesCbcCipher.encrypt(string, "aM4}PpLfn/KG&+8+", "6Y<_kNMv3_av?{]H"));
      closeableHttpClient.execute(httpGet);
   }

   public static void run() throws IOException {
      CloseableHttpClient closeableHttpClient = HttpClients.createDefault();
      HttpGet httpGet = new HttpGet("http://huesos.space/auth/post");
      String string = UserInfo.username + ":" + UserInfo.rank;
      httpGet.setHeader("User-Agent", "NovoProtect/1.0 " + UserInfo.text8);
      httpGet.setHeader("param", AesCbcCipher.encrypt(string, "aM4}PpLfn/KG&+8+", "6Y<_kNMv3_av?{]H"));
      closeableHttpClient.execute(httpGet);
   }

   public static String createText(String string, String string2, String string3) throws Throwable {
      CloseableHttpClient closeableHttpClient = HttpClients.createDefault();
      HttpGet httpGet = new HttpGet(string);
      if (!string2.isEmpty()) {
         httpGet.setHeader("X-Client-Hwid", string2);
      }

      if (!string3.isEmpty()) {
         httpGet.setHeader("X-Client-LT", string3);
      }

      httpGet.setHeader("User-Agent", "NovoProtect/1.0 " + UserInfo.text8);
      httpGet.setHeader(
         "X-Client-Sig", IOUtils.toString(ProtectionReporter.class.getResourceAsStream("/assets/minecraft/textures/gui/presets/drought.png"), StandardCharsets.UTF_8)
      );
      httpGet.setHeader("X-Novo-Time", ZonedDateTime.now(ZoneId.systemDefault()).getZone().getId());
      CloseableHttpResponse closeableHttpResponse = closeableHttpClient.execute(httpGet);
      Header header = closeableHttpResponse.getFirstHeader("X-NovoProtect-Signature");
      Header header2 = closeableHttpResponse.getFirstHeader("X-NovoProtect-DelsyToken");
      if (header != null) {
         System.setProperty("novo.signature", header.getValue());
         System.setProperty("novo.publicKey", closeableHttpResponse.getFirstHeader("X-NovoProtect-PublicKey").getValue());
      }

      if (header2 != null) {
         System.setProperty("novo.delsyToken", AesCbcCipher.encrypt(header2.getValue(), "WHTTB3KKadKgqFg5", "tJGZ2ZnM7bF6qDhs"));
      }

      return IOUtils.toString(closeableHttpResponse.getEntity().getContent(), StandardCharsets.UTF_8);
   }
}
