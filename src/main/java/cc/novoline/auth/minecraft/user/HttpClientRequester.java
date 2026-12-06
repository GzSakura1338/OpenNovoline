package cc.novoline.auth.minecraft.user;

import cc.novoline.auth.minecraft.util.SSLFix;
import java.io.IOException;
import java.util.function.Function;
import org.apache.http.HttpResponse;
import org.apache.http.client.fluent.Request;
import org.apache.http.util.EntityUtils;
import org.apache.log4j.Logger;

public class HttpClientRequester<A> implements Requester<A> {
   private final Function<A, Request> requestFactory;

   public HttpClientRequester(Function<A, Request> requestFactory) {
      this.requestFactory = requestFactory;
   }

   @Override
   public String makeRequest(Logger logger, A argument) throws InvalidResponseException, IOException {
      SSLFix.execute();
      Request request = (Request)this.requestFactory.apply(argument);
      logger.trace("Sending request: {}" + request);
      HttpResponse httpResponse = request.execute().returnResponse();
      logger.trace("Reading response");
      String response = EntityUtils.toString(httpResponse.getEntity());
      logger.trace("Response: {}" + response);
      int statusCode = httpResponse.getStatusLine().getStatusCode();
      logger.trace("Status code: {}" + statusCode);
      if (statusCode >= 200 && statusCode <= 299) {
         return response;
      } else {
         throw new InvalidStatusCodeException(statusCode, response);
      }
   }
}
