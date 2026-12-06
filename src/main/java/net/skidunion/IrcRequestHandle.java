/*
 * Decompiled with CFR 0.152.
 */
package net.skidunion;

import java.util.function.Consumer;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Metadata(mv={1, 1, 16}, bv={1, 0, 3}, k=1, d1={"\u0000,\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0003\u0018\u00002\b\u0012\u0004\u0012\u00020\u00020\u0001B\u0015\u0012\u0006\u0010\u0003\u001a\u00020\u0004\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u00a2\u0006\u0002\u0010\u0007J(\u0010\n\u001a\u00020\u000b2\u000e\u0010\f\u001a\n\u0012\u0004\u0012\u00020\u0002\u0018\u00010\r2\u000e\u0010\u000e\u001a\n\u0012\u0004\u0012\u00020\u000f\u0018\u00010\rH\u0016R\u0011\u0010\u0003\u001a\u00020\u0004\u00a2\u0006\b\n\u0000\u001a\u0004\b\b\u0010\tR\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u0003"}, d2={"Lnet/skidunion/X;", "Lnet/skidunion/ay;", "", "b", "Lnet/skidunion/S;", "a", "Lnet/skidunion/h;", "(Lnet/skidunion/S;Lnet/skidunion/h;)V", "a", "()Lnet/skidunion/S;", "a", "", "successCallback", "Ljava/util/function/Consumer;", "failureCallback", ""})
public final class IrcRequestHandle
implements RequestHandle<Object> {
    @NotNull
    private final IrcClient ircClient;
    private final OutgoingPacket outgoingPacket;

    @NotNull
    public final IrcClient getIrcClient() {
        return this.ircClient;
    }

    @Override
    public void subscribe(@Nullable Consumer<Object> consumer, @Nullable Consumer<Throwable> consumer2) throws IllegalStateException {
        if (consumer != null || consumer2 != null) {
            throw new IllegalStateException("Callbacks are unavailable in a non-receiving request");
        }
        this.ircClient.setOutgoingPacket(this.outgoingPacket);
    }

    public IrcRequestHandle(@NotNull IrcClient webSocketClientSub, @NotNull OutgoingPacket loggerHolderSub) {
        Intrinsics.checkParameterIsNotNull(webSocketClientSub, "client");
        Intrinsics.checkParameterIsNotNull(loggerHolderSub, "sending");
        this.ircClient = webSocketClientSub;
        this.outgoingPacket = loggerHolderSub;
    }

    @Override
    public void subscribe(@Nullable Consumer<Object> consumer) {
        this.subscribe(consumer, (Consumer<Throwable>)null);
    }

    @Override
    public void send() {
        this.subscribe((java.util.function.Consumer) null, (Consumer<Throwable>)null);
    }
}

