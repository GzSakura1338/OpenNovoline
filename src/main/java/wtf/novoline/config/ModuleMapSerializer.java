/*
 * Decompiled with CFR 0.152.
 */
package wtf.novoline.config;

import cc.novoline.misc.BaseSub27;
import wtf.novoline.module.ModuleHolder;
import ninja.leaping.configurate.objectmapping.ObjectMappingException;
import ninja.leaping.configurate.ConfigurationNode;
import ninja.leaping.configurate.objectmapping.serialize.TypeSerializer;
import ninja.leaping.configurate.ValueType;
import wtf.novoline.module.ModuleMap;
import wtf.novoline.utils.Checks;
import com.google.common.reflect.TypeToken;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import java.util.Map;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleManager;

public final class ModuleMapSerializer
implements TypeSerializer<ModuleMap> {
    private final @NonNull Logger logger = LogManager.getLogger();
    private final @NonNull ModuleManager moduleManager;

    @Override
    public @NonNull ModuleMap deserialize(@NonNull TypeToken<?> typeToken, @NonNull ConfigurationNode hasNULLKind) {
        ModuleMap object2ObjectArrayMapSub = this.moduleManager.getModules();
        ModuleMap object2ObjectArrayMapSub2 = new ModuleMap();
        for (Map.Entry<Object, ? extends ConfigurationNode> entry : hasNULLKind.getChildrenMap().entrySet()) {
            ModuleHolder cloneableImpl;
            String string = entry.getKey().toString();
            ConfigurationNode hasNULLKind2 = entry.getValue();
            if (hasNULLKind2.getValueType() == ValueType.NULL || (cloneableImpl = (ModuleHolder)object2ObjectArrayMapSub.get(string)) == null) continue;
            Module module = null;
            ObjectMappingException exceptionSub = null;
            try {
                module = (Module)hasNULLKind2.computeValue(cloneableImpl.getTypeToken());
            }
            catch (ObjectMappingException exceptionSub2) {
                exceptionSub = exceptionSub2;
            }
            if (module == null) {
                String string2 = "Cannot initiate " + string + " module. Skipping it...";
                if (exceptionSub != null) {
                    this.logger.warn(string2, (Throwable)exceptionSub);
                    continue;
                }
                this.logger.warn(string2);
                continue;
            }
            object2ObjectArrayMapSub2.put(string, BaseSub27.createBaseSub27(string, module));
        }
        return object2ObjectArrayMapSub2;
    }

    @Override
    public void serialize(@NonNull TypeToken<?> typeToken, @Nullable ModuleMap object2ObjectArrayMapSub, @NonNull ConfigurationNode hasNULLKind) throws ObjectMappingException {
        if (object2ObjectArrayMapSub == null) {
            hasNULLKind.setValue((java.lang.Object) null);
            return;
        }
        for (Object2ObjectMap.Entry entry : object2ObjectArrayMapSub.object2ObjectEntrySet()) {
            String string = (String)entry.getKey();
            ModuleHolder cloneableImpl = (ModuleHolder)entry.getValue();
            if (cloneableImpl == null) continue;
            TypeToken typeToken2 = ((ModuleHolder)entry.getValue()).getTypeToken();
            Object ModuleT = ((ModuleHolder)entry.getValue()).getModule();
            hasNULLKind.getNode(string).setValue(typeToken2, ModuleT);
        }
    }

    public ModuleMapSerializer(@NonNull int n, int n2, ModuleManager moduleManager, short s) {
        Checks.notNull(moduleManager, "module manager");
        this.moduleManager = moduleManager;
    }
}

