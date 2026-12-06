package wtf.novoline.script.packet;

import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C02PacketUseEntity;
import wtf.novoline.event.ScriptApi;

public class UseEntityWrapper implements ScriptPacket {
   private C02PacketUseEntity c02PacketUseEntity;

   @ScriptApi
   public C02PacketUseEntity.Action getAction() {
      return this.c02PacketUseEntity.getAction();
   }

   public UseEntityWrapper(C02PacketUseEntity c02PacketUseEntity) {
      this.c02PacketUseEntity = c02PacketUseEntity;
   }

   @ScriptApi
   @Override
   public Packet getPacket() {
      return this.c02PacketUseEntity;
   }

   @ScriptApi
   @Override
   public String getName() {
      return "0x02";
   }
}
