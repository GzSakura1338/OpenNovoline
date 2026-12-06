package cc.novoline.auth;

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
import java.io.IOException;
import java.net.URLDecoder;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;
import net.freeutils.httpserver.HTTPServer;
import net.freeutils.httpserver.HTTPServer.VirtualHost;

public class Boot {
   private static final HTTPServer server = new HTTPServer(28562);
   private static final VirtualHost host = server.getVirtualHost(null);
   public static OAuthApplication microsoftAuth = OAuthApplication.NOVOLINE_APP_PARAMETERS;

   public static void close() {
      server.stop();
   }

   public static MinecraftUser startServer() throws IOException {
      AtomicReference<MinecraftUser> mcUser = null;
      host.addContext(
         "/",
         (req, res) -> {
            if (req.getParams().containsKey("error")) {
               res.getHeaders().add("Content-Type", "text/plain");
               res.send(500, URLDecoder.decode((String)req.getParams().get("error_description")));
               close();
               return 0;
            } else if (!req.getParams().containsKey("code")) {
               res.getHeaders().add("Content-Type", "text/plain");
               res.send(400, "Code is missing");
               close();
               return 0;
            } else {
               try {
                  Account account = new Account();
                  account.setPassword((String)req.getParams().get("code"));
                  account.setUsername("********");
                  if (Objects.isNull(account.getAccessToken())) {
                     MicrosoftOAuthCodeExchanger microsoftOAuthCodeExchanger = new MicrosoftOAuthCodeExchangerImpl(
                        "1f2e7916-9ecf-4495-a87b-f9f54ae7b707", "https://login.live.com/oauth20_token.srf"
                     );
                     MicrosoftOAuthExchangeCode o = new MicrosoftOAuthExchangeCode(
                        (String)req.getParams().get("code"), new RedirectUrl("http://localhost:28562")
                     );
                     mcUser.set(doRequest(microsoftOAuthCodeExchanger, o));
                  } else if (account.getMicrosoftOAuthToken().isExpired()) {
                     MicrosoftOAuthCodeExchanger microsoftOAuthCodeExchanger = new MicrosoftOAuthRefreshCodeExchangerIMpl(
                        "1f2e7916-9ecf-4495-a87b-f9f54ae7b707", "https://login.live.com/oauth20_token.srf"
                     );
                     MicrosoftOAuthExchangeCode o = new MicrosoftOAuthExchangeCode(
                        account.getMicrosoftOAuthToken().getRefreshToken(), new RedirectUrl("http://localhost:28562")
                     );
                     mcUser.set(doRequest(microsoftOAuthCodeExchanger, o));
                  }
               } catch (Exception exception) {
                  res.getHeaders().add("Content-Type", "text/html");
                  res.send(500, "" + exception);
                  close();
                  return 0;
               }

               res.getHeaders().add("Content-Type", "text/plain");
               res.send(200, "Received ms code: " + (String)req.getParams().get("code") + ". Go back to Alt Repository");
               close();
               return 0;
            }
         },
         "GET"
      );
      server.start();
      return (MinecraftUser)mcUser.get();
   }

   public static MinecraftUser doRequest(MicrosoftOAuthCodeExchanger microsoftOAuthCodeExchanger, MicrosoftOAuthExchangeCode payload) throws IOException, MinecraftAuthenticationException {
      XboxLiveAuthenticator xboxLiveAuthenticator = new XboxLiveAuthenticator(microsoftAuth);
      MinecraftOAuthAuthenticate minecraftOAuthAuthenticate = new MinecraftOAuthAuthenticate(
         microsoftOAuthCodeExchanger,
         xboxLiveAuthenticator,
         new XSTSAuthenticator(),
         new MinecraftServicesAuthenticator(),
         new GameOwnershipValidator(),
         new MinecraftProfileRequester(),
         new MinecraftProfileConverter()
      );
      return minecraftOAuthAuthenticate.authenticate(payload);
   }
}
