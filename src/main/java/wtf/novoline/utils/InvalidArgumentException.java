package wtf.novoline.utils;

public final class InvalidArgumentException extends IllegalArgumentException {
   public InvalidArgumentException(String arg0) {
      super(arg0);
   }

   public InvalidArgumentException() {
   }

   public InvalidArgumentException(Throwable arg0) {
      super(arg0);
   }

   public InvalidArgumentException(String arg0, Throwable arg1) {
      super(arg0, arg1);
   }
}
