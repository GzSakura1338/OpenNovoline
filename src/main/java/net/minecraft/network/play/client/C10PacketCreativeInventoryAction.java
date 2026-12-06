package net.minecraft.network.play.client;

import java.io.IOException;
import net.minecraft.item.ItemStack;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayServer;

public class C10PacketCreativeInventoryAction implements Packet<INetHandlerPlayServer> {
   private int slotId;
   private ItemStack stack;

   public int getSlotId() {
      return this.slotId;
   }

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.writeShort(this.slotId);
      packetBuffer.computePacketBuffer(this.stack);
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.slotId = packetBuffer.readShort();
      this.stack = packetBuffer.readItemStackFromBuffer();
   }

   public C10PacketCreativeInventoryAction(int slotId, ItemStack itemStack) {
      this.slotId = slotId;
      this.stack = itemStack != null ? itemStack.copy() : null;
   }

   public C10PacketCreativeInventoryAction() {
   }

   public ItemStack getStack() {
      return this.stack;
   }

   public void processPacket(INetHandlerPlayServer iNetHandlerPlayServer) {
      iNetHandlerPlayServer.processCreativeInventoryAction(this);
   }
}
