package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.item.ItemStack;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;

public class S04PacketEntityEquipment implements Packet<INetHandlerPlayClient> {
   private ItemStack itemStack;
   private int entityID;
   private int equipmentSlot;

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.computePacketBuffer(this.entityID);
      packetBuffer.writeShort(this.equipmentSlot);
      packetBuffer.computePacketBuffer(this.itemStack);
   }

   public S04PacketEntityEquipment(int entityID, int equipmentSlot, ItemStack itemStack) {
      this.entityID = entityID;
      this.equipmentSlot = equipmentSlot;
      this.itemStack = itemStack == null ? null : itemStack.copy();
   }

   public int getEntityID() {
      return this.entityID;
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.entityID = packetBuffer.readVarIntFromBuffer();
      this.equipmentSlot = packetBuffer.readShort();
      this.itemStack = packetBuffer.readItemStackFromBuffer();
   }

   public ItemStack getItemStack() {
      return this.itemStack;
   }

   public int getEquipmentSlot() {
      return this.equipmentSlot;
   }

   public S04PacketEntityEquipment() {
   }

   public void processPacket(INetHandlerPlayClient iNetHandlerPlayClient) {
      iNetHandlerPlayClient.handleEntityEquipment(this);
   }
}
