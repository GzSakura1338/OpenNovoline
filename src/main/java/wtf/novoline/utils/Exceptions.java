package wtf.novoline.utils;

public final class Exceptions {
   @SuppressWarnings("unchecked")
   private static <T extends Throwable> T sneakyThrow(Throwable throwable) throws T {
      throw (T) throwable;
   }

   public static RuntimeException rethrow(Throwable throwable) {
      return sneakyThrow(throwable);
   }

   private Exceptions() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }
}
