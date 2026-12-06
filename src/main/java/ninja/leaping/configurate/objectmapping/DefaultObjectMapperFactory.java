package ninja.leaping.configurate.objectmapping;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.LoadingCache;
import java.util.Objects;
import java.util.concurrent.ExecutionException;
import org.checkerframework.checker.nullness.qual.NonNull;

public class DefaultObjectMapperFactory implements ObjectMapperFactory {
   private static final ObjectMapperFactory INSTANCE = new DefaultObjectMapperFactory();
   private final LoadingCache<Class<?>, ObjectMapper<?>> mapperCache = CacheBuilder.newBuilder()
      .weakKeys()
      .maximumSize(500L)
      .build(new ObjectMapperCacheLoader(this));

   public static @NonNull ObjectMapperFactory getInstance() {
      return INSTANCE;
   }

   public String toString() {
      return "DefaultObjectMapperFactory{}";
   }

   @Override
   public <T> @NonNull ObjectMapper<T> getMapper(@NonNull Class<T> clazz) throws ObjectMappingException {
      Objects.requireNonNull(clazz, "type");

      try {
         return (ObjectMapper<T>)this.mapperCache.get(clazz);
      } catch (ExecutionException executionException) {
         if (executionException.getCause() instanceof ObjectMappingException) {
            throw (ObjectMappingException)executionException.getCause();
         } else {
            throw new ObjectMappingException(executionException);
         }
      }
   }
}
