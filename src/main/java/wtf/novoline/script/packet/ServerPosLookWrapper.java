package wtf.novoline.script.packet;

import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S08PacketPlayerPosLook;
import wtf.novoline.event.ScriptApi;

public class ServerPosLookWrapper implements ScriptPacket {
   private S08PacketPlayerPosLook s08PacketPlayerPosLook;

   @ScriptApi
   public void setPitch(float f) {
      this.s08PacketPlayerPosLook.setPitch(f);
   }

   @ScriptApi
   @Override
   public Packet getPacket() {
      return this.s08PacketPlayerPosLook;
   }

   @ScriptApi
   @Override
   public String getName() {
      return "S0x08";
   }

   public ServerPosLookWrapper(S08PacketPlayerPosLook s08PacketPlayerPosLook) {
      this.s08PacketPlayerPosLook = s08PacketPlayerPosLook;
   }

   @ScriptApi
   public void setYaw(float f) {
      this.s08PacketPlayerPosLook.setYaw(f);
   }
}
