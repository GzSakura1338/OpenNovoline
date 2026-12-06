package ninja.leaping.configurate.util;

import com.google.common.collect.Iterators;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.Objects;
import java.util.function.BiConsumer;
import org.checkerframework.checker.nullness.qual.NonNull;
import ninja.leaping.configurate.ConfigurationNode;
import ninja.leaping.configurate.transformation.NodePath;

public abstract class ConfigurationNodeWalker {
   public static final ConfigurationNodeWalker BREADTH_FIRST = new BreadthFirstWalker();
   public static final ConfigurationNodeWalker DEPTH_FIRST_PRE_ORDER = new DepthFirstPreOrderWalker();
   public static final ConfigurationNodeWalker DEPTH_FIRST_POST_ORDER = new DepthFirstPostOrderWalker();

   private static <T extends ConfigurationNode> Iterator<VisitedNodeImpl<T>> createIterator2(VisitedNodeImpl<T> hasAggImpl) {
      ConfigurationNode configurationNode = hasAggImpl.getConfigurationNode();
      switch (configurationNode.getValueType()) {
         case LIST:
            Object[] objectArray = hasAggImpl.getValueArray2();
            return Iterators.transform(configurationNode.getChildrenList().iterator(), object -> {
               Objects.requireNonNull(object);
               Object[] objectArray2 = calculatePath(objectArray, object.getValue());
               return new VisitedNodeImpl<>(objectArray2, (T)object);
            });
         case MAP:
            Object[] objectArray3 = hasAggImpl.getValueArray2();
            return Iterators.transform(configurationNode.getChildrenMap().entrySet().iterator(), entry -> {
               Objects.requireNonNull(entry);
               ConfigurationNode configurationNode2 = (ConfigurationNode)entry.getValue();
               Object[] objectArray4 = calculatePath(objectArray3, entry.getKey());
               return new VisitedNodeImpl<>(objectArray4, (T)configurationNode2);
            });
         default:
            return Collections.emptyIterator();
      }
   }

   public <T extends ConfigurationNode> void walk(@NonNull T object, @NonNull BiConsumer<? super NodePath, ? super T> biConsumer) {
      Iterator iterator = this.walk(object);

      while (iterator.hasNext()) {
         VisitedNode hasAgg = (VisitedNode)iterator.next();
         biConsumer.accept(hasAgg.getNodePath(), (T) hasAgg.getConfigurationNode());
      }
   }

   private static Object[] calculatePath(Object[] objectArray, Object object) {
      if (objectArray.length == 1 && objectArray[0] == null) {
         return new Object[]{object};
      } else {
         Object[] objectArray2 = Arrays.copyOf(objectArray, objectArray.length + 1);
         objectArray2[objectArray2.length - 1] = object;
         return objectArray2;
      }
   }

   public abstract <T extends ConfigurationNode> @NonNull Iterator<VisitedNode<T>> walk(@NonNull T object);

   public <T extends ConfigurationNode> @NonNull Iterator<T> computeIterator2(@NonNull T object) {
      return Iterators.transform(this.walk(object), VisitedNode::getConfigurationNode);
   }

   public static Iterator createIterator(VisitedNodeImpl hasAggImpl) {
      return createIterator2(hasAggImpl);
   }
}
