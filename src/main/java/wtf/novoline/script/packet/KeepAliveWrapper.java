package wtf.novoline.script.packet;

import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C00PacketKeepAlive;
import wtf.novoline.event.ScriptApi;

public class KeepAliveWrapper implements ScriptPacket {
   private C00PacketKeepAlive c00PacketKeepAlive;

   public KeepAliveWrapper(C00PacketKeepAlive c00PacketKeepAlive) {
      this.c00PacketKeepAlive = c00PacketKeepAlive;
   }

   @ScriptApi
   public int getKey() {
      return this.c00PacketKeepAlive.getKey();
   }

   @ScriptApi
   public void setKey(int n) {
      this.c00PacketKeepAlive.setKey(n);
   }

   @ScriptApi
   @Override
   public String getName() {
      return "0x00";
   }

   @ScriptApi
   @Override
   public Packet getPacket() {
      return this.c00PacketKeepAlive;
   }
}
