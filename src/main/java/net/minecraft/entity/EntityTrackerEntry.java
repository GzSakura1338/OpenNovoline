package net.minecraft.entity;

import com.google.common.collect.Sets;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.entity.ai.attributes.ServersideAttributeMap;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.entity.item.EntityEnderCrystal;
import net.minecraft.entity.item.EntityEnderEye;
import net.minecraft.entity.item.EntityEnderPearl;
import net.minecraft.entity.item.EntityExpBottle;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.entity.item.EntityFireworkRocket;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.entity.item.EntityPainting;
import net.minecraft.entity.item.EntityTNTPrimed;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.passive.IAnimals;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.entity.projectile.EntityEgg;
import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.entity.projectile.EntityFishHook;
import net.minecraft.entity.projectile.EntityPotion;
import net.minecraft.entity.projectile.EntitySmallFireball;
import net.minecraft.entity.projectile.EntitySnowball;
import net.minecraft.entity.projectile.EntityWitherSkull;
import net.minecraft.init.Items;
import net.minecraft.item.ItemMap;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S04PacketEntityEquipment;
import net.minecraft.network.play.server.S0APacketUseBed;
import net.minecraft.network.play.server.S0CPacketSpawnPlayer;
import net.minecraft.network.play.server.S0EPacketSpawnObject;
import net.minecraft.network.play.server.S0FPacketSpawnMob;
import net.minecraft.network.play.server.S10PacketSpawnPainting;
import net.minecraft.network.play.server.S11PacketSpawnExperienceOrb;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import net.minecraft.network.play.server.S14PacketEntity;
import net.minecraft.network.play.server.S18PacketEntityTeleport;
import net.minecraft.network.play.server.S19PacketEntityHeadLook;
import net.minecraft.network.play.server.S1BPacketEntityAttach;
import net.minecraft.network.play.server.S1CPacketEntityMetadata;
import net.minecraft.network.play.server.S1DPacketEntityEffect;
import net.minecraft.network.play.server.S20PacketEntityProperties;
import net.minecraft.network.play.server.S49PacketUpdateEntityNBT;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.storage.MapData;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class EntityTrackerEntry {
   private static final Logger logger = LogManager.getLogger();
   public double motionZ;
   public int encodedRotationYaw;
   private Entity lastRidingEntity;
   public int updateFrequency;
   public boolean playerEntitiesUpdated;
   public int lastHeadMotion;
   public double lastTrackedEntityMotionX;
   private int ticksSinceLastForcedTeleport;
   public int encodedPosY;
   private double lastTrackedEntityPosX;
   public int trackingDistanceThreshold;
   public Entity trackedEntity;
   public int encodedPosZ;
   public int encodedPosX;
   public int encodedRotationPitch;
   private double lastTrackedEntityPosZ;
   private final boolean sendVelocityUpdates;
   private double lastTrackedEntityPosY;
   private boolean onGround;
   public Set<EntityPlayerMP> trackingPlayers = Sets.<EntityPlayerMP>newHashSet();
   private boolean ridingEntity;
   public double lastTrackedEntityMotionY;
   private boolean firstUpdateDone;
   public int updateCounter;

   public void sendDestroyEntityPacketToTrackedPlayers() {
      for (EntityPlayerMP entityPlayerMP : this.trackingPlayers) {
         entityPlayerMP.removeEntity(this.trackedEntity);
      }
   }

   private boolean isPlayerWatchingThisChunk(EntityPlayerMP entityPlayerMP) {
      return entityPlayerMP.getServerForPlayer().getPlayerManager().isPlayerWatchingChunk(entityPlayerMP, this.trackedEntity.chunkCoordX, this.trackedEntity.chunkCoordZ);
   }

   public void sendPacketToTrackedPlayers(Packet packet) {
      for (EntityPlayerMP entityPlayerMP : this.trackingPlayers) {
         entityPlayerMP.playerNetServerHandler.sendPacket(packet);
      }
   }

   public int hashCode() {
      return this.trackedEntity.getEntityId();
   }

   public void removeTrackedPlayerSymmetric(EntityPlayerMP entityPlayerMP) {
      if (this.trackingPlayers.contains(entityPlayerMP)) {
         this.trackingPlayers.remove(entityPlayerMP);
         entityPlayerMP.removeEntity(this.trackedEntity);
      }
   }

   public void removeFromTrackedPlayers(EntityPlayerMP entityPlayerMP) {
      if (this.trackingPlayers.contains(entityPlayerMP)) {
         entityPlayerMP.removeEntity(this.trackedEntity);
         this.trackingPlayers.remove(entityPlayerMP);
      }
   }

   public EntityTrackerEntry(Entity entity, int trackingDistanceThreshold, int updateFrequency, boolean sendVelocityUpdates) {
      this.trackedEntity = entity;
      this.trackingDistanceThreshold = trackingDistanceThreshold;
      this.updateFrequency = updateFrequency;
      this.sendVelocityUpdates = sendVelocityUpdates;
      this.encodedPosX = MathHelper.floor_double(entity.posX * 32.0);
      this.encodedPosY = MathHelper.floor_double(entity.posY * 32.0);
      this.encodedPosZ = MathHelper.floor_double(entity.posZ * 32.0);
      this.encodedRotationYaw = MathHelper.floor_float(entity.rotationYaw * 256.0F / 360.0F);
      this.encodedRotationPitch = MathHelper.floor_float(entity.rotationPitch * 256.0F / 360.0F);
      this.lastHeadMotion = MathHelper.floor_float(entity.getRotationYawHead() * 256.0F / 360.0F);
      this.onGround = entity.onGround;
   }

   public void updatePlayerList(List<EntityPlayer> list) {
      this.playerEntitiesUpdated = false;
      if (!this.firstUpdateDone || this.trackedEntity.getDistanceSq(this.lastTrackedEntityPosX, this.lastTrackedEntityPosY, this.lastTrackedEntityPosZ) > 16.0) {
         this.lastTrackedEntityPosX = this.trackedEntity.posX;
         this.lastTrackedEntityPosY = this.trackedEntity.posY;
         this.lastTrackedEntityPosZ = this.trackedEntity.posZ;
         this.firstUpdateDone = true;
         this.playerEntitiesUpdated = true;
         this.updatePlayerEntities(list);
      }

      if (this.lastRidingEntity != this.trackedEntity.ridingEntity || this.trackedEntity.ridingEntity != null && this.updateCounter % 60 == 0) {
         this.lastRidingEntity = this.trackedEntity.ridingEntity;
         this.sendPacketToTrackedPlayers(new S1BPacketEntityAttach(0, this.trackedEntity, this.trackedEntity.ridingEntity));
      }

      if (this.trackedEntity instanceof EntityItemFrame && this.updateCounter % 10 == 0) {
         EntityItemFrame entityItemFrame = (EntityItemFrame)this.trackedEntity;
         ItemStack displayedItem = entityItemFrame.getDisplayedItem();
         if (displayedItem != null && displayedItem.getItem() instanceof ItemMap) {
            MapData mapData = Items.filled_map.getMapData(displayedItem, this.trackedEntity.worldObj);

            for (EntityPlayer entityPlayer : list) {
               EntityPlayerMP entityPlayerMP = (EntityPlayerMP)entityPlayer;
               mapData.updateVisiblePlayers(entityPlayerMP, displayedItem);
               Packet packet = Items.filled_map.createMapDataPacket(displayedItem, this.trackedEntity.worldObj, entityPlayerMP);
               if (packet != null) {
                  entityPlayerMP.playerNetServerHandler.sendPacket(packet);
               }
            }
         }

         this.sendMetadataToAllAssociatedPlayers();
      }

      if (this.updateCounter % this.updateFrequency == 0 || this.trackedEntity.isAirBorne || this.trackedEntity.getDataWatcher().hasObjectChanged()) {
         if (this.trackedEntity.ridingEntity == null) {
            this.ticksSinceLastForcedTeleport++;
            int n = MathHelper.floor_double(this.trackedEntity.posX * 32.0);
            int n2 = MathHelper.floor_double(this.trackedEntity.posY * 32.0);
            int n3 = MathHelper.floor_double(this.trackedEntity.posZ * 32.0);
            int n4 = MathHelper.floor_float(this.trackedEntity.rotationYaw * 256.0F / 360.0F);
            int n5 = MathHelper.floor_float(this.trackedEntity.rotationPitch * 256.0F / 360.0F);
            int n6 = n - this.encodedPosX;
            int n7 = n2 - this.encodedPosY;
            int n8 = n3 - this.encodedPosZ;
            Object object = null;
            boolean flag = Math.abs(n6) >= 4 || Math.abs(n7) >= 4 || Math.abs(n8) >= 4 || this.updateCounter % 60 == 0;
            boolean flag2 = Math.abs(n4 - this.encodedRotationYaw) >= 4 || Math.abs(n5 - this.encodedRotationPitch) >= 4;
            if (this.updateCounter > 0 || this.trackedEntity instanceof EntityArrow) {
               if (n6 >= -128
                  && n6 < 128
                  && n7 >= -128
                  && n7 < 128
                  && n8 >= -128
                  && n8 < 128
                  && this.ticksSinceLastForcedTeleport <= 400
                  && !this.ridingEntity
                  && this.onGround == this.trackedEntity.onGround) {
                  if ((!flag || !flag2) && !(this.trackedEntity instanceof EntityArrow)) {
                     if (flag) {
                        object = new S14PacketEntity.S15PacketEntityRelMove(
                           this.trackedEntity.getEntityId(), (byte)n6, (byte)n7, (byte)n8, this.trackedEntity.onGround
                        );
                     } else if (flag2) {
                        object = new S14PacketEntity.S16PacketEntityLook(this.trackedEntity.getEntityId(), (byte)n4, (byte)n5, this.trackedEntity.onGround);
                     }
                  } else {
                     object = new S14PacketEntity.S17PacketEntityLookMove(
                        this.trackedEntity.getEntityId(), (byte)n6, (byte)n7, (byte)n8, (byte)n4, (byte)n5, this.trackedEntity.onGround
                     );
                  }
               } else {
                  this.onGround = this.trackedEntity.onGround;
                  this.ticksSinceLastForcedTeleport = 0;
                  object = new S18PacketEntityTeleport(
                     this.trackedEntity.getEntityId(), n, n2, n3, (byte)n4, (byte)n5, this.trackedEntity.onGround
                  );
               }
            }

            if (this.sendVelocityUpdates) {
               double d = this.trackedEntity.motionX - this.lastTrackedEntityMotionX;
               double d2 = this.trackedEntity.motionY - this.lastTrackedEntityMotionY;
               double d3 = this.trackedEntity.motionZ - this.motionZ;
               double d4 = d * d + d2 * d2 + d3 * d3;
               if (d4 > 4.0E-4 || d4 > 0.0 && this.trackedEntity.motionX == 0.0 && this.trackedEntity.motionY == 0.0 && this.trackedEntity.motionZ == 0.0
                  )
                {
                  this.lastTrackedEntityMotionX = this.trackedEntity.motionX;
                  this.lastTrackedEntityMotionY = this.trackedEntity.motionY;
                  this.motionZ = this.trackedEntity.motionZ;
                  this.sendPacketToTrackedPlayers(
                     new S12PacketEntityVelocity(this.trackedEntity.getEntityId(), this.lastTrackedEntityMotionX, this.lastTrackedEntityMotionY, this.motionZ)
                  );
               }
            }

            if (object != null) {
               this.sendPacketToTrackedPlayers((Packet)object);
            }

            this.sendMetadataToAllAssociatedPlayers();
            if (flag) {
               this.encodedPosX = n;
               this.encodedPosY = n2;
               this.encodedPosZ = n3;
            }

            if (flag2) {
               this.encodedRotationYaw = n4;
               this.encodedRotationPitch = n5;
            }

            this.ridingEntity = false;
         } else {
            int n9 = MathHelper.floor_float(this.trackedEntity.rotationYaw * 256.0F / 360.0F);
            int n10 = MathHelper.floor_float(this.trackedEntity.rotationPitch * 256.0F / 360.0F);
            boolean flag3 = Math.abs(n9 - this.encodedRotationYaw) >= 4 || Math.abs(n10 - this.encodedRotationPitch) >= 4;
            if (flag3) {
               this.sendPacketToTrackedPlayers(
                  new S14PacketEntity.S16PacketEntityLook(this.trackedEntity.getEntityId(), (byte)n9, (byte)n10, this.trackedEntity.onGround)
               );
               this.encodedRotationYaw = n9;
               this.encodedRotationPitch = n10;
            }

            this.encodedPosX = MathHelper.floor_double(this.trackedEntity.posX * 32.0);
            this.encodedPosY = MathHelper.floor_double(this.trackedEntity.posY * 32.0);
            this.encodedPosZ = MathHelper.floor_double(this.trackedEntity.posZ * 32.0);
            this.sendMetadataToAllAssociatedPlayers();
            this.ridingEntity = true;
         }

         int n11 = MathHelper.floor_float(this.trackedEntity.getRotationYawHead() * 256.0F / 360.0F);
         if (Math.abs(n11 - this.lastHeadMotion) >= 4) {
            this.sendPacketToTrackedPlayers(new S19PacketEntityHeadLook(this.trackedEntity, (byte)n11));
            this.lastHeadMotion = n11;
         }

         this.trackedEntity.isAirBorne = false;
      }

      this.updateCounter++;
      if (this.trackedEntity.velocityChanged) {
         this.sendPacketToTrackedPlayersAndTrackedEntity(new S12PacketEntityVelocity(this.trackedEntity));
         this.trackedEntity.velocityChanged = false;
      }
   }

   public void updatePlayerEntity(EntityPlayerMP entityPlayerMP) {
      if (entityPlayerMP != this.trackedEntity) {
         if (this.isPlayerWithinTrackingDistance(entityPlayerMP)) {
            if (!this.trackingPlayers.contains(entityPlayerMP) && (this.isPlayerWatchingThisChunk(entityPlayerMP) || this.trackedEntity.forceSpawn)) {
               this.trackingPlayers.add(entityPlayerMP);
               Packet packet = this.createSpawnPacket();
               entityPlayerMP.playerNetServerHandler.sendPacket(packet);
               if (!this.trackedEntity.getDataWatcher().getIsBlank()) {
                  entityPlayerMP.playerNetServerHandler
                     .sendPacket(new S1CPacketEntityMetadata(this.trackedEntity.getEntityId(), this.trackedEntity.getDataWatcher(), true));
               }

               NBTTagCompound nbtTagCompound = this.trackedEntity.getNBTTagCompound();
               if (nbtTagCompound != null) {
                  entityPlayerMP.playerNetServerHandler.sendPacket(new S49PacketUpdateEntityNBT(this.trackedEntity.getEntityId(), nbtTagCompound));
               }

               if (this.trackedEntity instanceof EntityLivingBase) {
                  ServersideAttributeMap serversideAttributeMap = (ServersideAttributeMap)((EntityLivingBase)this.trackedEntity).getAttributeMap();
                  Collection watchedAttributes = serversideAttributeMap.getWatchedAttributes();
                  if (!watchedAttributes.isEmpty()) {
                     entityPlayerMP.playerNetServerHandler.sendPacket(new S20PacketEntityProperties(this.trackedEntity.getEntityId(), watchedAttributes));
                  }
               }

               this.lastTrackedEntityMotionX = this.trackedEntity.motionX;
               this.lastTrackedEntityMotionY = this.trackedEntity.motionY;
               this.motionZ = this.trackedEntity.motionZ;
               if (this.sendVelocityUpdates && !(packet instanceof S0FPacketSpawnMob)) {
                  entityPlayerMP.playerNetServerHandler
                     .sendPacket(
                        new S12PacketEntityVelocity(
                           this.trackedEntity.getEntityId(), this.trackedEntity.motionX, this.trackedEntity.motionY, this.trackedEntity.motionZ
                        )
                     );
               }

               if (this.trackedEntity.ridingEntity != null) {
                  entityPlayerMP.playerNetServerHandler.sendPacket(new S1BPacketEntityAttach(0, this.trackedEntity, this.trackedEntity.ridingEntity));
               }

               if (this.trackedEntity instanceof EntityLiving && ((EntityLiving)this.trackedEntity).getLeashedToEntity() != null) {
                  entityPlayerMP.playerNetServerHandler
                     .sendPacket(new S1BPacketEntityAttach(1, this.trackedEntity, ((EntityLiving)this.trackedEntity).getLeashedToEntity()));
               }

               if (this.trackedEntity instanceof EntityLivingBase) {
                  for (int i = 0; i < 5; i++) {
                     ItemStack itemStack = ((EntityLivingBase)this.trackedEntity).getEquipmentInSlot(i);
                     if (itemStack != null) {
                        entityPlayerMP.playerNetServerHandler.sendPacket(new S04PacketEntityEquipment(this.trackedEntity.getEntityId(), i, itemStack));
                     }
                  }
               }

               if (this.trackedEntity instanceof EntityPlayer) {
                  EntityPlayer entityPlayer = (EntityPlayer)this.trackedEntity;
                  if (entityPlayer.isPlayerSleeping()) {
                     entityPlayerMP.playerNetServerHandler.sendPacket(new S0APacketUseBed(entityPlayer, new BlockPos(this.trackedEntity)));
                  }
               }

               if (this.trackedEntity instanceof EntityLivingBase) {
                  EntityLivingBase entityLivingBase = (EntityLivingBase)this.trackedEntity;

                  for (PotionEffect potionEffect : entityLivingBase.getActivePotionEffects()) {
                     entityPlayerMP.playerNetServerHandler.sendPacket(new S1DPacketEntityEffect(this.trackedEntity.getEntityId(), potionEffect));
                  }
               }
            }
         } else if (this.trackingPlayers.contains(entityPlayerMP)) {
            this.trackingPlayers.remove(entityPlayerMP);
            entityPlayerMP.removeEntity(this.trackedEntity);
         }
      }
   }

   public void sendPacketToTrackedPlayersAndTrackedEntity(Packet packet) {
      this.sendPacketToTrackedPlayers(packet);
      if (this.trackedEntity instanceof EntityPlayerMP) {
         ((EntityPlayerMP)this.trackedEntity).playerNetServerHandler.sendPacket(packet);
      }
   }

   public boolean isPlayerWithinTrackingDistance(EntityPlayerMP entityPlayerMP) {
      double d = entityPlayerMP.posX - this.encodedPosX / 32;
      double d2 = entityPlayerMP.posZ - this.encodedPosZ / 32;
      return d >= -this.trackingDistanceThreshold
         && d <= this.trackingDistanceThreshold
         && d2 >= -this.trackingDistanceThreshold
         && d2 <= this.trackingDistanceThreshold
         && this.trackedEntity.isSpectatedByPlayer(entityPlayerMP);
   }

   public void updatePlayerEntities(List<EntityPlayer> list) {
      for (EntityPlayer entityPlayer : list) {
         this.updatePlayerEntity((EntityPlayerMP)entityPlayer);
      }
   }

   private Packet createSpawnPacket() {
      if (this.trackedEntity.isDead) {
         logger.warn("Fetching addPacket for removed entity");
      }

      if (this.trackedEntity instanceof EntityItem) {
         return new S0EPacketSpawnObject(this.trackedEntity, 2, 1);
      } else if (this.trackedEntity instanceof EntityPlayerMP) {
         return new S0CPacketSpawnPlayer((EntityPlayer)this.trackedEntity);
      } else if (this.trackedEntity instanceof EntityMinecart) {
         EntityMinecart entityMinecart = (EntityMinecart)this.trackedEntity;
         return new S0EPacketSpawnObject(this.trackedEntity, 10, entityMinecart.getMinecartType().getNetworkID());
      } else if (this.trackedEntity instanceof EntityBoat) {
         return new S0EPacketSpawnObject(this.trackedEntity, 1);
      } else if (this.trackedEntity instanceof IAnimals) {
         this.lastHeadMotion = MathHelper.floor_float(this.trackedEntity.getRotationYawHead() * 256.0F / 360.0F);
         return new S0FPacketSpawnMob((EntityLivingBase)this.trackedEntity);
      } else if (this.trackedEntity instanceof EntityFishHook) {
         EntityPlayer entityPlayer = ((EntityFishHook)this.trackedEntity).angler;
         return new S0EPacketSpawnObject(this.trackedEntity, 90, entityPlayer != null ? entityPlayer.getEntityId() : this.trackedEntity.getEntityId());
      } else if (this.trackedEntity instanceof EntityArrow) {
         Entity entity = ((EntityArrow)this.trackedEntity).shootingEntity;
         return new S0EPacketSpawnObject(this.trackedEntity, 60, entity != null ? entity.getEntityId() : this.trackedEntity.getEntityId());
      } else if (this.trackedEntity instanceof EntitySnowball) {
         return new S0EPacketSpawnObject(this.trackedEntity, 61);
      } else if (this.trackedEntity instanceof EntityPotion) {
         return new S0EPacketSpawnObject(this.trackedEntity, 73, ((EntityPotion)this.trackedEntity).getPotionDamage());
      } else if (this.trackedEntity instanceof EntityExpBottle) {
         return new S0EPacketSpawnObject(this.trackedEntity, 75);
      } else if (this.trackedEntity instanceof EntityEnderPearl) {
         return new S0EPacketSpawnObject(this.trackedEntity, 65);
      } else if (this.trackedEntity instanceof EntityEnderEye) {
         return new S0EPacketSpawnObject(this.trackedEntity, 72);
      } else if (this.trackedEntity instanceof EntityFireworkRocket) {
         return new S0EPacketSpawnObject(this.trackedEntity, 76);
      } else if (this.trackedEntity instanceof EntityFireball) {
         EntityFireball entityFireball = (EntityFireball)this.trackedEntity;
         int n = 63;
         if (this.trackedEntity instanceof EntitySmallFireball) {
            n = 64;
         } else if (this.trackedEntity instanceof EntityWitherSkull) {
            n = 66;
         }

         S0EPacketSpawnObject s0EPacketSpawnObject;
         if (entityFireball.shootingEntity != null) {
            s0EPacketSpawnObject = new S0EPacketSpawnObject(this.trackedEntity, n, ((EntityFireball)this.trackedEntity).shootingEntity.getEntityId());
         } else {
            s0EPacketSpawnObject = new S0EPacketSpawnObject(this.trackedEntity, n, 0);
         }

         s0EPacketSpawnObject.setSpeedX((int)(entityFireball.accelerationX * 8000.0));
         s0EPacketSpawnObject.setSpeedY((int)(entityFireball.accelerationY * 8000.0));
         s0EPacketSpawnObject.setSpeedZ((int)(entityFireball.accelerationZ * 8000.0));
         return s0EPacketSpawnObject;
      } else if (this.trackedEntity instanceof EntityEgg) {
         return new S0EPacketSpawnObject(this.trackedEntity, 62);
      } else if (this.trackedEntity instanceof EntityTNTPrimed) {
         return new S0EPacketSpawnObject(this.trackedEntity, 50);
      } else if (this.trackedEntity instanceof EntityEnderCrystal) {
         return new S0EPacketSpawnObject(this.trackedEntity, 51);
      } else if (this.trackedEntity instanceof EntityFallingBlock) {
         EntityFallingBlock entityFallingBlock = (EntityFallingBlock)this.trackedEntity;
         return new S0EPacketSpawnObject(this.trackedEntity, 70, Block.getStateId(entityFallingBlock.getBlock()));
      } else if (this.trackedEntity instanceof EntityArmorStand) {
         return new S0EPacketSpawnObject(this.trackedEntity, 78);
      } else if (this.trackedEntity instanceof EntityPainting) {
         return new S10PacketSpawnPainting((EntityPainting)this.trackedEntity);
      } else if (this.trackedEntity instanceof EntityItemFrame) {
         EntityItemFrame entityItemFrame = (EntityItemFrame)this.trackedEntity;
         S0EPacketSpawnObject s0EPacketSpawnObject2 = new S0EPacketSpawnObject(this.trackedEntity, 71, entityItemFrame.facingDirection.getHorizontalIndex());
         BlockPos hangingPosition = entityItemFrame.getHangingPosition();
         s0EPacketSpawnObject2.setX(MathHelper.floor_float(hangingPosition.getX() * 32));
         s0EPacketSpawnObject2.setY(MathHelper.floor_float(hangingPosition.getY() * 32));
         s0EPacketSpawnObject2.setZ(MathHelper.floor_float(hangingPosition.getZ() * 32));
         return s0EPacketSpawnObject2;
      } else if (this.trackedEntity instanceof EntityLeashKnot) {
         EntityLeashKnot entityLeashKnot = (EntityLeashKnot)this.trackedEntity;
         S0EPacketSpawnObject s0EPacketSpawnObject3 = new S0EPacketSpawnObject(this.trackedEntity, 77);
         BlockPos blockPos = entityLeashKnot.getHangingPosition();
         s0EPacketSpawnObject3.setX(MathHelper.floor_float(blockPos.getX() * 32));
         s0EPacketSpawnObject3.setY(MathHelper.floor_float(blockPos.getY() * 32));
         s0EPacketSpawnObject3.setZ(MathHelper.floor_float(blockPos.getZ() * 32));
         return s0EPacketSpawnObject3;
      } else if (this.trackedEntity instanceof EntityXPOrb) {
         return new S11PacketSpawnExperienceOrb((EntityXPOrb)this.trackedEntity);
      } else {
         throw new IllegalArgumentException("Don't know how to add " + this.trackedEntity.getClass() + "!");
      }
   }

   public boolean equals(Object object) {
      return object instanceof EntityTrackerEntry && ((EntityTrackerEntry)object).trackedEntity.getEntityId() == this.trackedEntity.getEntityId();
   }

   private void sendMetadataToAllAssociatedPlayers() {
      DataWatcher dataWatcher = this.trackedEntity.getDataWatcher();
      if (dataWatcher.hasObjectChanged()) {
         this.sendPacketToTrackedPlayersAndTrackedEntity(new S1CPacketEntityMetadata(this.trackedEntity.getEntityId(), dataWatcher, false));
      }

      if (this.trackedEntity instanceof EntityLivingBase) {
         ServersideAttributeMap serversideAttributeMap = (ServersideAttributeMap)((EntityLivingBase)this.trackedEntity).getAttributeMap();
         Set attributeInstanceSet = serversideAttributeMap.getAttributeInstanceSet();
         if (!attributeInstanceSet.isEmpty()) {
            this.sendPacketToTrackedPlayersAndTrackedEntity(new S20PacketEntityProperties(this.trackedEntity.getEntityId(), attributeInstanceSet));
         }

         attributeInstanceSet.clear();
      }
   }
}
