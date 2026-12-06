package wtf.novoline.event;

public enum EventState {
   PRE,
   POST;

   public static boolean isEnabled() {
      return false;
   }
}
