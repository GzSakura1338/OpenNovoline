package net.minecraft.entity;

import java.util.UUID;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.ai.EntityAITasks;
import net.minecraft.entity.ai.EntityJumpHelper;
import net.minecraft.entity.ai.EntityLookHelper;
import net.minecraft.entity.ai.EntityMoveHelper;
import net.minecraft.entity.ai.EntitySenses;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntityGhast;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagFloat;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.network.play.server.S1BPacketEntityAttach;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.pathfinding.PathNavigateGround;
import net.minecraft.src.Config;
import net.minecraft.stats.AchievementList;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.MathHelper;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.biome.BiomeGenBase;
import net.optifine.BlockPosM;
import net.optifine.reflect.Reflector;

public abstract class EntityLiving extends EntityLivingBase {
   public EntityMoveHelper moveHelper;
   public PathNavigate navigator;
   public EntityJumpHelper jumpHelper;
   private NBTTagCompound leashNBTTag;
   private EntitySenses senses;
   public float[] equipmentDropChances;
   public final EntityAITasks targetTasks;
   private boolean persistenceRequired;
   private EntityLookHelper lookHelper;
   public int experienceValue;
   private ItemStack[] equipment = new ItemStack[5];
   public BiomeGenBase biomeGenBase;
   public int intValue4;
   private EntityBodyHelper bodyHelper;
   private boolean isLeashed;
   private EntityLivingBase attackTarget;
   public BlockPos blockPos;
   private boolean canPickUpLoot;
   public int livingSoundTime;
   private Entity leashedToEntity;
   public final EntityAITasks tasks;

   public void setEnchantmentBasedOnDifficulty(DifficultyInstance difficultyInstance) {
      float clampedAdditionalDifficulty = difficultyInstance.getClampedAdditionalDifficulty();
      if (this.getHeldItem() != null && this.rand.nextFloat() < 0.25F * clampedAdditionalDifficulty) {
         EnchantmentHelper.addRandomEnchantment(this.rand, this.getHeldItem(), (int)(5.0F + clampedAdditionalDifficulty * this.rand.nextInt(18)));
      }

      for (int i = 0; i < 4; i++) {
         ItemStack itemStack = this.getCurrentArmor(i);
         if (itemStack != null && this.rand.nextFloat() < 0.5F * clampedAdditionalDifficulty) {
            EnchantmentHelper.addRandomEnchantment(this.rand, itemStack, (int)(5.0F + clampedAdditionalDifficulty * this.rand.nextInt(18)));
         }
      }
   }

   public static int getArmorPosition(ItemStack itemStack) {
      if (itemStack.getItem() == Item.getItemFromBlock(Blocks.pumpkin) || itemStack.getItem() == Items.skull) {
         return 4;
      } else {
         if (itemStack.getItem() instanceof ItemArmor) {
            switch (((ItemArmor)itemStack.getItem()).armorType) {
               case 0:
                  return 4;
               case 1:
                  return 3;
               case 2:
                  return 2;
               case 3:
                  return 1;
            }
         }

         return 0;
      }
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound nbtTagCompound) {
      super.writeEntityToNBT(nbtTagCompound);
      nbtTagCompound.setBoolean("CanPickUpLoot", this.canPickUpLoot());
      nbtTagCompound.setBoolean("PersistenceRequired", this.persistenceRequired);
      NBTTagList nbtTagList = new NBTTagList();

      for (ItemStack itemStack : this.equipment) {
         NBTTagCompound nbtTagCompound2 = new NBTTagCompound();
         if (itemStack != null) {
            itemStack.writeToNBT(nbtTagCompound2);
         }

         nbtTagList.appendTag(nbtTagCompound2);
      }

      nbtTagCompound.setTag("Equipment", nbtTagList);
      NBTTagList nbtTagList2 = new NBTTagList();

      for (float f : this.equipmentDropChances) {
         nbtTagList2.appendTag(new NBTTagFloat(f));
      }

      nbtTagCompound.setTag("DropChances", nbtTagList2);
      nbtTagCompound.setBoolean("Leashed", this.isLeashed);
      if (this.leashedToEntity != null) {
         NBTTagCompound nbtTagCompound3 = new NBTTagCompound();
         if (this.leashedToEntity instanceof EntityLivingBase) {
            nbtTagCompound3.setLong("UUIDMost", this.leashedToEntity.getUUID().getMostSignificantBits());
            nbtTagCompound3.setLong("UUIDLeast", this.leashedToEntity.getUUID().getLeastSignificantBits());
         } else if (this.leashedToEntity instanceof EntityHanging) {
            BlockPos hangingPosition = ((EntityHanging)this.leashedToEntity).getHangingPosition();
            nbtTagCompound3.setInteger("X", hangingPosition.getX());
            nbtTagCompound3.setInteger("Y", hangingPosition.getY());
            nbtTagCompound3.setInteger("Z", hangingPosition.getZ());
         }

         nbtTagCompound.setTag("Leash", nbtTagCompound3);
      }

      if (this.isAIDisabled()) {
         nbtTagCompound.setBoolean("NoAI", this.isAIDisabled());
      }
   }

   public void updateLeashedState() {
      if (this.leashNBTTag != null) {
         this.recreateLeash();
      }

      if (this.isLeashed) {
         if (!this.isEntityAlive()) {
            this.clearLeashed(true, true);
         }

         if (this.leashedToEntity == null || this.leashedToEntity.isDead) {
            this.clearLeashed(true, true);
         }
      }
   }

   public boolean canEquipItem(ItemStack itemStack) {
      return true;
   }

   public IEntityLivingData onInitialSpawn(DifficultyInstance difficultyInstance, IEntityLivingData iEntityLivingData) {
      this.getEntityAttribute(SharedMonsterAttributes.followRange)
         .applyModifier(new AttributeModifier("Random spawn bonus", this.rand.nextGaussian() * 0.05, 1));
      return iEntityLivingData;
   }

   @Override
   public void dropFewItems(boolean flag, int n) {
      Item dropItem = this.getDropItem();
      if (dropItem != null) {
         int n2 = this.rand.nextInt(3);
         if (n > 0) {
            n2 += this.rand.nextInt(n + 1);
         }

         for (int i = 0; i < n2; i++) {
            this.dropItem(dropItem, 1);
         }
      }
   }

   @Override
   public ItemStack[] getInventory() {
      return this.equipment;
   }

   @Override
   public boolean isEntityInsideOpaqueBlock() {
      if (!this.noClip) {
         BlockPosM blockPosM = new BlockPosM(0, 0, 0);

         for (int i = 0; i < 8; i++) {
            double d = this.posX + ((i >> 0) % 2 - 0.5F) * this.width * 0.8F;
            double d2 = this.posY + ((i >> 1) % 2 - 0.5F) * 0.1F;
            double d3 = this.posZ + ((i >> 2) % 2 - 0.5F) * this.width * 0.8F;
            blockPosM.setXyz(d, d2 + this.getEyeHeight(), d3);
            if (this.worldObj.getBlockState(blockPosM).getBlock().isVisuallyOpaque()) {
               return true;
            }
         }
      }

      return false;
   }

   @Override
   public ItemStack getHeldItem() {
      return this.equipment[0];
   }

   public void eatGrassBonus() {
   }

   public EntityLivingBase getAttackTarget() {
      return this.attackTarget;
   }

   @Override
   public int getMaxFallHeight() {
      if (this.getAttackTarget() == null) {
         return 3;
      } else {
         int n = (int)(this.getHealth() - this.getMaxHealth() * 0.33F);
         n -= (3 - this.worldObj.getDifficulty().getDifficultyId()) * 4;
         if (n < 0) {
            n = 0;
         }

         return n + 3;
      }
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound nbtTagCompound) {
      super.readEntityFromNBT(nbtTagCompound);
      if (nbtTagCompound.hasKey("CanPickUpLoot", 1)) {
         this.setCanPickUpLoot(nbtTagCompound.getBoolean("CanPickUpLoot"));
      }

      this.persistenceRequired = nbtTagCompound.getBoolean("PersistenceRequired");
      if (nbtTagCompound.hasKey("Equipment", 9)) {
         NBTTagList nbtTagList = nbtTagCompound.getTagList("Equipment", 10);

         for (int i = 0; i < this.equipment.length; i++) {
            this.equipment[i] = ItemStack.loadItemStackFromNBT(nbtTagList.getCompoundTagAt(i));
         }
      }

      if (nbtTagCompound.hasKey("DropChances", 9)) {
         NBTTagList nbtTagList2 = nbtTagCompound.getTagList("DropChances", 5);

         for (int j = 0; j < nbtTagList2.tagCount(); j++) {
            this.equipmentDropChances[j] = nbtTagList2.getFloatAt(j);
         }
      }

      this.isLeashed = nbtTagCompound.getBoolean("Leashed");
      if (this.isLeashed && nbtTagCompound.hasKey("Leash", 10)) {
         this.leashNBTTag = nbtTagCompound.getCompoundTag("Leash");
      }

      this.setNoAI(nbtTagCompound.getBoolean("NoAI"));
   }

   public void setEquipmentBasedOnDifficulty(DifficultyInstance difficultyInstance) {
      if (this.rand.nextFloat() < 0.15F * difficultyInstance.getClampedAdditionalDifficulty()) {
         int n = this.rand.nextInt(2);
         float f = this.worldObj.getDifficulty() == EnumDifficulty.HARD ? 0.1F : 0.25F;
         if (this.rand.nextFloat() < 0.095F) {
            n++;
         }

         if (this.rand.nextFloat() < 0.095F) {
            n++;
         }

         if (this.rand.nextFloat() < 0.095F) {
            n++;
         }

         for (int i = 3; i >= 0; i--) {
            ItemStack itemStack = this.getCurrentArmor(i);
            if (i < 3 && this.rand.nextFloat() < f) {
               break;
            }

            if (itemStack == null) {
               Item item = getArmorItemForSlot(i + 1, n);
               if (item != null) {
                  this.setCurrentItemOrArmor(i + 1, new ItemStack(item));
               }
            }
         }
      }
   }

   private boolean canSkipUpdate() {
      if (this.isChild()) {
         return false;
      } else if (this.hurtTime > 0) {
         return false;
      } else if (this.ticksExisted < 20) {
         return false;
      } else {
         World entityWorld = this.getEntityWorld();
         if (entityWorld == null) {
            return false;
         } else if (entityWorld.getPlayerEntities().size() != 1) {
            return false;
         } else {
            Entity entity = (Entity)entityWorld.getPlayerEntities().get(0);
            double d = Math.max(Math.abs(this.posX - entity.posX) - 16.0, 0.0);
            double d2 = Math.max(Math.abs(this.posZ - entity.posZ) - 16.0, 0.0);
            double d3 = d * d + d2 * d2;
            return !this.isInRangeToRenderDist(d3);
         }
      }
   }

   public boolean canDespawn() {
      return true;
   }

   @Override
   public ItemStack getEquipmentInSlot(int n) {
      return this.equipment[n];
   }

   @Override
   public boolean replaceItemInInventory(int n, ItemStack itemStack) {
      int n2;
      if (n == 99) {
         n2 = 0;
      } else {
         n2 = n - 100 + 1;
         if (n2 < 0 || n2 >= this.equipment.length) {
            return false;
         }
      }

      if (itemStack != null && getArmorPosition(itemStack) != n2 && (n2 != 4 || !(itemStack.getItem() instanceof ItemBlock))) {
         return false;
      } else {
         this.setCurrentItemOrArmor(n2, itemStack);
         return true;
      }
   }

   public void setAttackTarget(EntityLivingBase entityLivingBase) {
      this.attackTarget = entityLivingBase;
      Reflector.handleReflectorMethod(Reflector.reflectorMethod50, this, entityLivingBase);
   }

   @Override
   public int getExperiencePoints(EntityPlayer entityPlayer) {
      if (this.experienceValue > 0) {
         int n = this.experienceValue;
         ItemStack[] inventory = this.getInventory();

         for (int i = 0; i < inventory.length; i++) {
            if (inventory[i] != null && this.equipmentDropChances[i] <= 1.0F) {
               n += 1 + this.rand.nextInt(3);
            }
         }

         return n;
      } else {
         return this.experienceValue;
      }
   }

   public boolean getCanSpawnHere() {
      return true;
   }

   public void setCanPickUpLoot(boolean flag) {
      this.canPickUpLoot = flag;
   }

   @Override
   public void onUpdate() {
      if (Config.isSmoothWorld() && this.canSkipUpdate()) {
         this.onUpdateMinimal();
      } else {
         super.onUpdate();
         if (!this.worldObj.isRemote) {
            this.updateLeashedState();
         }
      }
   }

   public void faceEntity(Entity entity, float f, float f2) {
      double d = entity.posX - this.posX;
      double d2 = entity.posZ - this.posZ;
      double d3;
      if (entity instanceof EntityLivingBase) {
         EntityLivingBase entityLivingBase = (EntityLivingBase)entity;
         d3 = entityLivingBase.posY + entityLivingBase.getEyeHeight() - (this.posY + this.getEyeHeight());
      } else {
         d3 = (entity.getEntityBoundingBox().minY + entity.getEntityBoundingBox().maxY) / 2.0 - (this.posY + this.getEyeHeight());
      }

      double d4 = (float)Math.sqrt(d * d + d2 * d2);
      float f3 = (float)(MathHelper.atan2(d2, d) * 180.0 / Math.PI) - 90.0F;
      float f4 = (float)(-(MathHelper.atan2(d3, d4) * 180.0 / Math.PI));
      this.rotationPitch = this.updateRotation(this.rotationPitch, f4, f2);
      this.rotationYaw = this.updateRotation(this.rotationYaw, f3, f);
   }

   public PathNavigate getNavigator() {
      return this.navigator;
   }

   public void setEquipmentDropChance(int n, float f) {
      this.equipmentDropChances[n] = f;
   }

   @Override
   public final void updateEntityActionState() {
      this.entityAge++;
      this.worldObj.theProfiler.startSection("checkDespawn");
      this.despawnEntity();
      this.worldObj.theProfiler.endSection();
      this.worldObj.theProfiler.startSection("sensing");
      this.senses.clearSensingCache();
      this.worldObj.theProfiler.endSection();
      this.worldObj.theProfiler.startSection("targetSelector");
      this.targetTasks.onUpdateTasks();
      this.worldObj.theProfiler.endSection();
      this.worldObj.theProfiler.startSection("goalSelector");
      this.tasks.onUpdateTasks();
      this.worldObj.theProfiler.endSection();
      this.worldObj.theProfiler.startSection("navigation");
      this.navigator.onUpdateNavigation();
      this.worldObj.theProfiler.endSection();
      this.worldObj.theProfiler.startSection("mob tick");
      this.updateAITasks();
      this.worldObj.theProfiler.endSection();
      this.worldObj.theProfiler.startSection("controls");
      this.worldObj.theProfiler.startSection("move");
      this.moveHelper.onUpdateMoveHelper();
      this.worldObj.theProfiler.endStartSection("look");
      this.lookHelper.onUpdateLook();
      this.worldObj.theProfiler.endStartSection("jump");
      this.jumpHelper.doJump();
      this.worldObj.theProfiler.endSection();
      this.worldObj.theProfiler.endSection();
   }

   public Item getDropItem() {
      return null;
   }

   private void onUpdateMinimal() {
      this.entityAge++;
      if (this instanceof EntityMob) {
         float f = this.getBrightness(1.0F);
         if (f > 0.5F) {
            this.entityAge += 2;
         }
      }

      this.despawnEntity();
   }

   public void updateAITasks() {
   }

   @Override
   public void setCurrentItemOrArmor(int n, ItemStack itemStack) {
      this.equipment[n] = itemStack;
   }

   public int getMaxSpawnedInChunk() {
      return 4;
   }

   public void setNoAI(boolean flag) {
      this.dataWatcher.updateObject(15, (byte)(flag ? 1 : 0));
   }

   @Override
   public void handleStatusUpdate(byte b) {
      if (b == 20) {
         this.spawnExplosionParticle();
      } else {
         super.handleStatusUpdate(b);
      }
   }

   public int getTalkInterval() {
      return 80;
   }

   public void spawnExplosionParticle() {
      if (this.worldObj.isRemote) {
         for (int i = 0; i < 20; i++) {
            double d = this.rand.nextGaussian() * 0.02;
            double d2 = this.rand.nextGaussian() * 0.02;
            double d3 = this.rand.nextGaussian() * 0.02;
            double d4 = 10.0;
            this.worldObj
               .spawnParticle(
                  EnumParticleTypes.EXPLOSION_NORMAL,
                  this.posX + this.rand.nextFloat() * this.width * 2.0F - this.width - d * d4,
                  this.posY + this.rand.nextFloat() * this.height - d2 * d4,
                  this.posZ + this.rand.nextFloat() * this.width * 2.0F - this.width - d3 * d4,
                  d,
                  d2,
                  d3
               );
         }
      } else {
         this.worldObj.setEntityState(this, (byte)20);
      }
   }

   @Override
   public void dropEquipment(boolean flag3, int n) {
      for (int i = 0; i < this.getInventory().length; i++) {
         ItemStack itemStack = this.getEquipmentInSlot(i);
         boolean flag = this.equipmentDropChances[i] > 1.0F;
         if (itemStack != null && (flag3 || flag) && this.rand.nextFloat() - n * 0.01F < this.equipmentDropChances[i]) {
            if (!flag && itemStack.isItemStackDamageable()) {
               int n2 = Math.max(itemStack.getMaxDamage() - 25, 1);
               int n3 = itemStack.getMaxDamage() - this.rand.nextInt(this.rand.nextInt(n2) + 1);
               if (n3 > n2) {
                  n3 = n2;
               }

               if (n3 < 1) {
                  n3 = 1;
               }

               itemStack.setItemDamage(n3);
            }

            this.entityDropItem(itemStack, 0.0F);
         }
      }
   }

   @Override
   public void entityInit() {
      super.entityInit();
      this.dataWatcher.addObject(15, (byte)0);
   }

   public boolean canPickUpLoot() {
      return this.canPickUpLoot;
   }

   public String getLivingSound() {
      return null;
   }

   public EntityMoveHelper getMoveHelper() {
      return this.moveHelper;
   }

   public boolean getLeashed() {
      return this.isLeashed;
   }

   public boolean canAttackClass(Class clazz) {
      return clazz != EntityGhast.class;
   }

   public PathNavigate getNewNavigator(World world) {
      return new PathNavigateGround(this, world);
   }

   @Override
   public void onEntityUpdate() {
      super.onEntityUpdate();
      this.worldObj.theProfiler.startSection("mobBaseTick");
      if (this.isEntityAlive() && this.rand.nextInt(1000) < this.livingSoundTime++) {
         this.livingSoundTime = -this.getTalkInterval();
         this.playLivingSound();
      }

      this.worldObj.theProfiler.endSection();
   }

   public int getVerticalFaceSpeed() {
      return 40;
   }

   private float updateRotation(float f, float f2, float f3) {
      float f4 = MathHelper.wrapAngleTo180_float(f2 - f);
      if (f4 > f3) {
         f4 = f3;
      }

      if (f4 < -f3) {
         f4 = -f3;
      }

      return f + f4;
   }

   @Override
   public ItemStack getCurrentArmor(int n) {
      return this.equipment[n + 1];
   }

   public void playLivingSound() {
      String livingSound = this.getLivingSound();
      if (livingSound != null) {
         this.playSound(livingSound, this.getSoundVolume(), this.getSoundPitch());
      }
   }

   public EntityLookHelper getLookHelper() {
      return this.lookHelper;
   }

   private void recreateLeash() {
      if (this.isLeashed && this.leashNBTTag != null) {
         if (this.leashNBTTag.hasKey("UUIDMost", 4) && this.leashNBTTag.hasKey("UUIDLeast", 4)) {
            UUID uuid = new UUID(this.leashNBTTag.getLong("UUIDMost"), this.leashNBTTag.getLong("UUIDLeast"));

            for (EntityLivingBase entityLivingBase : this.worldObj.getEntitiesWithinAABB(EntityLivingBase.class, this.getEntityBoundingBox().expand(10.0, 10.0, 10.0))) {
               if (entityLivingBase.getUUID().equals(uuid)) {
                  this.leashedToEntity = entityLivingBase;
                  break;
               }
            }
         } else if (this.leashNBTTag.hasKey("X", 99) && this.leashNBTTag.hasKey("Y", 99) && this.leashNBTTag.hasKey("Z", 99)) {
            BlockPos blockPos = new BlockPos(this.leashNBTTag.getInteger("X"), this.leashNBTTag.getInteger("Y"), this.leashNBTTag.getInteger("Z"));
            EntityLeashKnot entityLeashKnot = EntityLeashKnot.getKnotForPosition(this.worldObj, blockPos);
            if (entityLeashKnot == null) {
               entityLeashKnot = EntityLeashKnot.createKnot(this.worldObj, blockPos);
            }

            this.leashedToEntity = entityLeashKnot;
         } else {
            this.clearLeashed(false, true);
         }
      }

      this.leashNBTTag = null;
   }

   public void despawnEntity() {
      Object object = Reflector.createObject(Reflector.reflectorField9);
      Object object2 = Reflector.createObject(Reflector.reflectorField7);
      if (this.persistenceRequired) {
         this.entityAge = 0;
      } else {
         Object object3;
         if ((this.entityAge & 31) != 31 || (object3 = Reflector.createObject2(Reflector.reflectorMethod37, this)) == object) {
            EntityPlayer entityPlayer = this.worldObj.getClosestPlayerToEntity(this, -1.0);
            if (entityPlayer != null) {
               double d = entityPlayer.posX - this.posX;
               double d2 = entityPlayer.posY - this.posY;
               double d3 = entityPlayer.posZ - this.posZ;
               double d4 = d * d + d2 * d2 + d3 * d3;
               if (this.canDespawn() && d4 > 16384.0) {
                  this.setDead();
               }

               if (this.entityAge > 600 && this.rand.nextInt(800) == 0 && d4 > 1024.0 && this.canDespawn()) {
                  this.setDead();
               } else if (d4 < 1024.0) {
                  this.entityAge = 0;
               }
            }
         } else if (object3 == object2) {
            this.entityAge = 0;
         } else {
            this.setDead();
         }
      }
   }

   public void setLeashedToEntity(Entity entity, boolean flag) {
      this.isLeashed = true;
      this.leashedToEntity = entity;
      if (!this.worldObj.isRemote && flag && this.worldObj instanceof WorldServer) {
         ((WorldServer)this.worldObj).getEntityTracker().sendToAllTrackingEntity(this, new S1BPacketEntityAttach(1, this, this.leashedToEntity));
      }
   }

   public boolean canBeSteered() {
      return false;
   }

   public EntitySenses getEntitySenses() {
      return this.senses;
   }

   @Override
   public float updateDistance(float f, float f2) {
      this.bodyHelper.updateRenderAngles();
      return f2;
   }

   public static Item getArmorItemForSlot(int n, int n2) {
      switch (n) {
         case 4:
            if (n2 == 0) {
               return Items.leather_helmet;
            } else if (n2 == 1) {
               return Items.golden_helmet;
            } else if (n2 == 2) {
               return Items.chainmail_helmet;
            } else if (n2 == 3) {
               return Items.iron_helmet;
            } else if (n2 == 4) {
               return Items.diamond_helmet;
            }
         case 3:
            if (n2 == 0) {
               return Items.leather_chestplate;
            } else if (n2 == 1) {
               return Items.golden_chestplate;
            } else if (n2 == 2) {
               return Items.chainmail_chestplate;
            } else if (n2 == 3) {
               return Items.iron_chestplate;
            } else if (n2 == 4) {
               return Items.diamond_chestplate;
            }
         case 2:
            if (n2 == 0) {
               return Items.leather_leggings;
            } else if (n2 == 1) {
               return Items.golden_leggings;
            } else if (n2 == 2) {
               return Items.chainmail_leggings;
            } else if (n2 == 3) {
               return Items.iron_leggings;
            } else if (n2 == 4) {
               return Items.diamond_leggings;
            }
         case 1:
            if (n2 == 0) {
               return Items.leather_boots;
            } else if (n2 == 1) {
               return Items.golden_boots;
            } else if (n2 == 2) {
               return Items.chainmail_boots;
            } else if (n2 == 3) {
               return Items.iron_boots;
            } else if (n2 == 4) {
               return Items.diamond_boots;
            }
         default:
            return null;
      }
   }

   public float getRenderSizeModifier() {
      return 1.0F;
   }

   public void clearLeashed(boolean flag, boolean flag4) {
      if (this.isLeashed) {
         this.isLeashed = false;
         this.leashedToEntity = null;
         if (!this.worldObj.isRemote && flag4) {
            this.dropItem(Items.lead, 1);
         }

         if (!this.worldObj.isRemote && flag && this.worldObj instanceof WorldServer) {
            ((WorldServer)this.worldObj).getEntityTracker().sendToAllTrackingEntity(this, new S1BPacketEntityAttach(1, this, null));
         }
      }
   }

   public void setMoveForward(float f) {
      this.moveForward = f;
   }

   public void enablePersistence() {
      this.persistenceRequired = true;
   }

   @Override
   public void setAIMoveSpeed(float f) {
      super.setAIMoveSpeed(f);
      this.setMoveForward(f);
   }

   @Override
   public final boolean interactFirst(EntityPlayer entityPlayer) {
      if (this.getLeashed() && this.getLeashedToEntity() == entityPlayer) {
         this.clearLeashed(true, !entityPlayer.capabilities.isCreativeMode());
         return true;
      } else {
         ItemStack currentItem = entityPlayer.inventory.getCurrentItem();
         if (currentItem != null && currentItem.getItem() == Items.lead && this.allowLeashing()) {
            if (!(this instanceof EntityTameable) || !((EntityTameable)this).isTamed()) {
               this.setLeashedToEntity(entityPlayer, true);
               currentItem.stackSize--;
               return true;
            }

            if (((EntityTameable)this).isOwner(entityPlayer)) {
               this.setLeashedToEntity(entityPlayer, true);
               currentItem.stackSize--;
               return true;
            }
         }

         return this.interact(entityPlayer) || super.interactFirst(entityPlayer);
      }
   }

   public boolean isNoDespawnRequired() {
      return this.persistenceRequired;
   }

   public boolean interact(EntityPlayer entityPlayer) {
      return false;
   }

   public boolean allowLeashing() {
      return !this.getLeashed() && !(this instanceof IMob);
   }

   @Override
   public void onLivingUpdate() {
      super.onLivingUpdate();
      this.worldObj.theProfiler.startSection("looting");
      if (!this.worldObj.isRemote && this.canPickUpLoot() && !this.dead && this.worldObj.getGameRules().getBoolean("mobGriefing")) {
         for (EntityItem entityItem : this.worldObj.getEntitiesWithinAABB(EntityItem.class, this.getEntityBoundingBox().expand(1.0, 0.0, 1.0))) {
            if (!entityItem.isDead && entityItem.getEntityItem() != null && !entityItem.cannotPickup()) {
               this.updateEquipmentIfNeeded(entityItem);
            }
         }
      }

      this.worldObj.theProfiler.endSection();
   }

   public EntityJumpHelper getJumpHelper() {
      return this.jumpHelper;
   }

   public Entity getLeashedToEntity() {
      return this.leashedToEntity;
   }

   public boolean isNotColliding() {
      return this.worldObj.checkNoEntityCollision(this.getEntityBoundingBox(), this)
         && this.worldObj.getCollidingBoundingBoxes(this, this.getEntityBoundingBox()).isEmpty()
         && !this.worldObj.isAnyLiquid(this.getEntityBoundingBox());
   }

   public void updateEquipmentIfNeeded(EntityItem entityItem) {
      ItemStack itemStack = entityItem.getEntityItem();
      int n = getArmorPosition(itemStack);
      if (n > -1) {
         boolean flag = true;
         ItemStack itemStack2 = this.getEquipmentInSlot(n);
         if (itemStack2 != null) {
            if (n == 0) {
               if (itemStack.getItem() instanceof ItemSword && !(itemStack2.getItem() instanceof ItemSword)) {
                  flag = true;
               } else if (itemStack.getItem() instanceof ItemSword && itemStack2.getItem() instanceof ItemSword) {
                  ItemSword itemSword = (ItemSword)itemStack.getItem();
                  ItemSword itemSword2 = (ItemSword)itemStack2.getItem();
                  if (itemSword.getDamageVsEntity() != itemSword2.getDamageVsEntity()) {
                     flag = itemSword.getDamageVsEntity() > itemSword2.getDamageVsEntity();
                  } else {
                     flag = itemStack.getMetadata() > itemStack2.getMetadata() || itemStack.hasTagCompound() && !itemStack2.hasTagCompound();
                  }
               } else if (itemStack.getItem() instanceof ItemBow && itemStack2.getItem() instanceof ItemBow) {
                  flag = itemStack.hasTagCompound() && !itemStack2.hasTagCompound();
               } else {
                  flag = false;
               }
            } else if (itemStack.getItem() instanceof ItemArmor && !(itemStack2.getItem() instanceof ItemArmor)) {
               flag = true;
            } else if (itemStack.getItem() instanceof ItemArmor && itemStack2.getItem() instanceof ItemArmor) {
               ItemArmor itemArmor = (ItemArmor)itemStack.getItem();
               ItemArmor itemArmor2 = (ItemArmor)itemStack2.getItem();
               if (itemArmor.damageReduceAmount != itemArmor2.damageReduceAmount) {
                  flag = itemArmor.damageReduceAmount > itemArmor2.damageReduceAmount;
               } else {
                  flag = itemStack.getMetadata() > itemStack2.getMetadata() || itemStack.hasTagCompound() && !itemStack2.hasTagCompound();
               }
            } else {
               flag = false;
            }
         }

         if (flag && this.canEquipItem(itemStack)) {
            if (itemStack2 != null && this.rand.nextFloat() - 0.1F < this.equipmentDropChances[n]) {
               this.entityDropItem(itemStack2, 0.0F);
            }

            if (itemStack.getItem() == Items.diamond && entityItem.getThrower() != null) {
               EntityPlayer entityPlayer = this.worldObj.getPlayerEntityByName(entityItem.getThrower());
               if (entityPlayer != null) {
                  entityPlayer.triggerAchievement(AchievementList.diamondsToYou);
               }
            }

            this.setCurrentItemOrArmor(n, itemStack);
            this.equipmentDropChances[n] = 2.0F;
            this.persistenceRequired = true;
            this.onItemPickup(entityItem, 1);
            entityItem.setDead();
         }
      }
   }

   @Override
   public void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getAttributeMap().registerAttribute(SharedMonsterAttributes.followRange).setBaseValue(16.0);
   }

   public EntityLiving(World world) {
      super(world);
      this.equipmentDropChances = new float[5];
      this.intValue4 = 0;
      this.biomeGenBase = null;
      this.blockPos = null;
      this.tasks = new EntityAITasks(world != null && world.theProfiler != null ? world.theProfiler : null);
      this.targetTasks = new EntityAITasks(world != null && world.theProfiler != null ? world.theProfiler : null);
      this.lookHelper = new EntityLookHelper(this);
      this.moveHelper = new EntityMoveHelper(this);
      this.jumpHelper = new EntityJumpHelper(this);
      this.bodyHelper = new EntityBodyHelper(this);
      this.navigator = this.getNewNavigator(world);
      this.senses = new EntitySenses(this);

      for (int i = 0; i < this.equipmentDropChances.length; i++) {
         this.equipmentDropChances[i] = 0.085F;
      }

      UUID uuid = this.getUUID();
      long leastSignificantBits = uuid.getLeastSignificantBits();
      this.intValue4 = (int)(leastSignificantBits & 2147483647L);
   }

   public boolean isAIDisabled() {
      return this.dataWatcher.getWatchableObjectByte(15) != 0;
   }

   @Override
   public boolean isServerWorld() {
      return super.isServerWorld() && !this.isAIDisabled();
   }

   public static enum SpawnPlacementType {
      ON_GROUND("ON_GROUND"),
      IN_AIR("IN_AIR"),
      IN_WATER("IN_WATER");

      private static final EntityLiving.SpawnPlacementType[] $VALUES2 = new EntityLiving.SpawnPlacementType[]{ON_GROUND, IN_AIR, IN_WATER};

      private SpawnPlacementType(String string) {
      }
   }
}
