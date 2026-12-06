/*
 * Decompiled with CFR 0.152.
 */
package ninja.leaping.configurate;

import ninja.leaping.configurate.objectmapping.serialize.TypeSerializerCollection;
import ninja.leaping.configurate.util.MapFactory;
import ninja.leaping.configurate.objectmapping.ObjectMapperFactory;
import ninja.leaping.configurate.objectmapping.DefaultObjectMapperFactory;
import ninja.leaping.configurate.util.MapFactories;
import ninja.leaping.configurate.objectmapping.serialize.TypeSerializers;
import com.google.common.collect.ImmutableSet;
import java.util.Objects;
import java.util.Set;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ConfigurationOptions {
    private final TypeSerializerCollection serializers;
    private final ImmutableSet<Class<?>> acceptedTypes;
    private final boolean shouldCopyDefaults;
    private final String header;
    private final ObjectMapperFactory objectMapperFactory;
    private final MapFactory mapFactory;

    private ConfigurationOptions(@NotNull MapFactory hasConcurrentMap, @Nullable String header, @NotNull TypeSerializerCollection copyOnWriteArrayListSubHolder, @Nullable Set<Class<?>> set, @NotNull ObjectMapperFactory hasConstructorHolder, boolean bl) {
        ValueType.createTextArray();
        this.mapFactory = hasConcurrentMap;
        this.header = header;
        this.serializers = copyOnWriteArrayListSubHolder;
        this.acceptedTypes = set == null ? null : ImmutableSet.copyOf(set);
        this.objectMapperFactory = hasConstructorHolder;
        this.shouldCopyDefaults = bl;
    }

    public String toString() {
        return "ConfigurationOptions{mapFactory=" + this.mapFactory + ", header='" + this.header + '\'' + ", serializers=" + this.serializers + ", acceptedTypes=" + this.acceptedTypes + ", objectMapperFactory=" + this.objectMapperFactory + ", shouldCopyDefaults=" + this.shouldCopyDefaults + '}';
    }

    @NotNull
    public ConfigurationOptions withNativeTypes(@Nullable Set<Class<?>> set) {
        ValueType.createTextArray();
        if (Objects.equals(this.acceptedTypes, set)) {
            return this;
        }
        return new ConfigurationOptions(this.mapFactory, this.header, this.serializers, set, this.objectMapperFactory, this.shouldCopyDefaults);
    }

    @NotNull
    public ConfigurationOptions withHeader(@Nullable String string) {
        ValueType.createTextArray();
        if (Objects.equals(this.header, string)) {
            return this;
        }
        return new ConfigurationOptions(this.mapFactory, string, this.serializers, this.acceptedTypes, this.objectMapperFactory, this.shouldCopyDefaults);
    }

    @NotNull
    public TypeSerializerCollection getSerializers() {
        return this.serializers;
    }

    public boolean acceptsType(@NotNull Class<?> clazz) {
        String[] stringArray = ValueType.createTextArray();
        Objects.requireNonNull(clazz, "type");
        String[] stringArray2 = stringArray;
        if (this.acceptedTypes == null) {
            return true;
        }
        if (this.acceptedTypes.contains(clazz)) {
            return true;
        }
        for (Class clazz2 : this.acceptedTypes) {
            if (!clazz2.isAssignableFrom(clazz)) continue;
            return true;
        }
        return false;
    }

    @Nullable
    public String getHeader() {
        return this.header;
    }

    @NotNull
    public MapFactory getMapFactory() {
        return this.mapFactory;
    }

    public boolean equals(Object object) {
        String[] stringArray = ValueType.createTextArray();
        if (this == object) {
            return true;
        }
        if (!(object instanceof ConfigurationOptions)) {
            return false;
        }
        ConfigurationOptions immutableSetHolder = (ConfigurationOptions)object;
        return Objects.equals(this.shouldCopyDefaults, immutableSetHolder.shouldCopyDefaults) && Objects.equals(this.mapFactory, immutableSetHolder.mapFactory) && Objects.equals(this.header, immutableSetHolder.header) && Objects.equals(this.serializers, immutableSetHolder.serializers) && Objects.equals(this.acceptedTypes, immutableSetHolder.acceptedTypes) && Objects.equals(this.objectMapperFactory, immutableSetHolder.objectMapperFactory);
    }

    @NotNull
    public static ConfigurationOptions defaults() {
        return new ConfigurationOptions(MapFactories.INSERTION_ORDERED, null, TypeSerializers.getDEFAULT_SERIALIZERS(), null, DefaultObjectMapperFactory.getInstance(), false);
    }

    public int hashCode() {
        return Objects.hash(this.mapFactory, this.header, this.serializers, this.acceptedTypes, this.objectMapperFactory, this.shouldCopyDefaults);
    }

    @Nullable
    public ImmutableSet<Class<?>> getObjectMapperFactory() {
        return this.acceptedTypes;
    }

    @NotNull
    public ConfigurationOptions computeConfigurationOptions(boolean bl) {
        ValueType.createTextArray();
        if (this.shouldCopyDefaults == bl) {
            return this;
        }
        return new ConfigurationOptions(this.mapFactory, this.header, this.serializers, this.acceptedTypes, this.objectMapperFactory, bl);
    }

    @NotNull
    public ObjectMapperFactory getObjectMapperFactory2() {
        return this.objectMapperFactory;
    }

    public boolean shouldCopyDefaults() {
        return this.shouldCopyDefaults;
    }

    @NotNull
    public ConfigurationOptions withSerializers(@NotNull TypeSerializerCollection copyOnWriteArrayListSubHolder) {
        ValueType.createTextArray();
        Objects.requireNonNull(copyOnWriteArrayListSubHolder, "serializers");
        if (this.serializers == copyOnWriteArrayListSubHolder) {
            return this;
        }
        return new ConfigurationOptions(this.mapFactory, this.header, copyOnWriteArrayListSubHolder, this.acceptedTypes, this.objectMapperFactory, this.shouldCopyDefaults);
    }

    @NotNull
    public ConfigurationOptions withMapFactory(@NotNull MapFactory hasConcurrentMap) {
        ValueType.createTextArray();
        Objects.requireNonNull(hasConcurrentMap, "mapFactory");
        if (this.mapFactory == hasConcurrentMap) {
            return this;
        }
        return new ConfigurationOptions(hasConcurrentMap, this.header, this.serializers, this.acceptedTypes, this.objectMapperFactory, this.shouldCopyDefaults);
    }

    @NotNull
    public ConfigurationOptions withObjectMapperFactory(@NotNull ObjectMapperFactory hasConstructorHolder) {
        ValueType.createTextArray();
        Objects.requireNonNull(hasConstructorHolder, "factory");
        if (this.objectMapperFactory == hasConstructorHolder) {
            return this;
        }
        return new ConfigurationOptions(this.mapFactory, this.header, this.serializers, this.acceptedTypes, hasConstructorHolder, this.shouldCopyDefaults);
    }
}

