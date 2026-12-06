package novo.cookie;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.Base64;
import java.util.Objects;
import java.util.concurrent.ForkJoinPool;
import java.util.function.Consumer;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.ResponseBody;
import okhttp3.Request.Builder;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.HttpClients;

public class CookieAuthenticator {
   private String path;
   private String cookie;
   private String errorMessage;
   private final OkHttpClient client = new OkHttpClient().newBuilder().followRedirects(false).followSslRedirects(false).build();

   public CookieAuthenticator(String pathToFile) {
      this.path = pathToFile;
   }

   public CookieAuthenticator() {
   }

   public void validateCookie(String cookie) {
      HttpGet request = new HttpGet(
         "https://login.live.com/oauth20_authorize.srf?redirect_uri=https://sisu.xboxlive.com/connect/oauth/XboxLive&response_type=code&state=LAAAAAEB2OQKA4AphougPWXz6j8KrT_KxS1BLPFjAd7VgjpBw60PmPFt0diwZWZkMzMwZmY5ZjgzNDU2YWEzZTdiMWYyYmQ4NWNkMWMx&client_id=000000004420578E&scope=XboxLive.Signin&lw=1&fl=dob,easi2&xsup=1&cobrandid=8058f65d-ce06-4c30-9559-473c9275a65d"
      );
      request.setHeader("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,*/*;q=0.8");
      request.setHeader("Accept-Encoding", "gzip, deflate, br");
      request.setHeader("Accept-Language", "en-US,en;q=0.5");
      request.setHeader("Cache-Control", "no-cache");
      request.setHeader("Connection", "keep-alive");
      request.setHeader("Cookie", cookie);
      request.setHeader("Host", "login.live.com");
      request.setHeader("Pragma", "no-cache");
      request.setHeader("Sec-Fetch-Dest", "document");
      request.setHeader("Sec-Fetch-Mode", "navigate");
      request.setHeader("Sec-Fetch-Site", "none");
      request.setHeader("Sec-Fetch-User", "?1");
      request.setHeader("Upgrade-Insecure-Requests", "1");
      request.setHeader("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:105.0) Gecko/20100101 Firefox/105.0");

      try {
         HttpClients.createDefault().execute(request);
      } catch (IOException ioException) {
         ioException.printStackTrace();
      }
   }

   public String getCookiesFromFile(String path) {
      File file = new File(path);
      BufferedReader bufferedReader = null;
      StringBuilder stringBuilder = new StringBuilder();

      try {
         FileReader fileReader = new FileReader(file);
         bufferedReader = new BufferedReader(fileReader);
      } catch (IOException ioException) {
      }

      bufferedReader.lines().forEach(line -> {
         stringBuilder.append(line);
         stringBuilder.append("; ");
         stringBuilder.append("\n");
      });
      return stringBuilder.toString();
   }

   public void authenticateAsync(Consumer<JsonObject> out) {
      this.cookie = this.formatCookies(this.getCookiesFromFile(this.path));
      this.validateCookie(this.cookie);
      ForkJoinPool.commonPool().execute(() -> {
         try {
            this.authenticate(out);
         } catch (IOException ioException) {
            ioException.printStackTrace();
         }
      });
   }

   public void authenticateAsync(String cookie, Consumer<JsonObject> out) {
      this.cookie = cookie;
      ForkJoinPool.commonPool().execute(() -> {
         try {
            this.authenticate(out);
         } catch (IOException ioException) {
            ioException.printStackTrace();
         }
      });
   }

   private void authenticate(Consumer<JsonObject> out) throws IOException {
      String redirectLocation = this.getRedirectLocation();
      String xboxUrl = this.getXboxUrl(redirectLocation);
      String encodedTokenData = this.getEncodedTokenData(xboxUrl);
      String minecraftAccessToken = this.authenticateMinecraft(encodedTokenData);
      if (this.checkLicense(minecraftAccessToken)) {
         out.accept(this.constructProfile(minecraftAccessToken));
      } else {
         this.errorMessage = "No game license";
      }
   }

   private JsonObject constructProfile(String accessToken) throws IOException {
      Request request = new Builder()
         .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:102.0) Gecko/20100101 Firefox/102.0")
         .header("Authorization", "Bearer " + accessToken)
         .url("https://api.minecraftservices.com/minecraft/profile")
         .build();
      Response response = this.client.newCall(request).execute();
      JsonObject profile = JsonParser.parseString(((ResponseBody)Objects.requireNonNull(response.body())).string()).getAsJsonObject();
      JsonObject out = new JsonObject();
      out.addProperty("uuid", profile.get("id").getAsString());
      out.addProperty("username", profile.get("name").getAsString());
      out.addProperty("token", accessToken);
      return out;
   }

   private boolean checkLicense(String accessToken) throws IOException {
      Request request = new Builder()
         .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:102.0) Gecko/20100101 Firefox/102.0")
         .header("Authorization", "Bearer " + accessToken)
         .url("https://api.minecraftservices.com/entitlements/license?requestId=checker")
         .build();
      Response response = this.client.newCall(request).execute();
      boolean hasGames = false;

      for (JsonElement element : JsonParser.parseString(((ResponseBody)Objects.requireNonNull(response.body())).string())
         .getAsJsonObject()
         .get("items")
         .getAsJsonArray()) {
         JsonObject asJsonObject = element.getAsJsonObject();
         String source = asJsonObject.get("source").getAsString();
         if (source.equals("PURCHASE") || source.equals("MC_PURCHASE")) {
            hasGames = true;
            break;
         }
      }

      return hasGames;
   }

   private String authenticateMinecraft(String encodedData) throws IOException {
      JsonArray array = JsonParser.parseString(new String(Base64.getDecoder().decode(encodedData))).getAsJsonArray();
      String userHash = array.get(1)
         .getAsJsonObject()
         .get("Item2")
         .getAsJsonObject()
         .get("DisplayClaims")
         .getAsJsonObject()
         .get("xui")
         .getAsJsonArray()
         .get(0)
         .getAsJsonObject()
         .get("uhs")
         .getAsString();
      String tempToken = array.get(1).getAsJsonObject().get("Item2").getAsJsonObject().get("Token").getAsString();
      MediaType JSON = MediaType.parse("application/json; charset=utf-8");
      RequestBody body = RequestBody.create(
         JSON, String.format("{\n\t\"identityToken\": \"XBL3.0 x=%s;%s\",\n\t\"ensureLegacyEnabled\": \"True\"\n}", userHash, tempToken)
      );
      Request request = new Builder()
         .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:102.0) Gecko/20100101 Firefox/102.0")
         .url("https://api.minecraftservices.com/authentication/login_with_xbox")
         .post(body)
         .build();
      Response response = this.client.newCall(request).execute();
      JsonObject asJsonObject = JsonParser.parseString(((ResponseBody)Objects.requireNonNull(response.body())).string()).getAsJsonObject();
      if (!asJsonObject.has("access_token")) {
         throw new UnsupportedOperationException(this.errorMessage = "No microsoft access token present!");
      } else {
         return asJsonObject.get("access_token").getAsString();
      }
   }

   private String getEncodedTokenData(String xboxUrl) throws IOException {
      Request request = new Builder()
         .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:102.0) Gecko/20100101 Firefox/102.0")
         .header("Cookie", this.cookie)
         .url(xboxUrl)
         .build();
      Response response = this.client.newCall(request).execute();
      if (response.code() == 401 && ((String)Objects.requireNonNull(response.header("WWW-Authenticate"))).contains("account_creation_required")) {
         throw new UnsupportedOperationException(this.errorMessage = "Account creation required!");
      } else if (response.code() == 302 && ((String)Objects.requireNonNull(response.header("Location"))).contains("accessToken=")) {
         return ((String)Objects.requireNonNull(response.header("Location"))).split("accessToken=")[1];
      } else {
         throw new UnsupportedOperationException(this.errorMessage = "Access token is not present!");
      }
   }

   private String getRedirectLocation() throws IOException {
      Request request = new Builder()
         .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:102.0) Gecko/20100101 Firefox/102.0")
         .header("Cookie", this.cookie)
         .url("https://sisu.xboxlive.com/connect/XboxLive/?state=login&ru=https://www.minecraft.net/en-us/login")
         .build();
      Response response = this.client.newCall(request).execute();
      if (response.code() == 302 && ((String)Objects.requireNonNull(response.header("Location"))).contains("oauth20_authorize.srf")) {
         return response.header("Location");
      } else {
         throw new UnsupportedOperationException(this.errorMessage = "Redirect location not found");
      }
   }

   private String getXboxUrl(String location) throws IOException {
      Request request = new Builder()
         .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:102.0) Gecko/20100101 Firefox/102.0")
         .header("Cookie", this.cookie)
         .url(location)
         .build();
      Response response = this.client.newCall(request).execute();
      if (response.code() == 302 && ((String)Objects.requireNonNull(response.header("Location"))).contains("code=")) {
         return response.header("Location");
      } else {
         throw new UnsupportedOperationException(this.errorMessage = "No code/redirect present");
      }
   }

   public String formatCookies(String fileContent) {
      StringBuilder cook = new StringBuilder();

      for (String s : fileContent.split("\n")) {
         String[] strings = s.split("\t");
         cook.append(strings[5]).append("=").append(strings[6]);
      }

      return cook.substring(0, cook.length() - 2);
   }

   public String getErrorMessage() {
      return this.errorMessage;
   }

   public void setErrorMessage(String errorMessage) {
      this.errorMessage = errorMessage;
   }
}
