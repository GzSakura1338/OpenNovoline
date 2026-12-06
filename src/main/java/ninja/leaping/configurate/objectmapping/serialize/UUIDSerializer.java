package ninja.leaping.configurate.objectmapping.serialize;

import com.google.common.reflect.TypeToken;
import java.util.UUID;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import ninja.leaping.configurate.ConfigurationNode;
import ninja.leaping.configurate.objectmapping.ObjectMappingException;

public class UUIDSerializer implements TypeSerializer<UUID> {
   public void serialize(@NonNull TypeToken<?> typeToken, @Nullable UUID uuid, @NonNull ConfigurationNode configurationNode) {
      configurationNode.setValue(uuid != null ? uuid.toString() : null);
   }

   public UUID deserialize(@NonNull TypeToken<?> typeToken, @NonNull ConfigurationNode configurationNode) throws ObjectMappingException {
      try {
         return UUID.fromString(configurationNode.getString());
      } catch (IllegalArgumentException illegalArgumentException) {
         throw new ObjectMappingException("Value not a UUID", illegalArgumentException);
      }
   }

   private UUIDSerializer() {
   }

   public UUIDSerializer(MapTypeToken typeTokenSub9) {
      this();
   }
}
