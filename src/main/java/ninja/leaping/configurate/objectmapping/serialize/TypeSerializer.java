package ninja.leaping.configurate.objectmapping.serialize;

import com.google.common.reflect.TypeToken;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import ninja.leaping.configurate.ConfigurationNode;
import ninja.leaping.configurate.objectmapping.ObjectMappingException;

public interface TypeSerializer<T> {
   @Nullable
   T deserialize(@NotNull TypeToken<?> typeToken, @NotNull ConfigurationNode configurationNode) throws ObjectMappingException;

   void serialize(@NotNull TypeToken<?> typeToken, @Nullable T object, @NotNull ConfigurationNode configurationNode) throws ObjectMappingException;
}
