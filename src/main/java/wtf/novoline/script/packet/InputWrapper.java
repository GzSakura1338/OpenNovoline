package wtf.novoline.script.packet;

import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C0CPacketInput;
import wtf.novoline.event.ScriptApi;

public class InputWrapper implements ScriptPacket {
   private C0CPacketInput c0CPacketInput;

   @ScriptApi
   public void setSneaking(boolean flag) {
      this.c0CPacketInput.setSneaking(flag);
   }

   @ScriptApi
   public void setStrafeSpeed(float f) {
      this.c0CPacketInput.setStrafeSpeed(f);
   }

   @ScriptApi
   public boolean isSneaking() {
      return this.c0CPacketInput.isSneaking();
   }

   @ScriptApi
   @Override
   public String getName() {
      return "0x0C";
   }

   @ScriptApi
   public float getForwardSpeed() {
      return this.c0CPacketInput.getForwardSpeed();
   }

   @ScriptApi
   public void setForwardSpeed(float f) {
      this.c0CPacketInput.setForwardSpeed(f);
   }

   @ScriptApi
   public boolean isJumping() {
      return this.c0CPacketInput.isJumping();
   }

   public InputWrapper(C0CPacketInput c0CPacketInput) {
      this.c0CPacketInput = c0CPacketInput;
   }

   @ScriptApi
   @Override
   public Packet getPacket() {
      return this.c0CPacketInput;
   }

   @ScriptApi
   public float getStrafeSpeed() {
      return this.c0CPacketInput.getStrafeSpeed();
   }

   @ScriptApi
   public void setJumping(boolean flag) {
      this.c0CPacketInput.setJumping(flag);
   }
}
