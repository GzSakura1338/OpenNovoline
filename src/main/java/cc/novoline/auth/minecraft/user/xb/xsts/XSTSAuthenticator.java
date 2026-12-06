package cc.novoline.auth.minecraft.user.xb.xsts;

import cc.novoline.auth.minecraft.user.HttpClientRequester;
import cc.novoline.auth.minecraft.user.InvalidResponseException;
import cc.novoline.auth.minecraft.user.InvalidStatusCodeException;
import cc.novoline.auth.minecraft.user.Requester;
import cc.novoline.auth.minecraft.user.xb.XboxServiceAuthStrategy;
import cc.novoline.auth.minecraft.user.xb.XboxServiceAuthenticationResponse;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import java.io.IOException;
import java.util.Locale;
import org.apache.http.client.fluent.Request;
import org.apache.http.entity.ContentType;
import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;

public class XSTSAuthenticator extends XboxServiceAuthStrategy {
   private static final Logger LOGGER = LogManager.getLogger(XSTSAuthenticator.class);

   public XSTSAuthenticator() {
      super(
         LOGGER,
         new HttpClientRequester<>(
            xboxLiveToken -> Request.Post("https://xsts.auth.xboxlive.com/xsts/authorize")
               .bodyString(
                  String.format(
                     Locale.ROOT,
                     "{\"Properties\":{\"SandboxId\":\"RETAIL\",\"UserTokens\":[\"%s\"]},\"RelyingParty\": \"rp://api.minecraftservices.com/\",\"TokenType\": \"JWT\"}",
                     xboxLiveToken
                  ),
                  ContentType.APPLICATION_JSON
               )
         )
      );
   }

   XSTSAuthenticator(Requester<String> requester) {
      super(LOGGER, requester);
   }

   private static XSTSAuthenticationException parseXErr(JsonObject response) {
      if (response.has("XErr")) {
         JsonElement xErr = response.get("XErr");
         if (xErr instanceof JsonPrimitive) {
            String asString = xErr.getAsString();
            switch (asString) {
               case "2148916233":
                  return new NoXboxAccountException();
               case "2148916238":
                  return new ChildAccountException();
            }
         }
      }

      return null;
   }

   public XboxServiceAuthenticationResponse xstsAuthenticate(String xboxLiveToken) throws XSTSAuthenticationException, IOException {
      try {
         return this.requestAndParse(xboxLiveToken);
      } catch (InvalidResponseException invalidResponseException) {
         if (invalidResponseException instanceof InvalidStatusCodeException && ((InvalidStatusCodeException)invalidResponseException).getStatusCode() == 401) {
            JsonObject response = invalidResponseException.getResponseAsJson();
            if (response != null) {
               XSTSAuthenticationException e2 = parseXErr(response);
               if (e2 != null) {
                  throw e2;
               }
            }
         }

         throw new XSTSAuthenticationException(invalidResponseException);
      }
   }
}
