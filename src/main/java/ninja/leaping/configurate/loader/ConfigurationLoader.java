package ninja.leaping.configurate.loader;

import java.io.IOException;
import org.jetbrains.annotations.NotNull;
import ninja.leaping.configurate.ConfigurationNode;
import ninja.leaping.configurate.ConfigurationOptions;

public interface ConfigurationLoader<NodeType extends ConfigurationNode> {
   default boolean isEnabled2() {
      return true;
   }

   default boolean isEnabled() {
      return true;
   }

   void save(@NotNull ConfigurationNode configurationNode) throws IOException;

   @NotNull
   NodeType computeConfigurationNode(@NotNull ConfigurationOptions configurationOptions) throws IOException;

   @NotNull
   NodeType computeConfigurationNode2(@NotNull ConfigurationOptions configurationOptions);

   @NotNull
   default NodeType getConfigurationNode2() {
      return this.computeConfigurationNode2(this.getDefaultOptions());
   }

   @NotNull
   default NodeType getConfigurationNode() throws IOException {
      return this.computeConfigurationNode(this.getDefaultOptions());
   }

   @NotNull
   ConfigurationOptions getDefaultOptions();
}
