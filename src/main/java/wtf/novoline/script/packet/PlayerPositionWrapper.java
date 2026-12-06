package wtf.novoline.script.packet;

import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C03PacketPlayer;
import wtf.novoline.event.ScriptApi;

public class PlayerPositionWrapper implements ScriptPacket {
   private C03PacketPlayer.C04PacketPlayerPosition c04PacketPlayerPosition;

   @ScriptApi
   public void setOnGround(boolean flag) {
      this.c04PacketPlayerPosition.setOnGround(flag);
   }

   @ScriptApi
   @Override
   public String getName() {
      return "0x04";
   }

   @ScriptApi
   public double getY() {
      return this.c04PacketPlayerPosition.getPositionY();
   }

   @ScriptApi
   public boolean isOnGround() {
      return this.c04PacketPlayerPosition.isOnGround();
   }

   @ScriptApi
   public double getX() {
      return this.c04PacketPlayerPosition.getPositionX();
   }

   @ScriptApi
   @Override
   public Packet getPacket() {
      return this.c04PacketPlayerPosition;
   }

   @ScriptApi
   public double getZ() {
      return this.c04PacketPlayerPosition.getPositionZ();
   }

   @ScriptApi
   public void setZ(double d) {
      this.c04PacketPlayerPosition.setZ(d);
   }

   @ScriptApi
   public void setX(double d) {
      this.c04PacketPlayerPosition.setX(d);
   }

   @ScriptApi
   public void setY(double d) {
      this.c04PacketPlayerPosition.setY(d);
   }

   public PlayerPositionWrapper(C03PacketPlayer.C04PacketPlayerPosition c04PacketPlayerPosition) {
      this.c04PacketPlayerPosition = c04PacketPlayerPosition;
   }
}
