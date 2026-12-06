package net.minecraft.network.play.server;

import com.google.common.collect.Lists;
import java.io.IOException;
import java.util.ArrayList;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;

public class S21PacketChunkData implements Packet<INetHandlerPlayClient> {
   private int chunkX;
   private boolean isGroundUp;
   private S21PacketChunkData.Extracted extractedData;
   private int chunkZ;

   public int getChunkZ() {
      return this.chunkZ;
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.chunkX = packetBuffer.readInt();
      this.chunkZ = packetBuffer.readInt();
      this.isGroundUp = packetBuffer.readBoolean();
      this.extractedData = new S21PacketChunkData.Extracted();
      this.extractedData.dataSize = packetBuffer.readShort();
      this.extractedData.data = packetBuffer.readByteArray();
   }

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.writeInt(this.chunkX);
      packetBuffer.writeInt(this.chunkZ);
      packetBuffer.writeBoolean(this.isGroundUp);
      packetBuffer.writeShort((short)(this.extractedData.dataSize & 65535));
      packetBuffer.writeByteArray(this.extractedData.data);
   }

   public S21PacketChunkData() {
   }

   private static int copyBytes(byte[] bArray, byte[] bArray2, int n) {
      System.arraycopy(bArray, 0, bArray2, n, bArray.length);
      return n + bArray.length;
   }

   public byte[] getExtractedDataBytes() {
      return this.extractedData.data;
   }

   public static S21PacketChunkData.Extracted getExtractedData(Chunk chunk, boolean flag, boolean flag2, int n) {
      ExtendedBlockStorage[] blockStorageArray = chunk.getBlockStorageArray();
      S21PacketChunkData.Extracted extracted = new S21PacketChunkData.Extracted();
      ArrayList arrayList = Lists.newArrayList();

      for (int i = 0; i < blockStorageArray.length; i++) {
         ExtendedBlockStorage extendedBlockStorage = blockStorageArray[i];
         if (extendedBlockStorage != null && (!flag || !extendedBlockStorage.isEmpty()) && (n & 1 << i) != 0) {
            extracted.dataSize |= 1 << i;
            arrayList.add(extendedBlockStorage);
         }
      }

      extracted.data = new byte[getCompressedChunkSize(Integer.bitCount(extracted.dataSize), flag2, flag)];
      int n2 = 0;

      for (ExtendedBlockStorage extendedBlockStorage2 : (Iterable<ExtendedBlockStorage>) (arrayList)) {
         char[] data = extendedBlockStorage2.getData();

         for (char c : data) {
            extracted.data[n2++] = (byte)(c & 255);
            extracted.data[n2++] = (byte)(c >> '\b' & 0xFF);
         }
      }

      for (ExtendedBlockStorage extendedBlockStorage3 : (Iterable<ExtendedBlockStorage>) (arrayList)) {
         n2 = copyBytes(extendedBlockStorage3.getBlocklightArray().getData(), extracted.data, n2);
      }

      if (flag2) {
         for (ExtendedBlockStorage extendedBlockStorage4 : (Iterable<ExtendedBlockStorage>) (arrayList)) {
            n2 = copyBytes(extendedBlockStorage4.getSkylightArray().getData(), extracted.data, n2);
         }
      }

      if (flag) {
         copyBytes(chunk.getBiomeArray(), extracted.data, n2);
      }

      return extracted;
   }

   public int getExtractedSize() {
      return this.extractedData.dataSize;
   }

   public void processPacket(INetHandlerPlayClient iNetHandlerPlayClient) {
      iNetHandlerPlayClient.handleChunkData(this);
   }

   public boolean isGroundUp() {
      return this.isGroundUp;
   }

   public int getChunkX() {
      return this.chunkX;
   }

   public S21PacketChunkData(Chunk chunk, boolean flag, int n) {
      this.chunkX = chunk.xPosition;
      this.chunkZ = chunk.zPosition;
      this.isGroundUp = flag;
      this.extractedData = getExtractedData(chunk, flag, !chunk.getWorld().provider.getHasNoSky(), n);
   }

   public static int getCompressedChunkSize(int n, boolean flag, boolean flag2) {
      int n2 = n * 2 * 16 * 16 * 16;
      int n3 = n * 16 * 16 * 16 / 2;
      int n4 = flag ? n * 16 * 16 * 16 / 2 : 0;
      int n5 = flag2 ? 256 : 0;
      return n2 + n3 + n4 + n5;
   }

   public static class Extracted {
      public int dataSize;
      public byte[] data;
   }
}
