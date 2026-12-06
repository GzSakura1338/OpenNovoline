package net.minecraft.network.play.server;

import java.io.IOException;
import java.util.List;
import java.util.UUID;
import net.minecraft.entity.DataWatcher;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.util.MathHelper;

public class S0CPacketSpawnPlayer implements Packet<INetHandlerPlayClient> {
   private byte yaw;
   private List<DataWatcher.WatchableObject> watchedList;
   private int y;
   private byte pitch;
   private int z;
   private UUID playerId;
   private int entityId;
   private DataWatcher watcher;
   private int currentItem;
   private int x;

   public void processPacket(INetHandlerPlayClient iNetHandlerPlayClient) {
      iNetHandlerPlayClient.handleSpawnPlayer(this);
   }

   public int getX() {
      return this.x;
   }

   public List<DataWatcher.WatchableObject> getWatchedList() {
      if (this.watchedList == null) {
         this.watchedList = this.watcher.getAllWatched();
      }

      return this.watchedList;
   }

   public byte getYaw() {
      return this.yaw;
   }

   public int getEntityID() {
      return this.entityId;
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.entityId = packetBuffer.readVarIntFromBuffer();
      this.playerId = packetBuffer.readUuid();
      this.x = packetBuffer.readInt();
      this.y = packetBuffer.readInt();
      this.z = packetBuffer.readInt();
      this.yaw = packetBuffer.readByte();
      this.pitch = packetBuffer.readByte();
      this.currentItem = packetBuffer.readShort();
      this.watchedList = DataWatcher.readWatchedListFromPacketBuffer(packetBuffer);
   }

   public int getZ() {
      return this.z;
   }

   public int getY() {
      return this.y;
   }

   public S0CPacketSpawnPlayer() {
   }

   public S0CPacketSpawnPlayer(EntityPlayer entityPlayer) {
      this.entityId = entityPlayer.getEntityId();
      this.playerId = entityPlayer.getGameProfile().getId();
      this.x = MathHelper.floor_double(entityPlayer.posX * 32.0);
      this.y = MathHelper.floor_double(entityPlayer.posY * 32.0);
      this.z = MathHelper.floor_double(entityPlayer.posZ * 32.0);
      this.yaw = (byte)(entityPlayer.rotationYaw * 256.0F / 360.0F);
      this.pitch = (byte)(entityPlayer.rotationPitch * 256.0F / 360.0F);
      ItemStack currentItem = entityPlayer.inventory.getCurrentItem();
      this.currentItem = currentItem == null ? 0 : Item.getIdFromItem(currentItem.getItem());
      this.watcher = entityPlayer.getDataWatcher();
   }

   public UUID getPlayer() {
      return this.playerId;
   }

   public int getCurrentItemID() {
      return this.currentItem;
   }

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.computePacketBuffer(this.entityId);
      packetBuffer.computePacketBuffer(this.playerId);
      packetBuffer.writeInt(this.x);
      packetBuffer.writeInt(this.y);
      packetBuffer.writeInt(this.z);
      packetBuffer.writeByte(this.yaw);
      packetBuffer.writeByte(this.pitch);
      packetBuffer.writeShort(this.currentItem);
      this.watcher.writeTo(packetBuffer);
   }

   public byte getPitch() {
      return this.pitch;
   }
}
