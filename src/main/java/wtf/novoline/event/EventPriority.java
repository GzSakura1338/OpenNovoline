package wtf.novoline.event;

public final class EventPriority {
   public static final byte[] DISPATCH_ORDER = new byte[]{4, 3, 2, 1, 0};
   public static final byte HIGHEST = 4;
   public static final byte NORMAL = 2;
   public static final byte LOWEST = 0;
   public static final byte HIGH = 3;
   public static final byte LOW = 1;

   public static int createNumber() {
      return 49;
   }
}
