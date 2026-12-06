/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.resources.data;

import cc.novoline.synthetic.MetadataSerializerAccess;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.client.resources.data.IMetadataSection;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.EnumTypeAdapterFactory;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.IRegistry;
import net.minecraft.util.RegistrySimple;

public class IMetadataSerializer {
    private Gson gson;
    private final GsonBuilder gsonBuilder;
    private final IRegistry<String, Registration<? extends IMetadataSection>> metadataSectionSerializerRegistry = new RegistrySimple<String, Registration<? extends IMetadataSection>>();

    public <T extends IMetadataSection> T parseMetadataSection(String string, JsonObject jsonObject) {
        if (string == null) {
            throw new IllegalArgumentException("Metadata section name cannot be null");
        }
        if (!jsonObject.has(string)) {
            return (T)((IMetadataSection)null);
        }
        if (!jsonObject.get(string).isJsonObject()) {
            throw new IllegalArgumentException("Invalid metadata for '" + string + "' - expected object, found " + jsonObject.get(string));
        }
        Registration<? extends IMetadataSection> registration = this.metadataSectionSerializerRegistry.getObject(string);
        if (registration == null) {
            throw new IllegalArgumentException("Don't know how to handle metadata section '" + string + "'");
        }
        return (T)((IMetadataSection)this.getGson().fromJson((JsonElement)jsonObject.getAsJsonObject(string), registration.clazz));
    }

    public <T extends IMetadataSection> void registerMetadataSectionType(IMetadataSectionSerializer<T> hasText3, Class<T> clazz) {
        this.metadataSectionSerializerRegistry.putObject(hasText3.getSectionName(), new Registration(hasText3, clazz, null));
        this.gsonBuilder.registerTypeAdapter(clazz, hasText3);
        this.gson = null;
    }

    private Gson getGson() {
        if (this.gson == null) {
            this.gson = this.gsonBuilder.create();
        }
        return this.gson;
    }

    public IMetadataSerializer() {
        this.gsonBuilder = new GsonBuilder();
        this.gsonBuilder.registerTypeHierarchyAdapter(IChatComponent.class, new IChatComponent.Serializer());
        this.gsonBuilder.registerTypeHierarchyAdapter(ChatStyle.class, new ChatStyle.Serializer());
        this.gsonBuilder.registerTypeAdapterFactory(new EnumTypeAdapterFactory());
    }

    public class Registration<T extends IMetadataSection> {
        public final Class<T> clazz;
        public final IMetadataSectionSerializer<T> section;

        private Registration(IMetadataSectionSerializer<T> hasText3, Class<T> clazz) {
            this.section = hasText3;
            this.clazz = clazz;
        }

        public Registration(IMetadataSectionSerializer hasText3, Class clazz, MetadataSerializerAccess helper35) {
            this(hasText3, clazz);
        }
    }
}

