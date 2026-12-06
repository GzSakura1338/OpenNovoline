package net.skidunion;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Metadata(
   mv = {1, 1, 16},
   bv = {1, 0, 3},
   k = 1,
   d1 = "\u0000@\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0007\n\u0002\u0010\t\n\u0002\b\n\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\b&\u0018\u00002\u00020\u0001B\u0017\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\b\b\u0002\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006J\u0018\u0010\u001e\u001a\u00020\u001f2\u0006\u0010 \u001a\u00020!2\u0006\u0010\"\u001a\u00020#H\u0016R\u0014\u0010\u0007\u001a\u00020\bX\u0084\u0004¢\u0006\b\n\u0000\u001a\u0004\b\t\u0010\nR\u0014\u0010\u000b\u001a\u00020\fX\u0084\u0004¢\u0006\b\n\u0000\u001a\u0004\b\r\u0010\u000eR\u001a\u0010\u0002\u001a\u00020\u0003X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u000f\u0010\u0010\"\u0004\b\u0011\u0010\u0012R\u001e\u0010\u0013\u001a\u0004\u0018\u00010\u0014X\u0086\u000e¢\u0006\u0010\n\u0002\u0010\u0019\u001a\u0004\b\u0015\u0010\u0016\"\u0004\b\u0017\u0010\u0018R\u001a\u0010\u0004\u001a\u00020\u0005X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u001a\u0010\u001b\"\u0004\b\u001c\u0010\u001d¨\u0006 ",
   d2 = {
         "Lnet/skidunion/g;",
         "",
         "e",
         "",
         "f",
         "Lnet/skidunion/a_;",
         "(ILnet/skidunion/a_;)V",
         "c",
         "Lcom/google/gson/Gson;",
         "e",
         "()Lcom/google/gson/Gson;",
         "d",
         "Lorg/apache/logging/log4j/Logger;",
         "a",
         "()Lorg/apache/logging/log4j/Logger;",
         "f",
         "()I",
         "c",
         "(I)V",
         "a",
         "",
         "g",
         "()Ljava/lang/Long;",
         "a",
         "(Ljava/lang/Long;)V",
         "Ljava/lang/Long;",
         "c",
         "()Lnet/skidunion/a_;",
         "a",
         "(Lnet/skidunion/a_;)V",
         "a",
         "",
         "client",
         "Lnet/skidunion/S;",
         "args",
         "Lcom/google/gson/JsonObject;"
   }
)
public abstract class Packet {
   private int opcode;
   @NotNull
   private final Logger logger;
   @NotNull
   private final Gson gson;
   @Nullable
   private Long timestamp;
   @NotNull
   private PacketType type;

   public final int getOpcode() {
      return this.opcode;
   }

   public Packet(int opcode, PacketType packetType, DefaultConstructorMarker defaultConstructorMarker) {

      this(opcode, PacketType.SERVERBOUND);
   }

   @NotNull
   public final PacketType getType() {
      return this.type;
   }

   public final void setType(@NotNull PacketType packetType) {
      Intrinsics.checkParameterIsNotNull(packetType, "<set-?>");
      this.type = packetType;
   }

   @NotNull
   public final Logger getLogger() {
      return this.logger;
   }

   public final void setOpcode(int n) {
      this.opcode = n;
   }

   @NotNull
   public final Gson getGson() {
      return this.gson;
   }

   public final void setTimestamp(@Nullable Long longValue) {
      this.timestamp = longValue;
   }

   public void handle(@NotNull IrcClient client, @NotNull JsonObject args) {
      Intrinsics.checkParameterIsNotNull(client, "client");
      Intrinsics.checkParameterIsNotNull(args, "args");
   }

   @Nullable
   public final Long getTimestamp() {
      return this.timestamp;
   }

   public Packet(int opcode, @NotNull PacketType type) {
      super();
      Intrinsics.checkParameterIsNotNull(type, "type");
      this.opcode = opcode;
      this.type = type;
      Logger logger = LogManager.getLogger(this.getClass());
      Intrinsics.checkExpressionValueIsNotNull(logger, "LogManager.getLogger(javaClass)");
      this.logger = logger;
      this.gson = new Gson();
   }
}
