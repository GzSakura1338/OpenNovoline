/*
 * Decompiled with CFR 0.152.
 */
package net.skidunion;

import java.util.function.Consumer;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Metadata(mv={1, 1, 16}, bv={1, 0, 3}, k=1, d1={"\u0000B\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0003\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0016\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0000\b\u0086\b\u0018\u0000*\u0004\b\u0000\u0010\u00012\u00020\u0002B)\b\u0016\u0012\u0006\u0010\u0003\u001a\u00020\u0004\u0012\b\u0010\u0005\u001a\u0004\u0018\u00010\u0006\u0012\u000e\u0010\u0007\u001a\n\u0012\u0004\u0012\u00028\u0000\u0018\u00010\b\u00a2\u0006\u0002\u0010\tB9\b\u0016\u0012\u000e\u0010\n\u001a\n\u0012\u0004\u0012\u00028\u0000\u0018\u00010\u000b\u0012\u000e\u0010\f\u001a\n\u0012\u0004\u0012\u00020\r\u0018\u00010\u000b\u0012\u0006\u0010\u0003\u001a\u00020\u0004\u0012\b\u0010\u0005\u001a\u0004\u0018\u00010\u0006\u00a2\u0006\u0002\u0010\u000eBS\u0012\u000e\u0010\n\u001a\n\u0012\u0004\u0012\u00028\u0000\u0018\u00010\u000b\u0012\u000e\u0010\f\u001a\n\u0012\u0004\u0012\u00020\r\u0018\u00010\u000b\u0012\u0006\u0010\u0003\u001a\u00020\u0004\u0012\b\u0010\u0005\u001a\u0004\u0018\u00010\u0006\u0012\b\b\u0002\u0010\u000f\u001a\u00020\u0010\u0012\u0010\b\u0002\u0010\u0007\u001a\n\u0012\u0004\u0012\u00028\u0000\u0018\u00010\b\u00a2\u0006\u0002\u0010\u0011J\u0011\u0010\u001d\u001a\n\u0012\u0004\u0012\u00028\u0000\u0018\u00010\u000bH\u00c6\u0003J\u0011\u0010\u001e\u001a\n\u0012\u0004\u0012\u00020\r\u0018\u00010\u000bH\u00c6\u0003J\t\u0010\u001f\u001a\u00020\u0004H\u00c6\u0003J\u000b\u0010 \u001a\u0004\u0018\u00010\u0006H\u00c6\u0003J\t\u0010!\u001a\u00020\u0010H\u00c6\u0003J\u0011\u0010\"\u001a\n\u0012\u0004\u0012\u00028\u0000\u0018\u00010\bH\u00c6\u0003Je\u0010#\u001a\b\u0012\u0004\u0012\u00028\u00000\u00002\u0010\b\u0002\u0010\n\u001a\n\u0012\u0004\u0012\u00028\u0000\u0018\u00010\u000b2\u0010\b\u0002\u0010\f\u001a\n\u0012\u0004\u0012\u00020\r\u0018\u00010\u000b2\b\b\u0002\u0010\u0003\u001a\u00020\u00042\n\b\u0002\u0010\u0005\u001a\u0004\u0018\u00010\u00062\b\b\u0002\u0010\u000f\u001a\u00020\u00102\u0010\b\u0002\u0010\u0007\u001a\n\u0012\u0004\u0012\u00028\u0000\u0018\u00010\bH\u00c6\u0001J\u0013\u0010$\u001a\u00020\u00102\b\u0010%\u001a\u0004\u0018\u00010\u0002H\u00d6\u0003J\t\u0010&\u001a\u00020'H\u00d6\u0001J\t\u0010(\u001a\u00020)H\u00d6\u0001R\u0019\u0010\u0007\u001a\n\u0012\u0004\u0012\u00028\u0000\u0018\u00010\b\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0012\u0010\u0013R\u0011\u0010\u000f\u001a\u00020\u0010\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0014\u0010\u0015R\u0019\u0010\f\u001a\n\u0012\u0004\u0012\u00020\r\u0018\u00010\u000b\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0016\u0010\u0017R\u0013\u0010\u0005\u001a\u0004\u0018\u00010\u0006\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0018\u0010\u0019R\u0011\u0010\u0003\u001a\u00020\u0004\u00a2\u0006\b\n\u0000\u001a\u0004\b\u001a\u0010\u001bR\u0019\u0010\n\u001a\n\u0012\u0004\u0012\u00028\u0000\u0018\u00010\u000b\u00a2\u0006\b\n\u0000\u001a\u0004\b\u001c\u0010\u0017\u00a8\u0006*"}, d2={"Lnet/skidunion/a8;", "T", "", "f", "Lnet/skidunion/h;", "e", "Lnet/skidunion/g;", "d", "Lnet/skidunion/aW;", "(Lnet/skidunion/h;Lnet/skidunion/g;Lnet/skidunion/aW;)V", "a", "Ljava/util/function/Consumer;", "c", "", "(Ljava/util/function/Consumer;Ljava/util/function/Consumer;Lnet/skidunion/h;Lnet/skidunion/g;)V", "b", "", "(Ljava/util/function/Consumer;Ljava/util/function/Consumer;Lnet/skidunion/h;Lnet/skidunion/g;ZLnet/skidunion/aW;)V", "j", "()Lnet/skidunion/aW;", "b", "()Z", "k", "()Ljava/util/function/Consumer;", "h", "()Lnet/skidunion/g;", "g", "()Lnet/skidunion/h;", "i", "l", "c", "f", "d", "a", "m", "a", "equals", "other", "hashCode", "", "toString", "", "client"})
public final class Request<T> {
    private final boolean async;
    @Nullable
    private final Consumer<T> successCallback;
    @Nullable
    private final Packet receiving;
    @Nullable
    private final Consumer<Throwable> failureCallback;
    @NotNull
    private final OutgoingPacket sending;
    @Nullable
    private final PendingRequest<T> action;

    public final boolean isAsync() {
        return this.async;
    }

    @NotNull
    public final OutgoingPacket getSending() {
        return this.sending;
    }

    @Nullable
    public final Consumer<Throwable> getFailureCallback() {
        return this.failureCallback;
    }

    public boolean equals(@Nullable Object object) {
        block3: {
            block2: {
                if (this == object) break block2;
                if (!(object instanceof Request)) break block3;
                Request consumerHolder = (Request)object;
                if (!Intrinsics.areEqual(this.successCallback, consumerHolder.successCallback) || !Intrinsics.areEqual(this.failureCallback, consumerHolder.failureCallback) || !Intrinsics.areEqual(this.sending, consumerHolder.sending) || !Intrinsics.areEqual(this.receiving, consumerHolder.receiving) || this.async != consumerHolder.async || !Intrinsics.areEqual(this.action, consumerHolder.action)) break block3;
            }
            return true;
        }
        return false;
    }

    @Nullable
    public final Packet getReceiving() {
        return this.receiving;
    }

    public static /* synthetic */ Request createRequest(Request consumerHolder, Consumer consumer, Consumer consumer2, OutgoingPacket loggerHolderSub, Packet loggerHolder, boolean bl, PendingRequest webSocketClientSubHolder3, int n, Object object) {
        if ((n & 1) != 0) {
            consumer = consumerHolder.successCallback;
        }
        if ((n & 2) != 0) {
            consumer2 = consumerHolder.failureCallback;
        }
        if ((n & 4) != 0) {
            loggerHolderSub = consumerHolder.sending;
        }
        if ((n & 8) != 0) {
            loggerHolder = consumerHolder.receiving;
        }
        if ((n & 0x10) != 0) {
            bl = consumerHolder.async;
        }
        if ((n & 0x20) != 0) {
            webSocketClientSubHolder3 = consumerHolder.action;
        }
        return consumerHolder.computeRequest(consumer, consumer2, loggerHolderSub, loggerHolder, bl, webSocketClientSubHolder3);
    }

    public Request(@Nullable Consumer<T> successCallback, @Nullable Consumer<Throwable> failureCallback, @NotNull OutgoingPacket loggerHolderSub, @Nullable Packet loggerHolder) {
        this(successCallback, failureCallback, loggerHolderSub, loggerHolder, true, null, null);
        Intrinsics.checkParameterIsNotNull(loggerHolderSub, "sending");
    }

    public Request(@Nullable Consumer<T> successCallback, @Nullable Consumer<Throwable> failureCallback, @NotNull OutgoingPacket loggerHolderSub, @Nullable Packet loggerHolder, boolean bl, @Nullable PendingRequest<T> webSocketClientSubHolder3) {
        Intrinsics.checkParameterIsNotNull(loggerHolderSub, "sending");
        this.successCallback = successCallback;
        this.failureCallback = failureCallback;
        this.sending = loggerHolderSub;
        this.receiving = loggerHolder;
        this.async = bl;
        this.action = webSocketClientSubHolder3;
    }

    public final boolean isAsync2() {
        return this.async;
    }

    @Nullable
    public final Consumer<Throwable> getFailureCallback2() {
        return this.failureCallback;
    }

    @NotNull
    public String toString() {
        return "Request(successCallback=" + this.successCallback + ", failureCallback=" + this.failureCallback + ", sending=" + this.sending + ", receiving=" + this.receiving + ", async=" + this.async + ", action=" + this.action + ")";
    }

    @Nullable
    public final PendingRequest<T> getAction() {
        return this.action;
    }

    @NotNull
    public final OutgoingPacket getSending2() {
        return this.sending;
    }

    @Nullable
    public final Consumer<T> getSuccessCallback() {
        return this.successCallback;
    }

    @NotNull
    public final Request<T> computeRequest(@Nullable Consumer<T> consumer, @Nullable Consumer<Throwable> consumer2, @NotNull OutgoingPacket loggerHolderSub, @Nullable Packet loggerHolder, boolean bl, @Nullable PendingRequest<T> webSocketClientSubHolder3) {
        Intrinsics.checkParameterIsNotNull(loggerHolderSub, "sending");
        return new Request<T>(consumer, consumer2, loggerHolderSub, loggerHolder, bl, webSocketClientSubHolder3);
    }

    public Request(@NotNull OutgoingPacket loggerHolderSub, @Nullable Packet loggerHolder, @Nullable PendingRequest<T> webSocketClientSubHolder3) {
        this(null, null, loggerHolderSub, loggerHolder, false, webSocketClientSubHolder3);
        Intrinsics.checkParameterIsNotNull(loggerHolderSub, "sending");
    }

    @Nullable
    public final Packet getReceiving2() {
        return this.receiving;
    }

    @Nullable
    public final PendingRequest<T> getAction2() {
        return this.action;
    }

    public Request(Consumer successCallback, Consumer failureCallback, OutgoingPacket loggerHolderSub, Packet loggerHolder, boolean bl, PendingRequest webSocketClientSubHolder3, DefaultConstructorMarker defaultConstructorMarker) {

        this(successCallback, failureCallback, loggerHolderSub, loggerHolder, bl, null);
    }

    @Nullable
    public final Consumer<T> getSuccessCallback2() {
        return this.successCallback;
    }

    public int hashCode() {
        Consumer<T> consumer = this.successCallback;
        Consumer<Throwable> consumer2 = this.failureCallback;
        OutgoingPacket loggerHolderSub = this.sending;
        Packet loggerHolder = this.receiving;
        int n = ((((consumer != null ? consumer.hashCode() : 0) * 31 + (consumer2 != null ? consumer2.hashCode() : 0)) * 31 + (loggerHolderSub != null ? loggerHolderSub.hashCode() : 0)) * 31 + (loggerHolder != null ? loggerHolder.hashCode() : 0)) * 31;
        int n2 = this.async ? 1 : 0;
        if (n2 != 0) {
            n2 = 1;
        }
        PendingRequest<T> webSocketClientSubHolder3 = this.action;
        return (n + n2) * 31 + (webSocketClientSubHolder3 != null ? webSocketClientSubHolder3.hashCode() : 0);
    }
}

