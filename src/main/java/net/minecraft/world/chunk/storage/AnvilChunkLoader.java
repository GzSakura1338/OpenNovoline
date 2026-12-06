package net.minecraft.world.chunk.storage;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTSizeTracker;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.MinecraftException;
import net.minecraft.world.NextTickListEntry;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.NibbleArray;
import net.minecraft.world.storage.IThreadedFileIO;
import net.minecraft.world.storage.ThreadedFileIOBase;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class AnvilChunkLoader implements IChunkLoader, IThreadedFileIO {
   private static final Logger logger = LogManager.getLogger();
   private final File chunkSaveLocation;
   private final Set<ChunkCoordIntPair> pendingAnvilChunksCoordinates;
   private boolean savingExtraData;
   private final Map<ChunkCoordIntPair, NBTTagCompound> chunksToRemove = new ConcurrentHashMap();

   public void addChunkToPending(ChunkCoordIntPair chunkCoordIntPair, NBTTagCompound nbtTagCompound) {
      if (!this.pendingAnvilChunksCoordinates.contains(chunkCoordIntPair)) {
         this.chunksToRemove.put(chunkCoordIntPair, nbtTagCompound);
      }

      ThreadedFileIOBase.getThreadedIOInstance().queueIO(this);
   }

   @Override
   public void chunkTick() {
   }

   @Override
   public Chunk loadChunk(World world, int n, int n2) throws IOException {
      ChunkCoordIntPair chunkCoordIntPair = new ChunkCoordIntPair(n, n2);
      NBTTagCompound nbtTagCompound = (NBTTagCompound)this.chunksToRemove.get(chunkCoordIntPair);
      if (nbtTagCompound == null) {
         DataInputStream dataInputStream = RegionFileCache.getChunkInputStream(this.chunkSaveLocation, n, n2);
         if (dataInputStream == null) {
            return null;
         }

         nbtTagCompound = CompressedStreamTools.read(dataInputStream, NBTSizeTracker.INFINITE);
      }

      return this.checkedReadChunkFromNBT(world, n, n2, nbtTagCompound);
   }

   @Override
   public boolean writeNextIO() {
      if (this.chunksToRemove.isEmpty()) {
         if (this.savingExtraData) {
            logger.info("ThreadedAnvilChunkStorage ({}): All chunks are saved", this.chunkSaveLocation.getName());
         }

         return false;
      } else {
         ChunkCoordIntPair chunkCoordIntPair = (ChunkCoordIntPair)this.chunksToRemove.keySet().iterator().next();

         try {
            this.pendingAnvilChunksCoordinates.add(chunkCoordIntPair);
            NBTTagCompound nbtTagCompound = (NBTTagCompound)this.chunksToRemove.remove(chunkCoordIntPair);
            if (nbtTagCompound != null) {
               try {
                  this.writeChunkData(chunkCoordIntPair, nbtTagCompound);
               } catch (Exception exception) {
                  logger.error("Failed to save chunk", exception);
               }
            }
         } finally {
            this.pendingAnvilChunksCoordinates.remove(chunkCoordIntPair);
         }

         return true;
      }
   }

   @Override
   public void saveExtraData() {
      try {
         this.savingExtraData = true;

         while (true) {
            this.writeNextIO();
         }
      } finally {
         this.savingExtraData = false;
      }
   }

   public AnvilChunkLoader(File chunkSaveLocation) {
      this.pendingAnvilChunksCoordinates = Collections.newSetFromMap(new ConcurrentHashMap());
      this.savingExtraData = false;
      this.chunkSaveLocation = chunkSaveLocation;
   }

   @Override
   public void saveChunk(World world, Chunk chunk) throws MinecraftException, IOException {
      world.checkSessionLock();

      try {
         NBTTagCompound nbtTagCompound = new NBTTagCompound();
         NBTTagCompound nbtTagCompound2 = new NBTTagCompound();
         nbtTagCompound.setTag("Level", nbtTagCompound2);
         this.writeChunkToNBT(chunk, world, nbtTagCompound2);
         this.addChunkToPending(chunk.getChunkCoordIntPair(), nbtTagCompound);
      } catch (Exception exception) {
         logger.error("Failed to save chunk", exception);
      }
   }

   @Override
   public void saveExtraChunkData(World world, Chunk chunk) throws IOException {
   }

   private void writeChunkToNBT(Chunk chunk, World world, NBTTagCompound nbtTagCompound) {
      nbtTagCompound.setByte("V", (byte)1);
      nbtTagCompound.setInteger("xPos", chunk.xPosition);
      nbtTagCompound.setInteger("zPos", chunk.zPosition);
      nbtTagCompound.setLong("LastUpdate", world.getTotalWorldTime());
      nbtTagCompound.setIntArray("HeightMap", chunk.getHeightMap());
      nbtTagCompound.setBoolean("TerrainPopulated", chunk.isTerrainPopulated());
      nbtTagCompound.setBoolean("LightPopulated", chunk.isLightPopulated());
      nbtTagCompound.setLong("InhabitedTime", chunk.getInhabitedTime());
      ExtendedBlockStorage[] blockStorageArray = chunk.getBlockStorageArray();
      NBTTagList nbtTagList = new NBTTagList();
      boolean flag = !world.provider.getHasNoSky();

      for (ExtendedBlockStorage extendedBlockStorage : blockStorageArray) {
         if (extendedBlockStorage != null) {
            NBTTagCompound nbtTagCompound2 = new NBTTagCompound();
            nbtTagCompound2.setByte("Y", (byte)(extendedBlockStorage.getYLocation() >> 4 & 0xFF));
            byte[] bArray = new byte[extendedBlockStorage.getData().length];
            NibbleArray nibbleArray = new NibbleArray();
            NibbleArray nibbleArray2 = null;

            for (int i = 0; i < extendedBlockStorage.getData().length; i++) {
               char c = extendedBlockStorage.getData()[i];
               int n = i & 15;
               int n2 = i >> 8 & 15;
               int n3 = i >> 4 & 15;
               if (c >> '\f' != 0) {
                  if (nibbleArray2 == null) {
                     nibbleArray2 = new NibbleArray();
                  }

                  nibbleArray2.set(n, n2, n3, c >> '\f');
               }

               bArray[i] = (byte)(c >> 4 & 0xFF);
               nibbleArray.set(n, n2, n3, c & 15);
            }

            nbtTagCompound2.setByteArray("Blocks", bArray);
            nbtTagCompound2.setByteArray("Data", nibbleArray.getData());
            if (nibbleArray2 != null) {
               nbtTagCompound2.setByteArray("Add", nibbleArray2.getData());
            }

            nbtTagCompound2.setByteArray("BlockLight", extendedBlockStorage.getBlocklightArray().getData());
            if (flag) {
               nbtTagCompound2.setByteArray("SkyLight", extendedBlockStorage.getSkylightArray().getData());
            } else {
               nbtTagCompound2.setByteArray("SkyLight", new byte[extendedBlockStorage.getBlocklightArray().getData().length]);
            }

            nbtTagList.appendTag(nbtTagCompound2);
         }
      }

      nbtTagCompound.setTag("Sections", nbtTagList);
      nbtTagCompound.setByteArray("Biomes", chunk.getBiomeArray());
      chunk.setHasEntities(false);
      NBTTagList nbtTagList2 = new NBTTagList();

      for (int j = 0; j < chunk.getEntityLists().length; j++) {
         for (Entity entity : chunk.getEntityLists()[j]) {
            NBTTagCompound nbtTagCompound3 = new NBTTagCompound();
            if (entity.writeToNBTOptional(nbtTagCompound3)) {
               chunk.setHasEntities(true);
               nbtTagList2.appendTag(nbtTagCompound3);
            }
         }
      }

      nbtTagCompound.setTag("Entities", nbtTagList2);
      NBTTagList nbtTagList3 = new NBTTagList();

      for (TileEntity tileEntity : chunk.getTileEntityMap().values()) {
         NBTTagCompound nbtTagCompound4 = new NBTTagCompound();
         tileEntity.writeToNBT(nbtTagCompound4);
         nbtTagList3.appendTag(nbtTagCompound4);
      }

      nbtTagCompound.setTag("TileEntities", nbtTagList3);
      List list = world.getPendingBlockUpdates(chunk, false);
      if (list != null) {
         long totalWorldTime = world.getTotalWorldTime();
         NBTTagList nbtTagList4 = new NBTTagList();

         for (NextTickListEntry nextTickListEntry : (Iterable<NextTickListEntry>) (list)) {
            NBTTagCompound nbtTagCompound5 = new NBTTagCompound();
            ResourceLocation resourceLocation = Block.blockRegistry.getNameForObject(nextTickListEntry.getBlock());
            nbtTagCompound5.setString("i", resourceLocation == null ? "" : resourceLocation.toString());
            nbtTagCompound5.setInteger("x", nextTickListEntry.position.getX());
            nbtTagCompound5.setInteger("y", nextTickListEntry.position.getY());
            nbtTagCompound5.setInteger("z", nextTickListEntry.position.getZ());
            nbtTagCompound5.setInteger("t", (int)(nextTickListEntry.scheduledTime - totalWorldTime));
            nbtTagCompound5.setInteger("p", nextTickListEntry.priority);
            nbtTagList4.appendTag(nbtTagCompound5);
         }

         nbtTagCompound.setTag("TileTicks", nbtTagList4);
      }
   }

   private Chunk readChunkFromNBT(World world, NBTTagCompound nbtTagCompound) {
      int n = nbtTagCompound.getInteger("xPos");
      int n2 = nbtTagCompound.getInteger("zPos");
      Chunk chunk = new Chunk(world, n, n2);
      chunk.setHeightMap(nbtTagCompound.getIntArray("HeightMap"));
      chunk.setTerrainPopulated(nbtTagCompound.getBoolean("TerrainPopulated"));
      chunk.setLightPopulated(nbtTagCompound.getBoolean("LightPopulated"));
      chunk.setInhabitedTime(nbtTagCompound.getLong("InhabitedTime"));
      NBTTagList nbtTagList = nbtTagCompound.getTagList("Sections", 10);
      ExtendedBlockStorage[] extendedBlockStorageArray = new ExtendedBlockStorage[16];
      boolean flag = !world.provider.getHasNoSky();

      for (int i = 0; i < nbtTagList.tagCount(); i++) {
         NBTTagCompound nbtTagCompound2 = nbtTagList.getCompoundTagAt(i);
         byte b = nbtTagCompound2.getByte("Y");
         ExtendedBlockStorage extendedBlockStorage = new ExtendedBlockStorage(b << 4, flag);
         byte[] bArray = nbtTagCompound2.getByteArray("Blocks");
         NibbleArray nibbleArray = new NibbleArray(nbtTagCompound2.getByteArray("Data"));
         NibbleArray nibbleArray2 = nbtTagCompound2.hasKey("Add", 7) ? new NibbleArray(nbtTagCompound2.getByteArray("Add")) : null;
         char[] cArray = new char[bArray.length];

         for (int j = 0; j < cArray.length; j++) {
            int n3 = j & 15;
            int n4 = j >> 8 & 15;
            int n5 = j >> 4 & 15;
            int n6 = nibbleArray2 != null ? nibbleArray2.get(n3, n4, n5) : 0;
            cArray[j] = (char)(n6 << 12 | (bArray[j] & 255) << 4 | nibbleArray.get(n3, n4, n5));
         }

         extendedBlockStorage.setData(cArray);
         extendedBlockStorage.setBlocklightArray(new NibbleArray(nbtTagCompound2.getByteArray("BlockLight")));
         if (flag) {
            extendedBlockStorage.setSkylightArray(new NibbleArray(nbtTagCompound2.getByteArray("SkyLight")));
         }

         extendedBlockStorage.removeInvalidBlocks();
         extendedBlockStorageArray[b] = extendedBlockStorage;
      }

      chunk.setStorageArrays(extendedBlockStorageArray);
      if (nbtTagCompound.hasKey("Biomes", 7)) {
         chunk.setBiomeArray(nbtTagCompound.getByteArray("Biomes"));
      }

      NBTTagList nbtTagList2 = nbtTagCompound.getTagList("Entities", 10);
      if (nbtTagList2 != null) {
         for (int k = 0; k < nbtTagList2.tagCount(); k++) {
            NBTTagCompound nbtTagCompound3 = nbtTagList2.getCompoundTagAt(k);
            Entity entity = EntityList.createEntityFromNBT(nbtTagCompound3, world);
            chunk.setHasEntities(true);
            if (entity != null) {
               chunk.addEntity(entity);
               Entity entity2 = entity;

               for (NBTTagCompound nbtTagCompound4 = nbtTagCompound3; nbtTagCompound4.hasKey("Riding", 10); nbtTagCompound4 = nbtTagCompound4.getCompoundTag("Riding")) {
                  Entity entity3 = EntityList.createEntityFromNBT(nbtTagCompound4.getCompoundTag("Riding"), world);
                  if (entity3 != null) {
                     chunk.addEntity(entity3);
                     entity2.mountEntity(entity3);
                  }

                  entity2 = entity3;
               }
            }
         }
      }

      NBTTagList nbtTagList3 = nbtTagCompound.getTagList("TileEntities", 10);
      if (nbtTagList3 != null) {
         for (int l = 0; l < nbtTagList3.tagCount(); l++) {
            NBTTagCompound nbtTagCompound5 = nbtTagList3.getCompoundTagAt(l);
            TileEntity tileEntity = TileEntity.createAndLoadEntity(nbtTagCompound5);
            if (tileEntity != null) {
               chunk.addTileEntity(tileEntity);
            }
         }
      }

      if (nbtTagCompound.hasKey("TileTicks", 9)) {
         NBTTagList nbtTagList4 = nbtTagCompound.getTagList("TileTicks", 10);
         if (nbtTagList4 != null) {
            for (int m = 0; m < nbtTagList4.tagCount(); m++) {
               NBTTagCompound nbtTagCompound6 = nbtTagList4.getCompoundTagAt(m);
               Block block;
               if (nbtTagCompound6.hasKey("i", 8)) {
                  block = Block.getBlockFromName(nbtTagCompound6.getString("i"));
               } else {
                  block = Block.getBlockById(nbtTagCompound6.getInteger("i"));
               }

               world.scheduleBlockUpdate(
                  new BlockPos(nbtTagCompound6.getInteger("x"), nbtTagCompound6.getInteger("y"), nbtTagCompound6.getInteger("z")), block, nbtTagCompound6.getInteger("t"), nbtTagCompound6.getInteger("p")
               );
            }
         }
      }

      return chunk;
   }

   public Chunk checkedReadChunkFromNBT(World world, int n, int n2, NBTTagCompound nbtTagCompound) {
      if (!nbtTagCompound.hasKey("Level", 10)) {
         logger.error("Chunk file at " + n + "," + n2 + " is missing level data, skipping");
         return null;
      } else {
         NBTTagCompound nbtTagCompound2 = nbtTagCompound.getCompoundTag("Level");
         if (!nbtTagCompound2.hasKey("Sections", 9)) {
            logger.error("Chunk file at " + n + "," + n2 + " is missing block data, skipping");
            return null;
         } else {
            Chunk chunk = this.readChunkFromNBT(world, nbtTagCompound2);
            if (!chunk.isAtLocation(n, n2)) {
               logger.error(
                  "Chunk file at "
                     + n
                     + ","
                     + n2
                     + " is in the wrong location; relocating. (Expected "
                     + n
                     + ", "
                     + n2
                     + ", got "
                     + chunk.xPosition
                     + ", "
                     + chunk.zPosition
                     + ")"
               );
               nbtTagCompound2.setInteger("xPos", n);
               nbtTagCompound2.setInteger("zPos", n2);
               chunk = this.readChunkFromNBT(world, nbtTagCompound2);
            }

            return chunk;
         }
      }
   }

   private void writeChunkData(ChunkCoordIntPair chunkCoordIntPair, NBTTagCompound nbtTagCompound) throws IOException {
      DataOutputStream dataOutputStream = RegionFileCache.getChunkOutputStream(this.chunkSaveLocation, chunkCoordIntPair.chunkXPos, chunkCoordIntPair.chunkZPos);
      CompressedStreamTools.write(nbtTagCompound, dataOutputStream);
      dataOutputStream.close();
   }
}
