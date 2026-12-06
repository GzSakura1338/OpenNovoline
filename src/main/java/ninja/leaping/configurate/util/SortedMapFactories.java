package ninja.leaping.configurate.util;

import java.util.Comparator;
import java.util.Objects;
import ninja.leaping.configurate.util.MapFactory;
import ninja.leaping.configurate.util.SortedMapFactory;

public final class SortedMapFactories {
   public static MapFactory createMapFactory(Comparator<Object> comparator) {
      return new SortedMapFactory((Comparator)Objects.requireNonNull(comparator, "comparator"), null);
   }

   private SortedMapFactories() {
   }
}
