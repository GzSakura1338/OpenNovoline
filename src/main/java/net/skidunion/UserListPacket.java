package net.skidunion;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Map;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;

@Metadata(
   mv = {1, 1, 16},
   bv = {1, 0, 3},
   k = 1,
   d1 = "\u0000\u001c\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\bÆ\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0018\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\bH\u0016¨\u0006\u0005",
   d2 = {"Lnet/skidunion/A;", "Lnet/skidunion/g;", "()V", "a", "", "client", "Lnet/skidunion/S;", "args", "Lcom/google/gson/JsonObject;"}
)
public final class UserListPacket extends Packet {
   public static final UserListPacket BASE_SUB;

   static {
      UserListPacket userListPacket = new UserListPacket();
      BASE_SUB = userListPacket;
   }

   @Override
   public void handle(@NotNull IrcClient client, @NotNull JsonObject args) {
      Intrinsics.checkParameterIsNotNull(client, "client");
      Intrinsics.checkParameterIsNotNull(args, "args");
      JsonElement jsonElement = args.get("users");
      Intrinsics.checkExpressionValueIsNotNull(jsonElement, "args[\"users\"]");
      JsonArray asJsonArray = jsonElement.getAsJsonArray();
      Intrinsics.checkExpressionValueIsNotNull(asJsonArray, "users");

      for (Object object : asJsonArray) {
         JsonElement jsonElement2 = (JsonElement)object;
         UserEntity userEntity = BASE_SUB.getGson().fromJson(jsonElement2, UserEntity.class);
         Map map = (Map)client.getIrcState().getConcurrentHashMap2();
         String username = userEntity.getUsername();
         Intrinsics.checkExpressionValueIsNotNull(userEntity, "user");
         map.put(username, userEntity);
      }
   }

   private UserListPacket() {
      super(4, null, null);
   }
}
