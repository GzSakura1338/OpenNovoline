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
   d2 = {"Lnet/skidunion/F;", "Lnet/skidunion/g;", "()V", "a", "", "client", "Lnet/skidunion/S;", "args", "Lcom/google/gson/JsonObject;"}
)
public final class HandshakePacket extends Packet {
   public static final HandshakePacket BASE_SUB6;

   static {
      HandshakePacket handshakePacket = new HandshakePacket();
      BASE_SUB6 = handshakePacket;
   }

   @Override
   public void handle(@NotNull IrcClient client, @NotNull JsonObject args) {
      Intrinsics.checkParameterIsNotNull(client, "client");
      Intrinsics.checkParameterIsNotNull(args, "args");
      JsonElement jsonElement = args.get("key");
      Intrinsics.checkExpressionValueIsNotNull(jsonElement, "args[\"key\"]");
      String asString = jsonElement.getAsString();
      String string = Helper11.HELPER11.getText();
      RsaCipherCompanion helper8 = RsaCipher.rsaCipherCompanion;
      Intrinsics.checkExpressionValueIsNotNull(asString, "publicKey");
      RsaCipher decoderHolder = new RsaCipher(helper8.publicKeyFromBase64(asString));
      client.setOutgoingPacket(new AuthPacket(decoderHolder.encrypt(string), decoderHolder.encrypt(client.getText2())));
      client.setConnectionState(ConnectionState.LOGIN_SENT);
      client.setStringCipher(new AesHmacCipher(string));
   }

   private HandshakePacket() {
      super(1, null, null);
   }
}
