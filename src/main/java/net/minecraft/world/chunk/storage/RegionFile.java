package net.minecraft.world.chunk.storage;

import com.google.common.collect.Lists;
import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.List;
import java.util.zip.DeflaterOutputStream;
import java.util.zip.GZIPInputStream;
import java.util.zip.InflaterInputStream;

public class RegionFile {
   private static final byte[] emptySector = new byte[4096];
   private final File fileName;
   private long lastModified;
   private final int[] chunkTimestamps;
   private final int[] offsets = new int[1024];
   private int sizeDelta;
   private RandomAccessFile dataFile;
   private List<Boolean> sectorFree;

   private boolean outOfBounds(int n, int n2) {
      return n < 0 || n >= 32 || n2 < 0 || n2 >= 32;
   }

   public void close() throws IOException {
      if (this.dataFile != null) {
         this.dataFile.close();
      }
   }

   public synchronized DataInputStream getChunkDataInputStream(int n, int n2) {
      if (this.outOfBounds(n, n2)) {
         return null;
      } else {
         try {
            int n3 = this.getOffset(n, n2);
            if (n3 == 0) {
               return null;
            } else {
               int n4 = n3 >> 8;
               int n5 = n3 & 0xFF;
               if (n4 + n5 > this.sectorFree.size()) {
                  return null;
               } else {
                  this.dataFile.seek(n4 * 4096);
                  int n6 = this.dataFile.readInt();
                  if (n6 > 4096 * n5) {
                     return null;
                  } else if (n6 <= 0) {
                     return null;
                  } else {
                     byte b = this.dataFile.readByte();
                     if (b == 1) {
                        byte[] bArray = new byte[n6 - 1];
                        this.dataFile.read(bArray);
                        return new DataInputStream(new BufferedInputStream(new GZIPInputStream(new ByteArrayInputStream(bArray))));
                     } else if (b == 2) {
                        byte[] bArray2 = new byte[n6 - 1];
                        this.dataFile.read(bArray2);
                        return new DataInputStream(new BufferedInputStream(new InflaterInputStream(new ByteArrayInputStream(bArray2))));
                     } else {
                        return null;
                     }
                  }
               }
            }
         } catch (IOException ioException) {
            return null;
         }
      }
   }

   public RegionFile(File file) {
      this.chunkTimestamps = new int[1024];
      this.fileName = file;
      this.sizeDelta = 0;

      try {
         if (file.exists()) {
            this.lastModified = file.lastModified();
         }

         this.dataFile = new RandomAccessFile(file, "rw");
         if (this.dataFile.length() < 4096L) {
            for (int i = 0; i < 1024; i++) {
               this.dataFile.writeInt(0);
            }

            for (int j = 0; j < 1024; j++) {
               this.dataFile.writeInt(0);
            }

            this.sizeDelta += 8192;
         }

         if ((this.dataFile.length() & 4095L) != 0L) {
            for (int k = 0; k < (this.dataFile.length() & 4095L); k++) {
               this.dataFile.write(0);
            }
         }

         int n = (int)this.dataFile.length() / 4096;
         this.sectorFree = Lists.<Boolean>newArrayListWithCapacity(n);

         for (int l = 0; l < n; l++) {
            this.sectorFree.add(Boolean.TRUE);
         }

         this.sectorFree.set(0, Boolean.FALSE);
         this.sectorFree.set(1, Boolean.FALSE);
         this.dataFile.seek(0L);

         for (int m = 0; m < 1024; m++) {
            int n2 = this.dataFile.readInt();
            this.offsets[m] = n2;
            if (n2 != 0 && (n2 >> 8) + (n2 & 0xFF) <= this.sectorFree.size()) {
               for (int index = 0; index < (n2 & 0xFF); index++) {
                  this.sectorFree.set((n2 >> 8) + index, Boolean.FALSE);
               }
            }
         }

         for (int index2 = 0; index2 < 1024; index2++) {
            int n3 = this.dataFile.readInt();
            this.chunkTimestamps[index2] = n3;
         }
      } catch (IOException ioException) {
         ioException.printStackTrace();
      }
   }

   public DataOutputStream getChunkDataOutputStream(int n, int n2) {
      return this.outOfBounds(n, n2) ? null : new DataOutputStream(new DeflaterOutputStream(new RegionFile.ChunkBuffer(n, n2)));
   }

   private void setOffset(int n, int n2, int n3) throws IOException {
      this.offsets[n + n2 * 32] = n3;
      this.dataFile.seek((n + n2 * 32) * 4);
      this.dataFile.writeInt(n3);
   }

   private int getOffset(int n, int n2) {
      return this.offsets[n + n2 * 32];
   }

   private void setChunkTimestamp(int n, int n2, int n3) throws IOException {
      this.chunkTimestamps[n + n2 * 32] = n3;
      this.dataFile.seek(4096 + (n + n2 * 32) * 4);
      this.dataFile.writeInt(n3);
   }

   private void write(int n, byte[] bArray, int n2) throws IOException {
      this.dataFile.seek(n * 4096);
      this.dataFile.writeInt(n2 + 1);
      this.dataFile.writeByte(2);
      this.dataFile.write(bArray, 0, n2);
   }

   public synchronized void write(int n, int n2, byte[] bArray, int n3) {
      try {
         int n4 = this.getOffset(n, n2);
         int n5 = n4 >> 8;
         int n6 = n4 & 0xFF;
         int n7 = (n3 + 5) / 4096 + 1;
         if (n7 >= 256) {
            return;
         }

         if (n5 != 0 && n6 == n7) {
            this.write(n5, bArray, n3);
         } else {
            for (int i = 0; i < n6; i++) {
               this.sectorFree.set(n5 + i, Boolean.TRUE);
            }

            int n8 = this.sectorFree.indexOf(Boolean.TRUE);
            int n9 = 0;
            if (n8 != -1) {
               for (int j = n8; j < this.sectorFree.size(); j++) {
                  if (n9 != 0) {
                     if ((Boolean)this.sectorFree.get(j)) {
                        n9++;
                     } else {
                        n9 = 0;
                     }
                  } else if ((Boolean)this.sectorFree.get(j)) {
                     n8 = j;
                     n9 = 1;
                  }

                  if (n9 >= n7) {
                     break;
                  }
               }
            }

            if (n9 >= n7) {
               n5 = n8;
               this.setOffset(n, n2, n8 << 8 | n7);

               for (int k = 0; k < n7; k++) {
                  this.sectorFree.set(n5 + k, Boolean.FALSE);
               }

               this.write(n5, bArray, n3);
            } else {
               this.dataFile.seek(this.dataFile.length());
               n5 = this.sectorFree.size();

               for (int l = 0; l < n7; l++) {
                  this.dataFile.write(emptySector);
                  this.sectorFree.add(Boolean.FALSE);
               }

               this.sizeDelta += 4096 * n7;
               this.write(n5, bArray, n3);
               this.setOffset(n, n2, n5 << 8 | n7);
            }
         }

         this.setChunkTimestamp(n, n2, (int)(System.currentTimeMillis() / 1000L));
      } catch (IOException ioException) {
         ioException.printStackTrace();
      }
   }

   public boolean isChunkSaved(int n, int n2) {
      return this.getOffset(n, n2) != 0;
   }

   public class ChunkBuffer extends ByteArrayOutputStream {
      private int chunkZ;
      private int chunkX;

      public ChunkBuffer(int chunkX, int chunkZ) {
         super(8096);
         this.chunkX = chunkX;
         this.chunkZ = chunkZ;
      }

      public void close() throws IOException {
         RegionFile.this.write(this.chunkX, this.chunkZ, this.buf, this.count);
      }
   }
}
