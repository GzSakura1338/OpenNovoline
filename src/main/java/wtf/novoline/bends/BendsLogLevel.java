package wtf.novoline.bends;

public enum BendsLogLevel {
   INFO,
   DEBUG,
   ERROR;

   public static void handleText(String string, BendsLogLevel bendsLogLevel) {
      if (bendsLogLevel != DEBUG) {
         System.out.println("(MO'BENDS - " + bendsLogLevel.name() + " ) " + string);
      }
   }
}
