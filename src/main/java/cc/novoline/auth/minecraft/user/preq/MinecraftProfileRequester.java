package cc.novoline.auth.minecraft.user.preq;

import cc.novoline.auth.minecraft.user.GsonParser;
import cc.novoline.auth.minecraft.user.HttpClientRequester;
import cc.novoline.auth.minecraft.user.InvalidResponseException;
import cc.novoline.auth.minecraft.user.Parser;
import cc.novoline.auth.minecraft.user.RequestAndParseStrategy;
import cc.novoline.auth.minecraft.user.Requester;
import cc.novoline.auth.minecraft.user.mcsauth.MinecraftServicesToken;
import java.io.IOException;
import org.apache.http.client.fluent.Request;
import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;

public class MinecraftProfileRequester extends RequestAndParseStrategy<MinecraftServicesToken, MinecraftOAuthProfile> {
   private static final Logger LOGGER = LogManager.getLogger(MinecraftProfileRequester.class);

   public MinecraftProfileRequester() {
      this(
         new HttpClientRequester<>(
            token -> Request.Get("https://api.minecraftservices.com/minecraft/profile")
               .addHeader("Authorization", "Bearer " + ((MinecraftServicesToken)token).getAccessToken())
         )
      );
   }

   MinecraftProfileRequester(Requester<MinecraftServicesToken> requester) {
      this(requester, GsonParser.withDashlessUUIDAdapter(MinecraftOAuthProfile.class));
   }

   MinecraftProfileRequester(Requester<MinecraftServicesToken> requester, Parser<MinecraftOAuthProfile> parser) {
      super(LOGGER, requester, parser);
   }

   public MinecraftOAuthProfile requestProfile(MinecraftServicesToken token) throws MinecraftProfileRequestException, IOException {
      try {
         return this.requestAndParse(token);
      } catch (InvalidResponseException invalidResponseException) {
         throw new MinecraftProfileRequestException(invalidResponseException);
      }
   }
}
