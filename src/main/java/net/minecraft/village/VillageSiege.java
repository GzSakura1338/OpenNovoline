package net.minecraft.village;

import wtf.novoline.utils.Vec3d;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.SpawnerAnimals;
import net.minecraft.world.World;

public class VillageSiege {
   private int siegeState = -1;
   private int spawnY;
   private boolean siegeSetupComplete;
   private int spawnX;
   private int nextSpawnDelay;
   private World worldObj;
   private Village theVillage;
   private int spawnZ;
   private int zombiesToSpawn;

   private boolean spawnZombie() {
      Vec3d vec3d = this.findRandomSpawnPos(new BlockPos(this.spawnX, this.spawnY, this.spawnZ));
      if (vec3d == null) {
         return false;
      } else {
         EntityZombie entityZombie;
         try {
            entityZombie = new EntityZombie(this.worldObj);
            entityZombie.onInitialSpawn(this.worldObj.getDifficultyForLocation(new BlockPos(entityZombie)), null);
            entityZombie.setVillager(false);
         } catch (Exception exception) {
            exception.printStackTrace();
            return false;
         }

         entityZombie.setLocationAndAngles(vec3d.doubleValue, vec3d.doubleValue3, vec3d.doubleValue2, this.worldObj.rand.nextFloat() * 360.0F, 0.0F);
         this.worldObj.spawnEntityInWorld(entityZombie);
         BlockPos center = this.theVillage.getCenter();
         entityZombie.setHomePosAndDistance(center, this.theVillage.getVillageRadius());
         return true;
      }
   }

   private Vec3d findRandomSpawnPos(BlockPos blockPos) {
      for (int i = 0; i < 10; i++) {
         BlockPos blockPos2 = blockPos.add(this.worldObj.rand.nextInt(16) - 8, this.worldObj.rand.nextInt(6) - 3, this.worldObj.rand.nextInt(16) - 8);
         if (this.theVillage.isBlockPosWithinSqVillageRadius(blockPos2)
            && SpawnerAnimals.canCreatureTypeSpawnAtLocation(EntityLiving.SpawnPlacementType.ON_GROUND, this.worldObj, blockPos2)) {
            return new Vec3d(blockPos2.getX(), blockPos2.getY(), blockPos2.getZ());
         }
      }

      return null;
   }

   public VillageSiege(World worldObj) {
      this.worldObj = worldObj;
   }

   public void tick() {
      if (this.worldObj.isDaytime()) {
         this.siegeState = 0;
      } else if (this.siegeState != 2) {
         if (this.siegeState == 0) {
            float f = this.worldObj.getCelestialAngle(0.0F);
            if (f < 0.5 || f > 0.501) {
               return;
            }

            this.siegeState = this.worldObj.rand.nextInt(10) == 0 ? 1 : 2;
            this.siegeSetupComplete = false;
            if (this.siegeState == 2) {
               return;
            }
         }

         if (this.siegeState != -1) {
            if (!this.siegeSetupComplete) {
               if (!this.trySetupSiege()) {
                  return;
               }

               this.siegeSetupComplete = true;
            }

            if (this.nextSpawnDelay > 0) {
               this.nextSpawnDelay--;
            } else {
               this.nextSpawnDelay = 2;
               if (this.zombiesToSpawn > 0) {
                  this.spawnZombie();
                  this.zombiesToSpawn--;
               } else {
                  this.siegeState = 2;
               }
            }
         }
      }
   }

   private boolean trySetupSiege() {
      for (EntityPlayer entityPlayer : this.worldObj.getPlayerEntities()) {
         if (!entityPlayer.isSpectator()) {
            this.theVillage = this.worldObj.getVillageCollection().getNearestVillage(new BlockPos(entityPlayer), 1);
            if (this.theVillage != null
               && this.theVillage.getNumVillageDoors() >= 10
               && this.theVillage.getTicksSinceLastDoorAdding() >= 20
               && this.theVillage.getNumVillagers() >= 20) {
               BlockPos center = this.theVillage.getCenter();
               float villageRadius = this.theVillage.getVillageRadius();
               boolean flag = false;

               for (int i = 0; i < 10; i++) {
                  float f = this.worldObj.rand.nextFloat() * (float) Math.PI * 2.0F;
                  this.spawnX = center.getX() + (int)(MathHelper.cos(f) * villageRadius * 0.9);
                  this.spawnY = center.getY();
                  this.spawnZ = center.getZ() + (int)(MathHelper.sin(f) * villageRadius * 0.9);
                  flag = false;

                  for (Village village : this.worldObj.getVillageCollection().getVillageList()) {
                     if (village != this.theVillage && village.isBlockPosWithinSqVillageRadius(new BlockPos(this.spawnX, this.spawnY, this.spawnZ))) {
                        flag = true;
                        break;
                     }
                  }

                  if (!flag) {
                     break;
                  }
               }

               if (flag) {
                  return false;
               }

               Vec3d vec3d = this.findRandomSpawnPos(new BlockPos(this.spawnX, this.spawnY, this.spawnZ));
               if (vec3d != null) {
                  this.nextSpawnDelay = 0;
                  this.zombiesToSpawn = 20;
                  return true;
               }
            }
         }
      }

      return false;
   }
}
