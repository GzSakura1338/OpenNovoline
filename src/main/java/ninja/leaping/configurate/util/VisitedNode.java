package ninja.leaping.configurate.util;

import org.checkerframework.checker.nullness.qual.NonNull;
import ninja.leaping.configurate.ConfigurationNode;
import ninja.leaping.configurate.transformation.NodePath;

public interface VisitedNode<T extends ConfigurationNode> {
   @NonNull T getConfigurationNode();

   @NonNull NodePath getNodePath();
}
