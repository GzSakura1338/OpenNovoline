package ninja.leaping.configurate.objectmapping.serialize;

import com.google.common.reflect.TypeToken;
import java.util.Optional;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import ninja.leaping.configurate.ConfigurationNode;
import ninja.leaping.configurate.objectmapping.ObjectMappingException;
import ninja.leaping.configurate.util.EnumLookup;

public class EnumValueSerializer implements TypeSerializer<Enum> {
   public void serialize(@NonNull TypeToken<?> typeToken, @Nullable Enum enumValue, @NonNull ConfigurationNode configurationNode) {
      configurationNode.setValue(enumValue != null ? enumValue.name().toLowerCase() : null);
   }

   private EnumValueSerializer() {
   }

   public Enum deserialize(@NonNull TypeToken<?> typeToken, @NonNull ConfigurationNode configurationNode) throws ObjectMappingException {
      String string = configurationNode.getString();
      int n = 68;
      if (string == null) {
         throw new ObjectMappingException("No value present in node " + configurationNode);
      } else {
         Optional optional = EnumLookup.lookupEnum(typeToken.getRawType().asSubclass(Enum.class), string);
         if (!optional.isPresent()) {
            throw new ObjectMappingException("Invalid enum constant provided for " + configurationNode.getValue() + ": Expected a value of enum " + typeToken + ", got " + string);
         } else {
            return (Enum)optional.get();
         }
      }
   }

   public EnumValueSerializer(MapTypeToken typeTokenSub9) {
      this();
   }
}
