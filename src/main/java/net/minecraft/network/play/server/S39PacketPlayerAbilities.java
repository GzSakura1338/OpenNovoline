package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.entity.player.PlayerCapabilities;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;

public class S39PacketPlayerAbilities implements Packet<INetHandlerPlayClient> {
   private boolean creativeMode;
   private float flySpeed;
   private boolean invulnerable;
   private boolean allowFlying;
   private float walkSpeed;
   private boolean flying;

   public boolean isFlying() {
      return this.flying;
   }

   public boolean isCreativeMode() {
      return this.creativeMode;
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

   public void setInvulnerable(boolean flag) {
      this.invulnerable = flag;
   }

   public S39PacketPlayerAbilities(PlayerCapabilities playerCapabilities) {
      this.setInvulnerable(playerCapabilities.isDisableDamage());
      this.setFlying(playerCapabilities.isFlying());
      this.setAllowFlying(playerCapabilities.isAllowFlying());
      this.setCreativeMode(playerCapabilities.isCreativeMode());
      this.setFlySpeed(playerCapabilities.getFlySpeed());
      this.setWalkSpeed(playerCapabilities.getWalkSpeed());
   }

   public boolean isAllowFlying() {
      return this.allowFlying;
   }

   public void setFlySpeed(float f) {
      this.flySpeed = f;
   }

   public void setCreativeMode(boolean flag) {
      this.creativeMode = flag;
   }

   public float getFlySpeed() {
      return this.flySpeed;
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

   public S39PacketPlayerAbilities(float f, float f2, boolean flag, boolean flag2, boolean flag3, boolean flag4) {
      this.setFlying(flag);
      this.setAllowFlying(flag2);
      this.setCreativeMode(flag3);
      this.setInvulnerable(flag4);
      this.setFlySpeed(f);
      this.setWalkSpeed(f2);
   }

   public S39PacketPlayerAbilities() {
   }

   public void setFlying(boolean flag) {
      this.flying = flag;
   }

   public void setWalkSpeed(float f) {
      this.walkSpeed = f;
   }

   public boolean isInvulnerable() {
      return this.invulnerable;
   }

   public float getWalkSpeed() {
      return this.walkSpeed;
   }

   public void setAllowFlying(boolean flag) {
      this.allowFlying = flag;
   }

   public void processPacket(INetHandlerPlayClient iNetHandlerPlayClient) {
      iNetHandlerPlayClient.handlePlayerAbilities(this);
   }
}
