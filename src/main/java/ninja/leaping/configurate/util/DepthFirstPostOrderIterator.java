/*
 * Decompiled with CFR 0.152.
 */
package ninja.leaping.configurate.util;

import ninja.leaping.configurate.ConfigurationNode;
import ninja.leaping.configurate.util.ConfigurationNodeWalker;
import com.google.common.collect.AbstractIterator;
import com.google.common.collect.Iterators;
import java.util.ArrayDeque;

public final class DepthFirstPostOrderIterator<N extends ConfigurationNode>
extends AbstractIterator<VisitedNode<N>> {
    private final ArrayDeque<NodeAndChildren> arrayDeque = new ArrayDeque();

    @Override
    public VisitedNode<N> computeNext() {
        while (!this.arrayDeque.isEmpty()) {
            NodeAndChildren util38 = this.arrayDeque.getLast();
            if (util38.iterator.hasNext()) {
                VisitedNodeImpl hasAggImpl = (VisitedNodeImpl) util38.iterator.next();
                this.arrayDeque.addLast(new NodeAndChildren(this, hasAggImpl, ConfigurationNodeWalker.createIterator(hasAggImpl)));
                continue;
            }
            this.arrayDeque.removeLast();
            if (util38.visitedNodeImpl == null) continue;
            return util38.visitedNodeImpl;
        }
        return (VisitedNode)this.endOfData();
    }

    public DepthFirstPostOrderIterator(N n) {
        this.arrayDeque.addLast(new NodeAndChildren(this, null, Iterators.singletonIterator(new VisitedNodeImpl<N>(n.getPath(), n))));
    }
}

