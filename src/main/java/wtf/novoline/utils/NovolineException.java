package wtf.novoline.utils;

public final class NovolineException extends RuntimeException {
   public NovolineException(Throwable arg0) {
      super(arg0);
   }

   public NovolineException(String arg0) {
      super(arg0);
   }

   public NovolineException(String arg0, Throwable arg1) {
      super(arg0, arg1);
   }

   public NovolineException() {
   }
}
