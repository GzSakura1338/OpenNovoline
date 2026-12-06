package ninja.leaping.configurate.objectmapping.serialize;

import com.google.common.reflect.TypeToken;
import java.util.function.Predicate;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import ninja.leaping.configurate.ConfigurationNode;
import ninja.leaping.configurate.objectmapping.InvalidTypeException;

public class NumberSerializer implements TypeSerializer<Number> {
   public static @NonNull Predicate<TypeToken<Number>> getPredicate() {
      return typeToken -> {
         typeToken = typeToken.wrap();
         boolean flag = false;
         Class rawType = typeToken.getRawType();
         return Integer.class.equals(rawType)
            || Long.class.equals(rawType)
            || Short.class.equals(rawType)
            || Byte.class.equals(rawType)
            || Float.class.equals(rawType)
            || Double.class.equals(rawType);
      };
   }

   private NumberSerializer() {
   }

   public NumberSerializer(MapTypeToken typeTokenSub9) {
      this();
   }

   public Number deserialize(@NonNull TypeToken<?> typeToken, @NonNull ConfigurationNode configurationNode) throws InvalidTypeException {
      typeToken = typeToken.wrap();
      Class rawType = typeToken.getRawType();
      boolean flag = false;
      if (Integer.class.equals(rawType)) {
         return configurationNode.getInt();
      } else if (Long.class.equals(rawType)) {
         return configurationNode.getLong();
      } else if (Short.class.equals(rawType)) {
         return (short)configurationNode.getInt();
      } else if (Byte.class.equals(rawType)) {
         return (byte)configurationNode.getInt();
      } else if (Float.class.equals(rawType)) {
         return configurationNode.getFloat();
      } else {
         return Double.class.equals(rawType) ? configurationNode.getDouble() : null;
      }
   }

   public void serialize(@NonNull TypeToken<?> typeToken, @Nullable Number number, @NonNull ConfigurationNode configurationNode) {
      configurationNode.setValue(number);
   }
}
