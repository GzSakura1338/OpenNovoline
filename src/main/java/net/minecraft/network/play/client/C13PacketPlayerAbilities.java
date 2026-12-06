package net.minecraft.network.play.client;

import java.io.IOException;
import net.minecraft.entity.player.PlayerCapabilities;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayServer;
import net.minecraft.network.play.server.S39PacketPlayerAbilities;

public class C13PacketPlayerAbilities implements Packet<INetHandlerPlayServer> {
   private boolean creativeMode;
   private boolean invulnerable;
   private float flySpeed;
   private float walkSpeed;
   private boolean flying;
   private boolean allowFlying;

   public void setInvulnerable(boolean flag) {
      this.invulnerable = flag;
   }

   public boolean isAllowFlying() {
      return this.allowFlying;
   }

   public void processPacket(INetHandlerPlayServer iNetHandlerPlayServer) {
      iNetHandlerPlayServer.processPlayerAbilities(this);
   }

   public void setWalkSpeed(float f) {
      this.walkSpeed = f;
   }

   public boolean isFlying() {
      return this.flying;
   }

   public boolean isCreativeMode() {
      return this.creativeMode;
   }

   public float getWalkSpeed() {
      return this.walkSpeed;
   }

   public boolean isInvulnerable() {
      return this.invulnerable;
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      byte b = packetBuffer.readByte();
      this.setInvulnerable((b & 1) > 0);
      this.setFlying((b & 2) > 0);
      this.setAllowFlying((b & 4) > 0);
      this.setCreativeMode((b & 8) > 0);
      this.setFlySpeed(packetBuffer.readFloat());
      this.setWalkSpeed(packetBuffer.readFloat());
   }

   public C13PacketPlayerAbilities(S39PacketPlayerAbilities s39PacketPlayerAbilities) {
      this.setInvulnerable(s39PacketPlayerAbilities.isInvulnerable());
      this.setFlying(s39PacketPlayerAbilities.isFlying());
      this.setAllowFlying(s39PacketPlayerAbilities.isAllowFlying());
      this.setCreativeMode(s39PacketPlayerAbilities.isCreativeMode());
      this.setFlySpeed(s39PacketPlayerAbilities.getFlySpeed());
      this.setWalkSpeed(s39PacketPlayerAbilities.getWalkSpeed());
   }

   public void setCreativeMode(boolean flag) {
      this.creativeMode = flag;
   }

   public C13PacketPlayerAbilities() {
   }

   public void setAllowFlying(boolean flag) {
      this.allowFlying = flag;
   }

   public C13PacketPlayerAbilities(float f, float f2, boolean flag, boolean flag2, boolean flag3, boolean flag4) {
      this.setFlying(flag);
      this.setAllowFlying(flag2);
      this.setCreativeMode(flag3);
      this.setInvulnerable(flag4);
      this.setFlySpeed(f);
      this.setWalkSpeed(f2);
   }

   public void setFlying(boolean flag) {
      this.flying = flag;
   }

   public void setFlySpeed(float f) {
      this.flySpeed = f;
   }

   public C13PacketPlayerAbilities(PlayerCapabilities playerCapabilities) {
      this.setInvulnerable(playerCapabilities.isDisableDamage());
      this.setFlying(playerCapabilities.isFlying());
      this.setAllowFlying(playerCapabilities.isAllowFlying());
      this.setCreativeMode(playerCapabilities.isCreativeMode());
      this.setFlySpeed(playerCapabilities.getFlySpeed());
      this.setWalkSpeed(playerCapabilities.getWalkSpeed());
   }

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      int n = 0;
      if (this.isInvulnerable()) {
         n = (byte)(n | 1);
      }

      if (this.isFlying()) {
         n = (byte)(n | 2);
      }

      if (this.isAllowFlying()) {
         n = (byte)(n | 4);
      }

      if (this.isCreativeMode()) {
         n = (byte)(n | 8);
      }

      packetBuffer.writeByte(n);
      packetBuffer.writeFloat(this.flySpeed);
      packetBuffer.writeFloat(this.walkSpeed);
   }

   public float getFlySpeed() {
      return this.flySpeed;
   }
}
