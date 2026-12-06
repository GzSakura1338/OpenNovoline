/*
 * Decompiled with CFR 0.152.
 */
package cc.novoline.misc;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Stream;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class IterableImpl2<T, F>
implements Iterable<F> {
    private final Function<? super T, ? extends F> function;
    private final Collection<T> collection;
    private List<F> list;
    private final Supplier<Comparator<F>> supplier;

    public int size() {
        return this.list.size();
    }

    @Override
    @NotNull
    public Iterator<F> iterator() {
        return this.list.iterator();
    }

    public void setValue(T t) {
        if (!this.collection.contains(t)) {
            this.collection.add(t);
            F f = this.function.apply(t);
            if (f != null) {
                this.list.add(f);
                this.run3();
            }
        }
    }

    @NotNull
    public Stream<F> stream() {
        return this.list.stream();
    }

    public void run2() {
        this.list = new ObjectArrayList<F>(this.collection.size());
        for (T t : this.collection) {
            F f = this.function.apply(t);
            if (f == null) continue;
            this.list.add(f);
        }
        this.run3();
    }

    @NotNull
    private Set<F> computeSet(@NotNull Collection<? extends T> collection) {
        ObjectOpenHashSet objectOpenHashSet = new ObjectOpenHashSet(collection.size());
        for (T t : collection) {
            F f = this.function.apply(t);
            if (f == null) continue;
            objectOpenHashSet.add(f);
        }
        return objectOpenHashSet;
    }

    @NotNull
    public List<F> getList() {
        return this.list;
    }

    public int calculateNumber(@NotNull T t) {
        F f = this.function.apply(t);
        return f != null ? this.list.indexOf(f) : -1;
    }

    private void run3() {
        if (this.supplier != null) {
            this.list.sort(this.supplier.get());
        }
    }

    public IterableImpl2(@NotNull Collection<T> collection, @NotNull Function<? super T, ? extends F> function, @Nullable Supplier<Comparator<F>> supplier) {
        this.function = function;
        this.supplier = supplier;
        this.collection = collection;
        this.run2();
    }

    @NotNull
    public List<F> subList(int n, int n2) {
        return this.list.subList(n, n2);
    }

    @NotNull
    public Collection<T> getCollection() {
        return this.collection;
    }

    public void run() {
        this.collection.clear();
        this.list.clear();
    }

    public boolean checkValue(T t) {
        if (this.collection.remove(t)) {
            F f = this.function.apply(t);
            if (f != null) {
                this.list.remove(f);
            }
            return true;
        }
        return false;
    }

    public boolean isEnabled() {
        return this.size() < 1;
    }

    public F get(int n) {
        return this.list.get(n);
    }
}

