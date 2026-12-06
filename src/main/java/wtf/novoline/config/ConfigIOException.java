package wtf.novoline.config;

import java.io.IOException;

public final class ConfigIOException extends IOException {
   public ConfigIOException(Throwable arg0) {
      super(arg0);
   }

   public ConfigIOException() {
   }

   public ConfigIOException(String arg0, Throwable arg1) {
      super(arg0, arg1);
   }

   public ConfigIOException(String arg0) {
      super(arg0);
   }
}
