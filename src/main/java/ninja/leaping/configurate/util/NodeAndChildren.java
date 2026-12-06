/*
 * Decompiled with CFR 0.152.
 */
package ninja.leaping.configurate.util;

import java.util.Iterator;
import ninja.leaping.configurate.ConfigurationNode;

public final class NodeAndChildren<N extends ConfigurationNode> {
    public final DepthFirstPostOrderIterator depthFirstPostOrderIterator;
    public final Iterator<VisitedNodeImpl<N>> iterator;
    public final VisitedNodeImpl<N> visitedNodeImpl;

    /*
     * Ignored method signature, as it can't be verified against descriptor
     */
    public NodeAndChildren(DepthFirstPostOrderIterator abstractIteratorSub, VisitedNodeImpl hasAggImpl, Iterator iterator) {
        this.depthFirstPostOrderIterator = abstractIteratorSub;
        this.visitedNodeImpl = hasAggImpl;
        this.iterator = iterator;
    }
}

