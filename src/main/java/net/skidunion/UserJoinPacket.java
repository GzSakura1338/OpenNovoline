package net.skidunion;

import com.google.gson.JsonObject;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;

@Metadata(
   mv = {1, 1, 16},
   bv = {1, 0, 3},
   k = 1,
   d1 = "\u0000\u001c\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\bÆ\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0018\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\bH\u0016¨\u0006\u0005",
   d2 = {"Lnet/skidunion/y;", "Lnet/skidunion/g;", "()V", "a", "", "client", "Lnet/skidunion/S;", "args", "Lcom/google/gson/JsonObject;"}
)
public final class UserJoinPacket extends Packet {
   public static final UserJoinPacket LOGGER_HOLDER_SUB5;

   static {
      UserJoinPacket userJoinPacket = new UserJoinPacket();
      LOGGER_HOLDER_SUB5 = userJoinPacket;
   }

   private UserJoinPacket() {
      super(3, null, null);
   }

   @Override
   public void handle(@NotNull IrcClient client, @NotNull JsonObject args) {
      Intrinsics.checkParameterIsNotNull(client, "client");
      Intrinsics.checkParameterIsNotNull(args, "args");
      UserEntity userEntity = this.getGson().fromJson(args.get("data"), UserEntity.class);
      boolean flag = client.getIrcState().getConcurrentHashMap2().containsKey(userEntity.getUsername());
      Map map = (Map)client.getIrcState().getConcurrentHashMap2();
      String username = userEntity.getUsername();
      Intrinsics.checkExpressionValueIsNotNull(userEntity, "data");
      map.put(username, userEntity);
      ConcurrentHashMap concurrentHashMap = client.getIrcState().getConcurrentHashMap();
      MinecraftServerEntity serverEntity = userEntity.getServerEntity();
      String string = serverEntity != null ? serverEntity.getInGameName() : null;
      if (string != null) {
         concurrentHashMap.entrySet().removeIf(new PredicateImpl(string));
      }

      if (flag) {
         client.getIrcEventBus().post(new UserUpdateEvent(userEntity));
      }

      client.getIrcEventBus().post(new UserJoinEvent(userEntity));
   }
}
