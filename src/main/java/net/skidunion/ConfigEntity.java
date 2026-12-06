/*
 * Decompiled with CFR 0.152.
 */
package net.skidunion;

import com.google.gson.annotations.SerializedName;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Metadata(mv={1, 1, 16}, bv={1, 0, 3}, k=1, d1={"\u00000\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0011\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\b\u0086\b\u0018\u00002\u00020\u0001B-\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\u0006\u0010\u0007\u001a\u00020\b\u0012\u0006\u0010\t\u001a\u00020\b\u00a2\u0006\u0002\u0010\nJ\t\u0010\u0013\u001a\u00020\u0003H\u00c6\u0003J\t\u0010\u0014\u001a\u00020\u0003H\u00c6\u0003J\t\u0010\u0015\u001a\u00020\u0006H\u00c6\u0003J\t\u0010\u0016\u001a\u00020\bH\u00c6\u0003J\t\u0010\u0017\u001a\u00020\bH\u00c6\u0003J;\u0010\u0018\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u00062\b\b\u0002\u0010\u0007\u001a\u00020\b2\b\b\u0002\u0010\t\u001a\u00020\bH\u00c6\u0001J\u0013\u0010\u0019\u001a\u00020\u001a2\b\u0010\u001b\u001a\u0004\u0018\u00010\u0001H\u00d6\u0003J\t\u0010\u001c\u001a\u00020\u001dH\u00d6\u0001J\t\u0010\u001e\u001a\u00020\u0003H\u00d6\u0001R\u0016\u0010\u0007\u001a\u00020\b8\u0006X\u0087\u0004\u00a2\u0006\b\n\u0000\u001a\u0004\b\u000b\u0010\fR\u0016\u0010\u0004\u001a\u00020\u00038\u0006X\u0087\u0004\u00a2\u0006\b\n\u0000\u001a\u0004\b\r\u0010\u000eR\u0016\u0010\u0002\u001a\u00020\u00038\u0006X\u0087\u0004\u00a2\u0006\b\n\u0000\u001a\u0004\b\u000f\u0010\u000eR\u0016\u0010\u0005\u001a\u00020\u00068\u0006X\u0087\u0004\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0010\u0010\u0011R\u0016\u0010\t\u001a\u00020\b8\u0006X\u0087\u0004\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0012\u0010\f\u00a8\u0006\u001f"}, d2={"Lnet/skidunion/f;", "", "c", "", "b", "a", "Lnet/skidunion/aF;", "e", "Lnet/skidunion/aL;", "d", "(Ljava/lang/String;Ljava/lang/String;Lnet/skidunion/aF;Lnet/skidunion/aL;Lnet/skidunion/aL;)V", "d", "()Lnet/skidunion/aL;", "a", "()Ljava/lang/String;", "h", "f", "()Lnet/skidunion/aF;", "j", "e", "i", "c", "b", "g", "a", "equals", "", "other", "hashCode", "", "toString", "client"})
public final class ConfigEntity {
    @SerializedName(value="creationDate")
    @NotNull
    private final MongoDBLong creationDate;
    @SerializedName(value="updateDate")
    @NotNull
    private final MongoDBLong updateDate;
    @SerializedName(value="data")
    @NotNull
    private final String data;
    @SerializedName(value="owner")
    @NotNull
    private final UserEntity owner;
    @SerializedName(value="name")
    @NotNull
    private final String name;

    @NotNull
    public final UserEntity getOwner() {
        return this.owner;
    }

    @NotNull
    public final UserEntity getOwner2() {
        return this.owner;
    }

    @NotNull
    public final MongoDBLong getCreationDate() {
        return this.creationDate;
    }

    @NotNull
    public final String getData() {
        return this.data;
    }

    @NotNull
    public final MongoDBLong getUpdateDate() {
        return this.updateDate;
    }

    @NotNull
    public final ConfigEntity computeConfigEntity(@NotNull String string, @NotNull String string2, @NotNull UserEntity helper2Holder, @NotNull MongoDBLong numberSub, @NotNull MongoDBLong numberSub2) {
        Intrinsics.checkParameterIsNotNull(string, "name");
        Intrinsics.checkParameterIsNotNull(string2, "data");
        Intrinsics.checkParameterIsNotNull(helper2Holder, "owner");
        Intrinsics.checkParameterIsNotNull(numberSub, "creationDate");
        Intrinsics.checkParameterIsNotNull(numberSub2, "updateDate");
        return new ConfigEntity(string, string2, helper2Holder, numberSub, numberSub2);
    }

    @NotNull
    public final String getData2() {
        return this.data;
    }

    public static /* synthetic */ ConfigEntity createConfigEntity(ConfigEntity numberSubHolder, String string, String string2, UserEntity helper2Holder, MongoDBLong numberSub, MongoDBLong numberSub2, int n, Object object) {
        if ((n & 1) != 0) {
            string = numberSubHolder.name;
        }
        if ((n & 2) != 0) {
            string2 = numberSubHolder.data;
        }
        if ((n & 4) != 0) {
            helper2Holder = numberSubHolder.owner;
        }
        if ((n & 8) != 0) {
            numberSub = numberSubHolder.creationDate;
        }
        if ((n & 0x10) != 0) {
            numberSub2 = numberSubHolder.updateDate;
        }
        return numberSubHolder.computeConfigEntity(string, string2, helper2Holder, numberSub, numberSub2);
    }

    public boolean equals(@Nullable Object object) {
        block3: {
            block2: {
                if (this == object) break block2;
                if (!(object instanceof ConfigEntity)) break block3;
                ConfigEntity numberSubHolder = (ConfigEntity)object;
                if (!Intrinsics.areEqual(this.name, numberSubHolder.name) || !Intrinsics.areEqual(this.data, numberSubHolder.data) || !Intrinsics.areEqual(this.owner, numberSubHolder.owner) || !Intrinsics.areEqual(this.creationDate, numberSubHolder.creationDate) || !Intrinsics.areEqual(this.updateDate, numberSubHolder.updateDate)) break block3;
            }
            return true;
        }
        return false;
    }

    @NotNull
    public final MongoDBLong getUpdateDate2() {
        return this.updateDate;
    }

    public ConfigEntity(@NotNull String string, @NotNull String string2, @NotNull UserEntity helper2Holder, @NotNull MongoDBLong numberSub, @NotNull MongoDBLong numberSub2) {
        Intrinsics.checkParameterIsNotNull(string, "name");
        Intrinsics.checkParameterIsNotNull(string2, "data");
        Intrinsics.checkParameterIsNotNull(helper2Holder, "owner");
        Intrinsics.checkParameterIsNotNull(numberSub, "creationDate");
        Intrinsics.checkParameterIsNotNull(numberSub2, "updateDate");
        boolean bl = false;
        this.name = string;
        this.data = string2;
        this.owner = helper2Holder;
        this.creationDate = numberSub;
        this.updateDate = numberSub2;
    }

    @NotNull
    public final String getName() {
        return this.name;
    }

    @NotNull
    public final MongoDBLong getCreationDate2() {
        return this.creationDate;
    }

    @NotNull
    public final String getName2() {
        return this.name;
    }

    @NotNull
    public String toString() {
        return "ConfigEntity(name=" + this.name + ", data=" + this.data + ", owner=" + this.owner + ", creationDate=" + this.creationDate + ", updateDate=" + this.updateDate + ")";
    }

    public int hashCode() {
        String string = this.name;
        String string2 = this.data;
        UserEntity helper2Holder = this.owner;
        MongoDBLong numberSub = this.creationDate;
        MongoDBLong numberSub2 = this.updateDate;
        return ((((string != null ? string.hashCode() : 0) * 31 + (string2 != null ? string2.hashCode() : 0)) * 31 + (helper2Holder != null ? ((Object)helper2Holder).hashCode() : 0)) * 31 + (numberSub != null ? ((Object)numberSub).hashCode() : 0)) * 31 + (numberSub2 != null ? ((Object)numberSub2).hashCode() : 0);
    }
}

