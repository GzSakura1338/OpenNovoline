/*
 * Decompiled with CFR 0.152.
 */
package net.skidunion;

import com.google.gson.annotations.SerializedName;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Metadata(mv={1, 1, 16}, bv={1, 0, 3}, k=1, d1={"\u0000 \n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\b\n\u0002\b\t\n\u0002\u0010\u000b\n\u0002\b\u0004\b\u0086\b\u0018\u00002\u00020\u0001B\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u00a2\u0006\u0002\u0010\u0006J\t\u0010\u000b\u001a\u00020\u0003H\u00c6\u0003J\t\u0010\f\u001a\u00020\u0005H\u00c6\u0003J\u001d\u0010\r\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u0005H\u00c6\u0001J\u0013\u0010\u000e\u001a\u00020\u000f2\b\u0010\u0010\u001a\u0004\u0018\u00010\u0001H\u00d6\u0003J\t\u0010\u0011\u001a\u00020\u0005H\u00d6\u0001J\t\u0010\u0012\u001a\u00020\u0003H\u00d6\u0001R\u0016\u0010\u0002\u001a\u00020\u00038\u0006X\u0087\u0004\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0007\u0010\bR\u0011\u0010\u0004\u001a\u00020\u0005\u00a2\u0006\b\n\u0000\u001a\u0004\b\t\u0010\n\u00a8\u0006\u0013"}, d2={"Lnet/skidunion/I;", "", "b", "", "a", "", "(Ljava/lang/String;I)V", "a", "()Ljava/lang/String;", "c", "()I", "b", "d", "a", "equals", "", "other", "hashCode", "toString", "client"})
public final class RankEntity {
    private final transient int priority;
    @SerializedName(value="name")
    @NotNull
    private final String name;

    @NotNull
    public String toString() {
        return "RankEntity(name=" + this.name + ", priority=" + this.priority + ")";
    }

    public boolean equals(@Nullable Object object) {
        block3: {
            block2: {
                if (this == object) break block2;
                if (!(object instanceof RankEntity)) break block3;
                RankEntity helper2 = (RankEntity)object;
                if (!Intrinsics.areEqual(this.name, helper2.name) || this.priority != helper2.priority) break block3;
            }
            return true;
        }
        return false;
    }

    @NotNull
    public final RankEntity computeRankEntity(@NotNull String string, int n) {
        Intrinsics.checkParameterIsNotNull(string, "name");
        return new RankEntity(string, n);
    }

    @NotNull
    public final String getName() {
        return this.name;
    }

    public static /* synthetic */ RankEntity createRankEntity(RankEntity helper2, String string, int n, int n2, Object object) {
        if ((n2 & 1) != 0) {
            string = helper2.name;
        }
        if ((n2 & 2) != 0) {
            n = helper2.priority;
        }
        return helper2.computeRankEntity(string, n);
    }

    public RankEntity(@NotNull String string, int priority) {
        Intrinsics.checkParameterIsNotNull(string, "name");
        this.name = string;
        this.priority = priority;
    }

    public final int getPriority() {
        return this.priority;
    }

    public int hashCode() {
        String string = this.name;
        return (string != null ? string.hashCode() : 0) * 31 + Integer.hashCode(this.priority);
    }

    public final int getPriority2() {
        return this.priority;
    }

    @NotNull
    public final String getName2() {
        return this.name;
    }
}

