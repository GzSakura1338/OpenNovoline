package ninja.leaping.configurate.transformation;

import java.util.SortedMap;
import java.util.Map.Entry;
import org.checkerframework.checker.nullness.qual.NonNull;
import ninja.leaping.configurate.ConfigurationNode;

public class VersionedTransformation extends ConfigurationTransformation {
   private final Object[] versionPath;
   private final SortedMap<Integer, ConfigurationTransformation> versionTransformations;

   @Override
   public void apply(@NonNull ConfigurationNode configurationNode) {
      ConfigurationTransformation.createText();
      ConfigurationNode configurationNode2 = configurationNode.getNode(this.versionPath);
      int n = configurationNode2.getInt(-1);

      for (Entry entry : this.versionTransformations.entrySet()) {
         if ((Integer)entry.getKey() > n) {
            ((ConfigurationTransformation)entry.getValue()).apply(configurationNode);
            n = (Integer)entry.getKey();
         }
      }

      configurationNode2.setValue(n);
   }

   public VersionedTransformation(Object[] versionPath, SortedMap<Integer, ConfigurationTransformation> versionTransformations) {
      this.versionPath = versionPath;
      this.versionTransformations = versionTransformations;
   }
}
