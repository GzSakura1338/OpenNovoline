package ninja.leaping.configurate.util;

import com.google.common.collect.Iterators;
import java.util.ArrayDeque;
import java.util.Iterator;
import java.util.Queue;
import ninja.leaping.configurate.ConfigurationNode;
import ninja.leaping.configurate.util.ConfigurationNodeWalker;

public final class BreadthFirstIterator<N extends ConfigurationNode> implements Iterator<VisitedNode<N>> {
   private final Queue<VisitedNodeImpl<N>> queue = new ArrayDeque();

   public VisitedNode<N> next() {
      VisitedNodeImpl hasAggImpl = (VisitedNodeImpl)this.queue.remove();
      Iterators.addAll(this.queue, ConfigurationNodeWalker.createIterator(hasAggImpl));
      return hasAggImpl;
   }

   public boolean hasNext() {
      return !this.queue.isEmpty();
   }

   public BreadthFirstIterator(N n) {
      this.queue.add(new VisitedNodeImpl<>(n.getPath(), n));
   }
}
