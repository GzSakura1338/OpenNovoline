package ninja.leaping.configurate.util;

import java.util.Iterator;
import org.checkerframework.checker.nullness.qual.NonNull;
import ninja.leaping.configurate.ConfigurationNode;
import ninja.leaping.configurate.util.ConfigurationNodeWalker;

public final class DepthFirstPostOrderWalker extends ConfigurationNodeWalker {
   @Override
   public <T extends ConfigurationNode> @NonNull Iterator<VisitedNode<T>> walk(@NonNull T object) {
      return new DepthFirstPostOrderIterator<>(object);
   }
}
