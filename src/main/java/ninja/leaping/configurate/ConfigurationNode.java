/*
 * Decompiled with CFR 0.152.
 */
package ninja.leaping.configurate;

import ninja.leaping.configurate.objectmapping.ObjectMappingException;
import ninja.leaping.configurate.objectmapping.serialize.TypeSerializer;
import com.google.common.collect.ImmutableList;
import com.google.common.reflect.TypeToken;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface ConfigurationNode {
    public static final int NUMBER_DEF = 0;

    @NotNull
    public ValueType getValueType();

    default public long getLong(long l) {
        return this.getValue(Types::asLong, l);
    }

    @NotNull
    public ConfigurationNode getNode(Object ... objectArray);

    public <T> List<T> getList(@NotNull TypeToken<List<T>> typeToken, @Nullable List<T> list) throws ObjectMappingException;

    @NotNull
    public ConfigurationOptions getOptions();

    @Nullable
    default public <T> T computeValue(@NotNull TypeToken<T> typeToken) throws ObjectMappingException {
        return this.computeValue2(typeToken, null);
    }

    default public int getInt(int n) {
        return this.getValue(Types::asInt, n);
    }

    public <T> T getValue(@NotNull Function<Object, T> function, @Nullable T object);

    default public int getInt() {
        return this.getInt(0);
    }

    default public boolean isEnabled4() {
        return this.getValueType() == ValueType.MAP;
    }

    @NotNull
    default public <T> List<T> getList(@NotNull TypeToken<List<T>> typeToken) throws ObjectMappingException {
        return this.getList(typeToken, ImmutableList.of());
    }

    default public double getDouble() {
        return this.getDouble(0.0);
    }

    @NotNull
    public <T> List<T> getList(@NotNull Function<Object, T> function);

    default public boolean isEnabled() {
        return this.getValueType() == ValueType.LIST;
    }

    default public String getString(@Nullable String string) {
        return this.getValue(Types::createText2, string);
    }

    public Object getValue(@NotNull Supplier<Object> supplier);

    @NotNull
    public ConfigurationNode getBaseSub9();

    @NotNull
    public Object[] getPath();

    default public float getFloat(float f) {
        return this.getValue(Types::asFloat, Float.valueOf(f)).floatValue();
    }

    default public boolean getBoolean(boolean bl) {
        return this.getValue(Types::asBoolean, bl);
    }

    @NotNull
    public ConfigurationNode setValue(@Nullable Object object);

    public Object getValue(@Nullable Object object);

    public boolean isEnabled2();

    @NotNull
    public ConfigurationNode getHelper10();

    public <T> T getValue(@NotNull TypeToken<T> typeToken, @NotNull Supplier<T> supplier) throws ObjectMappingException;

    default public float getFloat() {
        return this.getFloat(0.0f);
    }

    @Nullable
    public Object getValue();

    @Nullable
    default public <T> T getValue(@NotNull Function<Object, T> function) {
        return this.getValue(function, (T)null);
    }

    default public double getDouble(double d) {
        return this.getValue(Types::asDouble, d);
    }

    @NotNull
    public ConfigurationNode mergeValuesFrom(@NotNull ConfigurationNode configurationNode);

    public boolean removeChild(@NotNull Object object);

    default public long getLong() {
        return this.getLong(0L);
    }

    @Nullable
    public ConfigurationNode getAttributedConfigurationNode();

    @Nullable
    default public Object getValue2() {
        return this.getValue((java.lang.Object) null);
    }

    public <T> T computeValue2(@NotNull TypeToken<T> typeToken, T t) throws ObjectMappingException;

    public <T> List<T> getList(@NotNull TypeToken<List<T>> typeToken, @NotNull Supplier<List<T>> supplier) throws ObjectMappingException;

    @NotNull
    public List<? extends ConfigurationNode> getChildrenList();

    public <T> List<T> getList(@NotNull Function<Object, T> function, @Nullable List<T> list);

    @NotNull
    default public <T> ConfigurationNode setValue(@NotNull TypeToken<T> typeToken, @Nullable T t) throws ObjectMappingException {
        String[] stringArray = ValueType.createTextArray();
        if (t == null) {
            this.setValue((java.lang.Object) null);
            return this;
        }
        TypeSerializer<T> hasValue = this.getOptions().getSerializers().get(typeToken);
        if (hasValue != null) {
            hasValue.serialize(typeToken, t, this);
        } else if (this.getOptions().acceptsType(t.getClass())) {
            this.setValue(t);
        } else {
            throw new ObjectMappingException("No serializer available for type " + typeToken);
        }
        return this;
    }

    public <T> T getValue(@NotNull Function<Object, T> function, @NotNull Supplier<T> supplier);

    @Nullable
    default public String getString() {
        return this.getString((java.lang.String) null);
    }

    default public boolean isEnabled3() {
        return this.getBoolean(false);
    }

    public <T> List<T> getList(@NotNull Function<Object, T> function, @NotNull Supplier<List<T>> supplier);

    @NotNull
    public Map<Object, ? extends ConfigurationNode> getChildrenMap();
}

