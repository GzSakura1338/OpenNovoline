package wtf.novoline.script.packet;

import java.util.UUID;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C18PacketSpectate;
import wtf.novoline.event.ScriptApi;

public class SpectateWrapper implements ScriptPacket {
   private C18PacketSpectate c18PacketSpectate;

   public SpectateWrapper(C18PacketSpectate c18PacketSpectate) {
      this.c18PacketSpectate = c18PacketSpectate;
   }

   @ScriptApi
   @Override
   public String getName() {
      return "0x18";
   }

   @ScriptApi
   @Override
   public Packet getPacket() {
      return this.c18PacketSpectate;
   }

   @ScriptApi
   public void setID(UUID uuid) {
      this.c18PacketSpectate.setId(uuid);
   }

   @ScriptApi
   public UUID getID() {
      return this.c18PacketSpectate.getId();
   }
}
