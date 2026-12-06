package wtf.novoline.bends;

import wtf.novoline.bends.data.BendsEntityData;

public class BendsVar {
   public static BendsEntityData tempData;

   public static float getNumber(String string) {
      if (string.equalsIgnoreCase("ticks")) {
         return tempData == null ? 0.0F : tempData.ticks;
      } else if (string.equalsIgnoreCase("ticksAfterPunch")) {
         return tempData == null ? 0.0F : tempData.ticksAfterPunch;
      } else {
         return Float.POSITIVE_INFINITY;
      }
   }
}
