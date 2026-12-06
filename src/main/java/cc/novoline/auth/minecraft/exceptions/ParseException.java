package cc.novoline.auth.minecraft.exceptions;

public class ParseException extends RuntimeException {
   private static final long serialVersionUID = -3231272464953548141L;

   public ParseException(String arg0) {
      super(arg0);
   }

   public ParseException(String message, Throwable cause) {
      super(message, cause);
   }

   public ParseException(Throwable cause) {
      super(cause);
   }
}
