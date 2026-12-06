package net.minecraft.util;

import java.io.OutputStream;
import java.io.PrintStream;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class LoggingPrintStream extends PrintStream {
   private static final Logger LOGGER = LogManager.getLogger();
   private final String domain;

   private void logString(String string) {
      StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
      StackTraceElement stackTraceElement = stackTrace[Math.min(3, stackTrace.length)];
      LOGGER.info("[{}]@.({}:{}): {}", this.domain, stackTraceElement.getFileName(), stackTraceElement.getLineNumber(), string);
   }

   public void println(String string) {
      this.logString(string);
   }

   public void println(Object object) {
      this.logString(String.valueOf(object));
   }

   public LoggingPrintStream(String domain, OutputStream arg0) {
      super(arg0);
      this.domain = domain;
   }
}
