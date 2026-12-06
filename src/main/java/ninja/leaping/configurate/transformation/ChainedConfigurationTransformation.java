package ninja.leaping.configurate.transformation;

import java.util.Arrays;
import org.checkerframework.checker.nullness.qual.NonNull;
import ninja.leaping.configurate.ConfigurationNode;

public class ChainedConfigurationTransformation extends ConfigurationTransformation {
   private final ConfigurationTransformation[] transformations;

   @Override
   public void apply(@NonNull ConfigurationNode configurationNode) {
      ConfigurationTransformation.createText();

      for (ConfigurationTransformation configurationTransformation : this.transformations) {
         configurationTransformation.apply(configurationNode);
      }
   }

   public ChainedConfigurationTransformation(ConfigurationTransformation[] configurationTransformationArray) {
      this.transformations = (ConfigurationTransformation[])Arrays.copyOf(configurationTransformationArray, configurationTransformationArray.length);
   }
}
