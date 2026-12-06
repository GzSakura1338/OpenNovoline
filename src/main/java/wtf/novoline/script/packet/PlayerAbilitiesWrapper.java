package wtf.novoline.script.packet;

import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C13PacketPlayerAbilities;
import wtf.novoline.event.ScriptApi;

public class PlayerAbilitiesWrapper implements ScriptPacket {
   private C13PacketPlayerAbilities c13PacketPlayerAbilities;

   @ScriptApi
   public void setFlySpeed(float f) {
      this.c13PacketPlayerAbilities.setFlySpeed(f);
   }

   @ScriptApi
   @Override
   public String getName() {
      return "0x13";
   }

   @ScriptApi
   public void setAllowFlying(boolean flag) {
      this.c13PacketPlayerAbilities.setAllowFlying(flag);
   }

   @ScriptApi
   @Override
   public Packet getPacket() {
      return this.c13PacketPlayerAbilities;
   }

   @ScriptApi
   public void setWalkSpeed(float f) {
      this.c13PacketPlayerAbilities.setWalkSpeed(f);
   }

   public PlayerAbilitiesWrapper(C13PacketPlayerAbilities c13PacketPlayerAbilities) {
      this.c13PacketPlayerAbilities = c13PacketPlayerAbilities;
   }

   @ScriptApi
   public void setCreativeMode(boolean flag) {
      this.c13PacketPlayerAbilities.setCreativeMode(flag);
   }

   @ScriptApi
   public void setInvurnerable(boolean flag) {
      this.c13PacketPlayerAbilities.setInvulnerable(flag);
   }

   @ScriptApi
   public void setFlying(boolean flag) {
      this.c13PacketPlayerAbilities.setFlying(flag);
   }
}
