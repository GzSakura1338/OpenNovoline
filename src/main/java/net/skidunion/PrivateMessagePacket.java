package net.skidunion;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;

@Metadata(
   mv = {1, 1, 16},
   bv = {1, 0, 3},
   k = 1,
   d1 = "\u0000\u001c\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\bÆ\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0018\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\bH\u0016¨\u0006\u0005",
   d2 = {"Lnet/skidunion/w;", "Lnet/skidunion/g;", "()V", "a", "", "client", "Lnet/skidunion/S;", "args", "Lcom/google/gson/JsonObject;"}
)
public final class PrivateMessagePacket extends Packet {
   public static final PrivateMessagePacket LOGGER_HOLDER_SUB3;

   private PrivateMessagePacket() {
      super(12, null, null);
   }

   @Override
   public void handle(@NotNull IrcClient client, @NotNull JsonObject args) {
      Intrinsics.checkParameterIsNotNull(client, "client");
      Intrinsics.checkParameterIsNotNull(args, "args");
      JsonElement jsonElement = args.get("from");
      Intrinsics.checkExpressionValueIsNotNull(jsonElement, "args[\"from\"]");
      String asString = jsonElement.getAsString();
      jsonElement = args.get("message");
      Intrinsics.checkExpressionValueIsNotNull(jsonElement, "args[\"message\"]");
      String string = jsonElement.getAsString();
      IrcEventBus ircEventBus = client.getIrcEventBus();
      Intrinsics.checkExpressionValueIsNotNull(asString, "from");
      Intrinsics.checkExpressionValueIsNotNull(string, "message");
      ircEventBus.post(new PrivateMessageEvent(new ChatEntity(asString, string, client)));
   }

   static {
      PrivateMessagePacket privateMessagePacket = new PrivateMessagePacket();
      LOGGER_HOLDER_SUB3 = privateMessagePacket;
   }
}
