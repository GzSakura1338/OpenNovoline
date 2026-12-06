package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.util.EnumParticleTypes;

public class S2APacketParticles implements Packet<INetHandlerPlayClient> {
   private int particleCount;
   private float xOffset;
   private EnumParticleTypes particleType;
   private float yOffset;
   private float particleSpeed;
   private int[] particleArguments;
   private float xCoord;
   private float zCoord;
   private float zOffset;
   private float yCoord;
   private boolean longDistance;

   public S2APacketParticles() {
   }

   public float getParticleSpeed() {
      return this.particleSpeed;
   }

   public double getZCoordinate() {
      return this.zCoord;
   }

   public double getXCoordinate() {
      return this.xCoord;
   }

   public float getZOffset() {
      return this.zOffset;
   }

   public float getYOffset() {
      return this.yOffset;
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.particleType = EnumParticleTypes.getParticleFromId(packetBuffer.readInt());
      if (this.particleType == null) {
         this.particleType = EnumParticleTypes.BARRIER;
      }

      this.longDistance = packetBuffer.readBoolean();
      this.xCoord = packetBuffer.readFloat();
      this.yCoord = packetBuffer.readFloat();
      this.zCoord = packetBuffer.readFloat();
      this.xOffset = packetBuffer.readFloat();
      this.yOffset = packetBuffer.readFloat();
      this.zOffset = packetBuffer.readFloat();
      this.particleSpeed = packetBuffer.readFloat();
      this.particleCount = packetBuffer.readInt();
      int argumentCount = this.particleType.getArgumentCount();
      this.particleArguments = new int[argumentCount];

      for (int i = 0; i < argumentCount; i++) {
         this.particleArguments[i] = packetBuffer.readVarIntFromBuffer();
      }
   }

   public int getParticleCount() {
      return this.particleCount;
   }

   public S2APacketParticles(
      EnumParticleTypes particleType, boolean longDistance, float xCoord, float yCoord, float zCoord, float xOffset, float yOffset, float zOffset, float particleSpeed, int particleCount, int... particleArguments
   ) {
      this.particleType = particleType;
      this.longDistance = longDistance;
      this.xCoord = xCoord;
      this.yCoord = yCoord;
      this.zCoord = zCoord;
      this.xOffset = xOffset;
      this.yOffset = yOffset;
      this.zOffset = zOffset;
      this.particleSpeed = particleSpeed;
      this.particleCount = particleCount;
      this.particleArguments = particleArguments;
   }

   public float getXOffset() {
      return this.xOffset;
   }

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.writeInt(this.particleType.getParticleID());
      packetBuffer.writeBoolean(this.longDistance);
      packetBuffer.writeFloat(this.xCoord);
      packetBuffer.writeFloat(this.yCoord);
      packetBuffer.writeFloat(this.zCoord);
      packetBuffer.writeFloat(this.xOffset);
      packetBuffer.writeFloat(this.yOffset);
      packetBuffer.writeFloat(this.zOffset);
      packetBuffer.writeFloat(this.particleSpeed);
      packetBuffer.writeInt(this.particleCount);
      int argumentCount = this.particleType.getArgumentCount();

      for (int i = 0; i < argumentCount; i++) {
         packetBuffer.computePacketBuffer(this.particleArguments[i]);
      }
   }

   public void processPacket(INetHandlerPlayClient iNetHandlerPlayClient) {
      iNetHandlerPlayClient.handleParticles(this);
   }

   public double getYCoordinate() {
      return this.yCoord;
   }

   public int[] getParticleArgs() {
      return this.particleArguments;
   }

   public EnumParticleTypes getParticleType() {
      return this.particleType;
   }

   public boolean isLongDistance() {
      return this.longDistance;
   }
}
