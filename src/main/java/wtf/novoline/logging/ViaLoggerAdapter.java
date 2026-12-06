package wtf.novoline.logging;

import java.text.MessageFormat;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

public class ViaLoggerAdapter extends Logger {
   private final org.apache.logging.log4j.Logger logger;

   public void log(Level level, String string) {
      if (level == Level.FINE) {
         this.logger.debug(string);
      } else if (level == Level.WARNING) {
         this.logger.warn(string);
      } else if (level == Level.SEVERE) {
         this.logger.error(string);
      } else if (level == Level.INFO) {
         this.logger.info(string);
      } else {
         this.logger.trace(string);
      }
   }

   public void log(Level level, String string, Object[] objectArray) {
      this.log(level, MessageFormat.format(string, objectArray));
   }

   public void log(Level level, String string, Object object) {
      if (level == Level.FINE) {
         this.logger.debug(string, object);
      } else if (level == Level.WARNING) {
         this.logger.warn(string, object);
      } else if (level == Level.SEVERE) {
         this.logger.error(string, object);
      } else if (level == Level.INFO) {
         this.logger.info(string, object);
      } else {
         this.logger.trace(string, object);
      }
   }

   public ViaLoggerAdapter(org.apache.logging.log4j.Logger logger) {
      super("logger", null);
      this.logger = logger;
   }

   public void log(LogRecord logRecord) {
      this.log(logRecord.getLevel(), logRecord.getMessage());
   }

   public void log(Level level, String string, Throwable throwable) {
      if (level == Level.FINE) {
         this.logger.debug(string, throwable);
      } else if (level == Level.WARNING) {
         this.logger.warn(string, throwable);
      } else if (level == Level.SEVERE) {
         this.logger.error(string, throwable);
      } else if (level == Level.INFO) {
         this.logger.info(string, throwable);
      } else {
         this.logger.trace(string, throwable);
      }
   }
}
