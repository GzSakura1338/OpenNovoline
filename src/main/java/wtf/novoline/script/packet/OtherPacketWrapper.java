package wtf.novoline.script.packet;

import net.minecraft.network.Packet;
import wtf.novoline.event.ScriptPacketEvent;

public class OtherPacketWrapper implements ScriptPacket<Object> {
   public final ScriptPacketEvent scriptPacketEvent;

   public OtherPacketWrapper(ScriptPacketEvent scriptPacketEvent) {
      this.scriptPacketEvent = scriptPacketEvent;
   }

   @Override
   public Packet getPacket() {
      return ScriptPacketEvent.packetOf(this.scriptPacketEvent);
   }

   @Override
   public String getName() {
      return "NOT_HANDLED";
   }
}
