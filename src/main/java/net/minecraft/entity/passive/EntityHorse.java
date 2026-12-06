package net.minecraft.entity.passive;

import com.google.common.base.Predicate;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIFollowParent;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMate;
import net.minecraft.entity.ai.EntityAIPanic;
import net.minecraft.entity.ai.EntityAIRunAroundLikeCrazy;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.ai.attributes.IAttribute;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.ai.attributes.RangedAttribute;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.AnimalChest;
import net.minecraft.inventory.IInvBasic;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.pathfinding.PathNavigateGround;
import net.minecraft.potion.Potion;
import net.minecraft.server.management.PreYggdrasilConverter;
import net.minecraft.util.BlockPos;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StatCollector;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.World;

public class EntityHorse extends EntityAnimal implements IInvBasic {
   private static final Predicate<Entity> horseBreedingSelector = entity -> entity instanceof EntityHorse && ((EntityHorse)entity).isBreeding();
   private static final IAttribute horseJumpStrength = new RangedAttribute(null, "horse.jumpStrength", 0.7, 0.0, 2.0)
      .setDescription("Jump Strength")
      .setShouldWatch(true);
   private static final String[] horseArmorTextures = new String[]{
      null,
      "textures/entity/horse/armor/horse_armor_iron.png",
      "textures/entity/horse/armor/horse_armor_gold.png",
      "textures/entity/horse/armor/horse_armor_diamond.png"
   };
   private static final String[] HORSE_ARMOR_TEXTURES_ABBR = new String[]{"", "meo", "goo", "dio"};
   private static final int[] armorValues = new int[]{0, 5, 7, 11};
   private static final String[] horseTextures = new String[]{
      "textures/entity/horse/horse_white.png",
      "textures/entity/horse/horse_creamy.png",
      "textures/entity/horse/horse_chestnut.png",
      "textures/entity/horse/horse_brown.png",
      "textures/entity/horse/horse_black.png",
      "textures/entity/horse/horse_gray.png",
      "textures/entity/horse/horse_darkbrown.png"
   };
   private static final String[] HORSE_TEXTURES_ABBR = new String[]{"hwh", "hcr", "hch", "hbr", "hbl", "hgr", "hdb"};
   private static final String[] horseMarkingTextures = new String[]{
      null,
      "textures/entity/horse/horse_markings_white.png",
      "textures/entity/horse/horse_markings_whitefield.png",
      "textures/entity/horse/horse_markings_whitedots.png",
      "textures/entity/horse/horse_markings_blackdots.png"
   };
   private static final String[] HORSE_MARKING_TEXTURES_ABBR = new String[]{"", "wo_", "wmo", "wdo", "bdo"};
   private int jumpRearingCounter;
   private boolean hasReproduced;
   public int rearStepCounter;
   private int eatingHaystackCounter;
   private float headLean;
   private float prevRearingAmount;
   private boolean validTexturePaths;
   private boolean rearBlocked;
   public boolean horseJumping;
   public int temper;
   private String[] horseTexturesArray = new String[3];
   private float prevHeadLean;
   public float jumpPower;
   private int openMouthCounter;
   private float rearingAmount;
   private float mouthOpenness;
   public int headTossCounter;
   private int gallopTime;
   private AnimalChest horseChest;
   private float prevMouthOpenness;
   private String texturePrefix;

   public boolean isEnabled() {
      return this.getHorseType() == 0;
   }

   @Override
   public int getTotalArmorValue() {
      return armorValues[this.getHorseArmorIndexSynced()];
   }

   @Override
   public float getEyeHeight() {
      return this.height;
   }

   @Override
   public boolean interact(EntityPlayer entityPlayer) {
      ItemStack currentItem = entityPlayer.inventory.getCurrentItem();
      if (currentItem != null && currentItem.getItem() == Items.spawn_egg) {
         return super.interact(entityPlayer);
      } else if (!this.isTame() && this.isUndead()) {
         return false;
      } else if (this.isTame() && this.isAdultHorse() && entityPlayer.isSneaking()) {
         this.openGUI(entityPlayer);
         return true;
      } else if (this.isEnabled2() && this.riddenByEntity != null) {
         return super.interact(entityPlayer);
      } else {
         if (currentItem != null) {
            boolean flag = false;
            if (this.isEnabled()) {
               int n = -1;
               if (currentItem.getItem() == Items.iron_horse_armor) {
                  n = 1;
               } else if (currentItem.getItem() == Items.golden_horse_armor) {
                  n = 2;
               } else if (currentItem.getItem() == Items.diamond_horse_armor) {
                  n = 3;
               }

               if (n >= 0) {
                  if (!this.isTame()) {
                     this.makeHorseRearWithSound();
                     return true;
                  }

                  this.openGUI(entityPlayer);
                  return true;
               }
            }

            if (!this.isUndead()) {
               float f = 0.0F;
               int n2 = 0;
               int n3 = 0;
               if (currentItem.getItem() == Items.wheat) {
                  f = 2.0F;
                  n2 = 20;
                  n3 = 3;
               } else if (currentItem.getItem() == Items.sugar) {
                  f = 1.0F;
                  n2 = 30;
                  n3 = 3;
               } else if (Block.getBlockFromItem(currentItem.getItem()) == Blocks.hay_block) {
                  f = 20.0F;
                  n2 = 180;
               } else if (currentItem.getItem() == Items.apple) {
                  f = 3.0F;
                  n2 = 60;
                  n3 = 3;
               } else if (currentItem.getItem() == Items.golden_carrot) {
                  f = 4.0F;
                  n2 = 60;
                  n3 = 5;
                  if (this.isTame() && this.getGrowingAge() == 0) {
                     flag = true;
                     this.setInLove(entityPlayer);
                  }
               } else if (currentItem.getItem() == Items.golden_apple) {
                  f = 10.0F;
                  n2 = 240;
                  n3 = 10;
                  if (this.isTame() && this.getGrowingAge() == 0) {
                     flag = true;
                     this.setInLove(entityPlayer);
                  }
               }

               if (this.getHealth() < this.getMaxHealth() && f > 0.0F) {
                  this.heal(f);
                  flag = true;
               }

               if (!this.isAdultHorse() && n2 > 0) {
                  this.addGrowth(n2);
                  flag = true;
               }

               if (n3 > 0 && (flag || !this.isTame()) && n3 < this.getMaxTemper()) {
                  flag = true;
                  this.increaseTemper(n3);
               }

               if (flag) {
                  this.playHorseMouthSound();
               }
            }

            if (!this.isTame() && !flag) {
               if (currentItem != null && currentItem.interactWithEntity(entityPlayer, this)) {
                  return true;
               }

               this.makeHorseRearWithSound();
               return true;
            }

            if (!flag && this.canCarryChest() && !this.isChested() && currentItem.getItem() == Item.getItemFromBlock(Blocks.chest)) {
               this.setChested(true);
               this.playSound("mob.chickenplop", 1.0F, (this.rand.nextFloat() - this.rand.nextFloat()) * 0.2F + 1.0F);
               flag = true;
               this.initHorseChest();
            }

            if (!flag && this.isEnabled2() && !this.isHorseSaddled() && currentItem.getItem() == Items.saddle) {
               this.openGUI(entityPlayer);
               return true;
            }

            if (flag) {
               if (!entityPlayer.capabilities.isCreativeMode() && --currentItem.stackSize == 0) {
                  entityPlayer.inventory.setInventorySlotContents(entityPlayer.inventory.currentItem, null);
               }

               return true;
            }
         }

         if (!this.isEnabled2() || this.riddenByEntity != null) {
            return super.interact(entityPlayer);
         } else if (currentItem != null && currentItem.interactWithEntity(entityPlayer, this)) {
            return true;
         } else {
            this.mountTo(entityPlayer);
            return true;
         }
      }
   }

   private double getModifiedJumpStrength() {
      return 0.4F + this.rand.nextDouble() * 0.2 + this.rand.nextDouble() * 0.2 + this.rand.nextDouble() * 0.2;
   }

   @Override
   public void updateLeashedDistance(float f) {
      if (f > 6.0F && this.isEatingHaystack()) {
         this.setEatingHaystack(false);
      }
   }

   public boolean isEatingHaystack() {
      return this.getHorseWatchableBoolean(32);
   }

   @Override
   public String getHurtSound() {
      this.openHorseMouth();
      if (this.rand.nextInt(3) == 0) {
         this.makeHorseRear();
      }

      int horseType = this.getHorseType();
      return horseType == 3 ? "mob.horse.zombie.hit" : (horseType == 4 ? "mob.horse.skeleton.hit" : (horseType != 1 && horseType != 2 ? "mob.horse.hit" : "mob.horse.donkey.hit"));
   }

   public int increaseTemper(int n) {
      int n2 = MathHelper.clamp_int(this.getTemper() + n, 0, this.getMaxTemper());
      this.setTemper(n2);
      return n2;
   }

   public void setTemper(int n) {
      this.temper = n;
   }

   public String getHorseTexture() {
      if (this.texturePrefix == null) {
         this.setHorseTexturePaths();
      }

      return this.texturePrefix;
   }

   public void setEatingHaystack(boolean flag) {
      this.setEating(flag);
   }

   @Override
   public int getMaxSpawnedInChunk() {
      return 6;
   }

   public boolean canWearArmor() {
      return this.getHorseType() == 0 || this.getHorseArmorIndexSynced() > 0;
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound nbtTagCompound) {
      super.readEntityFromNBT(nbtTagCompound);
      this.setEatingHaystack(nbtTagCompound.getBoolean("EatingHaystack"));
      this.setBreeding(nbtTagCompound.getBoolean("Bred"));
      this.setChested(nbtTagCompound.getBoolean("ChestedHorse"));
      this.setHasReproduced(nbtTagCompound.getBoolean("HasReproduced"));
      this.setHorseType(nbtTagCompound.getInteger("Type"));
      this.setHorseVariant(nbtTagCompound.getInteger("Variant"));
      this.setTemper(nbtTagCompound.getInteger("Temper"));
      this.setHorseTamed(nbtTagCompound.getBoolean("Tame"));
      String string;
      if (nbtTagCompound.hasKey("OwnerUUID", 8)) {
         string = nbtTagCompound.getString("OwnerUUID");
      } else {
         String string2 = nbtTagCompound.getString("Owner");
         string = PreYggdrasilConverter.getStringUUIDFromName(string2);
      }

      if (!string.isEmpty()) {
         this.setOwnerId(string);
      }

      IAttributeInstance iAttributeInstance = this.getAttributeMap().getAttributeInstanceByName("Speed");
      if (iAttributeInstance != null) {
         this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(iAttributeInstance.getBaseValue() * 0.25);
      }

      if (this.isChested()) {
         NBTTagList nbtTagList = nbtTagCompound.getTagList("Items", 10);
         this.initHorseChest();

         for (int i = 0; i < nbtTagList.tagCount(); i++) {
            NBTTagCompound nbtTagCompound2 = nbtTagList.getCompoundTagAt(i);
            int n = nbtTagCompound2.getByte("Slot") & 255;
            if (n >= 2 && n < this.horseChest.getSizeInventory()) {
               this.horseChest.setInventorySlotContents(n, ItemStack.loadItemStackFromNBT(nbtTagCompound2));
            }
         }
      }

      if (nbtTagCompound.hasKey("ArmorItem", 10)) {
         ItemStack itemStack = ItemStack.loadItemStackFromNBT(nbtTagCompound.getCompoundTag("ArmorItem"));
         if (itemStack != null && isArmorItem(itemStack.getItem())) {
            this.horseChest.setInventorySlotContents(1, itemStack);
         }
      }

      if (nbtTagCompound.hasKey("SaddleItem", 10)) {
         ItemStack itemStack2 = ItemStack.loadItemStackFromNBT(nbtTagCompound.getCompoundTag("SaddleItem"));
         if (itemStack2 != null && itemStack2.getItem() == Items.saddle) {
            this.horseChest.setInventorySlotContents(0, itemStack2);
         }
      } else if (nbtTagCompound.getBoolean("Saddle")) {
         this.horseChest.setInventorySlotContents(0, new ItemStack(Items.saddle));
      }

      this.updateHorseSlots();
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound nbtTagCompound) {
      super.writeEntityToNBT(nbtTagCompound);
      nbtTagCompound.setBoolean("EatingHaystack", this.isEatingHaystack());
      nbtTagCompound.setBoolean("ChestedHorse", this.isChested());
      nbtTagCompound.setBoolean("HasReproduced", this.getHasReproduced());
      nbtTagCompound.setBoolean("Bred", this.isBreeding());
      nbtTagCompound.setInteger("Type", this.getHorseType());
      nbtTagCompound.setInteger("Variant", this.getHorseVariant());
      nbtTagCompound.setInteger("Temper", this.getTemper());
      nbtTagCompound.setBoolean("Tame", this.isTame());
      nbtTagCompound.setString("OwnerUUID", this.getOwnerId());
      if (this.isChested()) {
         NBTTagList nbtTagList = new NBTTagList();

         for (int i = 2; i < this.horseChest.getSizeInventory(); i++) {
            ItemStack itemStack = this.horseChest.getStackInSlot(i);
            if (itemStack != null) {
               NBTTagCompound nbtTagCompound2 = new NBTTagCompound();
               nbtTagCompound2.setByte("Slot", (byte)i);
               itemStack.writeToNBT(nbtTagCompound2);
               nbtTagList.appendTag(nbtTagCompound2);
            }
         }

         nbtTagCompound.setTag("Items", nbtTagList);
      }

      if (this.horseChest.getStackInSlot(1) != null) {
         nbtTagCompound.setTag("ArmorItem", this.horseChest.getStackInSlot(1).writeToNBT(new NBTTagCompound()));
      }

      if (this.horseChest.getStackInSlot(0) != null) {
         nbtTagCompound.setTag("SaddleItem", this.horseChest.getStackInSlot(0).writeToNBT(new NBTTagCompound()));
      }
   }

   public boolean isTame() {
      return this.getHorseWatchableBoolean(2);
   }

   public void setChested(boolean flag) {
      this.setHorseWatchableBoolean(8, flag);
   }

   @Override
   public EntityAgeable createChild(EntityAgeable entityAgeable) {
      EntityHorse entityHorse = (EntityHorse)entityAgeable;
      EntityHorse entityHorse2 = new EntityHorse(this.worldObj);
      int n = this.getHorseType();
      int horseType = entityHorse.getHorseType();
      int n3 = 0;
      if (n == horseType) {
         n3 = n;
      } else if (n == 0 && horseType == 1 || n == 1 && horseType == 0) {
         n3 = 2;
      }

      if (n3 == 0) {
         int n4 = this.rand.nextInt(9);
         int n5;
         if (n4 < 4) {
            n5 = this.getHorseVariant() & 0xFF;
         } else if (n4 < 8) {
            n5 = entityHorse.getHorseVariant() & 0xFF;
         } else {
            n5 = this.rand.nextInt(7);
         }

         int n6 = this.rand.nextInt(5);
         if (n6 < 2) {
            n5 |= this.getHorseVariant() & 0xFF00;
         } else if (n6 < 4) {
            n5 |= entityHorse.getHorseVariant() & 0xFF00;
         } else {
            n5 |= this.rand.nextInt(5) << 8 & 0xFF00;
         }

         entityHorse2.setHorseVariant(n5);
      }

      entityHorse2.setHorseType(n3);
      double d = this.getEntityAttribute(SharedMonsterAttributes.maxHealth).getBaseValue()
         + entityAgeable.getEntityAttribute(SharedMonsterAttributes.maxHealth).getBaseValue()
         + this.getModifiedMaxHealth();
      entityHorse2.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(d / 3.0);
      double d2 = this.getEntityAttribute(horseJumpStrength).getBaseValue()
         + entityAgeable.getEntityAttribute(horseJumpStrength).getBaseValue()
         + this.getModifiedJumpStrength();
      entityHorse2.getEntityAttribute(horseJumpStrength).setBaseValue(d2 / 3.0);
      double d3 = this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).getBaseValue()
         + entityAgeable.getEntityAttribute(SharedMonsterAttributes.movementSpeed).getBaseValue()
         + this.getModifiedMovementSpeed();
      entityHorse2.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(d3 / 3.0);
      return entityHorse2;
   }

   public float getMouthOpennessAngle(float f) {
      return this.prevMouthOpenness + (this.mouthOpenness - this.prevMouthOpenness) * f;
   }

   private void playHorseStepSound() {
      this.headTossCounter = 1;
   }

   public String getAngrySoundName() {
      this.openHorseMouth();
      this.makeHorseRear();
      int horseType = this.getHorseType();
      return horseType != 3 && horseType != 4 ? (horseType != 1 && horseType != 2 ? "mob.horse.angry" : "mob.horse.donkey.angry") : null;
   }

   public void makeHorseRearWithSound() {
      this.makeHorseRear();
      String angrySoundName = this.getAngrySoundName();
      if (angrySoundName != null) {
         this.playSound(angrySoundName, this.getSoundVolume(), this.getSoundPitch());
      }
   }

   @Override
   public String getName() {
      if (this.hasCustomName()) {
         return this.getCustomNameTag();
      } else {
         int horseType = this.getHorseType();
         switch (horseType) {
            case 0:
            default:
               return StatCollector.translateToLocal("entity.horse.name");
            case 1:
               return StatCollector.translateToLocal("entity.donkey.name");
            case 2:
               return StatCollector.translateToLocal("entity.mule.name");
            case 3:
               return StatCollector.translateToLocal("entity.zombiehorse.name");
            case 4:
               return StatCollector.translateToLocal("entity.skeletonhorse.name");
         }
      }
   }

   public int getHorseVariant() {
      return this.dataWatcher.getWatchableObjectInt(20);
   }

   public int getMaxTemper() {
      return 100;
   }

   public boolean isHorseJumping() {
      return this.horseJumping;
   }

   @Override
   public void fall(float f, float f2) {
      if (f > 1.0F) {
         this.playSound("mob.horse.land", 0.4F, 1.0F);
      }

      int n = MathHelper.ceiling_float_int((f * 0.5F - 3.0F) * f2);
      if (n > 0) {
         this.attackEntityFrom(DamageSource.fall, n);
         if (this.riddenByEntity != null) {
            this.riddenByEntity.attackEntityFrom(DamageSource.fall, n);
         }

         Block block = this.worldObj.getBlockState(new BlockPos(this.posX, this.posY - 0.2 - this.prevRotationYaw, this.posZ)).getBlock();
         if (block.getMaterial() != Material.air && !this.isSilent()) {
            Block.SoundType soundType = block.stepSound;
            this.worldObj.playSoundAtEntity(this, soundType.getStepSound(), soundType.getVolume() * 0.5F, soundType.getFrequency() * 0.75F);
         }
      }
   }

   private double getModifiedMovementSpeed() {
      return (0.45F + this.rand.nextDouble() * 0.3 + this.rand.nextDouble() * 0.3 + this.rand.nextDouble() * 0.3) * 0.25;
   }

   public boolean isRearing() {
      return this.getHorseWatchableBoolean(64);
   }

   public boolean isAdultHorse() {
      return !this.isChild();
   }

   public int getHorseArmorIndexSynced() {
      return this.dataWatcher.getWatchableObjectInt(22);
   }

   @Override
   public String getDeathSound() {
      this.openHorseMouth();
      int horseType = this.getHorseType();
      return horseType == 3
         ? "mob.horse.zombie.death"
         : (horseType == 4 ? "mob.horse.skeleton.death" : (horseType != 1 && horseType != 2 ? "mob.horse.death" : "mob.horse.donkey.death"));
   }

   private float getModifiedMaxHealth() {
      return 15.0F + this.rand.nextInt(8) + this.rand.nextInt(9);
   }

   public float getRearingAmount(float f) {
      return this.prevRearingAmount + (this.rearingAmount - this.prevRearingAmount) * f;
   }

   @Override
   public boolean isMovementBlocked() {
      return this.riddenByEntity != null && this.isHorseSaddled() || this.isEatingHaystack() || this.isRearing();
   }

   @Override
   public void handleStatusUpdate(byte b) {
      if (b == 7) {
         this.spawnHorseParticles(true);
      } else if (b == 6) {
         this.spawnHorseParticles(false);
      } else {
         super.handleStatusUpdate(b);
      }
   }

   @Override
   public boolean allowLeashing() {
      return !this.isUndead() && super.allowLeashing();
   }

   private void resetTexturePrefix() {
      this.texturePrefix = null;
   }

   @Override
   public void setScaleForAge(boolean flag) {
      if (flag) {
         this.setScale(this.getHorseSize());
      } else {
         this.setScale(1.0F);
      }
   }

   public double getHorseJumpStrength() {
      return this.getEntityAttribute(horseJumpStrength).getAttributeValue();
   }

   private void initHorseChest() {
      AnimalChest animalChest = this.horseChest;
      this.horseChest = new AnimalChest("HorseChest", this.getChestSize());
      this.horseChest.setCustomName(this.getName());
      if (animalChest != null) {
         animalChest.removeInventoryChangeListener(this);
         int n = Math.min(animalChest.getSizeInventory(), this.horseChest.getSizeInventory());

         for (int i = 0; i < n; i++) {
            ItemStack itemStack = animalChest.getStackInSlot(i);
            if (itemStack != null) {
               this.horseChest.setInventorySlotContents(i, itemStack.copy());
            }
         }
      }

      this.horseChest.addInventoryChangeListener(this);
      this.updateHorseSlots();
   }

   private void dropItemsInChest(Entity entity, AnimalChest animalChest) {
      if (animalChest != null && !this.worldObj.isRemote) {
         for (int i = 0; i < animalChest.getSizeInventory(); i++) {
            ItemStack itemStack = animalChest.getStackInSlot(i);
            if (itemStack != null) {
               this.entityDropItem(itemStack, 0.0F);
            }
         }
      }
   }

   public void setHorseVariant(int n) {
      this.dataWatcher.updateObject(20, n);
      this.resetTexturePrefix();
   }

   public void setBreeding(boolean flag) {
      this.setHorseWatchableBoolean(16, flag);
   }

   @Override
   public void onUpdate() {
      super.onUpdate();
      if (this.worldObj.isRemote && this.dataWatcher.hasObjectChanged()) {
         this.dataWatcher.resetObjectChangedFlag();
         this.resetTexturePrefix();
      }

      if (this.openMouthCounter > 0 && ++this.openMouthCounter > 30) {
         this.openMouthCounter = 0;
         this.setHorseWatchableBoolean(128, false);
      }

      if (!this.worldObj.isRemote && this.jumpRearingCounter > 0 && ++this.jumpRearingCounter > 20) {
         this.jumpRearingCounter = 0;
         this.setRearing(false);
      }

      if (this.headTossCounter > 0 && ++this.headTossCounter > 8) {
         this.headTossCounter = 0;
      }

      if (this.rearStepCounter > 0) {
         this.rearStepCounter++;
         if (this.rearStepCounter > 300) {
            this.rearStepCounter = 0;
         }
      }

      this.prevHeadLean = this.headLean;
      if (this.isEatingHaystack()) {
         this.headLean = this.headLean + ((1.0F - this.headLean) * 0.4F + 0.05F);
         if (this.headLean > 1.0F) {
            this.headLean = 1.0F;
         }
      } else {
         this.headLean = this.headLean + ((0.0F - this.headLean) * 0.4F - 0.05F);
         if (this.headLean < 0.0F) {
            this.headLean = 0.0F;
         }
      }

      this.prevRearingAmount = this.rearingAmount;
      if (this.isRearing()) {
         this.prevHeadLean = this.headLean = 0.0F;
         this.rearingAmount = this.rearingAmount + ((1.0F - this.rearingAmount) * 0.4F + 0.05F);
         if (this.rearingAmount > 1.0F) {
            this.rearingAmount = 1.0F;
         }
      } else {
         this.rearBlocked = false;
         this.rearingAmount = this.rearingAmount + ((0.8F * this.rearingAmount * this.rearingAmount * this.rearingAmount - this.rearingAmount) * 0.6F - 0.05F);
         if (this.rearingAmount < 0.0F) {
            this.rearingAmount = 0.0F;
         }
      }

      this.prevMouthOpenness = this.mouthOpenness;
      if (this.getHorseWatchableBoolean(128)) {
         this.mouthOpenness = this.mouthOpenness + ((1.0F - this.mouthOpenness) * 0.7F + 0.05F);
         if (this.mouthOpenness > 1.0F) {
            this.mouthOpenness = 1.0F;
         }
      } else {
         this.mouthOpenness = this.mouthOpenness + ((0.0F - this.mouthOpenness) * 0.7F - 0.05F);
         if (this.mouthOpenness < 0.0F) {
            this.mouthOpenness = 0.0F;
         }
      }
   }

   @Override
   public void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getAttributeMap().registerAttribute(horseJumpStrength);
      this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(53.0);
      this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.225F);
   }

   public String[] getVariantTexturePaths() {
      if (this.texturePrefix == null) {
         this.setHorseTexturePaths();
      }

      return this.horseTexturesArray;
   }

   public void dropChests() {
      if (!this.worldObj.isRemote && this.isChested()) {
         this.dropItem(Item.getItemFromBlock(Blocks.chest), 1);
         this.setChested(false);
      }
   }

   public void setHorseTamed(boolean flag) {
      this.setHorseWatchableBoolean(2, flag);
   }

   public void setHorseArmorStack(ItemStack itemStack) {
      this.dataWatcher.updateObject(22, this.getHorseArmorIndex(itemStack));
      this.resetTexturePrefix();
   }

   @Override
   public void onInventoryChanged(InventoryBasic inventoryBasic) {
      int horseArmorIndexSynced = this.getHorseArmorIndexSynced();
      boolean horseSaddled = this.isHorseSaddled();
      this.updateHorseSlots();
      if (this.ticksExisted > 20) {
         if (horseArmorIndexSynced == 0 && horseArmorIndexSynced != this.getHorseArmorIndexSynced()) {
            this.playSound("mob.horse.armor", 0.5F, 1.0F);
         } else if (horseArmorIndexSynced != this.getHorseArmorIndexSynced()) {
            this.playSound("mob.horse.armor", 0.5F, 1.0F);
         }

         if (!horseSaddled && this.isHorseSaddled()) {
            this.playSound("mob.horse.leather", 0.5F, 1.0F);
         }
      }
   }

   @Override
   public void entityInit() {
      super.entityInit();
      this.dataWatcher.addObject(16, 0);
      this.dataWatcher.addObject(19, (byte)0);
      this.dataWatcher.addObject(20, 0);
      this.dataWatcher.addObject(21, "");
      this.dataWatcher.addObject(22, 0);
   }

   public void spawnHorseParticles(boolean flag) {
      EnumParticleTypes enumParticleTypes = flag ? EnumParticleTypes.HEART : EnumParticleTypes.SMOKE_NORMAL;

      for (int i = 0; i < 7; i++) {
         double d = this.rand.nextGaussian() * 0.02;
         double d2 = this.rand.nextGaussian() * 0.02;
         double d3 = this.rand.nextGaussian() * 0.02;
         this.worldObj
            .spawnParticle(
               enumParticleTypes,
               this.posX + this.rand.nextFloat() * this.width * 2.0F - this.width,
               this.posY + 0.5 + this.rand.nextFloat() * this.height,
               this.posZ + this.rand.nextFloat() * this.width * 2.0F - this.width,
               d,
               d2,
               d3
            );
      }
   }

   @Override
   public int getTalkInterval() {
      return 400;
   }

   @Override
   public void setEating(boolean flag) {
      this.setHorseWatchableBoolean(32, flag);
   }

   public boolean isChested() {
      return this.getHorseWatchableBoolean(8);
   }

   @Override
   public float getSoundVolume() {
      return 0.8F;
   }

   private boolean canMate() {
      return this.riddenByEntity == null
         && this.ridingEntity == null
         && this.isTame()
         && this.isAdultHorse()
         && !this.isSterile()
         && this.getHealth() >= this.getMaxHealth()
         && this.isInLove();
   }

   public int getTemper() {
      return this.temper;
   }

   @Override
   public boolean attackEntityFrom(DamageSource damageSource, float f) {
      Entity entity = damageSource.getEntity();
      return (this.riddenByEntity == null || !this.riddenByEntity.equals(entity)) && super.attackEntityFrom(damageSource, f);
   }

   @Override
   public String getLivingSound() {
      this.openHorseMouth();
      if (this.rand.nextInt(10) == 0 && !this.isMovementBlocked()) {
         this.makeHorseRear();
      }

      int horseType = this.getHorseType();
      return horseType == 3
         ? "mob.horse.zombie.idle"
         : (horseType == 4 ? "mob.horse.skeleton.idle" : (horseType != 1 && horseType != 2 ? "mob.horse.idle" : "mob.horse.donkey.idle"));
   }

   public boolean getHasReproduced() {
      return this.hasReproduced;
   }

   public boolean isSterile() {
      return this.isUndead() || this.getHorseType() == 2;
   }

   @Override
   public void playStepSound(BlockPos blockPos, Block block) {
      Block.SoundType soundType = block.stepSound;
      if (this.worldObj.getBlockState(blockPos.up()).getBlock() == Blocks.snow_layer) {
         soundType = Blocks.snow_layer.stepSound;
      }

      if (!block.getMaterial().isLiquid()) {
         int horseType = this.getHorseType();
         if (this.riddenByEntity != null && horseType != 1 && horseType != 2) {
            this.gallopTime++;
            if (this.gallopTime > 5 && this.gallopTime % 3 == 0) {
               this.playSound("mob.horse.gallop", soundType.getVolume() * 0.15F, soundType.getFrequency());
               if (horseType == 0 && this.rand.nextInt(10) == 0) {
                  this.playSound("mob.horse.breathe", soundType.getVolume() * 0.6F, soundType.getFrequency());
               }
            } else if (this.gallopTime <= 5) {
               this.playSound("mob.horse.wood", soundType.getVolume() * 0.15F, soundType.getFrequency());
            }
         } else if (soundType == Block.soundTypeWood) {
            this.playSound("mob.horse.wood", soundType.getVolume() * 0.15F, soundType.getFrequency());
         } else {
            this.playSound("mob.horse.soft", soundType.getVolume() * 0.15F, soundType.getFrequency());
         }
      }
   }

   @Override
   public void onLivingUpdate() {
      if (this.rand.nextInt(200) == 0) {
         this.playHorseStepSound();
      }

      super.onLivingUpdate();
      if (!this.worldObj.isRemote) {
         if (this.rand.nextInt(900) == 0 && this.deathTime == 0) {
            this.heal(1.0F);
         }

         if (!this.isEatingHaystack()
            && this.riddenByEntity == null
            && this.rand.nextInt(300) == 0
            && this.worldObj
                  .getBlockState(new BlockPos(MathHelper.floor_double(this.posX), MathHelper.floor_double(this.posY) - 1, MathHelper.floor_double(this.posZ)))
                  .getBlock()
               == Blocks.grass) {
            this.setEatingHaystack(true);
         }

         if (this.isEatingHaystack() && ++this.eatingHaystackCounter > 50) {
            this.eatingHaystackCounter = 0;
            this.setEatingHaystack(false);
         }

         if (this.isBreeding() && !this.isAdultHorse() && !this.isEatingHaystack()) {
            EntityHorse entityHorse = this.getClosestHorse(this, 16.0);
            if (entityHorse != null && this.getDistanceSqToEntity(entityHorse) > 4.0) {
               this.navigator.getPathToEntityLiving(entityHorse);
            }
         }
      }
   }

   private void setHorseTexturePaths() {
      this.texturePrefix = "horse/";
      this.horseTexturesArray[0] = null;
      this.horseTexturesArray[1] = null;
      this.horseTexturesArray[2] = null;
      int horseType = this.getHorseType();
      int horseVariant = this.getHorseVariant();
      if (horseType == 0) {
         int n = horseVariant & 0xFF;
         int n4 = (horseVariant & 0xFF00) >> 8;
         if (n >= horseTextures.length) {
            this.validTexturePaths = false;
            return;
         }

         this.horseTexturesArray[0] = horseTextures[n];
         this.texturePrefix = this.texturePrefix + HORSE_TEXTURES_ABBR[n];
         if (n4 >= horseMarkingTextures.length) {
            this.validTexturePaths = false;
            return;
         }

         this.horseTexturesArray[1] = horseMarkingTextures[n4];
         this.texturePrefix = this.texturePrefix + HORSE_MARKING_TEXTURES_ABBR[n4];
      } else {
         this.horseTexturesArray[0] = "";
         this.texturePrefix = this.texturePrefix + "_" + horseType + "_";
      }

      int horseArmorIndexSynced = this.getHorseArmorIndexSynced();
      if (horseArmorIndexSynced >= horseArmorTextures.length) {
         this.validTexturePaths = false;
      } else {
         this.horseTexturesArray[2] = horseArmorTextures[horseArmorIndexSynced];
         this.texturePrefix = this.texturePrefix + HORSE_ARMOR_TEXTURES_ABBR[horseArmorIndexSynced];
         this.validTexturePaths = true;
      }
   }

   public EntityHorse getClosestHorse(Entity entity, double d) {
      double d2 = Double.MAX_VALUE;
      Entity entity2 = null;

      for (Entity entity3 : this.worldObj.getEntitiesInAABBexcluding(entity, entity.getEntityBoundingBox().addCoord(d, d, d), horseBreedingSelector)) {
         double d3 = entity3.getDistanceSq(entity.posX, entity.posY, entity.posZ);
         if (d3 < d2) {
            entity2 = entity3;
            d2 = d3;
         }
      }

      return (EntityHorse)entity2;
   }

   public boolean hasValidTexturePaths() {
      return this.validTexturePaths;
   }

   @Override
   public boolean replaceItemInInventory(int n, ItemStack itemStack) {
      if (n == 499 && this.canCarryChest()) {
         if (itemStack == null && this.isChested()) {
            this.setChested(false);
            this.initHorseChest();
            return true;
         }

         if (itemStack != null && itemStack.getItem() == Item.getItemFromBlock(Blocks.chest) && !this.isChested()) {
            this.setChested(true);
            this.initHorseChest();
            return true;
         }
      }

      int n2 = n - 400;
      if (n2 >= 0 && n2 < 2 && n2 < this.horseChest.getSizeInventory()) {
         if (n2 == 0 && itemStack != null && itemStack.getItem() != Items.saddle) {
            return false;
         } else if (n2 == 1 && (itemStack != null && !isArmorItem(itemStack.getItem()) || !this.isEnabled())) {
            return false;
         } else {
            this.horseChest.setInventorySlotContents(n2, itemStack);
            this.updateHorseSlots();
            return true;
         }
      } else {
         int n3 = n - 500 + 2;
         if (n3 >= 2 && n3 < this.horseChest.getSizeInventory()) {
            this.horseChest.setInventorySlotContents(n3, itemStack);
            return true;
         } else {
            return false;
         }
      }
   }

   @Override
   public boolean isOnLadder() {
      return false;
   }

   @Override
   public void moveEntityWithHeading(float f, float f2) {
      if (this.riddenByEntity != null && this.riddenByEntity instanceof EntityLivingBase && this.isHorseSaddled()) {
         this.prevRotationYaw = this.rotationYaw = this.riddenByEntity.rotationYaw;
         this.rotationPitch = this.riddenByEntity.rotationPitch * 0.5F;
         this.setRotation(this.rotationYaw, this.rotationPitch);
         this.rotationYawHead = this.renderYawOffset = this.rotationYaw;
         f = ((EntityLivingBase)this.riddenByEntity).moveStrafing * 0.5F;
         f2 = ((EntityLivingBase)this.riddenByEntity).moveForward;
         if (f2 <= 0.0F) {
            f2 *= 0.25F;
            this.gallopTime = 0;
         }

         if (this.onGround && this.jumpPower == 0.0F && this.isRearing() && !this.rearBlocked) {
            f = 0.0F;
            f2 = 0.0F;
         }

         if (this.jumpPower > 0.0F && !this.isHorseJumping() && this.onGround) {
            this.motionY = this.getHorseJumpStrength() * this.jumpPower;
            if (this.isPotionActive(Potion.jump)) {
               this.motionY = this.motionY + (this.getActivePotionEffect(Potion.jump).getAmplifier() + 1) * 0.1F;
            }

            this.setHorseJumping(true);
            this.isAirBorne = true;
            if (f2 > 0.0F) {
               float f3 = MathHelper.sin(this.rotationYaw * (float) Math.PI / 180.0F);
               float f4 = MathHelper.cos(this.rotationYaw * (float) Math.PI / 180.0F);
               this.motionX = this.motionX + -0.4F * f3 * this.jumpPower;
               this.motionZ = this.motionZ + 0.4F * f4 * this.jumpPower;
               this.playSound("mob.horse.jump", 0.4F, 1.0F);
            }

            this.jumpPower = 0.0F;
         }

         this.stepHeight = 1.0F;
         this.jumpMovementFactor = this.getAIMoveSpeed() * 0.1F;
         if (!this.worldObj.isRemote) {
            this.setAIMoveSpeed((float)this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).getAttributeValue());
            super.moveEntityWithHeading(f, f2);
         }

         if (this.onGround) {
            this.jumpPower = 0.0F;
            this.setHorseJumping(false);
         }

         this.prevLimbSwingAmount = this.limbSwingAmount;
         double d = this.posX - this.prevPosX;
         double d2 = this.posZ - this.prevPosZ;
         float f5 = (float)Math.sqrt(d * d + d2 * d2) * 4.0F;
         if (f5 > 1.0F) {
            f5 = 1.0F;
         }

         this.limbSwingAmount = this.limbSwingAmount + (f5 - this.limbSwingAmount) * 0.4F;
         this.limbSwing = this.limbSwing + this.limbSwingAmount;
      } else {
         this.stepHeight = 0.5F;
         this.jumpMovementFactor = 0.02F;
         super.moveEntityWithHeading(f, f2);
      }
   }

   private void updateHorseSlots() {
      if (!this.worldObj.isRemote) {
         this.setHorseSaddled(this.horseChest.getStackInSlot(0) != null);
         if (this.isEnabled()) {
            this.setHorseArmorStack(this.horseChest.getStackInSlot(1));
         }
      }
   }

   public void setHasReproduced(boolean flag) {
      this.hasReproduced = flag;
   }

   public void setHorseSaddled(boolean flag) {
      this.setHorseWatchableBoolean(4, flag);
   }

   private void openHorseMouth() {
      if (!this.worldObj.isRemote) {
         this.openMouthCounter = 1;
         this.setHorseWatchableBoolean(128, true);
      }
   }

   public String getOwnerId() {
      return this.dataWatcher.getWatchableObjectString(21);
   }

   @Override
   public boolean canBePushed() {
      return this.riddenByEntity == null;
   }

   public static boolean isArmorItem(Item item) {
      return item == Items.iron_horse_armor || item == Items.golden_horse_armor || item == Items.diamond_horse_armor;
   }

   @Override
   public void updateRiderPosition() {
      super.updateRiderPosition();
      if (this.prevRearingAmount > 0.0F) {
         float f = MathHelper.sin(this.renderYawOffset * (float) Math.PI / 180.0F);
         float f2 = MathHelper.cos(this.renderYawOffset * (float) Math.PI / 180.0F);
         float f3 = 0.7F * this.prevRearingAmount;
         float f4 = 0.15F * this.prevRearingAmount;
         this.riddenByEntity
            .setPosition(this.posX + f3 * f, this.posY + this.getMountedYOffset() + this.riddenByEntity.getYOffset() + f4, this.posZ - f3 * f2);
         if (this.riddenByEntity instanceof EntityLivingBase) {
            ((EntityLivingBase)this.riddenByEntity).renderYawOffset = this.renderYawOffset;
         }
      }
   }

   public void setHorseJumping(boolean flag) {
      this.horseJumping = flag;
   }

   private void setHorseWatchableBoolean(int n, boolean flag) {
      int n2 = this.dataWatcher.getWatchableObjectInt(16);
      if (flag) {
         this.dataWatcher.updateObject(16, n2 | n);
      } else {
         this.dataWatcher.updateObject(16, n2 & ~n);
      }
   }

   private int getChestSize() {
      int horseType = this.getHorseType();
      return this.isChested() && (horseType == 1 || horseType == 2) ? 17 : 2;
   }

   public boolean isHorseSaddled() {
      return this.getHorseWatchableBoolean(4);
   }

   private void playHorseMouthSound() {
      this.openHorseMouth();
      if (!this.isSilent()) {
         this.worldObj.playSoundAtEntity(this, "eating", 1.0F, 1.0F + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.2F);
      }
   }

   public void openGUI(EntityPlayer entityPlayer) {
      if (!this.worldObj.isRemote && (this.riddenByEntity == null || this.riddenByEntity == entityPlayer) && this.isTame()) {
         this.horseChest.setCustomName(this.getName());
         entityPlayer.displayGUIHorse(this, this.horseChest);
      }
   }

   @Override
   public void onDeath(DamageSource damageSource) {
      super.onDeath(damageSource);
      if (!this.worldObj.isRemote) {
         this.dropChestItems();
      }
   }

   public boolean isBreeding() {
      return this.getHorseWatchableBoolean(16);
   }

   private int getHorseArmorIndex(ItemStack itemStack) {
      if (itemStack == null) {
         return 0;
      } else {
         Item item = itemStack.getItem();
         return item == Items.iron_horse_armor ? 1 : (item == Items.golden_horse_armor ? 2 : (item == Items.diamond_horse_armor ? 3 : 0));
      }
   }

   public void setHorseType(int n) {
      this.dataWatcher.updateObject(19, (byte)n);
      this.resetTexturePrefix();
   }

   public void setOwnerId(String string) {
      this.dataWatcher.updateObject(21, string);
   }

   public boolean isEnabled2() {
      return this.isAdultHorse();
   }

   @Override
   public boolean getCanSpawnHere() {
      this.prepareChunkForSpawn();
      return super.getCanSpawnHere();
   }

   public float getGrassEatingAmount(float f) {
      return this.prevHeadLean + (this.headLean - this.prevHeadLean) * f;
   }

   @Override
   public Item getDropItem() {
      boolean flag = this.rand.nextInt(4) == 0;
      int horseType = this.getHorseType();
      return horseType == 4 ? Items.bone : (horseType == 3 ? (flag ? null : Items.rotten_flesh) : Items.leather);
   }

   @Override
   public boolean isBreedingItem(ItemStack itemStack) {
      return false;
   }

   public boolean isUndead() {
      int horseType = this.getHorseType();
      return horseType == 3 || horseType == 4;
   }

   public void setRearing(boolean flag) {
      if (flag) {
         this.setEatingHaystack(false);
      }

      this.setHorseWatchableBoolean(64, flag);
   }

   public boolean prepareChunkForSpawn() {
      int n = MathHelper.floor_double(this.posX);
      int n2 = MathHelper.floor_double(this.posZ);
      this.worldObj.getBiomeGenForCoords(new BlockPos(n, 0, n2));
      return true;
   }

   private void mountTo(EntityPlayer entityPlayer) {
      entityPlayer.rotationYaw = this.rotationYaw;
      entityPlayer.rotationPitch = this.rotationPitch;
      this.setEatingHaystack(false);
      this.setRearing(false);
      if (!this.worldObj.isRemote) {
         entityPlayer.mountEntity(this);
      }
   }

   @Override
   public IEntityLivingData onInitialSpawn(DifficultyInstance difficultyInstance, IEntityLivingData iEntityLivingData) {
      iEntityLivingData = super.onInitialSpawn(difficultyInstance, iEntityLivingData);
      int n = 0;
      int n2;
      if (iEntityLivingData instanceof EntityHorse.GroupData) {
         n2 = ((EntityHorse.GroupData)iEntityLivingData).horseType;
         n = ((EntityHorse.GroupData)iEntityLivingData).horseVariant & 0xFF | this.rand.nextInt(5) << 8;
      } else {
         if (this.rand.nextInt(10) == 0) {
            n2 = 1;
         } else {
            int n3 = this.rand.nextInt(7);
            int n4 = this.rand.nextInt(5);
            n2 = 0;
            n = n3 | n4 << 8;
         }

         iEntityLivingData = new EntityHorse.GroupData(n2, n);
      }

      this.setHorseType(n2);
      this.setHorseVariant(n);
      if (this.rand.nextInt(5) == 0) {
         this.setGrowingAge(-24000);
      }

      if (n2 != 4 && n2 != 3) {
         this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(this.getModifiedMaxHealth());
         if (n2 == 0) {
            this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(this.getModifiedMovementSpeed());
         } else {
            this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.175F);
         }
      } else {
         this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(15.0);
         this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.2F);
      }

      if (n2 != 2 && n2 != 1) {
         this.getEntityAttribute(horseJumpStrength).setBaseValue(this.getModifiedJumpStrength());
      } else {
         this.getEntityAttribute(horseJumpStrength).setBaseValue(0.5);
      }

      this.setHealth(this.getMaxHealth());
      return iEntityLivingData;
   }

   public int getHorseType() {
      return this.dataWatcher.getWatchableObjectByte(19);
   }

   public boolean canCarryChest() {
      int horseType = this.getHorseType();
      return horseType == 2 || horseType == 1;
   }

   public boolean setTamedBy(EntityPlayer entityPlayer) {
      this.setOwnerId(entityPlayer.getUUID().toString());
      this.setHorseTamed(true);
      return true;
   }

   public void dropChestItems() {
      this.dropItemsInChest(this, this.horseChest);
      this.dropChests();
   }

   public float getHorseSize() {
      return 0.5F;
   }

   public void setJumpPower(int n) {
      if (this.isHorseSaddled()) {
         if (n < 0) {
            n = 0;
         } else {
            this.rearBlocked = true;
            this.makeHorseRear();
         }

         if (n >= 90) {
            this.jumpPower = 1.0F;
         } else {
            this.jumpPower = 0.4F + 0.4F * n / 90.0F;
         }
      }
   }

   @Override
   public boolean canMateWith(EntityAnimal entityAnimal) {
      if (entityAnimal == this) {
         return false;
      } else if (entityAnimal.getClass() != this.getClass()) {
         return false;
      } else {
         EntityHorse entityHorse = (EntityHorse)entityAnimal;
         if (this.canMate() && entityHorse.canMate()) {
            int horseType = this.getHorseType();
            int n = entityHorse.getHorseType();
            return horseType == n || horseType == 0 && n == 1 || horseType == 1 && n == 0;
         } else {
            return false;
         }
      }
   }

   private void makeHorseRear() {
      if (!this.worldObj.isRemote) {
         this.jumpRearingCounter = 1;
         this.setRearing(true);
      }
   }

   public EntityHorse(World world) {
      super(world);
      this.validTexturePaths = false;
      this.setSize(1.4F, 1.6F);
      this.isImmuneToFire = false;
      this.setChested(false);
      ((PathNavigateGround)this.getNavigator()).setAvoidsWater(true);
      this.tasks.addTask(0, new EntityAISwimming(this));
      this.tasks.addTask(1, new EntityAIPanic(this, 1.2));
      this.tasks.addTask(1, new EntityAIRunAroundLikeCrazy(this, 1.2));
      this.tasks.addTask(2, new EntityAIMate(this, 1.0));
      this.tasks.addTask(4, new EntityAIFollowParent(this, 1.0));
      this.tasks.addTask(6, new EntityAIWander(this, 0.7));
      this.tasks.addTask(7, new EntityAIWatchClosest(this, EntityPlayer.class, 6.0F));
      this.tasks.addTask(8, new EntityAILookIdle(this));
      this.initHorseChest();
   }

   private boolean getHorseWatchableBoolean(int n) {
      return (this.dataWatcher.getWatchableObjectInt(16) & n) != 0;
   }

   public static class GroupData implements IEntityLivingData {
      public int horseType;
      public int horseVariant;

      public GroupData(int horseType, int horseVariant) {
         this.horseType = horseType;
         this.horseVariant = horseVariant;
      }
   }
}
