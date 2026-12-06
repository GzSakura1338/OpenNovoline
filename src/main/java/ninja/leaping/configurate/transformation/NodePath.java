package ninja.leaping.configurate.transformation;

import java.util.Iterator;
import org.checkerframework.checker.nullness.qual.NonNull;

public interface NodePath extends Iterable<Object> {
   int size();

   Object[] getArray();

   Object get(int n);

   @NonNull Iterator<Object> iterator();
}
