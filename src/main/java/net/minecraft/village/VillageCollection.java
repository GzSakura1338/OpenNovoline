package net.minecraft.village;

import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.material.Material;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.WorldSavedData;

public class VillageCollection extends WorldSavedData {
   private final List<BlockPos> villagerPositionsList = Lists.<BlockPos>newArrayList();
   private World worldObj;
   private final List<Village> villageList;
   private int tickCounter;
   private final List<VillageDoorInfo> newDoors = Lists.<VillageDoorInfo>newArrayList();

   private int countBlocksCanSeeSky(BlockPos blockPos, EnumFacing enumFacing, int n) {
      int n2 = 0;

      for (int i = 1; i <= 5; i++) {
         if (this.worldObj.canSeeSky(blockPos.offset(enumFacing, i))) {
            if (++n2 >= n) {
               return n2;
            }
         }
      }

      return n2;
   }

   private void removeAnnihilatedVillages() {
      Iterator iterator = this.villageList.iterator();

      while (iterator.hasNext()) {
         Village village = (Village)iterator.next();
         if (village.isAnnihilated()) {
            iterator.remove();
            this.markDirty();
         }
      }
   }

   private void addDoorsAround(BlockPos blockPos) {
      int n = 16;
      int n2 = 4;
      int n3 = 16;

      for (int i = -n; i < n; i++) {
         for (int j = -n2; j < n2; j++) {
            for (int k = -n3; k < n3; k++) {
               BlockPos blockPos2 = blockPos.add(i, j, k);
               if (this.isWoodDoor(blockPos2)) {
                  VillageDoorInfo villageDoorInfo = this.checkDoorExistence(blockPos2);
                  if (villageDoorInfo == null) {
                     this.addToNewDoorsList(blockPos2);
                  } else {
                     villageDoorInfo.setLastActivityTimestamp(this.tickCounter);
                  }
               }
            }
         }
      }
   }

   public void addToVillagerPositionList(BlockPos blockPos) {
      if (this.villagerPositionsList.size() <= 64 && !this.positionInList(blockPos)) {
         this.villagerPositionsList.add(blockPos);
      }
   }

   private void dropOldestVillagerPosition() {
      if (!this.villagerPositionsList.isEmpty()) {
         this.addDoorsAround((BlockPos)this.villagerPositionsList.remove(0));
      }
   }

   public static String fileNameForProvider(WorldProvider worldProvider) {
      return "villages" + worldProvider.getInternalNameSuffix();
   }

   private VillageDoorInfo checkDoorExistence(BlockPos blockPos) {
      for (VillageDoorInfo villageDoorInfo : this.newDoors) {
         if (villageDoorInfo.getDoorBlockPos().getX() == blockPos.getX()
            && villageDoorInfo.getDoorBlockPos().getZ() == blockPos.getZ()
            && Math.abs(villageDoorInfo.getDoorBlockPos().getY() - blockPos.getY()) <= 1) {
            return villageDoorInfo;
         }
      }

      for (Village village : this.villageList) {
         VillageDoorInfo villageDoorInfo2 = village.getExistedDoor(blockPos);
         if (villageDoorInfo2 != null) {
            return villageDoorInfo2;
         }
      }

      return null;
   }

   private boolean isWoodDoor(BlockPos blockPos) {
      Block block = this.worldObj.getBlockState(blockPos).getBlock();
      return block instanceof BlockDoor && block.getMaterial() == Material.wood;
   }

   public void tick() {
      this.tickCounter++;

      for (Village village : this.villageList) {
         village.tick(this.tickCounter);
      }

      this.removeAnnihilatedVillages();
      this.dropOldestVillagerPosition();
      this.addNewDoorsToVillageOrCreateVillage();
      if (this.tickCounter % 400 == 0) {
         this.markDirty();
      }
   }

   private boolean positionInList(BlockPos blockPos) {
      for (BlockPos blockPos2 : this.villagerPositionsList) {
         if (blockPos2.equals(blockPos)) {
            return true;
         }
      }

      return false;
   }

   public Village getNearestVillage(BlockPos blockPos, int n) {
      Village village = null;
      double d = Float.MAX_VALUE;

      for (Village village2 : this.villageList) {
         double d2 = village2.getCenter().distanceSq(blockPos);
         if (d2 < d) {
            float f = n + village2.getVillageRadius();
            if (d2 <= f * f) {
               village = village2;
               d = d2;
            }
         }
      }

      return village;
   }

   public void setWorldsForAll(World world) {
      this.worldObj = world;

      for (Village village : this.villageList) {
         village.setWorld(world);
      }
   }

   @Override
   public void writeToNBT(NBTTagCompound nbtTagCompound) {
      nbtTagCompound.setInteger("Tick", this.tickCounter);
      NBTTagList nbtTagList = new NBTTagList();

      for (Village village : this.villageList) {
         NBTTagCompound nbtTagCompound2 = new NBTTagCompound();
         village.writeVillageDataToNBT(nbtTagCompound2);
         nbtTagList.appendTag(nbtTagCompound2);
      }

      nbtTagCompound.setTag("Villages", nbtTagList);
   }

   private void addToNewDoorsList(BlockPos blockPos) {
      EnumFacing enumFacing = EnumFacing.getHorizontal(BlockDoor.combineMetadata(this.worldObj, blockPos) & 3).rotateYCCW();
      EnumFacing opposite = enumFacing.getOpposite();
      int n = this.countBlocksCanSeeSky(blockPos, enumFacing, 5);
      int n2 = this.countBlocksCanSeeSky(blockPos, opposite, n + 1);
      if (n != n2) {
         this.newDoors.add(new VillageDoorInfo(blockPos, n < n2 ? enumFacing : opposite, this.tickCounter));
      }
   }

   public VillageCollection(String mapName) {
      super(mapName);
      this.villageList = Lists.<Village>newArrayList();
   }

   @Override
   public void readFromNBT(NBTTagCompound nbtTagCompound) {
      this.tickCounter = nbtTagCompound.getInteger("Tick");
      NBTTagList nbtTagList = nbtTagCompound.getTagList("Villages", 10);

      for (int i = 0; i < nbtTagList.tagCount(); i++) {
         NBTTagCompound nbtTagCompound2 = nbtTagList.getCompoundTagAt(i);
         Village village = new Village();
         village.readVillageDataFromNBT(nbtTagCompound2);
         this.villageList.add(village);
      }
   }

   public List<Village> getVillageList() {
      return this.villageList;
   }

   private void addNewDoorsToVillageOrCreateVillage() {
      for (VillageDoorInfo villageDoorInfo : this.newDoors) {
         Village village = this.getNearestVillage(villageDoorInfo.getDoorBlockPos(), 32);
         if (village == null) {
            village = new Village(this.worldObj);
            this.villageList.add(village);
            this.markDirty();
         }

         village.addVillageDoorInfo(villageDoorInfo);
      }

      this.newDoors.clear();
   }

   public VillageCollection(World world) {
      super(fileNameForProvider(world.provider));
      this.villageList = Lists.<Village>newArrayList();
      this.worldObj = world;
      this.markDirty();
   }
}
