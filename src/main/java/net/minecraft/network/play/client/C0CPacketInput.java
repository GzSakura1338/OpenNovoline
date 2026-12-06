package net.minecraft.network.play.client;

import java.io.IOException;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayServer;
import net.minecraft.util.MovementInput;

public class C0CPacketInput implements Packet<INetHandlerPlayServer> {
   private float strafeSpeed;
   private float forwardSpeed;
   private boolean jumping;
   private boolean sneaking;

   public void setSneaking(boolean flag) {
      this.sneaking = flag;
   }

   public C0CPacketInput(float strafeSpeed, float forwardSpeed, boolean jumping, boolean sneaking) {
      this.strafeSpeed = strafeSpeed;
      this.forwardSpeed = forwardSpeed;
      this.jumping = jumping;
      this.sneaking = sneaking;
   }

   public boolean isJumping() {
      return this.jumping;
   }

   public void setForwardSpeed(float f) {
      this.forwardSpeed = f;
   }

   public void setStrafeSpeed(float f) {
      this.strafeSpeed = f;
   }

   public float getStrafeSpeed() {
      return this.strafeSpeed;
   }

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.writeFloat(this.strafeSpeed);
      packetBuffer.writeFloat(this.forwardSpeed);
      int n = 0;
      if (this.jumping) {
         n = (byte)(n | 1);
      }

      if (this.sneaking) {
         n = (byte)(n | 2);
      }

      packetBuffer.writeByte(n);
   }

   public C0CPacketInput() {
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.strafeSpeed = packetBuffer.readFloat();
      this.forwardSpeed = packetBuffer.readFloat();
      byte b = packetBuffer.readByte();
      this.jumping = (b & 1) > 0;
      this.sneaking = (b & 2) > 0;
   }

   public void setJumping(boolean flag) {
      this.jumping = flag;
   }

   public boolean isSneaking() {
      return this.sneaking;
   }

   public float getForwardSpeed() {
      return this.forwardSpeed;
   }

   public C0CPacketInput(MovementInput movementInput) {
      this.strafeSpeed = movementInput.getAmount2();
      this.forwardSpeed = movementInput.getAmount2();
      this.jumping = movementInput.isEnabled();
      this.sneaking = movementInput.isEnabled2();
   }

   public void processPacket(INetHandlerPlayServer iNetHandlerPlayServer) {
      iNetHandlerPlayServer.processInput(this);
   }
}
