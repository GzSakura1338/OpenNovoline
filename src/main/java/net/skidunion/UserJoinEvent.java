/*
 * Decompiled with CFR 0.152.
 */
package net.skidunion;

import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;

@Metadata(mv={1, 1, 16}, bv={1, 0, 3}, k=1, d1={"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\u0002\u0010\u0004R\u0011\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0005\u0010\u0006\u00a8\u0006\u0007"}, d2={"Lnet/skidunion/ah;", "Lnet/skidunion/au;", "d", "Lnet/skidunion/aF;", "(Lnet/skidunion/aF;)V", "b", "()Lnet/skidunion/aF;", "client"})
public final class UserJoinEvent
extends IrcEvent {
    @NotNull
    private final UserEntity userEntity;

    public UserJoinEvent(@NotNull UserEntity helper2Holder) {
        Intrinsics.checkParameterIsNotNull(helper2Holder, "user");
        this.userEntity = helper2Holder;
    }

    @NotNull
    public final UserEntity getUserEntity() {
        return this.userEntity;
    }
}

