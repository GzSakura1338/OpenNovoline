package net.minecraft.network.play.server;

import java.io.IOException;
import java.util.Collection;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.util.Vec4b;
import net.minecraft.world.storage.MapData;

public class S34PacketMaps implements Packet<INetHandlerPlayClient> {
   private int mapMaxX;
   private int mapMinX;
   private byte[] mapDataBytes;
   private byte mapScale;
   private int mapMaxY;
   private int mapMinY;
   private int mapId;
   private Vec4b[] mapVisiblePlayersVec4b;

   public S34PacketMaps(int mapId, byte mapScale, Collection<Vec4b> collection, byte[] bArray, int n, int n3, int n4, int n5) {
      this.mapId = mapId;
      this.mapScale = mapScale;
      this.mapVisiblePlayersVec4b = (Vec4b[])collection.toArray(new Vec4b[collection.size()]);
      this.mapMinX = n;
      this.mapMinY = n3;
      this.mapMaxX = n4;
      this.mapMaxY = n5;
      this.mapDataBytes = new byte[n4 * n5];

      for (int i = 0; i < n4; i++) {
         for (int j = 0; j < n5; j++) {
            this.mapDataBytes[i + j * n4] = bArray[n + i + (n3 + j) * 128];
         }
      }
   }

   public S34PacketMaps() {
   }

   public void setMapdataTo(MapData mapData) {
      mapData.scale = this.mapScale;
      mapData.mapDecorations.clear();

      for (int i = 0; i < this.mapVisiblePlayersVec4b.length; i++) {
         Vec4b vec4b = this.mapVisiblePlayersVec4b[i];
         mapData.mapDecorations.put("icon-" + i, vec4b);
      }

      for (int j = 0; j < this.mapMaxX; j++) {
         for (int k = 0; k < this.mapMaxY; k++) {
            mapData.colors[this.mapMinX + j + (this.mapMinY + k) * 128] = this.mapDataBytes[j + k * this.mapMaxX];
         }
      }
   }

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.computePacketBuffer(this.mapId);
      packetBuffer.writeByte(this.mapScale);
      packetBuffer.computePacketBuffer(this.mapVisiblePlayersVec4b.length);

      for (Vec4b vec4b : this.mapVisiblePlayersVec4b) {
         packetBuffer.writeByte((vec4b.getIconBit() & 15) << 4 | vec4b.getRotation() & 15);
         packetBuffer.writeByte(vec4b.getX());
         packetBuffer.writeByte(vec4b.getY());
      }

      packetBuffer.writeByte(this.mapMaxX);
      if (this.mapMaxX > 0) {
         packetBuffer.writeByte(this.mapMaxY);
         packetBuffer.writeByte(this.mapMinX);
         packetBuffer.writeByte(this.mapMinY);
         packetBuffer.writeByteArray(this.mapDataBytes);
      }
   }

   public int getMapId() {
      return this.mapId;
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.mapId = packetBuffer.readVarIntFromBuffer();
      this.mapScale = packetBuffer.readByte();
      this.mapVisiblePlayersVec4b = new Vec4b[packetBuffer.readVarIntFromBuffer()];

      for (int i = 0; i < this.mapVisiblePlayersVec4b.length; i++) {
         short s = packetBuffer.readByte();
         this.mapVisiblePlayersVec4b[i] = new Vec4b((byte)(s >> 4 & 15), packetBuffer.readByte(), packetBuffer.readByte(), (byte)(s & 15));
      }

      this.mapMaxX = packetBuffer.readUnsignedByte();
      if (this.mapMaxX > 0) {
         this.mapMaxY = packetBuffer.readUnsignedByte();
         this.mapMinX = packetBuffer.readUnsignedByte();
         this.mapMinY = packetBuffer.readUnsignedByte();
         this.mapDataBytes = packetBuffer.readByteArray();
      }
   }

   public void processPacket(INetHandlerPlayClient iNetHandlerPlayClient) {
      iNetHandlerPlayClient.handleMaps(this);
   }
}
