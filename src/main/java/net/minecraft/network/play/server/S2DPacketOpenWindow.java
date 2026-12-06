package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.util.IChatComponent;

public class S2DPacketOpenWindow implements Packet<INetHandlerPlayClient> {
   private int slotCount;
   private int entityId;
   private IChatComponent windowTitle;
   private int windowId;
   private String inventoryType;

   public S2DPacketOpenWindow(int windowId, String inventoryType, IChatComponent windowTitle, int slotCount, int entityId) {
      this(windowId, inventoryType, windowTitle, slotCount);
      this.entityId = entityId;
   }

   public String getGuiId() {
      return this.inventoryType;
   }

   public int getEntityId() {
      return this.entityId;
   }

   public S2DPacketOpenWindow(int windowId, String inventoryType, IChatComponent windowTitle, int slotCount) {
      this.windowId = windowId;
      this.inventoryType = inventoryType;
      this.windowTitle = windowTitle;
      this.slotCount = slotCount;
   }

   public int getSlotCount() {
      return this.slotCount;
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.windowId = packetBuffer.readUnsignedByte();
      this.inventoryType = packetBuffer.readStringFromBuffer(32);
      this.windowTitle = packetBuffer.readChatComponent();
      this.slotCount = packetBuffer.readUnsignedByte();
      if (this.inventoryType.equals("EntityHorse")) {
         this.entityId = packetBuffer.readInt();
      }
   }

   public IChatComponent getWindowTitle() {
      return this.windowTitle;
   }

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.writeByte(this.windowId);
      packetBuffer.writeString(this.inventoryType);
      packetBuffer.computePacketBuffer(this.windowTitle);
      packetBuffer.writeByte(this.slotCount);
      if (this.inventoryType.equals("EntityHorse")) {
         packetBuffer.writeInt(this.entityId);
      }
   }

   public int getWindowId() {
      return this.windowId;
   }

   public void setWindowId(int n) {
      this.windowId = n;
   }

   public boolean hasSlots() {
      return this.slotCount > 0;
   }

   public S2DPacketOpenWindow() {
   }

   public void processPacket(INetHandlerPlayClient iNetHandlerPlayClient) {
      iNetHandlerPlayClient.handleOpenWindow(this);
   }

   public S2DPacketOpenWindow(int windowId, String inventoryType, IChatComponent windowTitle) {
      this(windowId, inventoryType, windowTitle, 0);
   }
}
