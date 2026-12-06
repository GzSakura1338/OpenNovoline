package cc.novoline.auth.minecraft.user.xb;

import cc.novoline.auth.minecraft.user.GsonParser;
import cc.novoline.auth.minecraft.user.Parser;
import cc.novoline.auth.minecraft.user.RequestAndParseStrategy;
import cc.novoline.auth.minecraft.user.Requester;
import org.apache.log4j.Logger;

public abstract class XboxServiceAuthStrategy extends RequestAndParseStrategy<String, XboxServiceAuthenticationResponse> {
   protected XboxServiceAuthStrategy(Logger logger, Requester<String> requester) {
      this(logger, requester, createGsonParser());
   }

   protected XboxServiceAuthStrategy(Logger logger, Requester<String> requester, Parser<XboxServiceAuthenticationResponse> parser) {
      super(logger, requester, parser);
   }

   protected static GsonParser<XboxServiceAuthenticationResponse> createGsonParser() {
      return GsonParser.withDeserializer(XboxServiceAuthenticationResponse.class, new XboxServiceAuthenticationResponse.Deserializer());
   }
}
