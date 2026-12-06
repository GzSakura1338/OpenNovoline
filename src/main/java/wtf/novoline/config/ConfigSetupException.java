package wtf.novoline.config;

public final class ConfigSetupException extends RuntimeException {
   public ConfigSetupException(String arg0, Throwable arg1) {
      super(arg0, arg1);
   }

   public ConfigSetupException(Throwable arg0) {
      super(arg0);
   }

   public ConfigSetupException(String arg0) {
      super(arg0);
   }

   public ConfigSetupException() {
   }
}
