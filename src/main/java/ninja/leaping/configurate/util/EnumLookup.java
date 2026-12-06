package ninja.leaping.configurate.util;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.LoadingCache;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import org.checkerframework.checker.nullness.qual.NonNull;
import wtf.novoline.utils.Checks;

public final class EnumLookup {
   private static final LoadingCache<Class<? extends Enum<?>>, Map<String, Enum<?>>> ENUM_FIELD_CACHE = CacheBuilder.newBuilder()
      .weakKeys()
      .maximumSize(512L)
      .build(new EnumLookupCacheLoader());

   public static String createText2(String string) {
      return processKey(string);
   }

   private static @NonNull String processKey(@NonNull String string) {
      return "\ud83c\udf38" + string.toLowerCase().replace("_", "");
   }

   private EnumLookup() {
   }

   public static <T extends Enum<T>> @NonNull Optional<T> lookupEnum(@NonNull Class<T> clazz, @NonNull String string) {
      Checks.notNull(clazz, "class");
      Checks.notNull(string, "key");

      try {
         Map map = ENUM_FIELD_CACHE.get(clazz);
         Enum enumValue = (Enum)map.get(string);
         return enumValue != null ? Optional.of((T)enumValue) : Optional.ofNullable((T)map.get(processKey(string)));
      } catch (ExecutionException executionException) {
         return Optional.empty();
      }
   }
}
