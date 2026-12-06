package ninja.leaping.configurate.util;

import com.google.common.cache.CacheLoader;
import com.google.common.collect.ImmutableMap;
import java.util.HashMap;
import java.util.Map;
import ninja.leaping.configurate.util.EnumLookup;
import wtf.novoline.utils.Checks;

public final class EnumLookupCacheLoader extends CacheLoader<Class<? extends Enum<?>>, Map<String, Enum<?>>> {
   public Map<String, Enum<?>> load(Class<? extends Enum<?>> clazz) {
      Checks.notNull(clazz, "key");
      HashMap hashMap = new HashMap();

      for (Enum enumValue : (Enum[])clazz.getEnumConstants()) {
         hashMap.put(enumValue.name(), enumValue);
         hashMap.putIfAbsent(EnumLookup.createText2(enumValue.name()), enumValue);
      }

      return ImmutableMap.copyOf(hashMap);
   }
}
