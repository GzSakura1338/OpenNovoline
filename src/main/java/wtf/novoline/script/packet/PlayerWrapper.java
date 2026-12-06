package wtf.novoline.script.packet;

import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C03PacketPlayer;
import wtf.novoline.event.ScriptApi;

public class PlayerWrapper implements ScriptPacket {
   public C03PacketPlayer c03PacketPlayer;

   @ScriptApi
   public void setOnGround(boolean flag) {
      this.c03PacketPlayer.setOnGround(flag);
   }

   @ScriptApi
   @Override
   public Packet getPacket() {
      return this.c03PacketPlayer;
   }

   @ScriptApi
   public boolean isOnGround() {
      return this.c03PacketPlayer.isOnGround();
   }

   public PlayerWrapper(C03PacketPlayer c03PacketPlayer) {
      this.c03PacketPlayer = c03PacketPlayer;
   }

   @ScriptApi
   @Override
   public String getName() {
      return "0x03";
   }
}
