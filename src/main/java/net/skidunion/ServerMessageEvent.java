/*
 * Decompiled with CFR 0.152.
 */
package net.skidunion;

import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;

@Metadata(mv={1, 1, 16}, bv={1, 0, 3}, k=1, d1={"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0006\u0018\u00002\u00020\u0001B\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u00a2\u0006\u0002\u0010\u0006R\u0011\u0010\u0004\u001a\u00020\u0005\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0007\u0010\bR\u0011\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\b\n\u0000\u001a\u0004\b\t\u0010\n\u00a8\u0006\u000b"}, d2={"Lnet/skidunion/aK;", "Lnet/skidunion/au;", "b", "", "d", "", "(Ljava/lang/String;Z)V", "b", "()Z", "b", "()Ljava/lang/String;", "client"})
public final class ServerMessageEvent
extends IrcEvent {
    private final boolean flag;
    @NotNull
    private final String text;

    @NotNull
    public final String getText() {
        return this.text;
    }

    public ServerMessageEvent(@NotNull String string, boolean bl) {
        Intrinsics.checkParameterIsNotNull(string, "message");
        this.text = string;
        this.flag = bl;
    }

    public final boolean isEnabled() {
        return this.flag;
    }
}

