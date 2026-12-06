/*
 * Decompiled with CFR 0.152.
 */
package net.skidunion;

import java.util.Collection;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Metadata(mv={1, 1, 16}, bv={1, 0, 3}, k=1, d1={"\u0000\"\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0010\u000e\n\u0002\u0018\u0002\n\u0002\b\u000e\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\u0002\u0010\u0004J\u0010\u0010\u0014\u001a\u0004\u0018\u00010\b2\u0006\u0010\u0015\u001a\u00020\u0007R\u001d\u0010\u0005\u001a\u000e\u0012\u0004\u0012\u00020\u0007\u0012\u0004\u0012\u00020\b0\u0006\u00a2\u0006\b\n\u0000\u001a\u0004\b\t\u0010\nR\u0011\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\b\n\u0000\u001a\u0004\b\u000b\u0010\fR\u001a\u0010\r\u001a\u00020\u0007X\u0086.\u00a2\u0006\u000e\n\u0000\u001a\u0004\b\u000e\u0010\u000f\"\u0004\b\u0010\u0010\u0011R\u001d\u0010\u0012\u001a\u000e\u0012\u0004\u0012\u00020\u0007\u0012\u0004\u0012\u00020\b0\u0006\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0013\u0010\n\u00a8\u0006\u0016"}, d2={"Lnet/skidunion/ag;", "", "d", "Lnet/skidunion/S;", "(Lnet/skidunion/S;)V", "a", "Ljava/util/concurrent/ConcurrentHashMap;", "", "Lnet/skidunion/aF;", "a", "()Ljava/util/concurrent/ConcurrentHashMap;", "d", "()Lnet/skidunion/S;", "b", "b", "()Ljava/lang/String;", "b", "(Ljava/lang/String;)V", "c", "c", "a", "nickname", "client"})
public final class IrcState {
    @NotNull
    private final ConcurrentHashMap<String, UserEntity> concurrentHashMap;
    @NotNull
    private final IrcClient ircClient;
    @NotNull
    public String text;
    @NotNull
    private final ConcurrentHashMap<String, UserEntity> concurrentHashMap2;

    @Nullable
    public final UserEntity computeUserEntity(@NotNull String string) {
        Intrinsics.checkParameterIsNotNull(string, "nickname");
        Object object = this.concurrentHashMap2.get(string);
        if (object == null) {
            Object v3;
            Object object2;
            Object object3;
            block4: {
                Collection<UserEntity> collection = this.concurrentHashMap.values();
                Intrinsics.checkExpressionValueIsNotNull(collection, "users.values");
                object3 = collection;
                Iterator iterator = ((Iterable)object3).iterator();
                while (iterator.hasNext()) {
                    object2 = iterator.next();
                    UserEntity helper2Holder = (UserEntity)object2;
                    MinecraftServerEntity helper14 = helper2Holder.getServerEntity();
                    if (!Intrinsics.areEqual(this.ircClient.getHashFunction().hash(string), helper14 != null ? helper14.getInGameName() : null)) continue;
                    v3 = object2;
                    break block4;
                }
                v3 = null;
            }
            UserEntity helper2Holder = (UserEntity) v3;
            if (helper2Holder != null) {
                object3 = helper2Holder;
                object2 = object3;
                Map map = this.concurrentHashMap2;
                Object object4 = object2;
                Intrinsics.checkExpressionValueIsNotNull(object4, "it");
                map.put(string, object4);
                object = object3;
            } else {
                object = null;
            }
        }
        return (UserEntity) object;
    }

    @NotNull
    public final String getText() {
        String string = this.text;
        if (string == null) {
            Intrinsics.throwUninitializedPropertyAccessException("selfUsername");
        }
        return string;
    }

    public final void setText(@NotNull String string) {
        Intrinsics.checkParameterIsNotNull(string, "<set-?>");
        this.text = string;
    }

    public IrcState(@NotNull IrcClient webSocketClientSub) {
        Intrinsics.checkParameterIsNotNull(webSocketClientSub, "ircClient");
        this.ircClient = webSocketClientSub;
        this.concurrentHashMap = new ConcurrentHashMap();
        this.concurrentHashMap2 = new ConcurrentHashMap();
    }

    @NotNull
    public final ConcurrentHashMap<String, UserEntity> getConcurrentHashMap2() {
        return this.concurrentHashMap;
    }

    @NotNull
    public final ConcurrentHashMap<String, UserEntity> getConcurrentHashMap() {
        return this.concurrentHashMap2;
    }

    @NotNull
    public final IrcClient getIrcClient() {
        return this.ircClient;
    }
}

