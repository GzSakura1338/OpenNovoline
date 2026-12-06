package cc.novoline.auth.minecraft.user.xb.auth;

import cc.novoline.auth.OAuthApplication;
import cc.novoline.auth.minecraft.user.HttpClientRequester;
import cc.novoline.auth.minecraft.user.InvalidResponseException;
import cc.novoline.auth.minecraft.user.MicrosoftOAuthToken;
import cc.novoline.auth.minecraft.user.Requester;
import cc.novoline.auth.minecraft.user.xb.XboxServiceAuthStrategy;
import cc.novoline.auth.minecraft.user.xb.XboxServiceAuthenticationResponse;
import java.io.IOException;
import java.util.Locale;
import org.apache.http.client.fluent.Request;
import org.apache.http.entity.ContentType;
import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;

public class XboxLiveAuthenticator extends XboxServiceAuthStrategy {
   private static final Logger LOGGER = LogManager.getLogger(XboxLiveAuthenticator.class);

   public XboxLiveAuthenticator(OAuthApplication application) {
      super(
         LOGGER,
         new HttpClientRequester<>(
            accessToken -> Request.Post("https://user.auth.xboxlive.com/user/authenticate")
               .bodyString(
                  String.format(
                     Locale.ROOT,
                     "{\"Properties\":{\"AuthMethod\":\"RPS\",\"SiteName\":\"user.auth.xboxlive.com\",\"RpsTicket\":\"%s\"},\"RelyingParty\":\"http://auth.xboxlive.com\",\"TokenType\":\"JWT\"}",
                     (application.isUseWeirdXboxTokenPrefix() ? "d=" : "") + accessToken
                  ),
                  ContentType.APPLICATION_JSON
               )
         )
      );
   }

   XboxLiveAuthenticator(Requester<String> requester) {
      super(LOGGER, requester);
   }

   public XboxServiceAuthenticationResponse xboxLiveAuthenticate(String accessToken) throws XboxLiveAuthenticationException, IOException {
      try {
         return this.requestAndParse(accessToken);
      } catch (InvalidResponseException invalidResponseException) {
         throw new XboxLiveAuthenticationException(invalidResponseException);
      }
   }

   public XboxServiceAuthenticationResponse xboxLiveAuthenticate(MicrosoftOAuthToken token) throws XboxLiveAuthenticationException, IOException {
      return this.xboxLiveAuthenticate(token.getAccessToken());
   }
}
