package ninja.leaping.configurate.transformation;

import java.util.Arrays;
import java.util.SortedMap;
import java.util.TreeMap;
import org.checkerframework.checker.nullness.qual.NonNull;
import ninja.leaping.configurate.transformation.ConfigurationTransformation;
import ninja.leaping.configurate.transformation.VersionedTransformation;

public final class VersionedTransformationBuilder {
   private final SortedMap<Integer, ConfigurationTransformation> sortedMap;
   private Object[] valueArray;

   public @NonNull VersionedTransformationBuilder computeVersionedTransformationBuilder(@NonNull Object... objectArray) {
      this.valueArray = Arrays.copyOf(objectArray, objectArray.length, Object[].class);
      return this;
   }

   public @NonNull ConfigurationTransformation getConfigurationTransformation() {
      return new VersionedTransformation(this.valueArray, this.sortedMap);
   }

   public VersionedTransformationBuilder() {
      ConfigurationTransformation.createText();
      this.valueArray = new Object[]{"version"};
      this.sortedMap = new TreeMap();
   }

   public @NonNull VersionedTransformationBuilder computeVersionedTransformationBuilder(int n, @NonNull ConfigurationTransformation configurationTransformation) {
      this.sortedMap.put(n, configurationTransformation);
      return this;
   }
}
