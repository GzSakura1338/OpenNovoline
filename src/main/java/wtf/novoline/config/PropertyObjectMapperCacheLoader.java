package wtf.novoline.config;

import com.google.common.cache.CacheLoader;
import wtf.novoline.config.PropertyMapperFactory;

public class PropertyObjectMapperCacheLoader extends CacheLoader<Class<?>, PropertyObjectMapper<?>> {
   public final PropertyMapperFactory propertyMapperFactory;

   public PropertyObjectMapper<?> load(Class<?> clazz) throws Exception {
      return new PropertyObjectMapper(clazz);
   }

   public PropertyObjectMapperCacheLoader(PropertyMapperFactory propertyMapperFactory) {
      this.propertyMapperFactory = propertyMapperFactory;
   }
}
