package net.skidunion;

import com.google.gson.JsonObject;
import java.util.Arrays;
import java.util.Map;
import java.util.Map.Entry;
import kotlin.Metadata;
import kotlin.Pair;
import kotlin.collections.MapsKt;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;

@Metadata(
   mv = {1, 1, 16},
   bv = {1, 0, 3},
   k = 1,
   d1 = "\u00004\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\u0011\n\u0002\u0018\u0002\n\u0002\u0010\u000e\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0010$\n\u0002\b\u0002\b\u0016\u0018\u00002\u00020\u0001B\u000f\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004B5\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u001c\u0010\u0005\u001a\u0018\u0012\u0014\b\u0001\u0012\u0010\u0012\u0004\u0012\u00020\b\u0012\u0006\u0012\u0004\u0018\u00010\t0\u00070\u0006\u0012\u0006\u0010\n\u001a\u00020\u000b¢\u0006\u0002\u0010\fB-\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u001c\u0010\u0005\u001a\u0018\u0012\u0014\b\u0001\u0012\u0010\u0012\u0004\u0012\u00020\b\u0012\u0006\u0012\u0004\u0018\u00010\t0\u00070\u0006¢\u0006\u0002\u0010\rB-\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0014\u0010\u000e\u001a\u0010\u0012\u0004\u0012\u00020\b\u0012\u0006\u0012\u0004\u0018\u00010\t0\u0007\u0012\u0006\u0010\n\u001a\u00020\u000b¢\u0006\u0002\u0010\u000fB%\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0014\u0010\u000e\u001a\u0010\u0012\u0004\u0012\u00020\b\u0012\u0006\u0012\u0004\u0018\u00010\t0\u0007¢\u0006\u0002\u0010\u0010B\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\n\u001a\u00020\u000b¢\u0006\u0002\u0010\u0011J\b\u0010\u0013\u001a\u00020\bH\u0016R\u001e\u0010\u0005\u001a\u0012\u0012\u0004\u0012\u00020\b\u0012\u0006\u0012\u0004\u0018\u00010\t\u0018\u00010\u0012X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u0014",
   d2 = {
         "Lnet/skidunion/h;",
         "Lnet/skidunion/g;",
         "opcode",
         "",
         "(I)V",
         "g",
         "",
         "Lkotlin/Pair;",
         "",
         "",
         "packetType",
         "Lnet/skidunion/a_;",
         "(I[Lkotlin/Pair;Lnet/skidunion/a_;)V",
         "(I[Lkotlin/Pair;)V",
         "arg",
         "(ILkotlin/Pair;Lnet/skidunion/a_;)V",
         "(ILkotlin/Pair;)V",
         "(ILnet/skidunion/a_;)V",
         "",
         "toString",
         "client"
   }
)
public class OutgoingPacket extends Packet {
   private Map<String, ? extends Object> args;

   public OutgoingPacket(int opcode, @NotNull PacketType type) {
      super(opcode, type);
      Intrinsics.checkParameterIsNotNull(type, "packetType");
   }

   public OutgoingPacket(int opcode, @NotNull Pair<String, ? extends Object> arg, @NotNull PacketType type) {
      this(opcode, type);
      Intrinsics.checkParameterIsNotNull(arg, "arg");
      Intrinsics.checkParameterIsNotNull(type, "packetType");
      this.args = MapsKt.mapOf(arg);
   }

   public OutgoingPacket(int opcode, @NotNull Pair<String, ? extends Object>[] args) {
      this(opcode, args, PacketType.PLAY);
      Intrinsics.checkParameterIsNotNull(args, "args");
   }

   public OutgoingPacket(int opcode, @NotNull Pair<String, ? extends Object>[] args, @NotNull PacketType type) {
      this(opcode, type);
      Intrinsics.checkParameterIsNotNull(args, "args");
      Intrinsics.checkParameterIsNotNull(type, "packetType");
      this.args = MapsKt.mapOf((Pair<? extends String, ? extends Object>[])Arrays.copyOf(args, args.length));
   }

   public OutgoingPacket(int opcode) {
      this(opcode, PacketType.PLAY);
   }

   @NotNull
   public String toString() {
      JsonObject jsonObject = new JsonObject();
      boolean flag = false;
      Long timestamp = this.getTimestamp();
      if (timestamp != null) {
         Long longValue = timestamp;
         long l = ((Number)longValue).longValue();
         jsonObject.addProperty("ts", (Number)l);
      }

      jsonObject.addProperty("opcode", (Number)this.getOpcode());
      if (this.args != null) {
         Map map = this.args;

         for (Entry entry : (Iterable<Entry>) (map.entrySet())) {
            String string = (String)entry.getKey();
            Object object = entry.getValue();
            jsonObject.add(string, this.getGson().toJsonTree(object));
         }
      }

      String string2 = this.getGson().toJson(jsonObject);
      Intrinsics.checkExpressionValueIsNotNull(string2, "gson.toJson(jsonObject)");
      return string2;
   }

   public OutgoingPacket(int opcode, @NotNull Pair<String, ? extends Object> arg) {
      this(opcode, arg, PacketType.PLAY);
      Intrinsics.checkParameterIsNotNull(arg, "arg");
   }
}
