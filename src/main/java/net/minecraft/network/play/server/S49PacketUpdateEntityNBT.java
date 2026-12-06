package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.world.World;

public class S49PacketUpdateEntityNBT implements Packet<INetHandlerPlayClient> {
   private NBTTagCompound tagCompound;
   private int entityId;

   public Entity getEntity(World world) {
      return world.getEntityByID(this.entityId);
   }

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.computePacketBuffer(this.entityId);
      packetBuffer.computePacketBuffer(this.tagCompound);
   }

   public S49PacketUpdateEntityNBT(int entityId, NBTTagCompound tagCompound) {
      this.entityId = entityId;
      this.tagCompound = tagCompound;
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.entityId = packetBuffer.readVarIntFromBuffer();
      this.tagCompound = packetBuffer.readNBTTagCompoundFromBuffer();
   }

   public void processPacket(INetHandlerPlayClient iNetHandlerPlayClient) {
      iNetHandlerPlayClient.handleEntityNBT(this);
   }

   public NBTTagCompound getTagCompound() {
      return this.tagCompound;
   }

   public S49PacketUpdateEntityNBT() {
   }
}
