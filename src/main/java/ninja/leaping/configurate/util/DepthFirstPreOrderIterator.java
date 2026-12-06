package ninja.leaping.configurate.util;

import com.google.common.collect.Iterators;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Iterator;
import ninja.leaping.configurate.ConfigurationNode;
import ninja.leaping.configurate.util.ConfigurationNodeWalker;

public final class DepthFirstPreOrderIterator<N extends ConfigurationNode> implements Iterator<VisitedNode<N>> {
   private final Deque<Iterator<VisitedNodeImpl<N>>> deque = new ArrayDeque();

   public VisitedNode<N> next() {
      Iterator iterator = (Iterator)this.deque.getLast();
      VisitedNodeImpl hasAggImpl = (VisitedNodeImpl)iterator.next();
      if (!iterator.hasNext()) {
         this.deque.removeLast();
      }

      Iterator iterator2 = ConfigurationNodeWalker.createIterator(hasAggImpl);
      if (iterator2.hasNext()) {
         this.deque.addLast(iterator2);
      }

      return hasAggImpl;
   }

   public DepthFirstPreOrderIterator(N n) {
      this.deque.push(Iterators.singletonIterator(new VisitedNodeImpl<>(n.getPath(), n)));
   }

   public boolean hasNext() {
      return !this.deque.isEmpty();
   }
}
