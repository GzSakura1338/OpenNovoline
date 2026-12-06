package net.optifine.shaders;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class SMCLog {
   private static final Logger LOGGER = LogManager.getLogger();

   public static void info(String string) {
      LOGGER.info("[Shaders] " + string);
   }

   public static void warning(String string, Object... objectArray) {
      String string2 = String.format(string, objectArray);
      LOGGER.warn("[Shaders] " + string2);
   }

   public static void handleText(String string, Object... objectArray) {
      String string2 = String.format(string, objectArray);
      LOGGER.debug("[Shaders] " + string2);
   }

   public static void handleText2(String string, Object... objectArray) {
      String string2 = String.format(string, objectArray);
      LOGGER.info("[Shaders] " + string2);
   }

   public static void warning(String string) {
      LOGGER.warn("[Shaders] " + string);
   }

   public static void fine(String string) {
      LOGGER.debug("[Shaders] " + string);
   }

   public static void handleText3(String string, Object... objectArray) {
      String string2 = String.format(string, objectArray);
      LOGGER.error("[Shaders] " + string2);
   }

   public static void severe(String string) {
      LOGGER.error("[Shaders] " + string);
   }
}
