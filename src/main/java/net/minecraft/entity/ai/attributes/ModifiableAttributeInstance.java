/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.entity.ai.attributes;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.util.Collection;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.BaseAttributeMap;
import net.minecraft.entity.ai.attributes.IAttribute;
import net.minecraft.entity.ai.attributes.IAttributeInstance;

public class ModifiableAttributeInstance
implements IAttributeInstance {
    private final Map<String, Set<AttributeModifier>> mapByName;
    private final Map<UUID, AttributeModifier> mapByUUID;
    private boolean needsUpdate = true;
    private double cachedValue;
    private double baseValue;
    private final Map<Integer, Set<AttributeModifier>> mapByOperation = Maps.newHashMap();
    private final BaseAttributeMap attributeMap;
    private final IAttribute genericAttribute;

    @Override
    public Collection<AttributeModifier> getModifiersByOperation(int n) {
        return this.mapByOperation.get(n);
    }

    @Override
    public void applyModifier(AttributeModifier attributeModifier) {
        if (this.getModifier(attributeModifier.getID()) != null) {
            throw new IllegalArgumentException("Modifier is already applied on this attribute!");
        }
        Set<AttributeModifier> set = this.mapByName.get(attributeModifier.getName());
        if (set == null) {
            set = Sets.newHashSet();
            this.mapByName.put(attributeModifier.getName(), set);
        }
        this.mapByOperation.get(attributeModifier.getOperation()).add(attributeModifier);
        set.add(attributeModifier);
        this.mapByUUID.put(attributeModifier.getID(), attributeModifier);
        this.flagForUpdate();
    }

    @Override
    public Collection<AttributeModifier> getModifiers() {
        HashSet<AttributeModifier> hashSet = Sets.newHashSet();
        for (int i = 0; i < 3; ++i) {
            hashSet.addAll(this.getModifiersByOperation(i));
        }
        return hashSet;
    }

    @Override
    public boolean hasModifier(AttributeModifier attributeModifier) {
        return this.mapByUUID.get(attributeModifier.getID()) != null;
    }

    @Override
    public AttributeModifier getModifier(UUID uUID) {
        return this.mapByUUID.get(uUID);
    }

    public void flagForUpdate() {
        this.needsUpdate = true;
        this.attributeMap.onAttributeModified(this);
    }

    @Override
    public void removeModifier(AttributeModifier attributeModifier) {
        for (int i = 0; i < 3; ++i) {
            Set<AttributeModifier> set = this.mapByOperation.get(i);
            set.remove(attributeModifier);
        }
        Set<AttributeModifier> set = this.mapByName.get(attributeModifier.getName());
        if (set != null) {
            set.remove(attributeModifier);
            if (set.isEmpty()) {
                this.mapByName.remove(attributeModifier.getName());
            }
        }
        this.mapByUUID.remove(attributeModifier.getID());
        this.flagForUpdate();
    }

    private Collection<AttributeModifier> getModifiersForOperation(int n) {
        HashSet<AttributeModifier> hashSet = Sets.newHashSet(this.getModifiersByOperation(n));
        for (IAttribute parentAttribute = this.genericAttribute.getParentAttribute(); parentAttribute != null; parentAttribute = parentAttribute.getParentAttribute()) {
            IAttributeInstance iAttributeInstance = this.attributeMap.getAttributeInstance(parentAttribute);
            if (iAttributeInstance == null) continue;
            hashSet.addAll(iAttributeInstance.getModifiersByOperation(n));
        }
        return hashSet;
    }

    @Override
    public void removeAllModifiers() {
        Collection<AttributeModifier> modifiers = this.getModifiers();
        if (modifiers != null) {
            for (AttributeModifier attributeModifier : Lists.newArrayList(modifiers)) {
                this.removeModifier(attributeModifier);
            }
        }
    }

    @Override
    public IAttribute getAttribute() {
        return this.genericAttribute;
    }

    @Override
    public double getAttributeValue() {
        if (this.needsUpdate) {
            this.cachedValue = this.computeValue();
            this.needsUpdate = false;
        }
        return this.cachedValue;
    }

    public ModifiableAttributeInstance(BaseAttributeMap attributeMap, IAttribute iAttribute) {
        this.mapByName = Maps.newHashMap();
        this.mapByUUID = Maps.newHashMap();
        this.attributeMap = attributeMap;
        this.genericAttribute = iAttribute;
        this.baseValue = iAttribute.getDefaultValue();
        for (int i = 0; i < 3; ++i) {
            this.mapByOperation.put(i, Sets.newHashSet());
        }
    }

    @Override
    public double getBaseValue() {
        return this.baseValue;
    }

    @Override
    public void setBaseValue(double d) {
        if (d != this.getBaseValue()) {
            this.baseValue = d;
            this.flagForUpdate();
        }
    }

    private double computeValue() {
        double baseValue = this.getBaseValue();
        for (AttributeModifier attributeModifier : this.getModifiersForOperation(0)) {
            baseValue += attributeModifier.getAmount();
        }
        double d = baseValue;
        for (AttributeModifier attributeModifier : this.getModifiersForOperation(1)) {
            d += baseValue * attributeModifier.getAmount();
        }
        for (AttributeModifier attributeModifier : this.getModifiersForOperation(2)) {
            d *= 1.0 + attributeModifier.getAmount();
        }
        return this.genericAttribute.clampValue(d);
    }
}

