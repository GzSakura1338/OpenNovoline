package wtf.novoline.script.packet;

import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C03PacketPlayer;
import wtf.novoline.event.ScriptApi;

public class PlayerPosLookWrapper implements ScriptPacket {
   private C03PacketPlayer.C06PacketPlayerPosLook c06PacketPlayerPosLook;

   @ScriptApi
   public double getZ() {
      return this.c06PacketPlayerPosLook.getPositionZ();
   }

   @ScriptApi
   public double getX() {
      return this.c06PacketPlayerPosLook.getPositionX();
   }

   public PlayerPosLookWrapper(C03PacketPlayer.C06PacketPlayerPosLook c06PacketPlayerPosLook) {
      this.c06PacketPlayerPosLook = c06PacketPlayerPosLook;
   }

   @ScriptApi
   public float getYaw() {
      return this.c06PacketPlayerPosLook.getYaw();
   }

   @ScriptApi
   public void setX(double d) {
      this.c06PacketPlayerPosLook.setX(d);
   }

   @ScriptApi
   public void setZ(double d) {
      this.c06PacketPlayerPosLook.setZ(d);
   }

   @ScriptApi
   public boolean isOnGround() {
      return this.c06PacketPlayerPosLook.isOnGround();
   }

   @ScriptApi
   @Override
   public String getName() {
      return "0x06";
   }

   @ScriptApi
   public void setY(double d) {
      this.c06PacketPlayerPosLook.setY(d);
   }

   @ScriptApi
   public double getY() {
      return this.c06PacketPlayerPosLook.getPositionY();
   }

   @ScriptApi
   public float getPitch() {
      return this.c06PacketPlayerPosLook.getPitch();
   }

   @ScriptApi
   public void setYaw(float f) {
      this.c06PacketPlayerPosLook.setYaw(f);
   }

   @ScriptApi
   @Override
   public Packet getPacket() {
      return this.c06PacketPlayerPosLook;
   }

   @ScriptApi
   public void setOnGround(boolean flag) {
      this.c06PacketPlayerPosLook.setOnGround(flag);
   }

   @ScriptApi
   public void setPitch(float f) {
      this.c06PacketPlayerPosLook.setPitch(f);
   }
}
