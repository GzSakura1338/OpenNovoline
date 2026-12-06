package ninja.leaping.configurate.transformation;

import java.util.SortedMap;
import java.util.TreeMap;
import org.checkerframework.checker.nullness.qual.NonNull;
import ninja.leaping.configurate.transformation.ConfigurationTransformation;
import ninja.leaping.configurate.transformation.MoveStrategy;
import ninja.leaping.configurate.transformation.NodePathComparator;
import ninja.leaping.configurate.transformation.SingleConfigurationTransformation;
import ninja.leaping.configurate.transformation.TransformAction;

public final class ConfigurationTransformationBuilder {
   private final SortedMap<Object[], TransformAction> sortedMap;
   private MoveStrategy moveStrategy = MoveStrategy.OVERWRITE;

   public @NonNull MoveStrategy getMoveStrategy() {
      return this.moveStrategy;
   }

   public @NonNull ConfigurationTransformationBuilder computeConfigurationTransformationBuilder(@NonNull MoveStrategy moveStrategy) {
      this.moveStrategy = moveStrategy;
      return this;
   }

   public @NonNull ConfigurationTransformation getConfigurationTransformation() {
      return new SingleConfigurationTransformation(this.sortedMap, this.moveStrategy);
   }

   public ConfigurationTransformationBuilder() {
      this.sortedMap = new TreeMap(new NodePathComparator());
   }

   public @NonNull ConfigurationTransformationBuilder computeConfigurationTransformationBuilder(Object[] objectArray, TransformAction transformAction) {
      this.sortedMap.put(objectArray, transformAction);
      return this;
   }
}
