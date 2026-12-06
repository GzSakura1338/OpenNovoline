/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.Validate;

public class ResourceLocation {
    public final String resourcePath;
    public final String resourceDomain;

    public ResourceLocation(String string) {
        this(ResourceLocation.splitObjectName(string));
    }

    public ResourceLocation(String string, String string2) {
        this(new String[]{string, string2});
    }

    public int hashCode() {
        return 31 * this.resourceDomain.hashCode() + this.resourcePath.hashCode();
    }

    public static String[] splitObjectName(String string) {
        String[] stringArray = new String[]{null, string};
        int n = string.indexOf(58);
        if (n >= 0) {
            stringArray[1] = string.substring(n + 1);
            if (n > 1) {
                stringArray[0] = string.substring(0, n);
            }
        }
        return stringArray;
    }

    public String toString() {
        return this.resourceDomain + ':' + this.resourcePath;
    }

    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (!(object instanceof ResourceLocation)) {
            return false;
        }
        ResourceLocation resourceLocation = (ResourceLocation)object;
        return this.resourceDomain.equals(resourceLocation.resourceDomain) && this.resourcePath.equals(resourceLocation.resourcePath);
    }

    public ResourceLocation(String ... stringArray) {
        this.resourceDomain = StringUtils.isEmpty(stringArray[0]) ? "minecraft" : stringArray[0].toLowerCase();
        this.resourcePath = stringArray[1];
        Validate.notNull(this.resourcePath);
    }

    public String getResourceDomain() {
        return this.resourceDomain;
    }

    public String getResourcePath() {
        return this.resourcePath;
    }
}

