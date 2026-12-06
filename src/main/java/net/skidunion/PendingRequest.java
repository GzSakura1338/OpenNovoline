/*
 * Decompiled with CFR 0.152.
 */
package net.skidunion;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import net.skidunion.RuntimeExceptionSub;
import net.skidunion.ThrowableSub;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Metadata(mv={1, 1, 16}, bv={1, 0, 3}, k=1, d1={"\u0000T\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0003\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0007\n\u0002\u0010\t\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\b\u0016\u0018\u0000*\u0004\b\u0000\u0010\u00012\b\u0012\u0004\u0012\u0002H\u00010\u0002B\u001d\u0012\u0006\u0010\u0003\u001a\u00020\u0004\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\u0006\u0010\u0007\u001a\u00020\b\u00a2\u0006\u0002\u0010\tJ\u0016\u0010!\u001a\u00020\"2\f\u0010#\u001a\b\u0012\u0004\u0012\u00028\u00000$H\u0002J\r\u0010%\u001a\u0004\u0018\u00018\u0000\u00a2\u0006\u0002\u0010\u0014J(\u0010&\u001a\u00020\"2\u000e\u0010'\u001a\n\u0012\u0004\u0012\u00028\u0000\u0018\u00010(2\u000e\u0010)\u001a\n\u0012\u0004\u0012\u00020\u000b\u0018\u00010(H\u0016R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u001a\u0010\n\u001a\u00020\u000bX\u0080.\u00a2\u0006\u000e\n\u0000\u001a\u0004\b\f\u0010\r\"\u0004\b\u000e\u0010\u000fR\u000e\u0010\u0010\u001a\u00020\u0011X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u001e\u0010\u0012\u001a\u0004\u0018\u00018\u0000X\u0080\u000e\u00a2\u0006\u0010\n\u0002\u0010\u0017\u001a\u0004\b\u0013\u0010\u0014\"\u0004\b\u0015\u0010\u0016R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u0012\u0010\u0018\u001a\u0004\u0018\u00010\u0019X\u0082\u000e\u00a2\u0006\u0004\n\u0002\u0010\u001aR\u001a\u0010\u001b\u001a\u00020\u001cX\u0080.\u00a2\u0006\u000e\n\u0000\u001a\u0004\b\u001d\u0010\u001e\"\u0004\b\u001f\u0010 \u00a8\u0006\u0003"}, d2={"Lnet/skidunion/aW;", "T", "Lnet/skidunion/ay;", "e", "Lnet/skidunion/S;", "a", "Lnet/skidunion/h;", "i", "Lnet/skidunion/g;", "(Lnet/skidunion/S;Lnet/skidunion/h;Lnet/skidunion/g;)V", "h", "", "c", "()Ljava/lang/Throwable;", "a", "(Ljava/lang/Throwable;)V", "b", "Lnet/skidunion/L;", "c", "d", "()Ljava/lang/Object;", "a", "(Ljava/lang/Object;)V", "Ljava/lang/Object;", "g", "", "Ljava/lang/Long;", "d", "Ljava/util/concurrent/CountDownLatch;", "e", "()Ljava/util/concurrent/CountDownLatch;", "a", "(Ljava/util/concurrent/CountDownLatch;)V", "a", "", "request", "Lnet/skidunion/a8;", "f", "a", "successCallback", "Ljava/util/function/Consumer;", "failureCallback"})
public class PendingRequest<T>
implements RequestHandle<T> {
    private final IrcClient ircClient;
    private OutgoingPacket outgoingPacket;
    @NotNull
    public Throwable throwable;
    @NotNull
    public CountDownLatch countDownLatch;
    private final RuntimeExceptionSub runtimeExceptionSub;
    private Long longValue;
    @Nullable
    private T value;
    private Packet packet;

    public final void setCountDownLatch(@NotNull CountDownLatch countDownLatch) {
        Intrinsics.checkParameterIsNotNull(countDownLatch, "<set-?>");
        this.countDownLatch = countDownLatch;
    }

    @Override
    public void subscribe(@Nullable Consumer<T> consumer) {
        this.subscribe(consumer, (java.util.function.Consumer) null);
    }

    @NotNull
    public final Throwable getThrowable() {
        Throwable throwable = this.throwable;
        if (throwable == null) {
            Intrinsics.throwUninitializedPropertyAccessException("error");
        }
        return throwable;
    }

    @Override
    public void send() {
        this.subscribe((java.util.function.Consumer) null, (java.util.function.Consumer) null);
    }

    @NotNull
    public final CountDownLatch getCountDownLatch() {
        CountDownLatch countDownLatch = this.countDownLatch;
        if (countDownLatch == null) {
            Intrinsics.throwUninitializedPropertyAccessException("waitForPacketLatch");
        }
        return countDownLatch;
    }

    public final void setValue(@Nullable T t) {
        this.value = t;
    }

    public final void setThrowable(@NotNull Throwable throwable) {
        Intrinsics.checkParameterIsNotNull(throwable, "<set-?>");
        this.throwable = throwable;
    }

    public PendingRequest(@NotNull IrcClient webSocketClientSub, @NotNull OutgoingPacket loggerHolderSub, @NotNull Packet loggerHolder) {
        Intrinsics.checkParameterIsNotNull(webSocketClientSub, "client");
        Intrinsics.checkParameterIsNotNull(loggerHolderSub, "sending");
        Intrinsics.checkParameterIsNotNull(loggerHolder, "receiving");
        this.ircClient = webSocketClientSub;
        this.outgoingPacket = loggerHolderSub;
        this.packet = loggerHolder;
        this.runtimeExceptionSub = new RuntimeExceptionSub();
        this.longValue = System.nanoTime();
        this.outgoingPacket.setTimestamp(this.longValue);
    }

    @Override
    public void subscribe(@Nullable Consumer<T> consumer, @Nullable Consumer<Throwable> consumer2) {
        if (!this.ircClient.isEnabled2() && this.outgoingPacket.getType() != PacketType.LOGIN) {
            throw this.runtimeExceptionSub;
        }
        Request<T> consumerHolder = new Request<T>(consumer, consumer2, this.outgoingPacket, this.packet);
        this.setRequest(consumerHolder);
        this.ircClient.setOutgoingPacket(this.outgoingPacket);
    }

    @Nullable
    public final T getValue() {
        return this.value;
    }

    @Nullable
    public final T getValue2() throws ThrowableSub {
        if (this.ircClient.isEnabled2() || this.outgoingPacket.getType() == PacketType.LOGIN) {
            Request consumerHolder = new Request(this.outgoingPacket, this.packet, this);
            this.setRequest(consumerHolder);
            this.ircClient.setOutgoingPacket(this.outgoingPacket);
            CountDownLatch countDownLatch = this.countDownLatch = new CountDownLatch(1);
            if (countDownLatch == null) {
                Intrinsics.throwUninitializedPropertyAccessException("waitForPacketLatch");
            }
            try {
                countDownLatch.await(5L, TimeUnit.SECONDS);
            } catch (InterruptedException interruptedException) {
                throw PendingRequest.<RuntimeException>sneakyThrow(interruptedException);
            }
            if (this.throwable != null) {
                Throwable throwable = this.throwable;
                if (throwable == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("error");
                }
                throw PendingRequest.<RuntimeException>sneakyThrow(throwable);
            }
            return this.value;
        }
        throw this.runtimeExceptionSub;
    }

    @SuppressWarnings("unchecked")
    private static <E extends Throwable> RuntimeException sneakyThrow(Throwable throwable) throws E {
        throw (E) throwable;
    }

    private final void setRequest(Request<T> consumerHolder) {
        this.ircClient.getCopyOnWriteArrayList().add(consumerHolder);
    }
}

