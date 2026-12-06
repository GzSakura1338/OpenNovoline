package cc.novoline.auth.minecraft.user.gos;

import cc.novoline.auth.minecraft.user.GsonParser;
import cc.novoline.auth.minecraft.user.HttpClientRequester;
import cc.novoline.auth.minecraft.user.InvalidResponseException;
import cc.novoline.auth.minecraft.user.Parser;
import cc.novoline.auth.minecraft.user.RequestAndParseStrategy;
import cc.novoline.auth.minecraft.user.Requester;
import cc.novoline.auth.minecraft.user.mcsauth.MinecraftServicesToken;
import java.io.IOException;
import java.util.List;
import org.apache.http.client.fluent.Request;
import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;

public class GameOwnershipValidator extends RequestAndParseStrategy<MinecraftServicesToken, MinecraftUserGameOwnershipResponse> {
   private static final Logger LOGGER = LogManager.getLogger(GameOwnershipValidator.class);

   public GameOwnershipValidator() {
      this(
         new HttpClientRequester<>(
            token -> Request.Get("https://api.minecraftservices.com/entitlements/mcstore")
               .addHeader("Authorization", "Bearer " + ((MinecraftServicesToken)token).getAccessToken())
         )
      );
   }

   GameOwnershipValidator(Requester<MinecraftServicesToken> requester) {
      this(requester, GsonParser.defaultParser(MinecraftUserGameOwnershipResponse.class));
   }

   GameOwnershipValidator(Requester<MinecraftServicesToken> requester, Parser<MinecraftUserGameOwnershipResponse> parser) {
      super(LOGGER, requester, parser);
   }

   public void checkGameOwnership(MinecraftServicesToken token) throws GameOwnershipValidationException, IOException {
      MinecraftUserGameOwnershipResponse response;
      try {
         response = this.requestAndParse(token);
      } catch (InvalidResponseException invalidResponseException) {
         throw new GameOwnershipValidationException(invalidResponseException);
      }

      List<MinecraftUserGameOwnershipResponse.Item> items = response.getItems();
      if (items.isEmpty()) {
         throw new GameOwnershipValidationException("no ownership found");
      } else if (items.stream().noneMatch(item -> "product_minecraft".equals(item.getName()))) {
         throw new GameOwnershipValidationException("no \"product_minecraft\"");
      } else if (items.stream().noneMatch(item -> "game_minecraft".equals(item.getName()))) {
         throw new GameOwnershipValidationException("no \"game_minecraft\"");
      }
   }
}
