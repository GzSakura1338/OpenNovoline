package ninja.leaping.configurate.util;

import java.util.Comparator;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ConcurrentSkipListMap;
import org.checkerframework.checker.nullness.qual.NonNull;

public final class SortedMapFactory implements MapFactory {
   private final Comparator<Object> comparator;

   public SortedMapFactory(Comparator comparator, MapFactoriesAccessMarker helper66) {
      this(comparator);
   }

   public int hashCode() {
      return this.comparator.hashCode();
   }

   public String toString() {
      return "SortedMapFactory{comparator=" + this.comparator + '}';
   }

   @Override
   public <K, V> @NonNull ConcurrentMap<K, V> create() {
      return new ConcurrentSkipListMap(this.comparator);
   }

   public boolean equals(Object object) {
      return object instanceof SortedMapFactory && this.comparator.equals(((SortedMapFactory)object).comparator);
   }

   private SortedMapFactory(Comparator<Object> comparator) {
      this.comparator = comparator;
   }
}
