package net.skidunion;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.HashMap;
import java.util.Map;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;

@Metadata(
   mv = {1, 1, 16},
   bv = {1, 0, 3},
   k = 1,
   d1 = "\u0000.\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0010\b\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\bÀ\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0016\u0010\b\u001a\u00020\t2\u0006\u0010\n\u001a\u00020\u000b2\u0006\u0010\f\u001a\u00020\rR*\u0010\u0003\u001a\u001e\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\u00060\u0004j\u000e\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\u0006`\u0007X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\n",
   d2 = {
         "Lnet/skidunion/O;",
         "",
         "()V",
         "b",
         "Ljava/util/HashMap;",
         "",
         "Lnet/skidunion/g;",
         "Lkotlin/collections/HashMap;",
         "a",
         "",
         "client",
         "Lnet/skidunion/S;",
         "message",
         ""
   }
)
public final class Helper3 {
   public static final Helper3 HELPER3;
   private static final HashMap<Integer, Packet> MAP = new HashMap();

   static {
      Helper3 helper3 = new Helper3();
      HELPER3 = helper3;
      ((Map)MAP).put(1, HandshakePacket.BASE_SUB6);
      ((Map)MAP).put(2, LoginSuccessPacket.BASE_SUB7);
      ((Map)MAP).put(3, UserJoinPacket.LOGGER_HOLDER_SUB5);
      ((Map)MAP).put(4, UserListPacket.BASE_SUB);
      ((Map)MAP).put(6, UserLeavePacket.LOGGER_HOLDER_SUB6);
      ((Map)MAP).put(7, ChatPacket.LOGGER_HOLDER_SUB2);
      ((Map)MAP).put(8, ServerMessagePacket.LOGGER_HOLDER_SUB4);
      ((Map)MAP).put(9, ConfigPacket.BASE_SUB4);
      ((Map)MAP).put(10, ConfigDataPacket.BASE_SUB3);
      ((Map)MAP).put(11, Opcode11Packet.BASE_SUB2);
      ((Map)MAP).put(12, PrivateMessagePacket.LOGGER_HOLDER_SUB3);
      ((Map)MAP).put(13, ConfigListPacket.BASE_SUB5);
   }

   private Helper3() {
   }

   public final void handleIrcClient(@NotNull IrcClient client, @NotNull String message) {
      Intrinsics.checkParameterIsNotNull(client, "client");
      Intrinsics.checkParameterIsNotNull(message, "message");
      JsonElement jsonElement = new JsonParser().parse(message);
      Intrinsics.checkExpressionValueIsNotNull(jsonElement, "JsonParser().parse(message)");
      JsonObject asJsonObject = jsonElement.getAsJsonObject();
      boolean flag = false;
      JsonElement jsonElement2 = asJsonObject.get("opcode");
      Intrinsics.checkExpressionValueIsNotNull(jsonElement2, "messageJson[\"opcode\"]");
      int asInt = jsonElement2.getAsInt();
      Packet packet = (Packet)MAP.get(asInt);
      if (packet != null) {
         Packet packet2 = packet;
         if (asJsonObject.has("ts")) {
            jsonElement = asJsonObject.get("ts");
            Intrinsics.checkExpressionValueIsNotNull(jsonElement, "messageJson[\"ts\"]");
            packet2.setTimestamp(jsonElement.getAsLong());
         }

         Intrinsics.checkExpressionValueIsNotNull(asJsonObject, "messageJson");
         packet2.handle(client, asJsonObject);
      }
   }
}
