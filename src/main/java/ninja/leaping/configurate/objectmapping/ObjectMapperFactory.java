package ninja.leaping.configurate.objectmapping;

import org.jetbrains.annotations.NotNull;

public interface ObjectMapperFactory {
   @NotNull
   <T> ObjectMapper<T> getMapper(@NotNull Class<T> clazz) throws ObjectMappingException;
}
