/*
 * Decompiled with CFR 0.152.
 */
package wtf.novoline.config;

import wtf.novoline.module.FactoryModuleHolder;
import ninja.leaping.configurate.objectmapping.BoundInstance;
import ninja.leaping.configurate.objectmapping.ObjectMappingException;
import ninja.leaping.configurate.ConfigurationNode;
import ninja.leaping.configurate.objectmapping.serialize.TypeSerializer;
import com.google.common.reflect.TypeToken;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleManager;

public final class ModuleSerializer
implements TypeSerializer<Object> {
    private final @NonNull ModuleManager moduleManager;

    @Override
    public void serialize(@NonNull TypeToken<?> typeToken, @Nullable Object object, @NonNull ConfigurationNode hasNULLKind) throws ObjectMappingException {
        if (object != null) {
            ((PropertyObjectMapper)hasNULLKind.getOptions().getObjectMapperFactory2().getMapper(object.getClass())).bind(object).setConfigurationNode(hasNULLKind);
        } else {
            hasNULLKind.setValue((java.lang.Object) null);
        }
    }

    @Override
    public Object deserialize(@NonNull TypeToken<?> typeToken, @NonNull ConfigurationNode hasNULLKind) throws ObjectMappingException {
        BoundInstance constructorHolderHolder;
        PropertyObjectMapper constructorHolderSub = (PropertyObjectMapper)hasNULLKind.getOptions().getObjectMapperFactory2().getMapper(typeToken.getRawType());
        if (!Module.class.isAssignableFrom(constructorHolderSub.getClazz())) {
            constructorHolderHolder = constructorHolderSub.getBoundInstance();
        } else {
            FactoryModuleHolder baseSub28;
            try {
                baseSub28 = (FactoryModuleHolder)this.moduleManager.getModules().getHolder(constructorHolderSub.getClazz());
            }
            catch (Throwable throwable) {
                throw new ObjectMappingException("No registered module is available for class " + constructorHolderSub.getClazz() + " but is required to construct new instances!", throwable);
            }
            constructorHolderHolder = constructorHolderSub.bind(baseSub28.createModule());
        }
        return constructorHolderHolder.computeValue(hasNULLKind);
    }

    public ModuleSerializer(@NonNull ModuleManager moduleManager) {
        this.moduleManager = moduleManager;
    }
}

