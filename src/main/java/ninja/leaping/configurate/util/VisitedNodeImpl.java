package ninja.leaping.configurate.util;

import com.google.common.collect.Iterators;
import java.util.Arrays;
import java.util.Iterator;
import org.checkerframework.checker.nullness.qual.NonNull;
import ninja.leaping.configurate.ConfigurationNode;
import ninja.leaping.configurate.transformation.NodePath;

public final class VisitedNodeImpl<T extends ConfigurationNode> implements VisitedNode<T>, NodePath {
   private final Object[] valueArray;
   private final T configurationNode;

   @Override
   public Object get(int n) {
      return this.valueArray[n];
   }

   @Override
   public Object[] getArray() {
      return Arrays.copyOf(this.valueArray, this.valueArray.length);
   }

   @Override
   public @NonNull Iterator<Object> iterator() {
      return Iterators.forArray(this.valueArray);
   }

   @Override
   public @NonNull T getConfigurationNode() {
      return this.configurationNode;
   }

   @Override
   public int size() {
      return this.valueArray.length;
   }

   @Override
   public @NonNull NodePath getNodePath() {
      return this;
   }

   public VisitedNodeImpl(Object[] valueArray, T t) {
      this.valueArray = valueArray;
      this.configurationNode = (T)t;
   }

   public Object[] getValueArray2() {
      return this.valueArray;
   }
}
