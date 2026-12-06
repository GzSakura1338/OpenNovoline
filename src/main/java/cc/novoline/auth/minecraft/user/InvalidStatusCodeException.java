package cc.novoline.auth.minecraft.user;

import org.apache.commons.lang3.StringUtils;

public class InvalidStatusCodeException extends InvalidResponseException {
   private final int statusCode;

   public InvalidStatusCodeException(int statusCode, String response) {
      super(response, format(statusCode, response));
      this.statusCode = statusCode;
   }

   private static String format(int statusCode, String response) {
      return StringUtils.isEmpty(response) ? String.valueOf(statusCode) : statusCode + ": \"" + response + "\"";
   }

   public int getStatusCode() {
      return this.statusCode;
   }
}
