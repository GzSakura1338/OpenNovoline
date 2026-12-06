package net.minecraft.util;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import org.apache.logging.log4j.Logger;

public final class Util {
   public static <V> void handleFutureTask(FutureTask<V> futureTask, Logger logger) {
      try {
         futureTask.run();
         futureTask.get();
      } catch (InterruptedException | ExecutionException object) {
      }
   }

   public static Util.EnumOS getOSType() {
      String string = System.getProperty("os.name").toLowerCase();
      return string.contains("win")
         ? Util.EnumOS.WINDOWS
         : (
            string.contains("mac")
               ? Util.EnumOS.OSX
               : (
                  string.contains("solaris")
                     ? Util.EnumOS.SOLARIS
                     : (
                        string.contains("sunos")
                           ? Util.EnumOS.SOLARIS
                           : (string.contains("linux") ? Util.EnumOS.LINUX : (string.contains("unix") ? Util.EnumOS.LINUX : Util.EnumOS.UNKNOWN))
                     )
               )
         );
   }

   public static enum EnumOS {
      LINUX,
      SOLARIS,
      WINDOWS,
      OSX,
      UNKNOWN;
   }
}
