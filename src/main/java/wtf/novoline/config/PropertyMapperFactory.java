package wtf.novoline.config;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.LoadingCache;
import java.util.concurrent.ExecutionException;
import org.checkerframework.checker.nullness.qual.NonNull;
import ninja.leaping.configurate.objectmapping.ObjectMapperFactory;
import ninja.leaping.configurate.objectmapping.ObjectMappingException;
import wtf.novoline.utils.Checks;

public final class PropertyMapperFactory implements ObjectMapperFactory {
   private static final PropertyMapperFactory LOADING_CACHE_HOLDER = new PropertyMapperFactory();
   private final LoadingCache<Class<?>, PropertyObjectMapper<?>> loadingCache = CacheBuilder.newBuilder()
      .weakKeys()
      .maximumSize(500L)
      .build(new PropertyObjectMapperCacheLoader(this));

   public @NonNull String toString() {
      return "PropertyMapperFactory{}";
   }

   public <T> @NonNull PropertyObjectMapper<T> getMapper(@NonNull Class<T> clazz) throws ObjectMappingException {
      Checks.notNull(clazz, "type");
      int n = 115;

      try {
         return (PropertyObjectMapper<T>)this.loadingCache.get(clazz);
      } catch (ExecutionException executionException) {
         if (executionException.getCause() instanceof ObjectMappingException) {
            throw (ObjectMappingException)executionException.getCause();
         } else {
            throw new ObjectMappingException(executionException);
         }
      }
   }
}
