package ninja.leaping.configurate.objectmapping;

public class ObjectMappingException extends Exception {
   public ObjectMappingException(String arg0, Throwable arg1, boolean arg2, boolean arg3) {
      super(arg0, arg1, arg2, arg3);
   }

   public ObjectMappingException(Throwable arg0) {
      super(arg0);
   }

   public ObjectMappingException(String arg0, Throwable arg1) {
      super(arg0, arg1);
   }

   public ObjectMappingException() {
   }

   public ObjectMappingException(String arg0) {
      super(arg0);
   }
}
