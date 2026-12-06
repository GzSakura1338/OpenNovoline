package cc.novoline.auth.minecraft.user;

import cc.novoline.auth.minecraft.exceptions.ParseException;
import cc.novoline.auth.minecraft.user.preq.Validatable;
import java.io.IOException;
import org.apache.log4j.Logger;

public abstract class RequestAndParseStrategy<A, V extends Validatable> {
   private final Logger logger;
   private final Requester<A> requester;
   private final Parser<V> parser;

   protected RequestAndParseStrategy(Logger logger, Requester<A> requester, Parser<V> parser) {
      this.logger = logger;
      this.requester = requester;
      this.parser = parser;
   }

   protected V requestAndParse(A argument) throws IOException, InvalidResponseException {
      String response = this.requester.makeRequest(this.logger, argument);

      try {
         return this.parser.parseResponse(this.logger, response);
      } catch (ParseException parseException) {
         parseException.printStackTrace();
         throw new InvalidResponseException(response, parseException);
      }
   }
}
