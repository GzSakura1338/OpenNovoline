package wtf.novoline.script.packet;

import net.minecraft.network.Packet;
import wtf.novoline.event.ScriptApi;

public interface ScriptPacket<T> {
   @ScriptApi
   String getName();

   @ScriptApi
   Packet getPacket();
}
