/*
 * Decompiled with CFR 0.152.
 */
package net.skidunion;

import com.google.gson.annotations.SerializedName;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Metadata(mv={1, 1, 16}, bv={1, 0, 3}, k=1, d1={"\u0000.\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u000e\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\b\u0086\b\u0018\u00002\u00020\u0001B\u001f\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\b\u0010\u0006\u001a\u0004\u0018\u00010\u0007\u00a2\u0006\u0002\u0010\bJ\t\u0010\u0011\u001a\u00020\u0003H\u00c6\u0003J\t\u0010\u0012\u001a\u00020\u0005H\u00c6\u0003J\u000b\u0010\u0013\u001a\u0004\u0018\u00010\u0007H\u00c6\u0003J)\u0010\u0014\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00052\n\b\u0002\u0010\u0006\u001a\u0004\u0018\u00010\u0007H\u00c6\u0001J\u0013\u0010\u0015\u001a\u00020\u00162\b\u0010\u0017\u001a\u0004\u0018\u00010\u0001H\u00d6\u0003J\t\u0010\u0018\u001a\u00020\u0019H\u00d6\u0001J\t\u0010\u001a\u001a\u00020\u0003H\u00d6\u0001R\u0016\u0010\u0004\u001a\u00020\u00058\u0006X\u0087\u0004\u00a2\u0006\b\n\u0000\u001a\u0004\b\t\u0010\nR \u0010\u0006\u001a\u0004\u0018\u00010\u00078\u0006@\u0006X\u0087\u000e\u00a2\u0006\u000e\n\u0000\u001a\u0004\b\u000b\u0010\f\"\u0004\b\r\u0010\u000eR\u0016\u0010\u0002\u001a\u00020\u00038\u0006X\u0087\u0004\u00a2\u0006\b\n\u0000\u001a\u0004\b\u000f\u0010\u0010\u00a8\u0006\u001b"}, d2={"Lnet/skidunion/aF;", "", "d", "", "a", "Lnet/skidunion/I;", "c", "Lnet/skidunion/e;", "(Ljava/lang/String;Lnet/skidunion/I;Lnet/skidunion/e;)V", "f", "()Lnet/skidunion/I;", "c", "()Lnet/skidunion/e;", "a", "(Lnet/skidunion/e;)V", "e", "()Ljava/lang/String;", "h", "a", "g", "a", "equals", "", "other", "hashCode", "", "toString", "client"})
public final class UserEntity {
    @SerializedName(value="serverData")
    @Nullable
    private MinecraftServerEntity serverEntity;
    @SerializedName(value="username")
    @NotNull
    private final String username;
    @SerializedName(value="rank")
    @NotNull
    private final RankEntity rankEntity;

    @NotNull
    public final RankEntity getRankEntity() {
        return this.rankEntity;
    }

    public final void setServerEntity(@Nullable MinecraftServerEntity helper14) {
        this.serverEntity = helper14;
    }

    @NotNull
    public String toString() {
        return "UserEntity(username=" + this.username + ", rankEntity=" + this.rankEntity + ", serverEntity=" + this.serverEntity + ")";
    }

    @NotNull
    public final UserEntity computeUserEntity(@NotNull String string, @NotNull RankEntity helper2, @Nullable MinecraftServerEntity helper14) {
        Intrinsics.checkParameterIsNotNull(string, "username");
        Intrinsics.checkParameterIsNotNull(helper2, "rankEntity");
        return new UserEntity(string, helper2, helper14);
    }

    @Nullable
    public final MinecraftServerEntity getServerEntity() {
        return this.serverEntity;
    }

    @Nullable
    public final MinecraftServerEntity getServerEntity2() {
        return this.serverEntity;
    }

    public int hashCode() {
        String string = this.username;
        RankEntity helper2 = this.rankEntity;
        MinecraftServerEntity helper14 = this.serverEntity;
        return ((string != null ? string.hashCode() : 0) * 31 + (helper2 != null ? ((Object)helper2).hashCode() : 0)) * 31 + (helper14 != null ? ((Object)helper14).hashCode() : 0);
    }

    @NotNull
    public final String getUsername() {
        return this.username;
    }

    @NotNull
    public final RankEntity getRankEntity2() {
        return this.rankEntity;
    }

    public boolean equals(@Nullable Object object) {
        block3: {
            block2: {
                if (this == object) break block2;
                if (!(object instanceof UserEntity)) break block3;
                UserEntity helper2Holder = (UserEntity)object;
                if (!Intrinsics.areEqual(this.username, helper2Holder.username) || !Intrinsics.areEqual(this.rankEntity, helper2Holder.rankEntity) || !Intrinsics.areEqual(this.serverEntity, helper2Holder.serverEntity)) break block3;
            }
            return true;
        }
        return false;
    }

    public static /* synthetic */ UserEntity createUserEntity(UserEntity helper2Holder, String string, RankEntity helper2, MinecraftServerEntity helper14, int n, Object object) {
        if ((n & 1) != 0) {
            string = helper2Holder.username;
        }
        if ((n & 2) != 0) {
            helper2 = helper2Holder.rankEntity;
        }
        if ((n & 4) != 0) {
            helper14 = helper2Holder.serverEntity;
        }
        return helper2Holder.computeUserEntity(string, helper2, helper14);
    }

    public UserEntity(@NotNull String string, @NotNull RankEntity helper2, @Nullable MinecraftServerEntity helper14) {
        Intrinsics.checkParameterIsNotNull(string, "username");
        Intrinsics.checkParameterIsNotNull(helper2, "rankEntity");
        this.username = string;
        this.rankEntity = helper2;
        this.serverEntity = helper14;
    }

    @NotNull
    public final String getUsername2() {
        return this.username;
    }
}

