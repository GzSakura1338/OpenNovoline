package net.minecraft.village;

import wtf.novoline.utils.Vec3d;
import com.google.common.collect.Lists;
import com.mojang.authlib.GameProfile;
import java.util.Iterator;
import java.util.List;
import java.util.TreeMap;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.management.PlayerProfileCache;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class Village {
   private BlockPos centerHelper;
   private BlockPos center;
   private int noBreedTicks;
   private final List<VillageDoorInfo> villageDoorInfoList = Lists.<VillageDoorInfo>newArrayList();
   private int villageRadius;
   private int tickCounter;
   private List<Village.VillageAggressor> villageAgressors;
   private World worldObj;
   private TreeMap<String, Integer> playerReputation;
   private int numIronGolems;
   private int numVillagers;
   private int lastAddDoorTimestamp;

   private void updateNumVillagers() {
      List list = this.worldObj
         .getEntitiesWithinAABB(
            EntityVillager.class,
            new AxisAlignedBB(
               this.center.getX() - this.villageRadius,
               this.center.getY() - 4,
               this.center.getZ() - this.villageRadius,
               this.center.getX() + this.villageRadius,
               this.center.getY() + 4,
               this.center.getZ() + this.villageRadius
            )
         );
      this.numVillagers = list.size();
      if (this.numVillagers == 0) {
         this.playerReputation.clear();
      }
   }

   public VillageDoorInfo getExistedDoor(BlockPos blockPos) {
      if (this.center.distanceSq(blockPos) > this.villageRadius * this.villageRadius) {
         return null;
      } else {
         for (VillageDoorInfo villageDoorInfo : this.villageDoorInfoList) {
            if (villageDoorInfo.getDoorBlockPos().getX() == blockPos.getX()
               && villageDoorInfo.getDoorBlockPos().getZ() == blockPos.getZ()
               && Math.abs(villageDoorInfo.getDoorBlockPos().getY() - blockPos.getY()) <= 1) {
               return villageDoorInfo;
            }
         }

         return null;
      }
   }

   public void addVillageDoorInfo(VillageDoorInfo villageDoorInfo) {
      this.villageDoorInfoList.add(villageDoorInfo);
      this.centerHelper = this.centerHelper.add(villageDoorInfo.getDoorBlockPos());
      this.updateVillageRadiusAndCenter();
      this.lastAddDoorTimestamp = villageDoorInfo.getInsidePosY();
   }

   public void readVillageDataFromNBT(NBTTagCompound nbtTagCompound) {
      this.numVillagers = nbtTagCompound.getInteger("PopSize");
      this.villageRadius = nbtTagCompound.getInteger("Radius");
      this.numIronGolems = nbtTagCompound.getInteger("Golems");
      this.lastAddDoorTimestamp = nbtTagCompound.getInteger("Stable");
      this.tickCounter = nbtTagCompound.getInteger("Tick");
      this.noBreedTicks = nbtTagCompound.getInteger("MTick");
      this.center = new BlockPos(nbtTagCompound.getInteger("CX"), nbtTagCompound.getInteger("CY"), nbtTagCompound.getInteger("CZ"));
      this.centerHelper = new BlockPos(nbtTagCompound.getInteger("ACX"), nbtTagCompound.getInteger("ACY"), nbtTagCompound.getInteger("ACZ"));
      NBTTagList nbtTagList = nbtTagCompound.getTagList("Doors", 10);

      for (int i = 0; i < nbtTagList.tagCount(); i++) {
         NBTTagCompound nbtTagCompound2 = nbtTagList.getCompoundTagAt(i);
         VillageDoorInfo villageDoorInfo = new VillageDoorInfo(
            new BlockPos(nbtTagCompound2.getInteger("X"), nbtTagCompound2.getInteger("Y"), nbtTagCompound2.getInteger("Z")),
            nbtTagCompound2.getInteger("IDX"),
            nbtTagCompound2.getInteger("IDZ"),
            nbtTagCompound2.getInteger("TS")
         );
         this.villageDoorInfoList.add(villageDoorInfo);
      }

      NBTTagList nbtTagList2 = nbtTagCompound.getTagList("Players", 10);

      for (int j = 0; j < nbtTagList2.tagCount(); j++) {
         NBTTagCompound nbtTagCompound3 = nbtTagList2.getCompoundTagAt(j);
         if (nbtTagCompound3.hasKey("UUID")) {
            PlayerProfileCache playerProfileCache = MinecraftServer.getServer().getPlayerProfileCache();
            GameProfile gameProfile = playerProfileCache.getProfileByUUID(UUID.fromString(nbtTagCompound3.getString("UUID")));
            if (gameProfile != null) {
               this.playerReputation.put(gameProfile.getName(), nbtTagCompound3.getInteger("S"));
            }
         } else {
            this.playerReputation.put(nbtTagCompound3.getString("Name"), nbtTagCompound3.getInteger("S"));
         }
      }
   }

   public void addOrRenewAgressor(EntityLivingBase entityLivingBase) {
      for (Village.VillageAggressor villageAggressor : this.villageAgressors) {
         if (villageAggressor.agressor == entityLivingBase) {
            villageAggressor.agressionTime = this.tickCounter;
            return;
         }
      }

      this.villageAgressors.add(new Village.VillageAggressor(entityLivingBase, this.tickCounter));
   }

   public int getReputationForPlayer(String string) {
      Integer integer = (Integer)this.playerReputation.get(string);
      return integer != null ? integer : 0;
   }

   public EntityPlayer getNearestTargetPlayer(EntityLivingBase entityLivingBase) {
      double d = Double.MAX_VALUE;
      EntityPlayer entityPlayer = null;

      for (String string : this.playerReputation.keySet()) {
         if (this.isPlayerReputationTooLow(string)) {
            EntityPlayer entityPlayer2 = this.worldObj.getPlayerEntityByName(string);
            if (entityPlayer2 != null) {
               double d2 = entityPlayer2.getDistanceSqToEntity(entityLivingBase);
               if (d2 <= d) {
                  entityPlayer = entityPlayer2;
                  d = d2;
               }
            }
         }
      }

      return entityPlayer;
   }

   private Vec3d findRandomSpawnPos(BlockPos blockPos, int n, int n2, int n3) {
      for (int i = 0; i < 10; i++) {
         BlockPos blockPos2 = blockPos.add(this.worldObj.rand.nextInt(16) - 8, this.worldObj.rand.nextInt(6) - 3, this.worldObj.rand.nextInt(16) - 8);
         if (this.isBlockPosWithinSqVillageRadius(blockPos2) && this.isAreaClearAround(new BlockPos(n, n2, n3), blockPos2)) {
            return new Vec3d(blockPos2.getX(), blockPos2.getY(), blockPos2.getZ());
         }
      }

      return null;
   }

   private void updateVillageRadiusAndCenter() {
      int n = this.villageDoorInfoList.size();
      if (n == 0) {
         this.center = new BlockPos(0, 0, 0);
         this.villageRadius = 0;
      } else {
         this.center = new BlockPos(this.centerHelper.getX() / n, this.centerHelper.getY() / n, this.centerHelper.getZ() / n);
         int n2 = 0;

         for (VillageDoorInfo villageDoorInfo : this.villageDoorInfoList) {
            n2 = Math.max(villageDoorInfo.getDistanceToDoorBlockSq(this.center), n2);
         }

         this.villageRadius = Math.max(32, (int)Math.sqrt(n2) + 1);
      }
   }

   public int getNumVillagers() {
      return this.numVillagers;
   }

   public void writeVillageDataToNBT(NBTTagCompound nbtTagCompound) {
      nbtTagCompound.setInteger("PopSize", this.numVillagers);
      nbtTagCompound.setInteger("Radius", this.villageRadius);
      nbtTagCompound.setInteger("Golems", this.numIronGolems);
      nbtTagCompound.setInteger("Stable", this.lastAddDoorTimestamp);
      nbtTagCompound.setInteger("Tick", this.tickCounter);
      nbtTagCompound.setInteger("MTick", this.noBreedTicks);
      nbtTagCompound.setInteger("CX", this.center.getX());
      nbtTagCompound.setInteger("CY", this.center.getY());
      nbtTagCompound.setInteger("CZ", this.center.getZ());
      nbtTagCompound.setInteger("ACX", this.centerHelper.getX());
      nbtTagCompound.setInteger("ACY", this.centerHelper.getY());
      nbtTagCompound.setInteger("ACZ", this.centerHelper.getZ());
      NBTTagList nbtTagList = new NBTTagList();

      for (VillageDoorInfo villageDoorInfo : this.villageDoorInfoList) {
         NBTTagCompound nbtTagCompound2 = new NBTTagCompound();
         nbtTagCompound2.setInteger("X", villageDoorInfo.getDoorBlockPos().getX());
         nbtTagCompound2.setInteger("Y", villageDoorInfo.getDoorBlockPos().getY());
         nbtTagCompound2.setInteger("Z", villageDoorInfo.getDoorBlockPos().getZ());
         nbtTagCompound2.setInteger("IDX", villageDoorInfo.getInsideOffsetX());
         nbtTagCompound2.setInteger("IDZ", villageDoorInfo.getInsideOffsetZ());
         nbtTagCompound2.setInteger("TS", villageDoorInfo.getInsidePosY());
         nbtTagList.appendTag(nbtTagCompound2);
      }

      nbtTagCompound.setTag("Doors", nbtTagList);
      NBTTagList nbtTagList2 = new NBTTagList();

      for (String string : this.playerReputation.keySet()) {
         NBTTagCompound nbtTagCompound3 = new NBTTagCompound();
         PlayerProfileCache playerProfileCache = MinecraftServer.getServer().getPlayerProfileCache();
         GameProfile gameProfile = playerProfileCache.getGameProfileForUsername(string);
         if (gameProfile != null) {
            nbtTagCompound3.setString("UUID", gameProfile.getId().toString());
            nbtTagCompound3.setInteger("S", (Integer)this.playerReputation.get(string));
            nbtTagList2.appendTag(nbtTagCompound3);
         }
      }

      nbtTagCompound.setTag("Players", nbtTagList2);
   }

   private void updateNumIronGolems() {
      List list = this.worldObj
         .getEntitiesWithinAABB(
            EntityIronGolem.class,
            new AxisAlignedBB(
               this.center.getX() - this.villageRadius,
               this.center.getY() - 4,
               this.center.getZ() - this.villageRadius,
               this.center.getX() + this.villageRadius,
               this.center.getY() + 4,
               this.center.getZ() + this.villageRadius
            )
         );
      this.numIronGolems = list.size();
   }

   private void removeDeadAndOldAgressors() {
      Iterator iterator = this.villageAgressors.iterator();

      while (iterator.hasNext()) {
         Village.VillageAggressor villageAggressor = (Village.VillageAggressor)iterator.next();
         if (!villageAggressor.agressor.isEntityAlive() || Math.abs(this.tickCounter - villageAggressor.agressionTime) > 300) {
            iterator.remove();
         }
      }
   }

   public VillageDoorInfo getDoorInfo(BlockPos blockPos) {
      VillageDoorInfo villageDoorInfo = null;
      int n = Integer.MAX_VALUE;

      for (VillageDoorInfo villageDoorInfo2 : this.villageDoorInfoList) {
         int n2 = villageDoorInfo2.getDistanceToDoorBlockSq(blockPos);
         if (n2 > 256) {
            n2 *= 1000;
         } else {
            n2 = villageDoorInfo2.getDoorOpeningRestrictionCounter();
         }

         if (n2 < n) {
            villageDoorInfo = villageDoorInfo2;
            n = n2;
         }
      }

      return villageDoorInfo;
   }

   public boolean isBlockPosWithinSqVillageRadius(BlockPos blockPos) {
      return this.center.distanceSq(blockPos) < this.villageRadius * this.villageRadius;
   }

   public void endMatingSeason() {
      this.noBreedTicks = this.tickCounter;
   }

   public void setDefaultPlayerReputation(int n) {
      for (String string : this.playerReputation.keySet()) {
         this.setReputationForPlayer(string, n);
      }
   }

   public boolean isAnnihilated() {
      return this.villageDoorInfoList.isEmpty();
   }

   private boolean isWoodDoor(BlockPos blockPos) {
      Block block = this.worldObj.getBlockState(blockPos).getBlock();
      return block instanceof BlockDoor && block.getMaterial() == Material.wood;
   }

   public int getVillageRadius() {
      return this.villageRadius;
   }

   public void tick(int n) {
      this.tickCounter = n;
      this.removeDeadAndOutOfRangeDoors();
      this.removeDeadAndOldAgressors();
      if (n % 20 == 0) {
         this.updateNumVillagers();
      }

      if (n % 30 == 0) {
         this.updateNumIronGolems();
      }

      int n2 = this.numVillagers / 10;
      if (this.numIronGolems < n2 && this.villageDoorInfoList.size() > 20 && this.worldObj.rand.nextInt(7000) == 0) {
         Vec3d vec3d = this.findRandomSpawnPos(this.center, 2, 4, 2);
         if (vec3d != null) {
            EntityIronGolem entityIronGolem = new EntityIronGolem(this.worldObj);
            entityIronGolem.setPosition(vec3d.doubleValue, vec3d.doubleValue3, vec3d.doubleValue2);
            this.worldObj.spawnEntityInWorld(entityIronGolem);
            this.numIronGolems++;
         }
      }
   }

   public VillageDoorInfo getNearestDoor(BlockPos blockPos) {
      VillageDoorInfo villageDoorInfo = null;
      int n = Integer.MAX_VALUE;

      for (VillageDoorInfo villageDoorInfo2 : this.villageDoorInfoList) {
         int n2 = villageDoorInfo2.getDistanceToDoorBlockSq(blockPos);
         if (n2 < n) {
            villageDoorInfo = villageDoorInfo2;
            n = n2;
         }
      }

      return villageDoorInfo;
   }

   private void removeDeadAndOutOfRangeDoors() {
      boolean flag = false;
      boolean flag2 = this.worldObj.rand.nextInt(50) == 0;
      Iterator iterator = this.villageDoorInfoList.iterator();

      while (iterator.hasNext()) {
         VillageDoorInfo villageDoorInfo = (VillageDoorInfo)iterator.next();
         if (flag2) {
            villageDoorInfo.resetDoorOpeningRestrictionCounter();
         }

         if (!this.isWoodDoor(villageDoorInfo.getDoorBlockPos()) || Math.abs(this.tickCounter - villageDoorInfo.getInsidePosY()) > 1200) {
            this.centerHelper = this.centerHelper.subtract(villageDoorInfo.getDoorBlockPos());
            flag = true;
            villageDoorInfo.setIsDetachedFromVillageFlag(true);
            iterator.remove();
         }
      }

      if (flag) {
         this.updateVillageRadiusAndCenter();
      }
   }

   public int getTicksSinceLastDoorAdding() {
      return this.tickCounter - this.lastAddDoorTimestamp;
   }

   public EntityLivingBase findNearestVillageAggressor(EntityLivingBase entityLivingBase) {
      double d = Double.MAX_VALUE;
      Village.VillageAggressor villageAggressor = null;

      for (Village.VillageAggressor villageAggressor2 : this.villageAgressors) {
         double d2 = villageAggressor2.agressor.getDistanceSqToEntity(entityLivingBase);
         if (d2 <= d) {
            villageAggressor = villageAggressor2;
            d = d2;
         }
      }

      return villageAggressor != null ? villageAggressor.agressor : null;
   }

   public boolean isMatingSeason() {
      return this.noBreedTicks == 0 || this.tickCounter - this.noBreedTicks >= 3600;
   }

   public BlockPos getCenter() {
      return this.center;
   }

   public int setReputationForPlayer(String string, int n) {
      int n2 = this.getReputationForPlayer(string);
      int n3 = MathHelper.clamp_int(n2 + n, -30, 10);
      this.playerReputation.put(string, n3);
      return n3;
   }

   public void setWorld(World world) {
      this.worldObj = world;
   }

   public int getNumVillageDoors() {
      return this.villageDoorInfoList.size();
   }

   public Village() {
      this.centerHelper = BlockPos.ORIGIN;
      this.center = BlockPos.ORIGIN;
      this.playerReputation = new TreeMap();
      this.villageAgressors = Lists.<Village.VillageAggressor>newArrayList();
   }

   public boolean isPlayerReputationTooLow(String string) {
      return this.getReputationForPlayer(string) <= -15;
   }

   private boolean isAreaClearAround(BlockPos blockPos, BlockPos blockPos2) {
      if (!World.doesBlockHaveSolidTopSurface(this.worldObj, blockPos2.down())) {
         return false;
      } else {
         int n = blockPos2.getX() - blockPos.getX() / 2;
         int n2 = blockPos2.getZ() - blockPos.getZ() / 2;

         for (int i = n; i < n + blockPos.getX(); i++) {
            for (int j = blockPos2.getY(); j < blockPos2.getY() + blockPos.getY(); j++) {
               for (int k = n2; k < n2 + blockPos.getZ(); k++) {
                  if (this.worldObj.getBlockState(new BlockPos(i, j, k)).getBlock().isNormalCube()) {
                     return false;
                  }
               }
            }
         }

         return true;
      }
   }

   public List<VillageDoorInfo> getVillageDoorInfoList() {
      return this.villageDoorInfoList;
   }

   public Village(World worldObj) {
      this.centerHelper = BlockPos.ORIGIN;
      this.center = BlockPos.ORIGIN;
      this.playerReputation = new TreeMap();
      this.villageAgressors = Lists.<Village.VillageAggressor>newArrayList();
      this.worldObj = worldObj;
   }

   public class VillageAggressor {
      public int agressionTime;
      public EntityLivingBase agressor;

      public VillageAggressor(EntityLivingBase agressor, int agressionTime) {
         this.agressor = agressor;
         this.agressionTime = agressionTime;
      }
   }
}
