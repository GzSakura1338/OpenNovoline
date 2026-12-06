package net.minecraft.network.play.server;

import java.io.IOException;
import java.util.List;
import net.minecraft.entity.DataWatcher;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;

public class S1CPacketEntityMetadata implements Packet<INetHandlerPlayClient> {
   private List<DataWatcher.WatchableObject> watchableObjects;
   private int entityId;

   public int getEntityId() {
      return this.entityId;
   }

   public S1CPacketEntityMetadata() {
   }

   public S1CPacketEntityMetadata(int entityId, DataWatcher dataWatcher, boolean flag) {
      this.entityId = entityId;
      if (flag) {
         this.watchableObjects = dataWatcher.getAllWatched();
      } else {
         this.watchableObjects = dataWatcher.getChanged();
      }
   }

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.computePacketBuffer(this.entityId);
      DataWatcher.writeWatchedListToPacketBuffer(this.watchableObjects, packetBuffer);
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.entityId = packetBuffer.readVarIntFromBuffer();
      this.watchableObjects = DataWatcher.readWatchedListFromPacketBuffer(packetBuffer);
   }

   public List<DataWatcher.WatchableObject> getWatchableObjects() {
      return this.watchableObjects;
   }

   public void processPacket(INetHandlerPlayClient iNetHandlerPlayClient) {
      iNetHandlerPlayClient.handleEntityMetadata(this);
   }
}
