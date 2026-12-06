package net.minecraft.entity.player;

import net.minecraft.client.entity.EntityPlayerSP;
import wtf.novoline.utils.Vec3d;
import wtf.novoline.event.PlayerSpeedEvent;
import wtf.novoline.module.Modules;
import wtf.novoline.event.EventBus;
import com.google.common.base.Charsets;
import com.google.common.collect.Lists;
import com.mojang.authlib.GameProfile;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBed;
import net.minecraft.block.BlockDirectional;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.command.server.CommandBlockLogic;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.IEntityMultiPart;
import net.minecraft.entity.IMerchant;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.boss.EntityDragonPart;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.entity.projectile.EntityFishHook;
import net.minecraft.event.ClickEvent;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ContainerPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryEnderChest;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import net.minecraft.potion.Potion;
import net.minecraft.scoreboard.IScoreObjectiveCriteria;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.Team;
import net.minecraft.server.MinecraftServer;
import net.minecraft.stats.AchievementList;
import net.minecraft.stats.StatBase;
import net.minecraft.stats.StatList;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.FoodStats;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.IInteractionObject;
import net.minecraft.world.LockCode;
import net.minecraft.world.World;
import net.minecraft.world.WorldSettings;
import wtf.novoline.module.combat.KillAura;
import wtf.novoline.module.movement.Sprint;

public abstract class EntityPlayer extends EntityLivingBase {
   public float cameraYaw;
   private BlockPos spawnChunk;
   public FoodStats foodStats;
   public double prevChasingPosZ;
   private int xpSeed;
   private int sleepTimer;
   private InventoryEnderChest theInventoryEnderChest;
   public double chasingPosY;
   public boolean sleeping;
   public boolean flag7;
   private int lastXPSound;
   public Container inventoryContainer;
   public int intValue10;
   private int itemInUseCount;
   public float renderOffsetX;
   public double chasingPosZ;
   public EntityFishHook fishEntity;
   public double prevChasingPosY;
   public float prevCameraYaw;
   public float speedOnGround;
   public float experience;
   public float renderOffsetY;
   public int experienceLevel;
   public Container openContainer;
   public float renderOffsetZ;
   public double prevChasingPosX;
   public InventoryPlayer inventory = new InventoryPlayer(this);
   public int flyToggleTimer;
   public float floatValue17;
   public double chasingPosX;
   private ItemStack itemInUse;
   public int xpCooldown;
   public float speedInAir;
   public int experienceTotal;
   public BlockPos playerLocation;
   private BlockPos startMinecartRidingCoordinate;
   public PlayerCapabilities capabilities;
   private boolean spawnForced;
   public GameProfile gameProfile;
   private boolean hasReducedDebug;

   public void displayGUIHorse(EntityHorse entityHorse, IInventory iInventory) {
   }

   public void addScore(int n) {
      int score = this.getScore();
      this.dataWatcher.updateObject(18, score + n);
   }

   @Override
   public void setDead() {
      super.setDead();
      this.inventoryContainer.onContainerClosed(this);
      if (this.openContainer != null) {
         this.openContainer.onContainerClosed(this);
      }
   }

   @Override
   public void onLivingUpdate() {
      if (this.flyToggleTimer > 0) {
         this.flyToggleTimer--;
      }

      if (this.worldObj.getDifficulty() == EnumDifficulty.PEACEFUL && this.worldObj.getGameRules().getBoolean("naturalRegeneration")) {
         if (this.getHealth() < this.getMaxHealth() && this.ticksExisted % 20 == 0) {
            this.heal(1.0F);
         }

         if (this.foodStats.needFood() && this.ticksExisted % 10 == 0) {
            this.foodStats.setFoodLevel(this.foodStats.getFoodLevel() + 1);
         }
      }

      this.inventory.decrementAnimations();
      this.prevCameraYaw = this.cameraYaw;
      super.onLivingUpdate();
      IAttributeInstance iAttributeInstance = this.getEntityAttribute(SharedMonsterAttributes.movementSpeed);
      if (!this.worldObj.isRemote) {
         iAttributeInstance.setBaseValue(this.capabilities.getWalkSpeed());
      }

      this.jumpMovementFactor = this.speedInAir;
      if (this.isSprinting()) {
         this.jumpMovementFactor = (float)(this.jumpMovementFactor + this.speedInAir * 0.3);
      }

      this.setAIMoveSpeed((float)iAttributeInstance.getAttributeValue());
      float f = (float)Math.sqrt(this.motionX * this.motionX + this.motionZ * this.motionZ);
      float f2 = (float)(Math.atan(-this.motionY * 0.2F) * 15.0);
      if (f > 0.1F) {
         f = 0.1F;
      }

      if (!this.onGround || this.getHealth() <= 0.0F) {
         f = 0.0F;
      }

      if (this.onGround || this.getHealth() <= 0.0F) {
         f2 = 0.0F;
      }

      this.cameraYaw = this.cameraYaw + (f - this.cameraYaw) * 0.4F;
      this.cameraPitch = this.cameraPitch + (f2 - this.cameraPitch) * 0.8F;
      if (this.getHealth() > 0.0F && !this.isSpectator()) {
         AxisAlignedBB axisAlignedBB;
         if (this.ridingEntity != null && !this.ridingEntity.isDead) {
            axisAlignedBB = this.getEntityBoundingBox().union(this.ridingEntity.getEntityBoundingBox()).expand(1.0, 0.0, 1.0);
         } else {
            axisAlignedBB = this.getEntityBoundingBox().expand(1.0, 0.5, 1.0);
         }

         for (Entity entity : this.worldObj.getEntitiesWithinAABBExcludingEntity(this, axisAlignedBB)) {
            if (!entity.isDead) {
               this.collideWithPlayer(entity);
            }
         }
      }
   }

   public void openEditSign(TileEntitySign tileEntitySign) {
   }

   public void closeScreen() {
      this.openContainer = this.inventoryContainer;
   }

   public EntityPlayer.EnumStatus trySleep(BlockPos blockPos) {
      if (!this.worldObj.isRemote) {
         if (this.isPlayerSleeping() || !this.isEntityAlive()) {
            return EntityPlayer.EnumStatus.OTHER_PROBLEM;
         }

         if (!this.worldObj.provider.isSurfaceWorld()) {
            return EntityPlayer.EnumStatus.NOT_POSSIBLE_HERE;
         }

         if (this.worldObj.isDaytime()) {
            return EntityPlayer.EnumStatus.NOT_POSSIBLE_NOW;
         }

         if (Math.abs(this.posX - blockPos.getX()) > 3.0 || Math.abs(this.posY - blockPos.getY()) > 2.0 || Math.abs(this.posZ - blockPos.getZ()) > 3.0) {
            return EntityPlayer.EnumStatus.TOO_FAR_AWAY;
         }

         double d = 8.0;
         double d2 = 5.0;
         List list = this.worldObj
            .getEntitiesWithinAABB(
               EntityMob.class,
               new AxisAlignedBB(blockPos.getX() - d, blockPos.getY() - d2, blockPos.getZ() - d, blockPos.getX() + d, blockPos.getY() + d2, blockPos.getZ() + d)
            );
         if (!list.isEmpty()) {
            return EntityPlayer.EnumStatus.NOT_SAFE;
         }
      }

      if (this.isRiding()) {
         this.mountEntity(null);
      }

      this.setSize(0.2F, 0.2F);
      if (this.worldObj.isBlockLoaded(blockPos)) {
         EnumFacing enumFacing = this.worldObj.getBlockState(blockPos).getValue(BlockDirectional.FACING);
         float f = 0.5F;
         float f2 = 0.5F;
         switch (enumFacing) {
            case SOUTH:
               f2 = 0.9F;
               break;
            case NORTH:
               f2 = 0.1F;
               break;
            case WEST:
               f = 0.1F;
               break;
            case EAST:
               f = 0.9F;
         }

         this.setRenderOffset(enumFacing);
         this.setPosition(blockPos.getX() + f, blockPos.getY() + 0.6875F, blockPos.getZ() + f2);
      } else {
         this.setPosition(blockPos.getX() + 0.5F, blockPos.getY() + 0.6875F, blockPos.getZ() + 0.5F);
      }

      this.sleeping = true;
      this.sleepTimer = 0;
      this.playerLocation = blockPos;
      this.motionX = this.motionZ = this.motionY = 0.0;
      if (!this.worldObj.isRemote) {
         this.worldObj.updateAllPlayersSleepingFlag();
      }

      return EntityPlayer.EnumStatus.OK;
   }

   private void collideWithPlayer(Entity entity) {
      entity.onCollideWithPlayer(this);
   }

   public float getArmorVisibility() {
      int n = 0;

      for (ItemStack itemStack : this.inventory.armorInventory) {
         if (itemStack != null) {
            n++;
         }
      }

      return (float)n / this.inventory.armorInventory.length;
   }

   @Override
   public String getSwimSound() {
      return "game.player.swim";
   }

   @Override
   public String getHurtSound() {
      return "game.player.hurt";
   }

   public void displayVillagerTradeGui(IMerchant iMerchant) {
   }

   public Scoreboard getWorldScoreboard() {
      return this.worldObj.getScoreboard();
   }

   public int getItemInUseDuration() {
      return this.isUsingItem() ? this.itemInUse.getMaxItemUseDuration() - this.itemInUseCount : 0;
   }

   public void sendPlayerAbilities() {
   }

   public void attackTargetEntityWithCurrentItem(Entity entity) {
      if (entity.canAttackWithItem() && !entity.hitByEntity(this)) {
         float f = (float)this.getEntityAttribute(SharedMonsterAttributes.attackDamage).getAttributeValue();
         int n = 0;
         float f2;
         if (entity instanceof EntityLivingBase) {
            f2 = EnchantmentHelper.getModifierForCreature(this.getHeldItem(), ((EntityLivingBase)entity).getCreatureAttribute());
         } else {
            f2 = EnchantmentHelper.getModifierForCreature(this.getHeldItem(), EnumCreatureAttribute.UNDEFINED);
         }

         n += EnchantmentHelper.getKnockbackModifier(this);
         if (this.isSprinting()) {
            n++;
         }

         if (f > 0.0F || f2 > 0.0F) {
            boolean flag3 = this.fallDistance > 0.0F
               && !this.onGround
               && !this.isOnLadder()
               && !this.isInWater()
               && !this.isPotionActive(Potion.blindness)
               && this.ridingEntity == null
               && entity instanceof EntityLivingBase;
            if (flag3 && f > 0.0F) {
               f *= 1.5F;
            }

            f += f2;
            boolean flag4 = false;
            int n2 = EnchantmentHelper.getFireAspectModifier(this);
            if (entity instanceof EntityLivingBase && n2 > 0 && !entity.isBurning()) {
               flag4 = true;
               entity.setFire(1);
            }

            double d = entity.motionX;
            double d2 = entity.motionY;
            double d3 = entity.motionZ;
            boolean flag = entity.attackEntityFrom(DamageSource.causePlayerDamage(this), f);
            if (flag) {
               if (n > 0) {
                  entity.addVelocity(
                     -MathHelper.sin(this.rotationYaw * (float) Math.PI / 180.0F) * n * 0.5F,
                     0.1,
                     MathHelper.cos(this.rotationYaw * (float) Math.PI / 180.0F) * n * 0.5F
                  );
                  Sprint module = Modules.SPRINT.getModule();
                  if (!module.isEnabled2()) {
                     this.motionX *= 0.6;
                     this.motionZ *= 0.6;
                  }

                  if (!module.isEnabled()) {
                     this.setSprinting(false);
                  }
               }

               if (entity instanceof EntityPlayerMP && entity.velocityChanged) {
                  ((EntityPlayerMP)entity).playerNetServerHandler.sendPacket(new S12PacketEntityVelocity(entity));
                  entity.velocityChanged = false;
                  entity.motionX = d;
                  entity.motionY = d2;
                  entity.motionZ = d3;
               }

               if (flag3) {
                  this.onCriticalHit(entity);
               }

               if (f2 > 0.0F) {
                  this.onEnchantmentCritical(entity);
               }

               if (f >= 18.0F) {
                  this.triggerAchievement(AchievementList.overkill);
               }

               this.setLastAttacker(entity);
               if (entity instanceof EntityLivingBase) {
                  EnchantmentHelper.applyThornEnchantments((EntityLivingBase)entity, this);
               }

               EnchantmentHelper.applyArthropodEnchantments(this, entity);
               ItemStack currentEquippedItem = this.getCurrentEquippedItem();
               Object object = entity;
               if (entity instanceof EntityDragonPart) {
                  IEntityMultiPart iEntityMultiPart = ((EntityDragonPart)entity).entityDragonObj;
                  if (iEntityMultiPart instanceof EntityLivingBase) {
                     object = (EntityLivingBase)iEntityMultiPart;
                  }
               }

               if (currentEquippedItem != null && object instanceof EntityLivingBase) {
                  currentEquippedItem.hitEntity((EntityLivingBase)object, this);
                  if (currentEquippedItem.stackSize <= 0) {
                     this.destroyCurrentEquippedItem();
                  }
               }

               if (entity instanceof EntityLivingBase) {
                  this.addStat(StatList.damageDealtStat, Math.round(f * 10.0F));
                  if (n2 > 0) {
                     entity.setFire(n2 * 4);
                  }
               }

               this.addExhaustion(0.3F);
            } else if (flag4) {
               entity.extinguish();
            }
         }
      }
   }

   @Override
   public String getDeathSound() {
      return "game.player.die";
   }

   @Override
   public void jump() {
      super.jump();
      this.triggerAchievement(StatList.jumpStat);
      if (this.isSprinting()) {
         this.addExhaustion(0.8F);
      } else {
         this.addExhaustion(0.2F);
      }
   }

   @Override
   public void fall(float f, float f2) {
      if (!this.capabilities.isAllowFlying()) {
         if (f >= 2.0F) {
            this.addStat(StatList.distanceFallenStat, (int)Math.round(f * 100.0));
         }

         super.fall(f, f2);
      }
   }

   public void clearItemInUse() {
      this.itemInUse = null;
      this.itemInUseCount = 0;
      if (!this.worldObj.isRemote) {
         this.setEating(false);
      }
   }

   public void setFakePlayer(boolean flag) {
      this.dropItem(
         this.inventory
            .decrStackSize(this.inventory.currentItem, flag && this.inventory.getCurrentItem() != null ? this.inventory.getCurrentItem().stackSize : 1),
         false,
         true
      );
   }

   @Override
   public boolean replaceItemInInventory(int n, ItemStack itemStack) {
      if (n >= 0 && n < this.inventory.mainInventory.length) {
         this.inventory.setInventorySlotContents(n, itemStack);
         return true;
      } else {
         int n2 = n - 100;
         if (n2 >= 0 && n2 < this.inventory.armorInventory.length) {
            int n3 = n2 + 1;
            if (itemStack != null && itemStack.getItem() != null) {
               if (itemStack.getItem() instanceof ItemArmor) {
                  if (EntityLiving.getArmorPosition(itemStack) != n3) {
                     return false;
                  }
               } else if (n3 != 4 || itemStack.getItem() != Items.skull && !(itemStack.getItem() instanceof ItemBlock)) {
                  return false;
               }
            }

            this.inventory.setInventorySlotContents(n2 + this.inventory.mainInventory.length, itemStack);
            return true;
         } else {
            int n4 = n - 200;
            if (n4 >= 0 && n4 < this.theInventoryEnderChest.getSizeInventory()) {
               this.theInventoryEnderChest.setInventorySlotContents(n4, itemStack);
               return true;
            } else {
               return false;
            }
         }
      }
   }

   @Override
   public float getAbsorptionAmount() {
      return this.getDataWatcher().getWatchableObjectFloat(17);
   }

   public boolean isWearing(EnumPlayerModelParts enumPlayerModelParts) {
      return (this.getDataWatcher().getWatchableObjectByte(10) & enumPlayerModelParts.getPartMask()) == enumPlayerModelParts.getPartMask();
   }

   @Override
   public boolean isMovementBlocked() {
      return this.getHealth() <= 0.0F || this.isPlayerSleeping();
   }

   @Override
   public String getFallSoundString(int n) {
      return n > 4 ? "game.player.hurt.fall.big" : "game.player.hurt.fall.small";
   }

   @Override
   public void onKillEntity(EntityLivingBase entityLivingBase) {
      if (entityLivingBase instanceof IMob) {
         this.triggerAchievement(AchievementList.killEnemy);
      }

      EntityList.EntityEggInfo entityEggInfo = (EntityList.EntityEggInfo)EntityList.entityEggs.get(EntityList.getEntityID(entityLivingBase));
      if (entityEggInfo != null) {
         this.triggerAchievement(entityEggInfo.killEntityStat);
      }
   }

   public InventoryEnderChest getInventoryEnderChest() {
      return this.theInventoryEnderChest;
   }

   @Override
   public Team getTeam() {
      return this.getWorldScoreboard().getPlayersTeam(this.getName());
   }

   @Override
   public void setCurrentItemOrArmor(int n, ItemStack itemStack) {
      this.inventory.armorInventory[n] = itemStack;
   }

   public boolean canAttackPlayer(EntityPlayer entityPlayer) {
      Team team = this.getTeam();
      Team team2 = entityPlayer.getTeam();
      return team == null || !team.isSameTeam(team2) || team.getAllowFriendlyFire();
   }

   @Override
   public void moveEntityWithHeading(float f, float f2) {
      double d = this.posX;
      double d2 = this.posY;
      double d3 = this.posZ;
      if (this.capabilities.isFlying() && this.ridingEntity == null) {
         double d4 = this.motionY;
         float f3 = this.jumpMovementFactor;
         this.jumpMovementFactor = this.capabilities.getFlySpeed() * (this.isSprinting() ? 2 : 1);
         super.moveEntityWithHeading(f, f2);
         this.motionY = d4 * 0.6;
         this.jumpMovementFactor = f3;
      } else {
         super.moveEntityWithHeading(f, f2);
      }

      this.addMovementStat(this.posX - d, this.posY - d2, this.posZ - d3);
   }

   public void trackStat(StatBase statBase) {
   }

   public int getXPSeed() {
      return this.xpSeed;
   }

   @Override
   public float getEyeHeight() {
      float f = 1.62F;
      if (this.isPlayerSleeping()) {
         f = 0.2F;
      }

      if (this.isSneaking()) {
         f -= 0.08F;
      }

      return f;
   }

   public boolean isAllowEdit() {
      return this.capabilities.isAllowEdit();
   }

   @Override
   public int getMaxInPortalTime() {
      return this.capabilities.isDisableDamage() ? 0 : 80;
   }

   @Override
   public void entityInit() {
      super.entityInit();
      this.dataWatcher.addObject(16, (byte)0);
      this.dataWatcher.addObject(17, 0.0F);
      this.dataWatcher.addObject(18, 0);
      this.dataWatcher.addObject(10, (byte)0);
   }

   @Override
   public void onUpdate() {
      this.noClip = this.isSpectator();
      if (this.isSpectator()) {
         this.onGround = false;
      }

      if (this.itemInUse != null) {
         ItemStack currentItem = this.inventory.getCurrentItem();
         if (currentItem == this.itemInUse) {
            if (this.itemInUseCount <= 25 && this.itemInUseCount % 4 == 0) {
               this.updateItemUse(currentItem, 5);
            }

            if (--this.itemInUseCount == 0 && !this.worldObj.isRemote) {
               this.onItemUseFinish();
            }
         } else {
            this.clearItemInUse();
         }
      }

      if (this.xpCooldown > 0) {
         this.xpCooldown--;
      }

      if (this.isPlayerSleeping()) {
         this.sleepTimer++;
         if (this.sleepTimer > 100) {
            this.sleepTimer = 100;
         }

         if (!this.worldObj.isRemote) {
            if (!this.isInBed()) {
               this.wakeUpPlayer(true, true, false);
            } else if (this.worldObj.isDaytime()) {
               this.wakeUpPlayer(false, true, true);
            }
         }
      } else if (this.sleepTimer > 0) {
         this.sleepTimer++;
         if (this.sleepTimer >= 110) {
            this.sleepTimer = 0;
         }
      }

      super.onUpdate();
      if (!this.worldObj.isRemote && this.openContainer != null && !this.openContainer.canInteractWith(this)) {
         this.closeScreen();
         this.openContainer = this.inventoryContainer;
      }

      if (this.isBurning() && this.capabilities.isDisableDamage()) {
         this.extinguish();
      }

      this.prevChasingPosX = this.chasingPosX;
      this.prevChasingPosY = this.chasingPosY;
      this.prevChasingPosZ = this.chasingPosZ;
      double d = this.posX - this.chasingPosX;
      double d2 = this.posY - this.chasingPosY;
      double d3 = this.posZ - this.chasingPosZ;
      double d4 = 10.0;
      if (d > d4) {
         this.prevChasingPosX = this.chasingPosX = this.posX;
      }

      if (d3 > d4) {
         this.prevChasingPosZ = this.chasingPosZ = this.posZ;
      }

      if (d2 > d4) {
         this.prevChasingPosY = this.chasingPosY = this.posY;
      }

      if (d < -d4) {
         this.prevChasingPosX = this.chasingPosX = this.posX;
      }

      if (d3 < -d4) {
         this.prevChasingPosZ = this.chasingPosZ = this.posZ;
      }

      if (d2 < -d4) {
         this.prevChasingPosY = this.chasingPosY = this.posY;
      }

      this.chasingPosX += d * 0.25;
      this.chasingPosZ += d3 * 0.25;
      this.chasingPosY += d2 * 0.25;
      if (this.ridingEntity == null) {
         this.startMinecartRidingCoordinate = null;
      }

      if (!this.worldObj.isRemote) {
         this.foodStats.onUpdate(this);
         this.triggerAchievement(StatList.minutesPlayedStat);
         if (this.isEntityAlive()) {
            this.triggerAchievement(StatList.timeSinceDeathStat);
         }
      }

      double d5 = MathHelper.clamp_double(this.posX, -2.9999999E7, 2.9999999E7);
      double d6 = MathHelper.clamp_double(this.posZ, -2.9999999E7, 2.9999999E7);
      if (d5 != this.posX || d6 != this.posZ) {
         this.setPosition(d5, this.posY, d6);
      }
   }

   public boolean interactWith(Entity entity) {
      if (this.isSpectator()) {
         if (entity instanceof IInventory) {
            this.displayGUIChest((IInventory)entity);
         }

         return false;
      } else {
         ItemStack currentEquippedItem = this.getCurrentEquippedItem();
         ItemStack itemStack = currentEquippedItem != null ? currentEquippedItem.copy() : null;
         if (!entity.interactFirst(this)) {
            if (currentEquippedItem != null && entity instanceof EntityLivingBase) {
               if (this.capabilities.isCreativeMode()) {
                  currentEquippedItem = itemStack;
               }

               if (currentEquippedItem.interactWithEntity(this, (EntityLivingBase)entity)) {
                  if (currentEquippedItem.stackSize <= 0 && !this.capabilities.isCreativeMode()) {
                     this.destroyCurrentEquippedItem();
                  }

                  return true;
               }
            }

            return false;
         } else {
            if (currentEquippedItem != null && currentEquippedItem == this.getCurrentEquippedItem()) {
               if (currentEquippedItem.stackSize <= 0 && !this.capabilities.isCreativeMode()) {
                  this.destroyCurrentEquippedItem();
               } else if (currentEquippedItem.stackSize < itemStack.stackSize && this.capabilities.isCreativeMode()) {
                  currentEquippedItem.stackSize = itemStack.stackSize;
               }
            }

            return true;
         }
      }
   }

   public void setReducedDebug(boolean flag) {
      this.hasReducedDebug = flag;
   }

   public int xpBarCap() {
      return this.experienceLevel >= 30
         ? 112 + (this.experienceLevel - 30) * 9
         : (this.experienceLevel >= 15 ? 37 + (this.experienceLevel - 15) * 5 : 7 + this.experienceLevel * 2);
   }

   public void onItemUseFinish() {
      if (this.itemInUse != null) {
         this.updateItemUse(this.itemInUse, 16);
         int n = this.itemInUse.stackSize;
         ItemStack itemStack = this.itemInUse.onItemUseFinish(this.worldObj, this);
         if (itemStack != this.itemInUse || itemStack != null && itemStack.stackSize != n) {
            this.inventory.mainInventory[this.inventory.currentItem] = itemStack;
            if (itemStack.stackSize == 0) {
               this.inventory.mainInventory[this.inventory.currentItem] = null;
            }
         }

         this.clearItemInUse();
      }
   }

   public void triggerAchievement(StatBase statBase) {
      this.addStat(statBase, 1);
   }

   @Override
   public boolean isPushedByWater() {
      return !this.capabilities.isFlying();
   }

   public void clonePlayer(EntityPlayer entityPlayer, boolean flag) {
      if (flag) {
         this.inventory.copyInventory(entityPlayer.inventory);
         this.setHealth(entityPlayer.getHealth());
         this.foodStats = entityPlayer.foodStats;
         this.experienceLevel = entityPlayer.experienceLevel;
         this.experienceTotal = entityPlayer.experienceTotal;
         this.experience = entityPlayer.experience;
         this.setScore(entityPlayer.getScore());
         this.lastPortalPos = entityPlayer.lastPortalPos;
         this.lastPortalVec = entityPlayer.lastPortalVec;
         this.teleportDirection = entityPlayer.teleportDirection;
      } else if (this.worldObj.getGameRules().getBoolean("keepInventory")) {
         this.inventory.copyInventory(entityPlayer.inventory);
         this.experienceLevel = entityPlayer.experienceLevel;
         this.experienceTotal = entityPlayer.experienceTotal;
         this.experience = entityPlayer.experience;
         this.setScore(entityPlayer.getScore());
      }

      this.xpSeed = entityPlayer.xpSeed;
      this.theInventoryEnderChest = entityPlayer.theInventoryEnderChest;
      this.getDataWatcher().updateObject(10, entityPlayer.getDataWatcher().getWatchableObjectByte(10));
   }

   @Override
   public void resetHeight() {
      if (!this.isSpectator()) {
         super.resetHeight();
      }
   }

   @Override
   public void setAmount(double d) {
      super.setAmount(d);
      this.triggerAchievement(StatList.jumpStat);
      if (this.isSprinting()) {
         this.addExhaustion(0.8F);
      } else {
         this.addExhaustion(0.2F);
      }
   }

   public boolean shouldHeal() {
      return this.getHealth() > 0.0F && this.getHealth() < this.getMaxHealth();
   }

   @Override
   public void onDeath(DamageSource damageSource) {
      super.onDeath(damageSource);
      this.setSize(0.2F, 0.2F);
      this.setPosition(this.posX, this.posY, this.posZ);
      this.motionY = 0.1F;
      if (this.getName().equals("Notch")) {
         this.dropItem(new ItemStack(Items.apple, 1), true, false);
      }

      if (!this.worldObj.getGameRules().getBoolean("keepInventory")) {
         this.inventory.dropAllItems();
      }

      if (damageSource != null) {
         this.motionX = -MathHelper.cos((this.attackedAtYaw + this.rotationYaw) * (float) Math.PI / 180.0F) * 0.1F;
         this.motionZ = -MathHelper.sin((this.attackedAtYaw + this.rotationYaw) * (float) Math.PI / 180.0F) * 0.1F;
      } else {
         this.motionX = this.motionZ = 0.0;
      }

      this.triggerAchievement(StatList.deathsStat);
      this.trackStat(StatList.timeSinceDeathStat);
   }

   public boolean canOpen(LockCode lockCode) {
      if (lockCode.isEmpty()) {
         return true;
      } else {
         ItemStack currentEquippedItem = this.getCurrentEquippedItem();
         return currentEquippedItem != null && currentEquippedItem.hasDisplayName() && currentEquippedItem.getDisplayName().equals(lockCode.getLock());
      }
   }

   public static UUID getUUID(GameProfile gameProfile) {
      UUID id = gameProfile.getId();
      if (id == null) {
         id = getOfflineUUID(gameProfile.getName());
      }

      return id;
   }

   @Override
   public void damageArmor(float f) {
      this.inventory.damageArmor(f);
   }

   public boolean isSpawnForced() {
      return this.spawnForced;
   }

   @Override
   public boolean isPlayer() {
      return true;
   }

   @Override
   public boolean attackEntityFrom(DamageSource damageSource, float f) {
      if (this.isEntityInvulnerable(damageSource)) {
         return false;
      } else if (this.capabilities.isDisableDamage() && !damageSource.canHarmInCreative()) {
         return false;
      } else {
         this.entityAge = 0;
         if (this.getHealth() <= 0.0F) {
            return false;
         } else {
            if (this.isPlayerSleeping() && !this.worldObj.isRemote) {
               this.wakeUpPlayer(true, true, false);
            }

            if (damageSource.isDifficultyScaled()) {
               if (this.worldObj.getDifficulty() == EnumDifficulty.PEACEFUL) {
                  f = 0.0F;
               }

               if (this.worldObj.getDifficulty() == EnumDifficulty.EASY) {
                  f = f / 2.0F + 1.0F;
               }

               if (this.worldObj.getDifficulty() == EnumDifficulty.HARD) {
                  f = f * 3.0F / 2.0F;
               }
            }

            if (f == 0.0F) {
               return false;
            } else {
               Entity entity = damageSource.getEntity();
               if (entity instanceof EntityArrow && ((EntityArrow)entity).shootingEntity != null) {
                  entity = ((EntityArrow)entity).shootingEntity;
               }

               return super.attackEntityFrom(damageSource, f);
            }
         }
      }
   }

   @Override
   public int getPortalCooldown() {
      return 10;
   }

   @Override
   public void preparePlayerToSpawn() {
      this.setSize(0.6F, 1.8F);
      super.preparePlayerToSpawn();
      this.setHealth(this.getMaxHealth());
      this.deathTime = 0;
   }

   @Override
   public void damageEntity(DamageSource damageSource, float f) {
      if (!this.isEntityInvulnerable(damageSource)) {
         if (!damageSource.isUnblockable() && this.isBlocking() && f > 0.0F) {
            f = (1.0F + f) * 0.5F;
         }

         f = this.applyArmorCalculations(damageSource, f);
         f = this.applyPotionDamageCalculations(damageSource, f);
         float f2 = Math.max(f - this.getAbsorptionAmount(), 0.0F);
         this.setAbsorptionAmount(this.getAbsorptionAmount() - (f - f2));
         if (f2 != 0.0F) {
            this.addExhaustion(damageSource.getHungerDamage());
            float health = this.getHealth();
            this.setHealth(this.getHealth() - f2);
            this.getCombatTracker().trackDamage(damageSource, health, f2);
            if (f2 < 3.4028235E37F) {
               this.addStat(StatList.damageTakenStat, Math.round(f2 * 10.0F));
            }
         }
      }
   }

   @Override
   public void addToPlayerScore(Entity entity, int n) {
      this.addScore(n);
      Collection collection = this.getWorldScoreboard().getObjectivesFromCriteria(IScoreObjectiveCriteria.totalKillCount);
      if (entity instanceof EntityPlayer) {
         this.triggerAchievement(StatList.playerKillsStat);
         collection.addAll(this.getWorldScoreboard().getObjectivesFromCriteria(IScoreObjectiveCriteria.playerKillCount));
         collection.addAll(this.getTeamScoreObjectives(entity));
      } else {
         this.triggerAchievement(StatList.mobKillsStat);
      }

      for (ScoreObjective scoreObjective : (Iterable<ScoreObjective>) (collection)) {
         Score score = this.getWorldScoreboard().getValueFromObjective(this.getName(), scoreObjective);
         score.incrementScore();
      }
   }

   @Override
   public double getYOffset() {
      return -0.35;
   }

   public void addMovementStat(double d, double d2, double d3) {
      if (this.ridingEntity == null) {
         if (this.isInsideOfMaterial(Material.water)) {
            int n = Math.round((float)Math.sqrt(d * d + d2 * d2 + d3 * d3) * 100.0F);
            if (n > 0) {
               this.addStat(StatList.distanceDoveStat, n);
               this.addExhaustion(0.015F * n * 0.01F);
            }
         } else if (this.isInWater()) {
            int n2 = Math.round((float)Math.sqrt(d * d + d3 * d3) * 100.0F);
            if (n2 > 0) {
               this.addStat(StatList.distanceSwumStat, n2);
               this.addExhaustion(0.015F * n2 * 0.01F);
            }
         } else if (this.isOnLadder()) {
            if (d2 > 0.0) {
               this.addStat(StatList.distanceClimbedStat, (int)Math.round(d2 * 100.0));
            }
         } else if (this.onGround) {
            int n3 = Math.round((float)Math.sqrt(d * d + d3 * d3) * 100.0F);
            if (n3 > 0) {
               this.addStat(StatList.distanceWalkedStat, n3);
               if (this.isSprinting()) {
                  this.addStat(StatList.distanceSprintedStat, n3);
                  this.addExhaustion(0.099999994F * n3 * 0.01F);
               } else {
                  if (this.isSneaking()) {
                     this.addStat(StatList.distanceCrouchedStat, n3);
                  }

                  this.addExhaustion(0.01F * n3 * 0.01F);
               }
            }
         } else {
            int n4 = Math.round((float)Math.sqrt(d * d + d3 * d3) * 100.0F);
            if (n4 > 25) {
               this.addStat(StatList.distanceFlownStat, n4);
            }
         }
      }
   }

   public BlockPos getBedLocation() {
      return this.spawnChunk;
   }

   @Override
   public int getTotalArmorValue() {
      return this.inventory.getTotalArmorValue();
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound nbtTagCompound) {
      super.readEntityFromNBT(nbtTagCompound);
      this.setEntityUniqueID(getUUID(this.gameProfile));
      NBTTagList nbtTagList = nbtTagCompound.getTagList("Inventory", 10);
      this.inventory.readFromNBT(nbtTagList);
      this.inventory.currentItem = nbtTagCompound.getInteger("SelectedItemSlot");
      this.sleeping = nbtTagCompound.getBoolean("Sleeping");
      this.sleepTimer = nbtTagCompound.getShort("SleepTimer");
      this.experience = nbtTagCompound.getFloat("XpP");
      this.experienceLevel = nbtTagCompound.getInteger("XpLevel");
      this.experienceTotal = nbtTagCompound.getInteger("XpTotal");
      this.xpSeed = nbtTagCompound.getInteger("XpSeed");
      if (this.xpSeed == 0) {
         this.xpSeed = this.rand.nextInt();
      }

      this.setScore(nbtTagCompound.getInteger("Score"));
      if (this.sleeping) {
         this.playerLocation = new BlockPos(this);
         this.wakeUpPlayer(true, true, false);
      }

      if (nbtTagCompound.hasKey("SpawnX", 99) && nbtTagCompound.hasKey("SpawnY", 99) && nbtTagCompound.hasKey("SpawnZ", 99)) {
         this.spawnChunk = new BlockPos(nbtTagCompound.getInteger("SpawnX"), nbtTagCompound.getInteger("SpawnY"), nbtTagCompound.getInteger("SpawnZ"));
         this.spawnForced = nbtTagCompound.getBoolean("SpawnForced");
      }

      this.foodStats.readNBT(nbtTagCompound);
      this.capabilities.readCapabilitiesFromNBT(nbtTagCompound);
      if (nbtTagCompound.hasKey("EnderItems", 9)) {
         NBTTagList nbtTagList2 = nbtTagCompound.getTagList("EnderItems", 10);
         this.theInventoryEnderChest.loadInventoryFromNBT(nbtTagList2);
      }
   }

   @Override
   public String getSplashSound() {
      return "game.player.swim.splash";
   }

   public void setNumber5(int n) {
      this.inventory.setInventorySlotContents(n, null);
   }

   @Override
   public void setInWeb() {
      if (!this.capabilities.isFlying()) {
         super.setInWeb();
      }
   }

   public EntityPlayer(World world, GameProfile gameProfile) {
      super(world);
      this.theInventoryEnderChest = new InventoryEnderChest();
      this.foodStats = new FoodStats();
      this.capabilities = new PlayerCapabilities();
      this.speedOnGround = 0.1F;
      this.speedInAir = 0.02F;
      this.hasReducedDebug = false;
      this.setEntityUniqueID(getUUID(gameProfile));
      this.gameProfile = gameProfile;
      this.inventoryContainer = new ContainerPlayer(this.inventory, !world.isRemote, this);
      this.openContainer = this.inventoryContainer;
      BlockPos spawnPoint = world.getSpawnPoint();
      this.setLocationAndAngles(spawnPoint.getX() + 0.5, spawnPoint.getY() + 1, spawnPoint.getZ() + 0.5, 0.0F, 0.0F);
      this.fireResistance = 20;
      this.flag7 = true;
   }

   public void destroyCurrentEquippedItem() {
      this.inventory.setInventorySlotContents(this.inventory.currentItem, null);
   }

   private void addMountedMovementStat(double d, double d2, double d3) {
      if (this.ridingEntity != null) {
         int n = Math.round((float)Math.sqrt(d * d + d2 * d2 + d3 * d3) * 100.0F);
         if (n > 0) {
            if (this.ridingEntity instanceof EntityMinecart) {
               this.addStat(StatList.distanceByMinecartStat, n);
               if (this.startMinecartRidingCoordinate == null) {
                  this.startMinecartRidingCoordinate = new BlockPos(this);
               } else if (this.startMinecartRidingCoordinate
                     .distanceSq(MathHelper.floor_double(this.posX), MathHelper.floor_double(this.posY), MathHelper.floor_double(this.posZ))
                  >= 1000000.0) {
                  this.triggerAchievement(AchievementList.onARail);
               }
            } else if (this.ridingEntity instanceof EntityBoat) {
               this.addStat(StatList.distanceByBoatStat, n);
            } else if (this.ridingEntity instanceof EntityPig) {
               this.addStat(StatList.distanceByPigStat, n);
            } else if (this.ridingEntity instanceof EntityHorse) {
               this.addStat(StatList.distanceByHorseStat, n);
            }
         }
      }
   }

   @Override
   public void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getAttributeMap().registerAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(1.0);
      this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.1F);
   }

   public void wakeUpPlayer(boolean flag3, boolean flag, boolean flag5) {
      this.setSize(0.6F, 1.8F);
      IBlockState iBlockState = this.worldObj.getBlockState(this.playerLocation);
      if (this.playerLocation != null && iBlockState.getBlock() == Blocks.bed) {
         this.worldObj.setBlockState(this.playerLocation, iBlockState.withProperty(BlockBed.OCCUPIED, Boolean.FALSE), 4);
         BlockPos blockPos = BlockBed.getSafeExitLocation(this.worldObj, this.playerLocation, 0);
         if (blockPos == null) {
            blockPos = this.playerLocation.up();
         }

         this.setPosition(blockPos.getX() + 0.5F, blockPos.getY() + 0.1F, blockPos.getZ() + 0.5F);
      }

      this.sleeping = false;
      if (!this.worldObj.isRemote && flag) {
         this.worldObj.updateAllPlayersSleepingFlag();
      }

      this.sleepTimer = flag3 ? 0 : 100;
      if (flag5) {
         this.setSpawnPoint(this.playerLocation, false);
      }
   }

   @Override
   public ItemStack getHeldItem() {
      return this.inventory.getCurrentItem();
   }

   public void setGameProfile(GameProfile gameProfile) {
      this.gameProfile = gameProfile;
   }

   public void onEnchantmentCritical(Entity entity) {
   }

   @Override
   public float getAIMoveSpeed() {
      float f = (float)this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).getAttributeValue();
      if (this instanceof EntityPlayerSP) {
         PlayerSpeedEvent playerSpeedEvent = new PlayerSpeedEvent(f);
         EventBus.post(playerSpeedEvent);
         f = playerSpeedEvent.getSpeed();
      }

      return f;
   }

   public void setGameType(WorldSettings.GameType gameType) {
   }

   public float getBedOrientationInDegrees() {
      if (this.playerLocation != null) {
         EnumFacing enumFacing = this.worldObj.getBlockState(this.playerLocation).getValue(BlockDirectional.FACING);
         switch (enumFacing) {
            case SOUTH:
               return 90.0F;
            case NORTH:
               return 270.0F;
            case WEST:
               return 0.0F;
            case EAST:
               return 180.0F;
         }
      }

      return 0.0F;
   }

   public boolean isPlayerFullyAsleep() {
      return this.sleeping && this.sleepTimer >= 100;
   }

   public ItemStack getItemInUse() {
      return this.itemInUse;
   }

   public static BlockPos getBedSpawnLocation(World world, BlockPos blockPos, boolean flag) {
      Block block = world.getBlockState(blockPos).getBlock();
      if (block != Blocks.bed) {
         if (!flag) {
            return null;
         } else {
            boolean flag4 = block.canSpawnInBlock();
            boolean flag5 = world.getBlockState(blockPos.up()).getBlock().canSpawnInBlock();
            return flag4 && flag5 ? blockPos : null;
         }
      } else {
         return BlockBed.getSafeExitLocation(world, blockPos, 0);
      }
   }

   @Override
   public String getName() {
      return this.gameProfile.getName();
   }

   private boolean isInBed() {
      return this.worldObj.getBlockState(this.playerLocation).getBlock() == Blocks.bed;
   }

   public boolean isUser() {
      return false;
   }

   @Override
   public boolean sendCommandFeedback() {
      return MinecraftServer.getServer().worldServers[0].getGameRules().getBoolean("sendCommandFeedback");
   }

   public void removeExperienceLevel(int n) {
      this.experienceLevel -= n;
      if (this.experienceLevel < 0) {
         this.experienceLevel = 0;
         this.experience = 0.0F;
         this.experienceTotal = 0;
      }

      this.xpSeed = this.rand.nextInt();
   }

   @Override
   public void updateRidden() {
      if (!this.worldObj.isRemote && this.isSneaking()) {
         this.mountEntity(null);
         this.setSneaking(false);
      } else {
         double d = this.posX;
         double d2 = this.posY;
         double d3 = this.posZ;
         float f = this.rotationYaw;
         float f2 = this.rotationPitch;
         super.updateRidden();
         this.prevCameraYaw = this.cameraYaw;
         this.cameraYaw = 0.0F;
         this.addMountedMovementStat(this.posX - d, this.posY - d2, this.posZ - d3);
         if (this.ridingEntity instanceof EntityPig) {
            this.rotationPitch = f2;
            this.rotationYaw = f;
            this.renderYawOffset = ((EntityPig)this.ridingEntity).renderYawOffset;
         }
      }
   }

   public int getSleepTimer() {
      return this.sleepTimer;
   }

   public void addChatComponentMessage(IChatComponent iChatComponent) {
   }

   public ItemStack getCurrentEquippedItem() {
      return this.inventory.getCurrentItem();
   }

   public int getScore() {
      return this.dataWatcher.getWatchableObjectInt(18);
   }

   @Override
   public void handleStatusUpdate(byte b) {
      if (b == 9) {
         this.onItemUseFinish();
      } else if (b == 23) {
         this.hasReducedDebug = false;
      } else if (b == 22) {
         this.hasReducedDebug = true;
      } else {
         super.handleStatusUpdate(b);
      }
   }

   public void joinEntityItemWithWorld(EntityItem entityItem) {
      this.worldObj.spawnEntityInWorld(entityItem);
   }

   public GameProfile getGameProfile() {
      return this.gameProfile;
   }

   public boolean canPlayerEdit(BlockPos blockPos, EnumFacing enumFacing, ItemStack itemStack) {
      if (this.capabilities.isAllowEdit()) {
         return true;
      } else if (itemStack == null) {
         return false;
      } else {
         BlockPos blockPos2 = blockPos.offset(enumFacing.getOpposite());
         Block block = this.worldObj.getBlockState(blockPos2).getBlock();
         return itemStack.canPlaceOn(block) || itemStack.canEditBlocks();
      }
   }

   public boolean canHarvestBlock(Block block) {
      return this.inventory.canHeldItemHarvest(block);
   }

   public static UUID getOfflineUUID(String string) {
      return UUID.nameUUIDFromBytes(("OfflinePlayer:" + string).getBytes(Charsets.UTF_8));
   }

   @Override
   public IChatComponent getDisplayName() {
      ChatComponentText chatComponentText = new ChatComponentText(ScorePlayerTeam.formatPlayerName(this.getTeam(), this.getName()));
      chatComponentText.getChatStyle().setChatClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/msg " + this.getName() + " "));
      chatComponentText.getChatStyle().setChatHoverEvent(this.getHoverEvent());
      chatComponentText.getChatStyle().setInsertion(this.getName());
      return chatComponentText;
   }

   @Override
   public boolean isEntityInsideOpaqueBlock() {
      return !this.sleeping && super.isEntityInsideOpaqueBlock();
   }

   public float getToolDigEfficiency(Block block) {
      float f = this.inventory.getStrVsBlock(block);
      if (f > 1.0F) {
         int n = EnchantmentHelper.getEfficiencyModifier(this);
         ItemStack currentItem = this.inventory.getCurrentItem();
         if (n > 0 && currentItem != null) {
            f += n * n + 1;
         }
      }

      if (this.isPotionActive(Potion.digSpeed)) {
         f *= 1.0F + (this.getActivePotionEffect(Potion.digSpeed).getAmplifier() + 1) * 0.2F;
      }

      if (this.isPotionActive(Potion.digSlowdown)) {
         float f2;
         switch (this.getActivePotionEffect(Potion.digSlowdown).getAmplifier()) {
            case 0:
               f2 = 0.3F;
               break;
            case 1:
               f2 = 0.09F;
               break;
            case 2:
               f2 = 0.0027F;
               break;
            case 3:
            default:
               f2 = 8.1E-4F;
         }

         f *= f2;
      }

      if (this.isInsideOfMaterial(Material.water) && !EnchantmentHelper.getAquaAffinityModifier(this)) {
         f /= 5.0F;
      }

      if (!this.onGround) {
         f /= 5.0F;
      }

      return f;
   }

   @Override
   public boolean isInvisibleToPlayer(EntityPlayer entityPlayer) {
      if (!this.isInvisible()) {
         return false;
      } else if (entityPlayer.isSpectator()) {
         return false;
      } else {
         Team team = this.getTeam();
         return team == null || entityPlayer == null || entityPlayer.getTeam() != team || !team.getSeeFriendlyInvisiblesEnabled();
      }
   }

   public void setItemInUse(ItemStack itemStack, int n) {
      if (itemStack != this.itemInUse) {
         this.itemInUse = itemStack;
         this.itemInUseCount = n;
         if (!this.worldObj.isRemote) {
            this.setEating(true);
         }
      }
   }

   @Override
   public ItemStack[] getInventory() {
      return this.inventory.armorInventory;
   }

   public void addExhaustion(float f) {
      if (!this.capabilities.isDisableDamage() && !this.worldObj.isRemote) {
         this.foodStats.addExhaustion(f);
      }
   }

   public void stopUsingItem() {
      if (this.itemInUse != null) {
         this.itemInUse.onPlayerStoppedUsing(this.worldObj, this, this.itemInUseCount);
      }

      this.clearItemInUse();
   }

   public abstract boolean isSpectator();

   private Collection<ScoreObjective> getTeamScoreObjectives(Entity entity) {
      ScorePlayerTeam scorePlayerTeam = this.getWorldScoreboard().getPlayersTeam(this.getName());
      if (scorePlayerTeam != null) {
         int colorIndex = scorePlayerTeam.getChatFormat().getColorIndex();
         if (colorIndex >= 0 && colorIndex < IScoreObjectiveCriteria.KILLED_BY_TEAM_OBJECTIVES.length) {
            for (ScoreObjective scoreObjective : this.getWorldScoreboard().getObjectivesFromCriteria(IScoreObjectiveCriteria.KILLED_BY_TEAM_OBJECTIVES[colorIndex])) {
               Score score = this.getWorldScoreboard().getValueFromObjective(entity.getName(), scoreObjective);
               score.incrementScore();
            }
         }
      }

      ScorePlayerTeam scorePlayerTeam2 = this.getWorldScoreboard().getPlayersTeam(entity.getName());
      if (scorePlayerTeam2 != null) {
         int n = scorePlayerTeam2.getChatFormat().getColorIndex();
         if (n >= 0 && n < IScoreObjectiveCriteria.TEAM_KILL_OBJECTIVES.length) {
            return this.getWorldScoreboard().getObjectivesFromCriteria(IScoreObjectiveCriteria.TEAM_KILL_OBJECTIVES[n]);
         }
      }

      return Lists.<ScoreObjective>newArrayList();
   }

   public void displayGui(IInteractionObject iInteractionObject) {
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound nbtTagCompound) {
      super.writeEntityToNBT(nbtTagCompound);
      nbtTagCompound.setTag("Inventory", this.inventory.writeToNBT(new NBTTagList()));
      nbtTagCompound.setInteger("SelectedItemSlot", this.inventory.currentItem);
      nbtTagCompound.setBoolean("Sleeping", this.sleeping);
      nbtTagCompound.setShort("SleepTimer", (short)this.sleepTimer);
      nbtTagCompound.setFloat("XpP", this.experience);
      nbtTagCompound.setInteger("XpLevel", this.experienceLevel);
      nbtTagCompound.setInteger("XpTotal", this.experienceTotal);
      nbtTagCompound.setInteger("XpSeed", this.xpSeed);
      nbtTagCompound.setInteger("Score", this.getScore());
      if (this.spawnChunk != null) {
         nbtTagCompound.setInteger("SpawnX", this.spawnChunk.getX());
         nbtTagCompound.setInteger("SpawnY", this.spawnChunk.getY());
         nbtTagCompound.setInteger("SpawnZ", this.spawnChunk.getZ());
         nbtTagCompound.setBoolean("SpawnForced", this.spawnForced);
      }

      this.foodStats.writeNBT(nbtTagCompound);
      this.capabilities.writeCapabilitiesToNBT(nbtTagCompound);
      nbtTagCompound.setTag("EnderItems", this.theInventoryEnderChest.saveInventoryToNBT());
      ItemStack currentItem = this.inventory.getCurrentItem();
      if (currentItem != null && currentItem.getItem() != null) {
         nbtTagCompound.setTag("SelectedItem", currentItem.writeToNBT(new NBTTagCompound()));
      }
   }

   @Override
   public void setAbsorptionAmount(float f) {
      if (f < 0.0F) {
         f = 0.0F;
      }

      this.getDataWatcher().updateObject(17, f);
   }

   @Override
   public void updateEntityActionState() {
      super.updateEntityActionState();
      this.updateArmSwingProgress();
      this.rotationYawHead = this.rotationYaw;
   }

   public boolean isUsingItem() {
      return this.itemInUse != null;
   }

   public void addExperienceLevel(int n) {
      this.experienceLevel += n;
      if (this.experienceLevel < 0) {
         this.experienceLevel = 0;
         this.experience = 0.0F;
         this.experienceTotal = 0;
      }

      if (n > 0 && this.experienceLevel % 5 == 0 && this.lastXPSound < this.ticksExisted - 100.0F) {
         float f = this.experienceLevel > 30 ? 1.0F : this.experienceLevel / 30.0F;
         this.worldObj.playSoundAtEntity(this, "random.levelup", f * 0.75F, 1.0F);
         this.lastXPSound = this.ticksExisted;
      }
   }

   @Override
   public void playSound(String string, float f, float f2) {
      this.worldObj.playSoundToNearExcept(this, string, f, f2);
   }

   @Override
   public boolean isPlayerSleeping() {
      return this.sleeping;
   }

   public void setScore(int n) {
      this.dataWatcher.updateObject(18, n);
   }

   public void displayGUIChest(IInventory iInventory) {
   }

   @Override
   public boolean canTriggerWalking() {
      return !this.capabilities.isFlying();
   }

   public void onCriticalHit(Entity entity) {
   }

   public FoodStats getFoodStats() {
      return this.foodStats;
   }

   public void setSpawnPoint(BlockPos blockPos, boolean flag) {
      if (blockPos != null) {
         this.spawnChunk = blockPos;
         this.spawnForced = flag;
      } else {
         this.spawnChunk = null;
         this.spawnForced = false;
      }
   }

   @Override
   public boolean getAlwaysRenderNameTagForRender() {
      return true;
   }

   @Override
   public ItemStack getEquipmentInSlot(int n) {
      return n == 0 ? this.inventory.getCurrentItem() : this.inventory.armorInventory[n - 1];
   }

   @Override
   public int getExperiencePoints(EntityPlayer entityPlayer) {
      if (this.worldObj.getGameRules().getBoolean("keepInventory")) {
         return 0;
      } else {
         int n = this.experienceLevel * 7;
         return Math.min(n, 100);
      }
   }

   public boolean isBlocking() {
      return this.isUsingItem() && this.itemInUse.getItem().getItemUseAction(this.itemInUse) == EnumAction.BLOCK;
   }

   public void addExperience(int n) {
      this.addScore(n);
      int n2 = Integer.MAX_VALUE - this.experienceTotal;
      if (n > n2) {
         n = n2;
      }

      this.experience = this.experience + (float)n / this.xpBarCap();

      for (this.experienceTotal += n; this.experience >= 1.0F; this.experience = this.experience / this.xpBarCap()) {
         this.experience = (this.experience - 1.0F) * this.xpBarCap();
         this.addExperienceLevel(1);
      }
   }

   public int getItemInUseCount() {
      return this.itemInUseCount;
   }

   public boolean checkBlock(Block block, ItemStack itemStack) {
      return this.inventory.checkBlock(block, itemStack);
   }

   public boolean canEat(boolean flag) {
      return (flag || this.foodStats.needFood()) && !this.capabilities.isDisableDamage();
   }

   @Override
   public ItemStack getCurrentArmor(int n) {
      return this.inventory.armorItemInSlot(n);
   }

   public boolean checkKillAura(KillAura killAura) {
      return this.itemInUse != null || killAura.shouldAutoblock();
   }

   public void addStat(StatBase statBase, int n) {
   }

   public void updateItemUse(ItemStack itemStack, int n) {
      if (itemStack.getItemUseAction() == EnumAction.DRINK) {
         this.playSound("random.drink", 0.5F, this.worldObj.rand.nextFloat() * 0.1F + 0.9F);
      }

      if (itemStack.getItemUseAction() == EnumAction.EAT) {
         for (int i = 0; i < n; i++) {
            Vec3d vec3d = new Vec3d((this.rand.nextFloat() - 0.5) * 0.1, Math.random() * 0.1 + 0.1, 0.0);
            vec3d = vec3d.computeVec3d(-this.rotationPitch * (float) Math.PI / 180.0F);
            vec3d = vec3d.computeVec3d2(-this.rotationYaw * (float) Math.PI / 180.0F);
            double d = -this.rand.nextFloat() * 0.6 - 0.3;
            Vec3d vec3d2 = new Vec3d((this.rand.nextFloat() - 0.5) * 0.3, d, 0.6);
            vec3d2 = vec3d2.computeVec3d(-this.rotationPitch * (float) Math.PI / 180.0F);
            vec3d2 = vec3d2.computeVec3d2(-this.rotationYaw * (float) Math.PI / 180.0F);
            vec3d2 = vec3d2.computeVec3d2(this.posX, this.posY + this.getEyeHeight(), this.posZ);
            if (itemStack.getHasSubtypes()) {
               this.worldObj
                  .spawnParticle(
                     EnumParticleTypes.ITEM_CRACK,
                     vec3d2.doubleValue,
                     vec3d2.doubleValue3,
                     vec3d2.doubleValue2,
                     vec3d.doubleValue,
                     vec3d.doubleValue3 + 0.05,
                     vec3d.doubleValue2,
                     Item.getIdFromItem(itemStack.getItem()),
                     itemStack.getMetadata()
                  );
            } else {
               this.worldObj
                  .spawnParticle(
                     EnumParticleTypes.ITEM_CRACK,
                     vec3d2.doubleValue,
                     vec3d2.doubleValue3,
                     vec3d2.doubleValue2,
                     vec3d.doubleValue,
                     vec3d.doubleValue3 + 0.05,
                     vec3d.doubleValue2,
                     Item.getIdFromItem(itemStack.getItem())
                  );
            }
         }

         this.playSound("random.eat", 0.5F + 0.5F * this.rand.nextInt(2), (this.rand.nextFloat() - this.rand.nextFloat()) * 0.2F + 1.0F);
      }
   }

   public EntityItem dropPlayerItemWithRandomChoice(ItemStack itemStack, boolean flag) {
      return this.dropItem(itemStack, false, false);
   }

   public void displayGUIBook(ItemStack itemStack) {
   }

   public void respawnPlayer() {
   }

   public EntityItem dropItem(ItemStack itemStack, boolean flag, boolean flag4) {
      if (itemStack == null) {
         return null;
      } else if (itemStack.stackSize == 0) {
         return null;
      } else {
         double d = this.posY - 0.3F + this.getEyeHeight();
         EntityItem entityItem = new EntityItem(this.worldObj, this.posX, d, this.posZ, itemStack);
         entityItem.setPickupDelay(40);
         if (flag4) {
            entityItem.setThrower(this.getName());
         }

         if (flag) {
            float f = this.rand.nextFloat() * 0.5F;
            float f2 = this.rand.nextFloat() * (float) Math.PI * 2.0F;
            entityItem.motionX = -MathHelper.sin(f2) * f;
            entityItem.motionZ = MathHelper.cos(f2) * f;
            entityItem.motionY = 0.2F;
         } else {
            float f3 = 0.3F;
            entityItem.motionX = -MathHelper.sin(this.rotationYaw / 180.0F * (float) Math.PI) * MathHelper.cos(this.rotationPitch / 180.0F * (float) Math.PI) * f3;
            entityItem.motionZ = MathHelper.cos(this.rotationYaw / 180.0F * (float) Math.PI) * MathHelper.cos(this.rotationPitch / 180.0F * (float) Math.PI) * f3;
            entityItem.motionY = -MathHelper.sin(this.rotationPitch / 180.0F * (float) Math.PI) * f3 + 0.1F;
            float f4 = this.rand.nextFloat() * (float) Math.PI * 2.0F;
            f3 = 0.02F * this.rand.nextFloat();
            entityItem.motionX = entityItem.motionX + (double)MathHelper.cos(f4) * f3;
            entityItem.motionY = entityItem.motionY + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.1F;
            entityItem.motionZ = entityItem.motionZ + (double)MathHelper.sin(f4) * f3;
         }

         this.joinEntityItemWithWorld(entityItem);
         if (flag4) {
            this.triggerAchievement(StatList.dropStat);
         }

         return entityItem;
      }
   }

   public void openEditCommandBlock(CommandBlockLogic commandBlockLogic) {
   }

   private void setRenderOffset(EnumFacing enumFacing) {
      this.renderOffsetX = 0.0F;
      this.renderOffsetZ = 0.0F;
      switch (enumFacing) {
         case SOUTH:
            this.renderOffsetZ = -1.8F;
            break;
         case NORTH:
            this.renderOffsetZ = 1.8F;
            break;
         case WEST:
            this.renderOffsetX = 1.8F;
            break;
         case EAST:
            this.renderOffsetX = -1.8F;
      }
   }

   public boolean hasReducedDebug() {
      return this.hasReducedDebug;
   }

   public static enum EnumChatVisibility {
      FULL(0, "options.chat.visibility.full"),
      SYSTEM(1, "options.chat.visibility.system"),
      HIDDEN(2, "options.chat.visibility.hidden");

      private static final EntityPlayer.EnumChatVisibility[] ID_LOOKUP = new EntityPlayer.EnumChatVisibility[values().length];
      private final int chatVisibility;
      private final String resourceKey;

      private EnumChatVisibility(int chatVisibility, String resourceKey) {
         this.chatVisibility = chatVisibility;
         this.resourceKey = resourceKey;
      }

      public String getResourceKey() {
         return this.resourceKey;
      }

      public int getChatVisibility() {
         return this.chatVisibility;
      }

      public static EntityPlayer.EnumChatVisibility getEnumChatVisibility(int n) {
         return ID_LOOKUP[n % ID_LOOKUP.length];
      }

      static {
         for (EntityPlayer.EnumChatVisibility enumChatVisibility : values()) {
            ID_LOOKUP[enumChatVisibility.chatVisibility] = enumChatVisibility;
         }
      }
   }

   public static enum EnumStatus {
      OK,
      NOT_POSSIBLE_HERE,
      NOT_POSSIBLE_NOW,
      TOO_FAR_AWAY,
      OTHER_PROBLEM,
      NOT_SAFE;
   }
}
