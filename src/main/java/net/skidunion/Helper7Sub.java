/*
 * Decompiled with CFR 0.152.
 */
package net.skidunion;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.function.Consumer;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import net.skidunion.ThrowableSub;
import org.jetbrains.annotations.NotNull;

@Metadata(mv={1, 1, 16}, bv={1, 0, 3}, k=1, d1={"\u0000n\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0003\n\u0002\b\u0005\n\u0002\u0010\t\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\u0002\u0010\u0004J$\u0010\u0005\u001a\u00020\u0006\"\u0004\b\u0000\u0010\u00072\f\u0010\b\u001a\b\u0012\u0004\u0012\u0002H\u00070\t2\u0006\u0010\n\u001a\u00020\u000bH\u0002J)\u0010\f\u001a\u00020\u0006\"\u0004\b\u0000\u0010\u00072\f\u0010\b\u001a\b\u0012\u0004\u0012\u0002H\u00070\t2\u0006\u0010\r\u001a\u0002H\u0007H\u0002\u00a2\u0006\u0002\u0010\u000eJ\u0016\u0010\u000f\u001a\b\u0012\u0002\b\u0003\u0018\u00010\t2\u0006\u0010\u0010\u001a\u00020\u0011H\u0002J5\u0010\u0012\u001a\u001e\u0012\n\u0012\b\u0012\u0004\u0012\u0002H\u00070\t0\u0013j\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u0002H\u00070\t`\u0014\"\u0006\b\u0000\u0010\u0007\u0018\u00012\u0006\u0010\u0015\u001a\u00020\u0016H\u0082\bJ\u0015\u0010\u0017\u001a\u00020\u00062\u0006\u0010\u0018\u001a\u00020\u0019H\u0010\u00a2\u0006\u0002\b\u001aJ\u0015\u0010\u001b\u001a\u00020\u00062\u0006\u0010\u0018\u001a\u00020\u001cH\u0010\u00a2\u0006\u0002\b\u001dJ\u0015\u0010\u001e\u001a\u00020\u00062\u0006\u0010\u0018\u001a\u00020\u001fH\u0010\u00a2\u0006\u0002\b J\u0010\u0010!\u001a\u00020\u00062\u0006\u0010\u0018\u001a\u00020\"H\u0016J4\u0010#\u001a\u00020\u0006\"\u0006\b\u0000\u0010\u0007\u0018\u00012\b\u0010$\u001a\u0004\u0018\u00010%2\u0017\u0010&\u001a\u0013\u0012\u0004\u0012\u0002H\u0007\u0012\u0004\u0012\u00020\u00060'\u00a2\u0006\u0002\b(H\u0082\bR\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u0002"}, d2={"Lnet/skidunion/W;", "Lnet/skidunion/V;", "a", "Lnet/skidunion/S;", "(Lnet/skidunion/S;)V", "a", "", "T", "request", "Lnet/skidunion/a8;", "error", "", "a", "data", "(Lnet/skidunion/a8;Ljava/lang/Object;)V", "a", "ts", "", "a", "Ljava/util/ArrayList;", "Lkotlin/collections/ArrayList;", "packet", "Lnet/skidunion/g;", "onConfigDownloaded", "event", "Lnet/skidunion/a0;", "a", "onConfigInfoReceived", "Lnet/skidunion/ak;", "a", "onConfigListReceived", "Lnet/skidunion/af;", "a", "a", "Lnet/skidunion/aK;", "a", "instance", "", "block", "Lkotlin/Function1;", "Lkotlin/ExtensionFunctionType;"})
public final class Helper7Sub
extends IrcEventAdapter {
    private final IrcClient ircClient;

    private final /* synthetic */ <T> ArrayList<Request<T>> computeArrayList(Packet loggerHolder) {
        ArrayList<Request<T>> arrayList = new ArrayList<Request<T>>();
        Iterable copyOnWriteArrayList = this.ircClient.getCopyOnWriteArrayList();
        for (Object t : copyOnWriteArrayList) {
            Request consumerHolder = (Request)t;
            if (consumerHolder.getReceiving2() == null || !Intrinsics.areEqual(consumerHolder.getReceiving2(), loggerHolder) || !Intrinsics.areEqual(consumerHolder.getSending2().getTimestamp(), loggerHolder.getTimestamp()) || !(consumerHolder instanceof Request)) continue;
            Request consumerHolder2 = consumerHolder;
            arrayList.add(consumerHolder2);
            this.ircClient.getCopyOnWriteArrayList().remove(consumerHolder);
        }
        return arrayList;
    }

    private final <T> void handleRequest(Request<T> consumerHolder, Throwable throwable) {
        if (consumerHolder.isAsync2()) {
            Consumer<Throwable> consumer = consumerHolder.getFailureCallback2();
            if (consumer != null) {
                consumer.accept(throwable);
            }
        } else {
            PendingRequest<T> webSocketClientSubHolder3 = consumerHolder.getAction2();
            if (webSocketClientSubHolder3 == null) {
                Intrinsics.throwNpe();
            }
            webSocketClientSubHolder3.setThrowable(throwable);
            consumerHolder.getAction2().getCountDownLatch().countDown();
        }
    }

    private final Request<?> computeRequest(long l) {
        Iterable copyOnWriteArrayList = this.ircClient.getCopyOnWriteArrayList();
        for (Object t : copyOnWriteArrayList) {
            Request consumerHolder = (Request)t;
            Long l2 = consumerHolder.getSending2().getTimestamp();
            if (l2 == null || l2 != l) continue;
            this.ircClient.getCopyOnWriteArrayList().remove(consumerHolder);
            return consumerHolder;
        }
        return null;
    }

    @Override
    public void setConfigDataEvent(@NotNull ConfigDataEvent baseSub8) {
        Intrinsics.checkParameterIsNotNull(baseSub8, "event");
        Object object = this;
        Packet loggerHolder = ConfigDataPacket.BASE_SUB3;
        Object object2 = new ArrayList();
        Iterable copyOnWriteArrayList = ((Helper7Sub)object).ircClient.getCopyOnWriteArrayList();
        for (Object t : copyOnWriteArrayList) {
            Request consumerHolder = (Request)t;
            if (consumerHolder.getReceiving2() == null || !Intrinsics.areEqual(consumerHolder.getReceiving2(), loggerHolder) || !Intrinsics.areEqual(consumerHolder.getSending2().getTimestamp(), loggerHolder.getTimestamp()) || !(consumerHolder instanceof Request)) continue;
            Request consumerHolder2 = consumerHolder;
            ((ArrayList)object2).add(consumerHolder2);
            ((Helper7Sub)object).ircClient.getCopyOnWriteArrayList().remove(consumerHolder);
        }
        object = (Iterable)object2;
        Iterator iterator = ((Iterable)object).iterator();
        while (iterator.hasNext()) {
            copyOnWriteArrayList = (Iterable) iterator.next();
            object2 = (Request)((Object)copyOnWriteArrayList);
            this.handleRequest((Request)object2, (Object)baseSub8.getText2());
        }
    }

    private final <T> void handleRequest(Request<T> consumerHolder, T t) {
        if (consumerHolder.isAsync2()) {
            Consumer<T> successCallback = consumerHolder.getSuccessCallback();
            if (successCallback != null) {
                successCallback.accept(t);
            }
        } else {
            PendingRequest<T> webSocketClientSubHolder3 = consumerHolder.getAction2();
            if (webSocketClientSubHolder3 == null) {
                Intrinsics.throwNpe();
            }
            webSocketClientSubHolder3.setValue(t);
            consumerHolder.getAction2().getCountDownLatch().countDown();
        }
    }

    @Override
    public void setConfigEvent(@NotNull ConfigEvent baseSub20) {
        Intrinsics.checkParameterIsNotNull(baseSub20, "event");
        Object object = this;
        Packet loggerHolder = ConfigPacket.BASE_SUB4;
        Object object2 = new ArrayList();
        Iterable copyOnWriteArrayList = ((Helper7Sub)object).ircClient.getCopyOnWriteArrayList();
        for (Object t : copyOnWriteArrayList) {
            Request consumerHolder = (Request)t;
            if (consumerHolder.getReceiving2() == null || !Intrinsics.areEqual(consumerHolder.getReceiving2(), loggerHolder) || !Intrinsics.areEqual(consumerHolder.getSending2().getTimestamp(), loggerHolder.getTimestamp()) || !(consumerHolder instanceof Request)) continue;
            Request consumerHolder2 = consumerHolder;
            ((ArrayList)object2).add(consumerHolder2);
            ((Helper7Sub)object).ircClient.getCopyOnWriteArrayList().remove(consumerHolder);
        }
        object = (Iterable)object2;
        Iterator iterator = ((Iterable)object).iterator();
        while (iterator.hasNext()) {
            copyOnWriteArrayList = (Iterable) iterator.next();
            object2 = (Request)((Object)copyOnWriteArrayList);
            this.handleRequest((Request)object2, (Object)baseSub20.getConfigEntity());
        }
    }

    private final /* synthetic */ <T> void handleValue(Object object, Function1<? super T, Unit> function1) {
        Intrinsics.reifiedOperationMarker(3, "T");
        if (object instanceof Object) {
            function1.invoke((T) object);
        }
    }

    public static final /* synthetic */ void handleHelper7Sub(Helper7Sub helper7Sub, Object object, Function1 function1) {
        helper7Sub.handleValue(object, function1);
    }

    @Override
    public void setConfigListEvent(@NotNull ConfigListEvent baseSub17) {
        Intrinsics.checkParameterIsNotNull(baseSub17, "event");
        Object object = this;
        Packet loggerHolder = ConfigListPacket.BASE_SUB5;
        Object object2 = new ArrayList();
        Iterable copyOnWriteArrayList = ((Helper7Sub)object).ircClient.getCopyOnWriteArrayList();
        for (Object t : copyOnWriteArrayList) {
            Request consumerHolder = (Request)t;
            if (consumerHolder.getReceiving2() == null || !Intrinsics.areEqual(consumerHolder.getReceiving2(), loggerHolder) || !Intrinsics.areEqual(consumerHolder.getSending2().getTimestamp(), loggerHolder.getTimestamp()) || !(consumerHolder instanceof Request)) continue;
            Request consumerHolder2 = consumerHolder;
            ((ArrayList)object2).add(consumerHolder2);
            ((Helper7Sub)object).ircClient.getCopyOnWriteArrayList().remove(consumerHolder);
        }
        object = (Iterable)object2;
        Iterator iterator = ((Iterable)object).iterator();
        while (iterator.hasNext()) {
            copyOnWriteArrayList = (Iterable) iterator.next();
            object2 = (Request)((Object)copyOnWriteArrayList);
            this.handleRequest((Request)object2, (Object)baseSub17.getList());
        }
    }

    public Helper7Sub(@NotNull IrcClient webSocketClientSub) {
        Intrinsics.checkParameterIsNotNull(webSocketClientSub, "client");
        this.ircClient = webSocketClientSub;
    }

    @Override
    public void setServerMessageEvent(@NotNull ServerMessageEvent baseSub12) {
        block3: {
            Intrinsics.checkParameterIsNotNull(baseSub12, "event");
            Long l = ServerMessagePacket.LOGGER_HOLDER_SUB4.getTimestamp();
            if (l == null) break block3;
            Long l2 = l;
            long l3 = ((Number)l2).longValue();
            Request<?> consumerHolder = this.computeRequest(l3);
            if (consumerHolder != null) {
                Request<?> consumerHolder2;
                Request<?> consumerHolder3 = consumerHolder2 = consumerHolder;
                if (baseSub12.isEnabled()) {
                    this.handleRequest((Request<Void>)(Request)consumerHolder3, (Throwable)new ThrowableSub(baseSub12.getText()));
                } else {
                    this.handleRequest((Request)consumerHolder3, (Object)null);
                }
                baseSub12.setState(true);
            }
        }
    }
}

