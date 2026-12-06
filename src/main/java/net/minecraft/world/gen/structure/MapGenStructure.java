package net.minecraft.world.gen.structure;

import com.google.common.collect.Maps;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.BlockPos;
import net.minecraft.util.LongHashMap;
import net.minecraft.util.ReportedException;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkPrimer;
import net.minecraft.world.gen.MapGenBase;
import net.minecraft.world.storage.MapStorage;
import net.optifine.reflect.Reflector;

public abstract class MapGenStructure extends MapGenBase {
   private LongHashMap longHashMap;
   private MapGenStructureData structureData;
   public Map<Long, StructureStart> structureMap = Maps.<Long, StructureStart>newHashMap();

   public abstract boolean canSpawnStructureAtCoords(int n, int n2);

   private void setStructureStart(int n, int n2, StructureStart structureStart) {
      this.structureData.writeInstance(structureStart.writeStructureComponentsToNBT(n, n2), n, n2);
      this.structureData.markDirty();
   }

   public boolean isInsideStructure(BlockPos blockPos) {
      this.initializeStructureData(this.worldObj);
      return this.getStructureAt(blockPos) != null;
   }

   public abstract StructureStart getStructureStart(int n, int n2);

   public abstract String getStructureName();

   public boolean generateStructure(World world, Random random, ChunkCoordIntPair chunkCoordIntPair) {
      this.initializeStructureData(world);
      int n = (chunkCoordIntPair.chunkXPos << 4) + 8;
      int n2 = (chunkCoordIntPair.chunkZPos << 4) + 8;
      boolean flag = false;

      for (Object object : this.structureMap.values()) {
         StructureStart structureStart = (StructureStart)object;
         if (structureStart.isSizeableStructure() && structureStart.isValidForPostProcess(chunkCoordIntPair) && structureStart.getBoundingBox().intersectsWith(n, n2, n + 15, n2 + 15)) {
            structureStart.generateStructure(world, random, new StructureBoundingBox(n, n2, n + 15, n2 + 15));
            structureStart.setChunkProcessed(chunkCoordIntPair);
            flag = true;
            this.setStructureStart(structureStart.getChunkPosX(), structureStart.getChunkPosZ(), structureStart);
         }
      }

      return flag;
   }

   @Override
   public final void recursiveGenerate(World world, int n, int n2, int n3, int n4, ChunkPrimer chunkPrimer) {
      this.initializeStructureData(world);
      if (!this.longHashMap.containsItem(ChunkCoordIntPair.chunkXZ2Int(n, n2))) {
         this.rand.nextInt();

         try {
            if (this.canSpawnStructureAtCoords(n, n2)) {
               StructureStart structureStart = this.getStructureStart(n, n2);
               this.structureMap.put(ChunkCoordIntPair.chunkXZ2Int(n, n2), structureStart);
               this.longHashMap.add(ChunkCoordIntPair.chunkXZ2Int(n, n2), structureStart);
               this.setStructureStart(n, n2, structureStart);
            }
         } catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.makeCrashReport(throwable, "Exception preparing structure feature");
            CrashReportCategory crashReportCategory = crashReport.makeCategory("Feature being prepared");
            crashReportCategory.addCrashSectionCallable("Is feature chunk", () -> this.canSpawnStructureAtCoords(n, n2) ? "True" : "False");
            crashReportCategory.addCrashSection("Chunk location", String.format("%d,%d", n, n2));
            crashReportCategory.addCrashSectionCallable("Chunk pos hash", () -> String.valueOf(ChunkCoordIntPair.chunkXZ2Int(n, n2)));
            crashReportCategory.addCrashSectionCallable("Structure type", () -> this.getClass().getCanonicalName());
            throw new ReportedException(crashReport);
         }
      }
   }

   public BlockPos getClosestStrongholdPos(World world, BlockPos blockPos) {
      this.worldObj = world;
      this.initializeStructureData(world);
      this.rand.setSeed(world.getSeed());
      long l = this.rand.nextLong();
      long l2 = this.rand.nextLong();
      long l3 = (blockPos.getX() >> 4) * l;
      long l4 = (blockPos.getZ() >> 4) * l2;
      this.rand.setSeed(l3 ^ l4 ^ world.getSeed());
      this.recursiveGenerate(world, blockPos.getX() >> 4, blockPos.getZ() >> 4, 0, 0, null);
      double d = Double.MAX_VALUE;
      BlockPos blockPos2 = null;

      for (Object object : this.structureMap.values()) {
         StructureStart structureStart = (StructureStart)object;
         if (structureStart.isSizeableStructure()) {
            StructureComponent structureComponent = (StructureComponent)structureStart.getComponents().get(0);
            BlockPos boundingBoxCenter = structureComponent.getBoundingBoxCenter();
            double d2 = boundingBoxCenter.distanceSq(blockPos);
            if (d2 < d) {
               d = d2;
               blockPos2 = boundingBoxCenter;
            }
         }
      }

      if (blockPos2 != null) {
         return blockPos2;
      } else {
         List coordList = this.getCoordList();
         if (coordList != null) {
            BlockPos blockPos4 = null;

            for (Object object2 : coordList) {
               double d3 = ((BlockPos)object2).distanceSq(blockPos);
               if (d3 < d) {
                  d = d3;
                  blockPos4 = (BlockPos)object2;
               }
            }

            return blockPos4;
         } else {
            return null;
         }
      }
   }

   public boolean isPositionInStructure(World world, BlockPos blockPos) {
      this.initializeStructureData(world);

      for (Object object : this.structureMap.values()) {
         StructureStart structureStart = (StructureStart)object;
         if (structureStart.isSizeableStructure() && structureStart.getBoundingBox().isVecInside(blockPos)) {
            return true;
         }
      }

      return false;
   }

   private void initializeStructureData(World world) {
      if (this.structureData == null) {
         if (Reflector.reflectorMethod88.isActive()) {
            MapStorage mapStorage = (MapStorage)Reflector.createObject4(world, Reflector.reflectorMethod88);
            this.structureData = (MapGenStructureData)mapStorage.loadData(MapGenStructureData.class, this.getStructureName());
         } else {
            this.structureData = (MapGenStructureData)world.loadItemData(MapGenStructureData.class, this.getStructureName());
         }

         if (this.structureData == null) {
            this.structureData = new MapGenStructureData(this.getStructureName());
            if (Reflector.reflectorMethod88.isActive()) {
               MapStorage mapStorage2 = (MapStorage)Reflector.createObject4(world, Reflector.reflectorMethod88);
               mapStorage2.setData(this.getStructureName(), this.structureData);
            } else {
               world.setItemData(this.getStructureName(), this.structureData);
            }
         } else {
            NBTTagCompound tagCompound = this.structureData.getTagCompound();

            for (String string : tagCompound.getKeySet()) {
               NBTBase nbtBase = tagCompound.getTag(string);
               if (nbtBase.getId() == 10) {
                  NBTTagCompound nbtTagCompound = (NBTTagCompound)nbtBase;
                  if (nbtTagCompound.hasKey("ChunkX") && nbtTagCompound.hasKey("ChunkZ")) {
                     int n = nbtTagCompound.getInteger("ChunkX");
                     int n2 = nbtTagCompound.getInteger("ChunkZ");
                     StructureStart structureStart = MapGenStructureIO.getStructureStart(nbtTagCompound, world);
                     if (structureStart != null) {
                        this.structureMap.put(ChunkCoordIntPair.chunkXZ2Int(n, n2), structureStart);
                        this.longHashMap.add(ChunkCoordIntPair.chunkXZ2Int(n, n2), structureStart);
                     }
                  }
               }
            }
         }
      }
   }

   public List getCoordList() {
      return null;
   }

   public StructureStart getStructureAt(BlockPos blockPos) {
      for (Object object : this.structureMap.values()) {
         StructureStart structureStart = (StructureStart)object;
         if (structureStart.isSizeableStructure() && structureStart.getBoundingBox().isVecInside(blockPos)) {
            for (StructureComponent structureComponent : structureStart.getComponents()) {
               if (structureComponent.getBoundingBox().isVecInside(blockPos)) {
                  return structureStart;
               }
            }
         }
      }

      return null;
   }

   public MapGenStructure() {
      this.longHashMap = new LongHashMap();
   }
}
