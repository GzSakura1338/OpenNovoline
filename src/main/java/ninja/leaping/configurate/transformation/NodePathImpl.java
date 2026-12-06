package ninja.leaping.configurate.transformation;

import com.google.common.collect.Iterators;
import java.util.Arrays;
import java.util.Iterator;
import org.checkerframework.checker.nullness.qual.NonNull;
import ninja.leaping.configurate.transformation.NodePath;

public final class NodePathImpl implements NodePath {
   public Object[] valueArray;

   @Override
   public Object[] getArray() {
      return Arrays.copyOf(this.valueArray, this.valueArray.length);
   }

   @Override
   public int size() {
      return this.valueArray.length;
   }

   @Override
   public Object get(int n) {
      return this.valueArray[n];
   }

   @Override
   public @NonNull Iterator<Object> iterator() {
      return Iterators.forArray(this.valueArray);
   }
}
