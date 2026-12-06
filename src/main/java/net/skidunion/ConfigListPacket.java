package net.skidunion;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.List;
import kotlin.Metadata;
import kotlin.collections.ArraysKt;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;

@Metadata(
   mv = {1, 1, 16},
   bv = {1, 0, 3},
   k = 1,
   d1 = "\u0000\u001c\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\bÆ\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0018\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\bH\u0016¨\u0006\u0005",
   d2 = {"Lnet/skidunion/E;", "Lnet/skidunion/g;", "()V", "a", "", "client", "Lnet/skidunion/S;", "args", "Lcom/google/gson/JsonObject;"}
)
public final class ConfigListPacket extends Packet {
   public static final ConfigListPacket BASE_SUB5;

   @Override
   public void handle(@NotNull IrcClient client, @NotNull JsonObject args) {
      Intrinsics.checkParameterIsNotNull(client, "client");
      Intrinsics.checkParameterIsNotNull(args, "args");
      Gson gson = this.getGson();
      JsonElement jsonElement = args.get("configs");
      Intrinsics.checkExpressionValueIsNotNull(jsonElement, "args[\"configs\"]");
      Object object = gson.fromJson(jsonElement.getAsJsonArray(), ConfigEntity[].class);
      Intrinsics.checkExpressionValueIsNotNull(object, "gson.fromJson(args[\"conf…onfigEntity>::class.java)");
      List list = ArraysKt.toMutableList((Object[])object);
      client.getIrcEventBus().post(new ConfigListEvent(list));
   }

   static {
      ConfigListPacket configListPacket = new ConfigListPacket();
      BASE_SUB5 = configListPacket;
   }

   private ConfigListPacket() {
      super(13, null, null);
   }
}
