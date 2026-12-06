package net.minecraft.world.chunk.storage;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.BlockPos;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.WorldChunkManager;
import net.minecraft.world.chunk.NibbleArray;

public class ChunkLoader {
   public static void convertToAnvilFormat(ChunkLoader.AnvilConverterData anvilConverterData, NBTTagCompound nbtTagCompound, WorldChunkManager worldChunkManager) {
      nbtTagCompound.setInteger("xPos", anvilConverterData.x);
      nbtTagCompound.setInteger("zPos", anvilConverterData.z);
      nbtTagCompound.setLong("LastUpdate", anvilConverterData.lastUpdated);
      int[] nArray = new int[anvilConverterData.heightmap.length];

      for (int i = 0; i < anvilConverterData.heightmap.length; i++) {
         nArray[i] = anvilConverterData.heightmap[i];
      }

      nbtTagCompound.setIntArray("HeightMap", nArray);
      nbtTagCompound.setBoolean("TerrainPopulated", anvilConverterData.terrainPopulated);
      NBTTagList nbtTagList = new NBTTagList();

      for (int j = 0; j < 8; j++) {
         boolean flag = true;

         for (int k = 0; k < 16 && flag; k++) {
            for (int l = 0; l < 16 && flag; l++) {
               for (int m = 0; m < 16; m++) {
                  int n = k << 11 | m << 7 | l + (j << 4);
                  byte b = anvilConverterData.blocks[n];
                  if (b != 0) {
                     flag = false;
                     break;
                  }
               }
            }
         }

         if (!flag) {
            byte[] bArray = new byte[4096];
            NibbleArray nibbleArray = new NibbleArray();
            NibbleArray nibbleArray2 = new NibbleArray();
            NibbleArray nibbleArray3 = new NibbleArray();

            for (int index = 0; index < 16; index++) {
               for (int index2 = 0; index2 < 16; index2++) {
                  for (int index3 = 0; index3 < 16; index3++) {
                     int n2 = index << 11 | index3 << 7 | index2 + (j << 4);
                     byte b2 = anvilConverterData.blocks[n2];
                     bArray[index2 << 8 | index3 << 4 | index] = (byte)(b2 & 255);
                     nibbleArray.set(index, index2, index3, anvilConverterData.data.get(index, index2 + (j << 4), index3));
                     nibbleArray2.set(index, index2, index3, anvilConverterData.skyLight.get(index, index2 + (j << 4), index3));
                     nibbleArray3.set(index, index2, index3, anvilConverterData.blockLight.get(index, index2 + (j << 4), index3));
                  }
               }
            }

            NBTTagCompound nbtTagCompound2 = new NBTTagCompound();
            nbtTagCompound2.setByte("Y", (byte)(j & 0xFF));
            nbtTagCompound2.setByteArray("Blocks", bArray);
            nbtTagCompound2.setByteArray("Data", nibbleArray.getData());
            nbtTagCompound2.setByteArray("SkyLight", nibbleArray2.getData());
            nbtTagCompound2.setByteArray("BlockLight", nibbleArray3.getData());
            nbtTagList.appendTag(nbtTagCompound2);
         }
      }

      nbtTagCompound.setTag("Sections", nbtTagList);
      byte[] bArray2 = new byte[256];
      BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

      for (int index4 = 0; index4 < 16; index4++) {
         for (int index5 = 0; index5 < 16; index5++) {
            mutableBlockPos.set(anvilConverterData.x << 4 | index4, 0, anvilConverterData.z << 4 | index5);
            bArray2[index5 << 4 | index4] = (byte)(worldChunkManager.getBiomeGenerator(mutableBlockPos, BiomeGenBase.DEFAULT_BIOME).biomeID & 0xFF);
         }
      }

      nbtTagCompound.setByteArray("Biomes", bArray2);
      nbtTagCompound.setTag("Entities", anvilConverterData.entities);
      nbtTagCompound.setTag("TileEntities", anvilConverterData.tileEntities);
      if (anvilConverterData.tileTicks != null) {
         nbtTagCompound.setTag("TileTicks", anvilConverterData.tileTicks);
      }
   }

   public static ChunkLoader.AnvilConverterData load(NBTTagCompound nbtTagCompound) {
      int n = nbtTagCompound.getInteger("xPos");
      int n2 = nbtTagCompound.getInteger("zPos");
      ChunkLoader.AnvilConverterData anvilConverterData = new ChunkLoader.AnvilConverterData(n, n2);
      anvilConverterData.blocks = nbtTagCompound.getByteArray("Blocks");
      anvilConverterData.data = new NibbleArrayReader(nbtTagCompound.getByteArray("Data"), 7);
      anvilConverterData.skyLight = new NibbleArrayReader(nbtTagCompound.getByteArray("SkyLight"), 7);
      anvilConverterData.blockLight = new NibbleArrayReader(nbtTagCompound.getByteArray("BlockLight"), 7);
      anvilConverterData.heightmap = nbtTagCompound.getByteArray("HeightMap");
      anvilConverterData.terrainPopulated = nbtTagCompound.getBoolean("TerrainPopulated");
      anvilConverterData.entities = nbtTagCompound.getTagList("Entities", 10);
      anvilConverterData.tileEntities = nbtTagCompound.getTagList("TileEntities", 10);
      anvilConverterData.tileTicks = nbtTagCompound.getTagList("TileTicks", 10);

      try {
         anvilConverterData.lastUpdated = nbtTagCompound.getLong("LastUpdate");
      } catch (ClassCastException classCastException) {
         anvilConverterData.lastUpdated = nbtTagCompound.getInteger("LastUpdate");
      }

      return anvilConverterData;
   }

   public static class AnvilConverterData {
      public long lastUpdated;
      public byte[] blocks;
      public final int x;
      public byte[] heightmap;
      public final int z;
      public NibbleArrayReader blockLight;
      public NBTTagList tileEntities;
      public NBTTagList tileTicks;
      public NibbleArrayReader data;
      public NBTTagList entities;
      public NibbleArrayReader skyLight;
      public boolean terrainPopulated;

      public AnvilConverterData(int x, int z) {
         this.x = x;
         this.z = z;
      }
   }
}
