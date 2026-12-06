package net.minecraft.client.multiplayer;

import java.util.concurrent.atomic.AtomicInteger;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class LanServerDetectorState {
   private static final Logger LOGGER = LogManager.getLogger();
   private static final AtomicInteger THREAD_COUNTER = new AtomicInteger(0);

   public static AtomicInteger getTHREAD_COUNTER() {
      return THREAD_COUNTER;
   }

   public static Logger createLogger() {
      return LOGGER;
   }
}
