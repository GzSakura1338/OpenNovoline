/*
 * Decompiled with CFR 0.152.
 */
package net.skidunion;

import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;

@Metadata(mv={1, 1, 16}, bv={1, 0, 3}, k=1, d1={"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0006\b\u0000\u0018\u00002\u00020\u0001B\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u00a2\u0006\u0002\u0010\u0005R\u0011\u0010\u0004\u001a\u00020\u0003\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0006\u0010\u0007R\u0011\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\b\n\u0000\u001a\u0004\b\b\u0010\u0007\u00a8\u0006\t"}, d2={"Lnet/skidunion/a0;", "Lnet/skidunion/au;", "a", "", "d", "(Ljava/lang/String;Ljava/lang/String;)V", "b", "()Ljava/lang/String;", "a", "client"})
public final class ConfigDataEvent
extends IrcEvent {
    @NotNull
    private final String text;
    @NotNull
    private final String text2;

    public ConfigDataEvent(@NotNull String string, @NotNull String string2) {
        Intrinsics.checkParameterIsNotNull(string, "name");
        Intrinsics.checkParameterIsNotNull(string2, "data");
        this.text = string;
        this.text2 = string2;
    }

    @NotNull
    public final String getText() {
        return this.text;
    }

    @NotNull
    public final String getText2() {
        return this.text2;
    }
}

