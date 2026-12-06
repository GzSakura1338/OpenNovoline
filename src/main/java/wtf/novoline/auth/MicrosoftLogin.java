package wtf.novoline.auth;

import cc.novoline.auth.OAuthApplication;
import cc.novoline.auth.minecraft.MicrosoftOAuthCodeExchanger;
import cc.novoline.auth.minecraft.auth.Account;
import cc.novoline.auth.minecraft.user.MicrosoftOAuthExchangeCode;
import cc.novoline.auth.minecraft.user.MinecraftAuthenticationException;
import cc.novoline.auth.minecraft.user.MinecraftOAuthAuthenticate;
import cc.novoline.auth.minecraft.user.MinecraftProfileConverter;
import cc.novoline.auth.minecraft.user.MinecraftUser;
import cc.novoline.auth.minecraft.user.RedirectUrl;
import cc.novoline.auth.minecraft.user.gos.GameOwnershipValidator;
import cc.novoline.auth.minecraft.user.mcsauth.MinecraftServicesAuthenticator;
import cc.novoline.auth.minecraft.user.oauth.exchange.MicrosoftOAuthCodeExchangerImpl;
import cc.novoline.auth.minecraft.user.oauth.exchange.MicrosoftOAuthRefreshCodeExchangerIMpl;
import cc.novoline.auth.minecraft.user.preq.MinecraftProfileRequester;
import cc.novoline.auth.minecraft.user.xb.auth.XboxLiveAuthenticator;
import cc.novoline.auth.minecraft.user.xb.xsts.XSTSAuthenticator;
import java.awt.Desktop;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLDecoder;
import java.util.ArrayList;
import java.util.Objects;
import net.freeutils.httpserver.HTTPServer;
import net.freeutils.httpserver.HTTPServer.VirtualHost;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Session;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import wtf.novoline.enums.AccountType;
import wtf.novoline.utils.notification.NotificationType;
import wtf.novoline.Novoline;
import wtf.novoline.gui.alt.AltAccount;
import wtf.novoline.gui.alt.CookieLoginPanel;
import wtf.novoline.utils.TaskTiming;
import wtf.novoline.utils.task.NotificationTask;

public class MicrosoftLogin {
   private final String authorizeUrl = "https://login.live.com/oauth20_authorize.srf?client_id=1f2e7916-9ecf-4495-a87b-f9f54ae7b707&prompt=select_account&cobrandid=8058f65d-ce06-4c30-9559-473c9275a65d&response_type=code&scope=Xboxlive.signin%20offline_access&redirect_uri=http://localhost:28562";
   private final VirtualHost virtualHost;
   private final OAuthApplication oAuthApplication = OAuthApplication.NOVOLINE_APP_PARAMETERS;
   private final HTTPServer callbackServer = new HTTPServer(28562);

   public void visitWithCookies(String string) {
      ArrayList arrayList = new ArrayList();
      String[] stringArray = string.split("\n");
      int n = stringArray.length;
      int n2 = 80;

      for (int i = 0; i < n; i++) {
         String string2 = stringArray[i];
         String[] stringArray2 = string2.split("\t");
         arrayList.add(stringArray2[5] + "=" + stringArray2[6]);
      }

      StringBuilder stringBuilder = new StringBuilder();

      for (String string3 : (Iterable<String>) (arrayList)) {
         stringBuilder.append(string3).append("; ");
      }

      StringBuilder stringBuilder2 = new StringBuilder(stringBuilder.toString().trim().substring(0, stringBuilder.length() - 2));
      CloseableHttpClient closeableHttpClient = HttpClients.createDefault();
      HttpGet httpGet = new HttpGet(
         "https://login.live.com/oauth20_authorize.srf?redirect_uri=https://sisu.xboxlive.com/connect/oauth/XboxLive&response_type=code&state=LAAAAAEB2OQKA4AphougPWXz6j8KrT_KxS1BLPFjAd7VgjpBw60PmPFt0diwZWZkMzMwZmY5ZjgzNDU2YWEzZTdiMWYyYmQ4NWNkMWMx&client_id=000000004420578E&scope=XboxLive.Signin&lw=1&fl=dob,easi2&xsup=1&cobrandid=8058f65d-ce06-4c30-9559-473c9275a65d"
      );
      httpGet.setHeader("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,*/*;q=0.8");
      httpGet.setHeader("Accept-Encoding", "gzip, deflate, br");
      httpGet.setHeader("Accept-Language", "en-US,en;q=0.5");
      httpGet.setHeader("Cache-Control", "no-cache");
      httpGet.setHeader("Connection", "keep-alive");
      httpGet.setHeader("Cookie", stringBuilder2.toString());
      httpGet.setHeader("Host", "login.live.com");
      httpGet.setHeader("Pragma", "no-cache");
      httpGet.setHeader("Sec-Fetch-Dest", "document");
      httpGet.setHeader("Sec-Fetch-Mode", "navigate");
      httpGet.setHeader("Sec-Fetch-Site", "none");
      httpGet.setHeader("Sec-Fetch-User", "?1");
      httpGet.setHeader("Upgrade-Insecure-Requests", "1");
      httpGet.setHeader("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:105.0) Gecko/20100101 Firefox/105.0");

      try {
         closeableHttpClient.execute(httpGet);
      } catch (IOException ioException) {
         ioException.printStackTrace();
      }
   }

   public MicrosoftLogin() {
      this.virtualHost = this.callbackServer.getVirtualHost(null);
   }

   public void openBrowser() {
      try {
         Desktop.getDesktop()
            .browse(
               new URI(
                  "https://login.live.com/oauth20_authorize.srf?client_id=1f2e7916-9ecf-4495-a87b-f9f54ae7b707&prompt=select_account&cobrandid=8058f65d-ce06-4c30-9559-473c9275a65d&response_type=code&scope=Xboxlive.signin%20offline_access&redirect_uri=http://localhost:28562"
               )
            );
      } catch (URISyntaxException | IOException object) {
         object.printStackTrace();
      }
   }

   public void loginInWindow(CookieLoginPanel cookieLoginPanel, String string, boolean flag) {
      MicrosoftLoginWindow microsoftLoginWindow = new MicrosoftLoginWindow(string);
      microsoftLoginWindow.open(
         "https://login.live.com/oauth20_authorize.srf?client_id=1f2e7916-9ecf-4495-a87b-f9f54ae7b707&prompt=select_account&cobrandid=8058f65d-ce06-4c30-9559-473c9275a65d&response_type=code&scope=Xboxlive.signin%20offline_access&redirect_uri=http://localhost:28562"
      );
      this.startCallbackServer(cookieLoginPanel, string, flag);
   }

   private void notifyLater(String string, String string2, NotificationType notificationType) {
      Novoline.getInstance().getTaskScheduler().schedule(new NotificationTask(this, 50, TaskTiming.TICK, string, string2, notificationType));
   }

   private void authenticate(CookieLoginPanel cookieLoginPanel, MicrosoftOAuthCodeExchanger microsoftOAuthCodeExchanger, MicrosoftOAuthExchangeCode microsoftOAuthExchangeCode, String string, boolean flag) throws IOException, MinecraftAuthenticationException, UnsupportedFlavorException {
      XboxLiveAuthenticator xboxLiveAuthenticator = new XboxLiveAuthenticator(this.oAuthApplication);
      MinecraftOAuthAuthenticate minecraftOAuthAuthenticate = new MinecraftOAuthAuthenticate(
         microsoftOAuthCodeExchanger,
         xboxLiveAuthenticator,
         new XSTSAuthenticator(),
         new MinecraftServicesAuthenticator(),
         new GameOwnershipValidator(),
         new MinecraftProfileRequester(),
         new MinecraftProfileConverter()
      );
      MinecraftUser minecraftUser = minecraftOAuthAuthenticate.authenticate(microsoftOAuthExchangeCode);
      if (flag) {
         AltAccount altAccount = new AltAccount(cookieLoginPanel.getParent().getParent())
            .computeAltAccount(minecraftUser.getUsername())
            .computeAltAccount3(minecraftUser.getUsername())
            .computeAltAccount2(string)
            .computeAltAccount(AccountType.COOKIE);
         cookieLoginPanel.getCookieFileField().setText(altAccount.getText2());
         altAccount = altAccount.computeAltAccount5(minecraftUser.getUUID().toString().replace("-", ""));
         cookieLoginPanel.setAltAccount(altAccount);
      } else {
         Minecraft.getMinecraft().session = new Session(
            minecraftUser.getUsername(), minecraftUser.getUUID().toString(), minecraftUser.getMinecraftToken().getAccessToken(), minecraftUser.getType()
         );
         this.notifyLater("Cookie Login", "Logged in as " + minecraftUser.getUsername(), NotificationType.INFO);
      }
   }

   public void startCallbackServer(CookieLoginPanel cookieLoginPanel, String string, boolean flag) {
      this.virtualHost
         .addContext(
            "/",
            (request, response) -> {
               if (request.getParams().containsKey("error")) {
                  response.getHeaders().add("Content-Type", "text/plain");
                  response.send(500, URLDecoder.decode((String)request.getParams().get("error_description")));
                  this.stopCallbackServer();
                  return 0;
               } else if (!request.getParams().containsKey("code")) {
                  response.getHeaders().add("Content-Type", "text/plain");
                  response.send(400, "Code is missing");
                  this.stopCallbackServer();
                  return 0;
               } else {
                  try {
                     Account account = new Account();
                     account.setPassword((String)request.getParams().get("code"));
                     account.setUsername("********");
                     if (Objects.isNull(account.getAccessToken())) {
                        MicrosoftOAuthCodeExchangerImpl microsoftOAuthCodeExchangerImpl = new MicrosoftOAuthCodeExchangerImpl(
                           "1f2e7916-9ecf-4495-a87b-f9f54ae7b707", "https://login.live.com/oauth20_token.srf"
                        );
                        MicrosoftOAuthExchangeCode microsoftOAuthExchangeCode = new MicrosoftOAuthExchangeCode(
                           (String)request.getParams().get("code"), new RedirectUrl("http://localhost:28562")
                        );
                        this.authenticate(cookieLoginPanel, microsoftOAuthCodeExchangerImpl, microsoftOAuthExchangeCode, string, flag);
                     } else if (account.getMicrosoftOAuthToken().isExpired()) {
                        MicrosoftOAuthRefreshCodeExchangerIMpl microsoftOAuthRefreshCodeExchangerIMpl = new MicrosoftOAuthRefreshCodeExchangerIMpl(
                           "1f2e7916-9ecf-4495-a87b-f9f54ae7b707", "https://login.live.com/oauth20_token.srf"
                        );
                        MicrosoftOAuthExchangeCode microsoftOAuthExchangeCode2 = new MicrosoftOAuthExchangeCode(
                           account.getMicrosoftOAuthToken().getRefreshToken(), new RedirectUrl("http://localhost:28562")
                        );
                        this.authenticate(cookieLoginPanel, microsoftOAuthRefreshCodeExchangerIMpl, microsoftOAuthExchangeCode2, string, flag);
                     }
                  } catch (Exception exception) {
                     response.getHeaders().add("Content-Type", "text/html");
                     response.send(500, "" + exception);
                     exception.printStackTrace();
                     this.stopCallbackServer();
                     return 0;
                  }

                  response.getHeaders().add("Content-Type", "text/plain");
                  response.send(200, "Received ms code: " + (String)request.getParams().get("code") + ". Go back to Alt Repository");
                  this.stopCallbackServer();
                  return 0;
               }
            },
            "GET"
         );

      try {
         this.callbackServer.start();
      } catch (IOException ioException) {
         ioException.printStackTrace();
      }
   }

   private void stopCallbackServer() {
      this.callbackServer.stop();
   }
}
