package wtf.novoline.script.packet;

import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C03PacketPlayer;
import wtf.novoline.event.ScriptApi;

public class PlayerLookWrapper implements ScriptPacket {
   private C03PacketPlayer.C05PacketPlayerLook c05PacketPlayerLook;

   @ScriptApi
   public float getPitch() {
      return this.c05PacketPlayerLook.getPitch();
   }

   public PlayerLookWrapper(C03PacketPlayer.C05PacketPlayerLook c05PacketPlayerLook) {
      this.c05PacketPlayerLook = c05PacketPlayerLook;
   }

   @ScriptApi
   public float getYaw() {
      return this.c05PacketPlayerLook.getYaw();
   }

   @ScriptApi
   public boolean isOnGround() {
      return this.c05PacketPlayerLook.isOnGround();
   }

   @ScriptApi
   @Override
   public String getName() {
      return "0x05";
   }

   @ScriptApi
   public void setPitch(float f) {
      this.c05PacketPlayerLook.setPitch(f);
   }

   @ScriptApi
   @Override
   public Packet getPacket() {
      return this.c05PacketPlayerLook;
   }

   @ScriptApi
   public void setYaw(float f) {
      this.c05PacketPlayerLook.setYaw(f);
   }

   @ScriptApi
   public void setOnGround(boolean flag) {
      this.c05PacketPlayerLook.setOnGround(flag);
   }
}
