package net.minecraft.network.play.server;

import wtf.novoline.utils.Vec3d;
import com.google.common.collect.Lists;
import java.io.IOException;
import java.util.List;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.util.BlockPos;

public class S27PacketExplosion implements Packet<INetHandlerPlayClient> {
   private double posZ;
   private float sourceZ;
   private float sourceX;
   private float strength;
   private float sourceY;
   private double posY;
   private List<BlockPos> affectedBlockPositions;
   private double posX;

   public void processPacket(INetHandlerPlayClient iNetHandlerPlayClient) {
      iNetHandlerPlayClient.handleExplosion(this);
   }

   public double getZ() {
      return this.posZ;
   }

   public float getMotionZ() {
      return this.sourceZ;
   }

   public void setPosY(double d) {
      this.posY = d;
   }

   public float getStrength() {
      return this.strength;
   }

   public List<BlockPos> getAffectedBlockPositions() {
      return this.affectedBlockPositions;
   }

   public S27PacketExplosion(double posX, double posY, double posZ, float strength, List<BlockPos> list, Vec3d vec3d) {
      this.posX = posX;
      this.posY = posY;
      this.posZ = posZ;
      this.strength = strength;
      this.affectedBlockPositions = Lists.<BlockPos>newArrayList(list);
      if (vec3d != null) {
         this.sourceX = (float)vec3d.doubleValue;
         this.sourceY = (float)vec3d.doubleValue3;
         this.sourceZ = (float)vec3d.doubleValue2;
      }
   }

   public void setPosX(double d) {
      this.posX = d;
   }

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.writeFloat((float)this.posX);
      packetBuffer.writeFloat((float)this.posY);
      packetBuffer.writeFloat((float)this.posZ);
      packetBuffer.writeFloat(this.strength);
      packetBuffer.writeInt(this.affectedBlockPositions.size());
      int n = (int)this.posX;
      int n2 = (int)this.posY;
      int n3 = (int)this.posZ;

      for (BlockPos blockPos : this.affectedBlockPositions) {
         int n4 = blockPos.getX() - n;
         int n5 = blockPos.getY() - n2;
         int n6 = blockPos.getZ() - n3;
         packetBuffer.writeByte(n4);
         packetBuffer.writeByte(n5);
         packetBuffer.writeByte(n6);
      }

      packetBuffer.writeFloat(this.sourceX);
      packetBuffer.writeFloat(this.sourceY);
      packetBuffer.writeFloat(this.sourceZ);
   }

   public double getX() {
      return this.posX;
   }

   public float getMotionX() {
      return this.sourceX;
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.posX = packetBuffer.readFloat();
      this.posY = packetBuffer.readFloat();
      this.posZ = packetBuffer.readFloat();
      this.strength = packetBuffer.readFloat();
      int n = packetBuffer.readInt();
      this.affectedBlockPositions = Lists.<BlockPos>newArrayListWithCapacity(n);
      int n2 = (int)this.posX;
      int n3 = (int)this.posY;
      int n4 = (int)this.posZ;

      for (int i = 0; i < n; i++) {
         int n5 = packetBuffer.readByte() + n2;
         int n6 = packetBuffer.readByte() + n3;
         int n7 = packetBuffer.readByte() + n4;
         this.affectedBlockPositions.add(new BlockPos(n5, n6, n7));
      }

      this.sourceX = packetBuffer.readFloat();
      this.sourceY = packetBuffer.readFloat();
      this.sourceZ = packetBuffer.readFloat();
   }

   public double getY() {
      return this.posY;
   }

   public void setPosZ(double d) {
      this.posZ = d;
   }

   public S27PacketExplosion() {
   }

   public float getMotionY() {
      return this.sourceY;
   }
}
