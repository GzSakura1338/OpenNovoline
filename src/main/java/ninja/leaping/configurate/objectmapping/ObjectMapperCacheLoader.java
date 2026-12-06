package ninja.leaping.configurate.objectmapping;

import com.google.common.cache.CacheLoader;
import ninja.leaping.configurate.objectmapping.DefaultObjectMapperFactory;
import ninja.leaping.configurate.objectmapping.ObjectMapper;

public class ObjectMapperCacheLoader extends CacheLoader<Class<?>, ObjectMapper<?>> {
   public final DefaultObjectMapperFactory defaultObjectMapperFactory;

   public ObjectMapperCacheLoader(DefaultObjectMapperFactory defaultObjectMapperFactory) {
      this.defaultObjectMapperFactory = defaultObjectMapperFactory;
   }

   public ObjectMapper<?> load(Class<?> clazz) throws Exception {
      return new ObjectMapper(clazz);
   }
}
