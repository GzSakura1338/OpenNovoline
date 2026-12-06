package cc.novoline.auth.minecraft.user.oauth.exchange;

import cc.novoline.auth.minecraft.MicrosoftOAuthCodeExchanger;
import cc.novoline.auth.minecraft.user.GsonParser;
import cc.novoline.auth.minecraft.user.HttpClientRequester;
import cc.novoline.auth.minecraft.user.MicrosoftOAuthExchangeCode;
import cc.novoline.auth.minecraft.user.MicrosoftOAuthToken;
import org.apache.http.client.fluent.Form;
import org.apache.http.client.fluent.Request;
import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;

public class MicrosoftOAuthRefreshCodeExchangerIMpl extends MicrosoftOAuthCodeExchanger {
   private static final Logger LOGGER = LogManager.getLogger(MicrosoftOAuthRefreshCodeExchangerIMpl.class);

   public MicrosoftOAuthRefreshCodeExchangerIMpl(String clientId, String url) {
      super(
         new HttpClientRequester<>(
            code -> Request.Post(url)
               .bodyForm(
                  Form.form()
                     .add("client_id", clientId)
                     .add("refresh_token", ((MicrosoftOAuthExchangeCode)code).getCode())
                     .add("grant_type", "refresh_token")
                     .add("redirect_uri", ((MicrosoftOAuthExchangeCode)code).getRedirectUrl().getUrl().toString())
                     .build()
               )
         ),
         GsonParser.lowerCaseWithUnderscores(MicrosoftOAuthToken.class)
      );
   }
}
