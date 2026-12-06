package net.minecraft.world.gen.structure;

import java.util.Iterator;
import java.util.LinkedList;
import java.util.Random;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.World;

public abstract class StructureStart {
   private int chunkPosX;
   public LinkedList<StructureComponent> components = new LinkedList();
   public StructureBoundingBox boundingBox;
   private int chunkPosZ;

   public int getChunkPosX() {
      return this.chunkPosX;
   }

   public void setRandomHeight(World world, Random random, int n, int n2) {
      int n3 = n2 - n + 1 - this.boundingBox.getYSize();
      int n4;
      if (n3 > 1) {
         n4 = n + random.nextInt(n3);
      } else {
         n4 = n;
      }

      int n5 = n4 - this.boundingBox.minY;
      this.boundingBox.offset(0, n5, 0);

      for (StructureComponent structureComponent : this.components) {
         structureComponent.offset(0, n5, 0);
      }
   }

   public void updateBoundingBox() {
      this.boundingBox = StructureBoundingBox.getNewBoundingBox();

      for (StructureComponent structureComponent : this.components) {
         this.boundingBox.expandTo(structureComponent.getBoundingBox());
      }
   }

   public int getChunkPosZ() {
      return this.chunkPosZ;
   }

   public void readStructureComponentsFromNBT(World world, NBTTagCompound nbtTagCompound) {
      this.chunkPosX = nbtTagCompound.getInteger("ChunkX");
      this.chunkPosZ = nbtTagCompound.getInteger("ChunkZ");
      if (nbtTagCompound.hasKey("BB")) {
         this.boundingBox = new StructureBoundingBox(nbtTagCompound.getIntArray("BB"));
      }

      NBTTagList nbtTagList = nbtTagCompound.getTagList("Children", 10);

      for (int i = 0; i < nbtTagList.tagCount(); i++) {
         this.components.add(MapGenStructureIO.getStructureComponent(nbtTagList.getCompoundTagAt(i), world));
      }

      this.readFromNBT(nbtTagCompound);
   }

   public void readFromNBT(NBTTagCompound nbtTagCompound) {
   }

   public void writeToNBT(NBTTagCompound nbtTagCompound) {
   }

   public void setChunkProcessed(ChunkCoordIntPair chunkCoordIntPair) {
   }

   public LinkedList<StructureComponent> getComponents() {
      return this.components;
   }

   public void generateStructure(World world, Random random, StructureBoundingBox structureBoundingBox) {
      Iterator iterator = this.components.iterator();

      while (iterator.hasNext()) {
         StructureComponent structureComponent = (StructureComponent)iterator.next();
         if (structureComponent.getBoundingBox().intersectsWith(structureBoundingBox) && !structureComponent.addComponentParts(world, random, structureBoundingBox)) {
            iterator.remove();
         }
      }
   }

   public boolean isSizeableStructure() {
      return true;
   }

   public StructureStart(int chunkPosX, int chunkPosZ) {
      this.chunkPosX = chunkPosX;
      this.chunkPosZ = chunkPosZ;
   }

   public StructureStart() {
   }

   public NBTTagCompound writeStructureComponentsToNBT(int n, int n2) {
      NBTTagCompound nbtTagCompound = new NBTTagCompound();
      nbtTagCompound.setString("id", MapGenStructureIO.getStructureStartName(this));
      nbtTagCompound.setInteger("ChunkX", n);
      nbtTagCompound.setInteger("ChunkZ", n2);
      nbtTagCompound.setTag("BB", this.boundingBox.toNBTTagIntArray());
      NBTTagList nbtTagList = new NBTTagList();

      for (StructureComponent structureComponent : this.components) {
         nbtTagList.appendTag(structureComponent.createStructureBaseNBT());
      }

      nbtTagCompound.setTag("Children", nbtTagList);
      this.writeToNBT(nbtTagCompound);
      return nbtTagCompound;
   }

   public boolean isValidForPostProcess(ChunkCoordIntPair chunkCoordIntPair) {
      return true;
   }

   public void markAvailableHeight(World world, Random random, int n) {
      int n2 = world.getSeaLevel() - n;
      int n3 = this.boundingBox.getYSize() + 1;
      if (n3 < n2) {
         n3 += random.nextInt(n2 - n3);
      }

      int n4 = n3 - this.boundingBox.maxY;
      this.boundingBox.offset(0, n4, 0);

      for (StructureComponent structureComponent : this.components) {
         structureComponent.offset(0, n4, 0);
      }
   }

   public StructureBoundingBox getBoundingBox() {
      return this.boundingBox;
   }
}
