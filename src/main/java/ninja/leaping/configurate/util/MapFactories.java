package ninja.leaping.configurate.util;

import java.util.LinkedHashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ConcurrentSkipListMap;
import org.checkerframework.checker.nullness.qual.NonNull;

public enum MapFactories implements MapFactory {
   UNORDERED {
      @Override
      public <K, V> @NonNull ConcurrentMap<K, V> create() {
         return new ConcurrentHashMap();
      }
   },
   SORTED_NATURAL {
      @Override
      public <K, V> @NonNull ConcurrentMap<K, V> create() {
         return new ConcurrentSkipListMap();
      }
   },
   INSERTION_ORDERED {
      @Override
      public <K, V> @NonNull ConcurrentMap<K, V> create() {
         return new SynchronizedWrapper<>(new LinkedHashMap(), null);
      }
   };

   MapFactories(MapFactoriesAccessMarker helper66) {
      this();
   }

   private MapFactories() {
   }
}
