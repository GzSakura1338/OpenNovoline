package net.minecraft.tileentity;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.WeightedRandom;
import net.minecraft.world.World;
import org.apache.commons.lang3.StringUtils;

public abstract class MobSpawnerBaseLogic {
   private int spawnRange;
   private int spawnDelay = 20;
   private final List<MobSpawnerBaseLogic.WeightedRandomMinecart> minecartToSpawn;
   private MobSpawnerBaseLogic.WeightedRandomMinecart randomEntity;
   private int spawnCount;
   private Entity cachedEntity;
   private int activatingRangeFromPlayer;
   private int maxNearbyEntities;
   private int minSpawnDelay;
   private double mobRotation;
   private String mobID = "Pig";
   private int maxSpawnDelay;
   private double prevMobRotation;

   public abstract BlockPos getSpawnerPosition();

   public double getPrevMobRotation() {
      return this.prevMobRotation;
   }

   public void updateSpawner() {
      if (this.isActivated()) {
         BlockPos spawnerPosition = this.getSpawnerPosition();
         if (this.getSpawnerWorld().isRemote) {
            double d = spawnerPosition.getX() + this.getSpawnerWorld().rand.nextFloat();
            double d2 = spawnerPosition.getY() + this.getSpawnerWorld().rand.nextFloat();
            double d3 = spawnerPosition.getZ() + this.getSpawnerWorld().rand.nextFloat();
            this.getSpawnerWorld().spawnParticle(EnumParticleTypes.SMOKE_NORMAL, d, d2, d3, 0.0, 0.0, 0.0);
            this.getSpawnerWorld().spawnParticle(EnumParticleTypes.FLAME, d, d2, d3, 0.0, 0.0, 0.0);
            if (this.spawnDelay > 0) {
               this.spawnDelay--;
            }

            this.prevMobRotation = this.mobRotation;
            this.mobRotation = (this.mobRotation + 1000.0F / (this.spawnDelay + 200.0F)) % 360.0;
         } else {
            if (this.spawnDelay == -1) {
               this.resetTimer();
            }

            if (this.spawnDelay > 0) {
               this.spawnDelay--;
               return;
            }

            boolean flag = false;

            for (int i = 0; i < this.spawnCount; i++) {
               Entity entity = EntityList.createEntityByName(this.getEntityNameToSpawn(), this.getSpawnerWorld());
               if (entity == null) {
                  return;
               }

               int n = this.getSpawnerWorld()
                  .getEntitiesWithinAABB(
                     entity.getClass(),
                     new AxisAlignedBB(spawnerPosition.getX(), spawnerPosition.getY(), spawnerPosition.getZ(), spawnerPosition.getX() + 1, spawnerPosition.getY() + 1, spawnerPosition.getZ() + 1)
                        .expand(this.spawnRange, this.spawnRange, this.spawnRange)
                  )
                  .size();
               if (n >= this.maxNearbyEntities) {
                  this.resetTimer();
                  return;
               }

               double d4 = spawnerPosition.getX() + (this.getSpawnerWorld().rand.nextDouble() - this.getSpawnerWorld().rand.nextDouble()) * this.spawnRange + 0.5;
               double d5 = spawnerPosition.getY() + this.getSpawnerWorld().rand.nextInt(3) - 1;
               double d6 = spawnerPosition.getZ() + (this.getSpawnerWorld().rand.nextDouble() - this.getSpawnerWorld().rand.nextDouble()) * this.spawnRange + 0.5;
               EntityLiving entityLiving = entity instanceof EntityLiving ? (EntityLiving)entity : null;
               entity.setLocationAndAngles(d4, d5, d6, this.getSpawnerWorld().rand.nextFloat() * 360.0F, 0.0F);
               if (entityLiving == null || entityLiving.getCanSpawnHere() && entityLiving.isNotColliding()) {
                  this.spawnNewEntity(entity, true);
                  this.getSpawnerWorld().playAuxSFX(2004, spawnerPosition, 0);
                  if (entityLiving != null) {
                     entityLiving.spawnExplosionParticle();
                  }

                  flag = true;
               }
            }

            if (flag) {
               this.resetTimer();
            }
         }
      }
   }

   private MobSpawnerBaseLogic.WeightedRandomMinecart getRandomEntity() {
      return this.randomEntity;
   }

   public abstract void broadcastEvent(int n);

   private Entity spawnNewEntity(Entity entity, boolean flag) {
      if (this.getRandomEntity() != null) {
         NBTTagCompound nbtTagCompound = new NBTTagCompound();
         entity.writeToNBTOptional(nbtTagCompound);

         for (String string : this.getRandomEntity().nbtData.getKeySet()) {
            NBTBase nbtBase = this.getRandomEntity().nbtData.getTag(string);
            nbtTagCompound.setTag(string, nbtBase.copy());
         }

         entity.readFromNBT(nbtTagCompound);
         if (entity.worldObj != null && flag) {
            entity.worldObj.spawnEntityInWorld(entity);
         }

         Entity entity2 = entity;

         while (nbtTagCompound.hasKey("Riding", 10)) {
            NBTTagCompound nbtTagCompound2 = nbtTagCompound.getCompoundTag("Riding");
            Entity entity3 = EntityList.createEntityByName(nbtTagCompound2.getString("id"), entity.worldObj);
            if (entity3 != null) {
               NBTTagCompound nbtTagCompound3 = new NBTTagCompound();
               entity3.writeToNBTOptional(nbtTagCompound3);

               for (String string2 : nbtTagCompound2.getKeySet()) {
                  NBTBase nbtBase2 = nbtTagCompound2.getTag(string2);
                  nbtTagCompound3.setTag(string2, nbtBase2.copy());
               }

               entity3.readFromNBT(nbtTagCompound3);
               entity3.setLocationAndAngles(entity2.posX, entity2.posY, entity2.posZ, entity2.rotationYaw, entity2.rotationPitch);
               if (entity.worldObj != null && flag) {
                  entity.worldObj.spawnEntityInWorld(entity3);
               }

               entity2.mountEntity(entity3);
            }

            entity2 = entity3;
            nbtTagCompound = nbtTagCompound2;
         }
      } else if (entity instanceof EntityLivingBase && entity.worldObj != null && flag) {
         if (entity instanceof EntityLiving) {
            ((EntityLiving)entity).onInitialSpawn(entity.worldObj.getDifficultyForLocation(new BlockPos(entity)), (IEntityLivingData)null);
         }

         entity.worldObj.spawnEntityInWorld(entity);
      }

      return entity;
   }

   public boolean setDelayToMin(int n) {
      if (n == 1 && this.getSpawnerWorld().isRemote) {
         this.spawnDelay = this.minSpawnDelay;
         return true;
      } else {
         return false;
      }
   }

   private boolean isActivated() {
      BlockPos spawnerPosition = this.getSpawnerPosition();
      return this.getSpawnerWorld().isAnyPlayerWithinRangeAt(spawnerPosition.getX() + 0.5, spawnerPosition.getY() + 0.5, spawnerPosition.getZ() + 0.5, this.activatingRangeFromPlayer);
   }

   public void readFromNBT(NBTTagCompound nbtTagCompound) {
      this.mobID = nbtTagCompound.getString("EntityId");
      this.spawnDelay = nbtTagCompound.getShort("Delay");
      this.minecartToSpawn.clear();
      if (nbtTagCompound.hasKey("SpawnPotentials", 9)) {
         NBTTagList nbtTagList = nbtTagCompound.getTagList("SpawnPotentials", 10);

         for (int i = 0; i < nbtTagList.tagCount(); i++) {
            this.minecartToSpawn.add(new MobSpawnerBaseLogic.WeightedRandomMinecart(nbtTagList.getCompoundTagAt(i)));
         }
      }

      if (nbtTagCompound.hasKey("SpawnData", 10)) {
         this.setRandomEntity(new MobSpawnerBaseLogic.WeightedRandomMinecart(nbtTagCompound.getCompoundTag("SpawnData"), this.mobID));
      } else {
         this.setRandomEntity((MobSpawnerBaseLogic.WeightedRandomMinecart)null);
      }

      if (nbtTagCompound.hasKey("MinSpawnDelay", 99)) {
         this.minSpawnDelay = nbtTagCompound.getShort("MinSpawnDelay");
         this.maxSpawnDelay = nbtTagCompound.getShort("MaxSpawnDelay");
         this.spawnCount = nbtTagCompound.getShort("SpawnCount");
      }

      if (nbtTagCompound.hasKey("MaxNearbyEntities", 99)) {
         this.maxNearbyEntities = nbtTagCompound.getShort("MaxNearbyEntities");
         this.activatingRangeFromPlayer = nbtTagCompound.getShort("RequiredPlayerRange");
      }

      if (nbtTagCompound.hasKey("SpawnRange", 99)) {
         this.spawnRange = nbtTagCompound.getShort("SpawnRange");
      }

      if (this.getSpawnerWorld() != null) {
         this.cachedEntity = null;
      }
   }

   public void writeToNBT(NBTTagCompound nbtTagCompound) {
      String entityNameToSpawn = this.getEntityNameToSpawn();
      if (!StringUtils.isEmpty(entityNameToSpawn)) {
         nbtTagCompound.setString("EntityId", entityNameToSpawn);
         nbtTagCompound.setShort("Delay", (short)this.spawnDelay);
         nbtTagCompound.setShort("MinSpawnDelay", (short)this.minSpawnDelay);
         nbtTagCompound.setShort("MaxSpawnDelay", (short)this.maxSpawnDelay);
         nbtTagCompound.setShort("SpawnCount", (short)this.spawnCount);
         nbtTagCompound.setShort("MaxNearbyEntities", (short)this.maxNearbyEntities);
         nbtTagCompound.setShort("RequiredPlayerRange", (short)this.activatingRangeFromPlayer);
         nbtTagCompound.setShort("SpawnRange", (short)this.spawnRange);
         if (this.getRandomEntity() != null) {
            nbtTagCompound.setTag("SpawnData", this.getRandomEntity().nbtData.copy());
         }

         if (this.getRandomEntity() != null || !this.minecartToSpawn.isEmpty()) {
            NBTTagList nbtTagList = new NBTTagList();
            if (!this.minecartToSpawn.isEmpty()) {
               for (MobSpawnerBaseLogic.WeightedRandomMinecart weightedRandomMinecart : this.minecartToSpawn) {
                  nbtTagList.appendTag(weightedRandomMinecart.toNBT());
               }
            } else {
               nbtTagList.appendTag(this.getRandomEntity().toNBT());
            }

            nbtTagCompound.setTag("SpawnPotentials", nbtTagList);
         }
      }
   }

   public MobSpawnerBaseLogic() {
      this.minecartToSpawn = Lists.<MobSpawnerBaseLogic.WeightedRandomMinecart>newArrayList();
      this.minSpawnDelay = 200;
      this.maxSpawnDelay = 800;
      this.spawnCount = 4;
      this.maxNearbyEntities = 6;
      this.activatingRangeFromPlayer = 16;
      this.spawnRange = 4;
   }

   public void setRandomEntity(MobSpawnerBaseLogic.WeightedRandomMinecart weightedRandomMinecart) {
      this.randomEntity = weightedRandomMinecart;
   }

   private void resetTimer() {
      if (this.maxSpawnDelay <= this.minSpawnDelay) {
         this.spawnDelay = this.minSpawnDelay;
      } else {
         int n = this.maxSpawnDelay - this.minSpawnDelay;
         this.spawnDelay = this.minSpawnDelay + this.getSpawnerWorld().rand.nextInt(n);
      }

      if (!this.minecartToSpawn.isEmpty()) {
         this.setRandomEntity(WeightedRandom.getRandomItem(this.getSpawnerWorld().rand, this.minecartToSpawn));
      }

      this.broadcastEvent(1);
   }

   public void setEntityName(String string) {
      this.mobID = string;
   }

   public abstract World getSpawnerWorld();

   private String getEntityNameToSpawn() {
      if (this.getRandomEntity() == null) {
         if (this.mobID != null && this.mobID.equals("Minecart")) {
            this.mobID = "MinecartRideable";
         }

         return this.mobID;
      } else {
         return this.getRandomEntity().entityType;
      }
   }

   public double getMobRotation() {
      return this.mobRotation;
   }

   public Entity getCachedEntity(World world) {
      if (this.cachedEntity == null) {
         Entity entity = EntityList.createEntityByName(this.getEntityNameToSpawn(), world);
         if (entity != null) {
            entity = this.spawnNewEntity(entity, false);
            this.cachedEntity = entity;
         }
      }

      return this.cachedEntity;
   }

   public class WeightedRandomMinecart extends WeightedRandom.Item {
      private final NBTTagCompound nbtData;
      private final String entityType;

      public WeightedRandomMinecart(NBTTagCompound nbtTagCompound) {
         this(nbtTagCompound.getCompoundTag("Properties"), nbtTagCompound.getString("Type"), nbtTagCompound.getInteger("Weight"));
      }

      public WeightedRandomMinecart(NBTTagCompound nbtTagCompound, String string) {
         this(nbtTagCompound, string, 1);
      }

      public NBTTagCompound toNBT() {
         NBTTagCompound nbtTagCompound = new NBTTagCompound();
         nbtTagCompound.setTag("Properties", this.nbtData);
         nbtTagCompound.setString("Type", this.entityType);
         nbtTagCompound.setInteger("Weight", this.itemWeight);
         return nbtTagCompound;
      }

      private WeightedRandomMinecart(NBTTagCompound nbtTagCompound, String string, int itemWeight) {
         super(itemWeight);
         if (string.equals("Minecart")) {
            if (nbtTagCompound != null) {
               string = EntityMinecart.EnumMinecartType.byNetworkID(nbtTagCompound.getInteger("Type")).getName();
            } else {
               string = "MinecartRideable";
            }
         }

         this.nbtData = nbtTagCompound;
         this.entityType = string;
      }
   }
}
