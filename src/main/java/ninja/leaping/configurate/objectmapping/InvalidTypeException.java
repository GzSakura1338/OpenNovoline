package ninja.leaping.configurate.objectmapping;

import com.google.common.reflect.TypeToken;

public class InvalidTypeException extends ObjectMappingException {
   public InvalidTypeException(TypeToken<?> typeToken) {
      super("Invalid type presented to serializer: " + typeToken);
   }
}
