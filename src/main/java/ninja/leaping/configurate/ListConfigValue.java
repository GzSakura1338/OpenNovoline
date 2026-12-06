/*
 * Decompiled with CFR 0.152.
 */
package ninja.leaping.configurate;

import com.google.common.collect.ImmutableList;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

public class ListConfigValue
extends ConfigValue {
    public final AtomicReference<List<SimpleConfigurationNode>> values = new AtomicReference(new ArrayList());

    public boolean equals(Object object) {
        String[] stringArray = ValueType.createTextArray();
        if (this == object) {
            return true;
        }
        if (object == null || this.getClass() != object.getClass()) {
            return false;
        }
        ListConfigValue baseSub67 = (ListConfigValue)object;
        return Objects.equals(this.values.get(), baseSub67.values.get());
    }

    public String toString() {
        return "ListConfigValue{values=" + this.values.get().toString() + '}';
    }

    public ListConfigValue(SimpleConfigurationNode helper10, Object object) {
        super(helper10);
        SimpleConfigurationNode helper102 = helper10.createNode((Object)0);
        helper102.attached = true;
        helper102.setValue(object);
        this.values.get().add(helper102);
    }

    public ListConfigValue(SimpleConfigurationNode helper10) {
        super(helper10);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public @Nullable Object getValue() {
        List<SimpleConfigurationNode> list;
        List<SimpleConfigurationNode> list2 = list = this.values.get();
        synchronized (list2) {
            String[] stringArray = ValueType.createTextArray();
            ArrayList<Object> arrayList = new ArrayList<Object>(list.size());
            for (SimpleConfigurationNode helper10 : list) {
                arrayList.add(helper10.getValue2());
            }
            return arrayList;
        }
    }

    @Override
    public void run() {
        List list = this.values.getAndSet(new ArrayList());
        ListConfigValue.detachNodes(list);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void detachNodes(List<SimpleConfigurationNode> list) {
        List<SimpleConfigurationNode> list2 = list;
        synchronized (list2) {
            String[] stringArray = ValueType.createTextArray();
            for (SimpleConfigurationNode helper10 : list) {
                helper10.attached = false;
                helper10.run2();
            }
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public @NonNull Iterable<SimpleConfigurationNode> getIterable() {
        List<SimpleConfigurationNode> list;
        List<SimpleConfigurationNode> list2 = list = this.values.get();
        synchronized (list2) {
            return ImmutableList.copyOf(list);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public @Nullable SimpleConfigurationNode computeSimpleConfigurationNode(@Nullable Object object) {
        List<SimpleConfigurationNode> list;
        Integer n = Types.asInt(object);
        String[] stringArray = ValueType.createTextArray();
        if (n == null || n < 0) {
            return null;
        }
        List<SimpleConfigurationNode> list2 = list = this.values.get();
        synchronized (list2) {
            if (n >= list.size()) {
                return null;
            }
            return list.get(n);
        }
    }

    @Override
    public @Nullable SimpleConfigurationNode computeSimpleConfigurationNode(@NonNull Object object, @Nullable SimpleConfigurationNode helper10) {
        return this.putChild((Integer)object, helper10, false);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public @NonNull ListConfigValue computeConfigValue(@NonNull SimpleConfigurationNode helper10) {
        ArrayList<SimpleConfigurationNode> arrayList;
        List<SimpleConfigurationNode> list;
        ListConfigValue baseSub67 = new ListConfigValue(helper10);
        String[] stringArray = ValueType.createTextArray();
        List<SimpleConfigurationNode> list2 = list = this.values.get();
        synchronized (list2) {
            arrayList = new ArrayList<SimpleConfigurationNode>(list.size());
            for (SimpleConfigurationNode helper102 : list) {
                arrayList.add(helper102.computeSimpleConfigurationNode(helper10));
            }
        }
        baseSub67.values.set(arrayList);
        return baseSub67;
    }

    @Override
    public void setValue(@Nullable Object set) {
        String[] stringArray = ValueType.createTextArray();
        if (!(set instanceof Collection)) {
            set = Collections.singleton(set);
        }
        Collection collection = (Collection) set;
        ArrayList<SimpleConfigurationNode> arrayList = new ArrayList<SimpleConfigurationNode>(collection.size());
        int n = 0;
        for (Object e : collection) {
            if (e == null) continue;
            SimpleConfigurationNode helper10 = this.simpleConfigurationNode.createNode((Object)n);
            arrayList.add(n, helper10);
            helper10.attached = true;
            helper10.setValue(e);
            ++n;
        }
        ListConfigValue.detachNodes(this.values.getAndSet(arrayList));
    }

    @Override
    public @Nullable SimpleConfigurationNode computeSimpleConfigurationNode2(@NonNull Object object, @Nullable SimpleConfigurationNode helper10) {
        return this.putChild((Integer)object, helper10, true);
    }

    @Override
    public ValueType getValueType() {
        return ValueType.LIST;
    }

    public int hashCode() {
        return this.values.get().hashCode();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private SimpleConfigurationNode putChild(int n, @Nullable SimpleConfigurationNode helper10, boolean bl) {
        List<SimpleConfigurationNode> list;
        ValueType.createTextArray();
        SimpleConfigurationNode helper102 = null;
        do {
            List<SimpleConfigurationNode> list2 = list = this.values.get();
            synchronized (list2) {
                if (helper10 == null) {
                    if (n < list.size()) {
                        helper102 = list.remove(n);
                        for (int i = n; i < list.size(); ++i) {
                            list.get((int)i).key = n;
                        }
                    }
                } else if (n >= 0 && n < list.size()) {
                    if (bl) {
                        return list.get(n);
                    }
                    helper102 = list.set(n, helper10);
                } else if (n == -1) {
                    list.add(helper10);
                    helper10.key = list.lastIndexOf(helper10);
                } else {
                    list.add(n, helper10);
                }
            }
        } while (!this.values.compareAndSet(list, list));
        return helper102;
    }
}

