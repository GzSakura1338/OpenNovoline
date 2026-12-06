package net.minecraft.network.play.server;

import java.io.IOException;
import java.util.List;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.world.chunk.Chunk;

public class S26PacketMapChunkBulk implements Packet<INetHandlerPlayClient> {
   private boolean isOverworld;
   private int[] xPositions;
   private S21PacketChunkData.Extracted[] chunksData;
   private int[] zPositions;

   public S26PacketMapChunkBulk(List<Chunk> list) {
      int n = list.size();
      this.xPositions = new int[n];
      this.zPositions = new int[n];
      this.chunksData = new S21PacketChunkData.Extracted[n];
      this.isOverworld = !((Chunk)list.get(0)).getWorld().provider.getHasNoSky();

      for (int i = 0; i < n; i++) {
         Chunk chunk = (Chunk)list.get(i);
         S21PacketChunkData.Extracted extracted = S21PacketChunkData.getExtractedData(chunk, true, this.isOverworld, 65535);
         this.xPositions[i] = chunk.xPosition;
         this.zPositions[i] = chunk.zPosition;
         this.chunksData[i] = extracted;
      }
   }

   public void processPacket(INetHandlerPlayClient iNetHandlerPlayClient) {
      iNetHandlerPlayClient.handleMapChunkBulk(this);
   }

   public int getChunkCount() {
      return this.xPositions.length;
   }

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.writeBoolean(this.isOverworld);
      packetBuffer.computePacketBuffer(this.chunksData.length);

      for (int i = 0; i < this.xPositions.length; i++) {
         packetBuffer.writeInt(this.xPositions[i]);
         packetBuffer.writeInt(this.zPositions[i]);
         packetBuffer.writeShort((short)(this.chunksData[i].dataSize & 65535));
      }

      for (int j = 0; j < this.xPositions.length; j++) {
         packetBuffer.writeBytes(this.chunksData[j].data);
      }
   }

   public int getChunkX(int n) {
      return this.xPositions[n];
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.isOverworld = packetBuffer.readBoolean();
      int n = packetBuffer.readVarIntFromBuffer();
      this.xPositions = new int[n];
      this.zPositions = new int[n];
      this.chunksData = new S21PacketChunkData.Extracted[n];

      for (int i = 0; i < n; i++) {
         this.xPositions[i] = packetBuffer.readInt();
         this.zPositions[i] = packetBuffer.readInt();
         this.chunksData[i] = new S21PacketChunkData.Extracted();
         this.chunksData[i].dataSize = packetBuffer.readShort() & '\uffff';
         this.chunksData[i].data = new byte[S21PacketChunkData.getCompressedChunkSize(
            Integer.bitCount(this.chunksData[i].dataSize), this.isOverworld, true
         )];
      }

      for (int j = 0; j < n; j++) {
         packetBuffer.readBytes(this.chunksData[j].data);
      }
   }

   public S26PacketMapChunkBulk() {
   }

   public byte[] getChunkBytes(int n) {
      return this.chunksData[n].data;
   }

   public int getChunkZ(int n) {
      return this.zPositions[n];
   }

   public int getChunkSize(int n) {
      return this.chunksData[n].dataSize;
   }
}
