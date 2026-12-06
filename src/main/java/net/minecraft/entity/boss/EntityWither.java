package net.minecraft.entity.boss;

import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIArrowAttack;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.entity.projectile.EntityWitherSkull;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.pathfinding.PathNavigateGround;
import net.minecraft.potion.PotionEffect;
import net.minecraft.stats.AchievementList;
import net.minecraft.util.BlockPos;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntitySelectors;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

public class EntityWither extends EntityMob implements IBossDisplayData, IRangedAttackMob {
   private static final Predicate<Entity> attackEntitySelector = entity -> entity instanceof EntityLivingBase
      && ((EntityLivingBase)entity).getCreatureAttribute() != EnumCreatureAttribute.UNDEAD;
   private int blockBreakCounter;
   private float[] headPitch = new float[2];
   private int[] attackVariant;
   private float[] prevHeadYaw;
   private float[] prevHeadPitch;
   private float[] headYaw = new float[2];
   private int[] attackCooldown;

   @Override
   public String getDeathSound() {
      return "mob.wither.death";
   }

   public int getWatchedTargetId(int n) {
      return this.dataWatcher.getWatchableObjectInt(17 + n);
   }

   @Override
   public void updateAITasks() {
      if (this.getInvulTime() > 0) {
         int n = this.getInvulTime() - 1;
         if (n <= 0) {
            this.worldObj
               .handleEntity(this, this.posX, this.posY + this.getEyeHeight(), this.posZ, 7.0F, false, this.worldObj.getGameRules().getBoolean("mobGriefing"));
            this.worldObj.playBroadcastSound(1013, new BlockPos(this), 0);
         }

         this.setInvulTime(n);
         if (this.ticksExisted % 10 == 0) {
            this.heal(10.0F);
         }
      } else {
         super.updateAITasks();

         for (int i = 1; i < 3; i++) {
            if (this.ticksExisted >= this.attackCooldown[i - 1]) {
               this.attackCooldown[i - 1] = this.ticksExisted + 10 + this.rand.nextInt(10);
               if (this.worldObj.getDifficulty() == EnumDifficulty.NORMAL || this.worldObj.getDifficulty() == EnumDifficulty.HARD) {
                  int n2 = i - 1;
                  int n3 = this.attackVariant[i - 1];
                  this.attackVariant[n2] = this.attackVariant[i - 1] + 1;
                  if (n3 > 15) {
                     float f = 10.0F;
                     float f2 = 5.0F;
                     double d = MathHelper.getRandomDoubleInRange(this.rand, this.posX - f, this.posX + f);
                     double d2 = MathHelper.getRandomDoubleInRange(this.rand, this.posY - f2, this.posY + f2);
                     double d3 = MathHelper.getRandomDoubleInRange(this.rand, this.posZ - f, this.posZ + f);
                     this.launchWitherSkullToCoords(i + 1, d, d2, d3, true);
                     this.attackVariant[i - 1] = 0;
                  }
               }

               int n4 = this.getWatchedTargetId(i);
               if (n4 > 0) {
                  Entity entity = this.worldObj.getEntityByID(n4);
                  if (entity == null || !entity.isEntityAlive() || !(this.getDistanceSqToEntity(entity) <= 900.0) || !this.canEntityBeSeen(entity)) {
                     this.updateWatchedTargetId(i, 0);
                  } else if (entity instanceof EntityPlayer && ((EntityPlayer)entity).capabilities.isDisableDamage()) {
                     this.updateWatchedTargetId(i, 0);
                  } else {
                     this.launchWitherSkullToEntity(i + 1, (EntityLivingBase)entity);
                     this.attackCooldown[i - 1] = this.ticksExisted + 40 + this.rand.nextInt(20);
                     this.attackVariant[i - 1] = 0;
                  }
               } else {
                  List list = this.worldObj
                     .getEntitiesWithinAABB(
                        EntityLivingBase.class,
                        this.getEntityBoundingBox().expand(20.0, 8.0, 20.0),
                        Predicates.and(attackEntitySelector, EntitySelectors.NOT_SPECTATING)
                     );

                  for (int j = 0; j < 10 && !list.isEmpty(); j++) {
                     EntityLivingBase entityLivingBase = (EntityLivingBase)list.get(this.rand.nextInt(list.size()));
                     if (entityLivingBase != this && entityLivingBase.isEntityAlive() && this.canEntityBeSeen(entityLivingBase)) {
                        if (entityLivingBase instanceof EntityPlayer) {
                           if (!((EntityPlayer)entityLivingBase).capabilities.isDisableDamage()) {
                              this.updateWatchedTargetId(i, entityLivingBase.getEntityId());
                           }
                        } else {
                           this.updateWatchedTargetId(i, entityLivingBase.getEntityId());
                        }
                        break;
                     }

                     list.remove(entityLivingBase);
                  }
               }
            }
         }

         if (this.getAttackTarget() != null) {
            this.updateWatchedTargetId(0, this.getAttackTarget().getEntityId());
         } else {
            this.updateWatchedTargetId(0, 0);
         }

         if (this.blockBreakCounter > 0) {
            this.blockBreakCounter--;
            if (this.blockBreakCounter == 0 && this.worldObj.getGameRules().getBoolean("mobGriefing")) {
               int n5 = MathHelper.floor_double(this.posY);
               int n6 = MathHelper.floor_double(this.posX);
               int n7 = MathHelper.floor_double(this.posZ);
               boolean flag = false;

               for (int k = -1; k <= 1; k++) {
                  for (int l = -1; l <= 1; l++) {
                     for (int m = 0; m <= 3; m++) {
                        int n8 = n6 + k;
                        int n9 = n5 + m;
                        int n10 = n7 + l;
                        BlockPos blockPos = new BlockPos(n8, n9, n10);
                        Block block = this.worldObj.getBlockState(blockPos).getBlock();
                        if (block.getMaterial() != Material.air && canDestroyBlock(block)) {
                           flag = this.worldObj.destroyBlock(blockPos, true) || flag;
                        }
                     }
                  }
               }

               if (flag) {
                  this.worldObj.playAuxSFXAtEntity(null, 1012, new BlockPos(this), 0);
               }
            }
         }

         if (this.ticksExisted % 20 == 0) {
            this.heal(1.0F);
         }
      }
   }

   public boolean isArmored() {
      return this.getHealth() <= this.getMaxHealth() / 2.0F;
   }

   private double getHeadZ(int n) {
      if (n <= 0) {
         return this.posZ;
      } else {
         float f = (this.renderYawOffset + 180 * (n - 1)) / 180.0F * (float) Math.PI;
         float f2 = MathHelper.sin(f);
         return this.posZ + f2 * 1.3;
      }
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound nbtTagCompound) {
      super.readEntityFromNBT(nbtTagCompound);
      this.setInvulTime(nbtTagCompound.getInteger("Invul"));
   }

   @Override
   public String getLivingSound() {
      return "mob.wither.idle";
   }

   @Override
   public void fall(float f, float f2) {
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound nbtTagCompound) {
      super.writeEntityToNBT(nbtTagCompound);
      nbtTagCompound.setInteger("Invul", this.getInvulTime());
   }

   private float interpolateAngle(float f, float f2, float f3) {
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
   public int getTotalArmorValue() {
      return 4;
   }

   public void setWitherInvulnerability() {
      this.setInvulTime(220);
      this.setHealth(this.getMaxHealth() / 3.0F);
   }

   private double getHeadY(int n) {
      return n <= 0 ? this.posY + 3.0 : this.posY + 2.2;
   }

   @Override
   public void despawnEntity() {
      this.entityAge = 0;
   }

   @Override
   public EnumCreatureAttribute getCreatureAttribute() {
      return EnumCreatureAttribute.UNDEAD;
   }

   @Override
   public int getBrightnessForRender(float f) {
      return 15728880;
   }

   private void launchWitherSkullToEntity(int n, EntityLivingBase entityLivingBase) {
      this.launchWitherSkullToCoords(n, entityLivingBase.posX, entityLivingBase.posY + entityLivingBase.getEyeHeight() * 0.5, entityLivingBase.posZ, n == 0 && this.rand.nextFloat() < 0.001F);
   }

   public void setInvulTime(int n) {
      this.dataWatcher.updateObject(20, n);
   }

   private void launchWitherSkullToCoords(int n, double d, double d2, double d3, boolean flag) {
      this.worldObj.playAuxSFXAtEntity(null, 1014, new BlockPos(this), 0);
      double d4 = this.getHeadX(n);
      double d5 = this.getHeadY(n);
      double d6 = this.getHeadZ(n);
      double d7 = d - d4;
      double d8 = d2 - d5;
      double d9 = d3 - d6;
      EntityWitherSkull entityWitherSkull = new EntityWitherSkull(this.worldObj, this, d7, d8, d9);
      if (flag) {
         entityWitherSkull.setInvulnerable(true);
      }

      entityWitherSkull.posY = d5;
      entityWitherSkull.posX = d4;
      entityWitherSkull.posZ = d6;
      this.worldObj.spawnEntityInWorld(entityWitherSkull);
   }

   public int getInvulTime() {
      return this.dataWatcher.getWatchableObjectInt(20);
   }

   @Override
   public String getHurtSound() {
      return "mob.wither.hurt";
   }

   public static boolean canDestroyBlock(Block block) {
      return block != Blocks.bedrock && block != Blocks.end_portal && block != Blocks.end_portal_frame && block != Blocks.command_block && block != Blocks.barrier;
   }

   @Override
   public void entityInit() {
      super.entityInit();
      this.dataWatcher.addObject(17, 0);
      this.dataWatcher.addObject(18, 0);
      this.dataWatcher.addObject(19, 0);
      this.dataWatcher.addObject(20, 0);
   }

   @Override
   public void onLivingUpdate() {
      this.motionY *= 0.6F;
      if (!this.worldObj.isRemote && this.getWatchedTargetId(0) > 0) {
         Entity entity = this.worldObj.getEntityByID(this.getWatchedTargetId(0));
         if (entity != null) {
            if (this.posY < entity.posY || !this.isArmored() && this.posY < entity.posY + 5.0) {
               if (this.motionY < 0.0) {
                  this.motionY = 0.0;
               }

               this.motionY = this.motionY + (0.5 - this.motionY) * 0.6F;
            }

            double d = entity.posX - this.posX;
            double d2 = entity.posZ - this.posZ;
            double d3 = d * d + d2 * d2;
            if (d3 > 9.0) {
               double d4 = (float)Math.sqrt(d3);
               this.motionX = this.motionX + (d / d4 * 0.5 - this.motionX) * 0.6F;
               this.motionZ = this.motionZ + (d2 / d4 * 0.5 - this.motionZ) * 0.6F;
            }
         }
      }

      if (this.motionX * this.motionX + this.motionZ * this.motionZ > 0.05F) {
         this.rotationYaw = (float)MathHelper.atan2(this.motionZ, this.motionX) * (180.0F / (float)Math.PI) - 90.0F;
      }

      super.onLivingUpdate();

      for (int i = 0; i < 2; i++) {
         this.prevHeadYaw[i] = this.headYaw[i];
         this.prevHeadPitch[i] = this.headPitch[i];
      }

      for (int j = 0; j < 2; j++) {
         int n = this.getWatchedTargetId(j + 1);
         Entity entity2 = null;
         if (n > 0) {
            entity2 = this.worldObj.getEntityByID(n);
         }

         if (entity2 != null) {
            double d5 = this.getHeadX(j + 1);
            double d6 = this.getHeadY(j + 1);
            double d7 = this.getHeadZ(j + 1);
            double d8 = entity2.posX - d5;
            double d9 = entity2.posY + entity2.getEyeHeight() - d6;
            double d10 = entity2.posZ - d7;
            double d11 = (float)Math.sqrt(d8 * d8 + d10 * d10);
            float f = (float)(MathHelper.atan2(d10, d8) * 180.0 / Math.PI) - 90.0F;
            float f2 = (float)(-(MathHelper.atan2(d9, d11) * 180.0 / Math.PI));
            this.headPitch[j] = this.interpolateAngle(this.headPitch[j], f2, 40.0F);
            this.headYaw[j] = this.interpolateAngle(this.headYaw[j], f, 10.0F);
         } else {
            this.headYaw[j] = this.interpolateAngle(this.headYaw[j], this.renderYawOffset, 10.0F);
         }
      }

      boolean armored = this.isArmored();

      for (int k = 0; k < 3; k++) {
         double d12 = this.getHeadX(k);
         double d13 = this.getHeadY(k);
         double d14 = this.getHeadZ(k);
         this.worldObj
            .spawnParticle(
               EnumParticleTypes.SMOKE_NORMAL,
               d12 + this.rand.nextGaussian() * 0.3F,
               d13 + this.rand.nextGaussian() * 0.3F,
               d14 + this.rand.nextGaussian() * 0.3F,
               0.0,
               0.0,
               0.0
            );
         if (armored && this.worldObj.rand.nextInt(4) == 0) {
            this.worldObj
               .spawnParticle(
                  EnumParticleTypes.SPELL_MOB,
                  d12 + this.rand.nextGaussian() * 0.3F,
                  d13 + this.rand.nextGaussian() * 0.3F,
                  d14 + this.rand.nextGaussian() * 0.3F,
                  0.7F,
                  0.7F,
                  0.5
               );
         }
      }

      if (this.getInvulTime() > 0) {
         for (int l = 0; l < 3; l++) {
            this.worldObj
               .spawnParticle(
                  EnumParticleTypes.SPELL_MOB,
                  this.posX + this.rand.nextGaussian() * 1.0,
                  this.posY + this.rand.nextFloat() * 3.3F,
                  this.posZ + this.rand.nextGaussian() * 1.0,
                  0.7F,
                  0.7F,
                  0.9F
               );
         }
      }
   }

   @Override
   public boolean attackEntityFrom(DamageSource damageSource, float f) {
      if (this.isEntityInvulnerable(damageSource)) {
         return false;
      } else if (damageSource == DamageSource.drown || damageSource.getEntity() instanceof EntityWither) {
         return false;
      } else if (this.getInvulTime() > 0 && damageSource != DamageSource.outOfWorld) {
         return false;
      } else {
         if (this.isArmored()) {
            Entity sourceOfDamage = damageSource.getSourceOfDamage();
            if (sourceOfDamage instanceof EntityArrow) {
               return false;
            }
         }

         Entity entity = damageSource.getEntity();
         if (!(entity instanceof EntityPlayer)
            && entity instanceof EntityLivingBase
            && ((EntityLivingBase)entity).getCreatureAttribute() == this.getCreatureAttribute()) {
            return false;
         } else {
            if (this.blockBreakCounter <= 0) {
               this.blockBreakCounter = 20;
            }

            for (int i = 0; i < this.attackVariant.length; i++) {
               this.attackVariant[i] = this.attackVariant[i] + 3;
            }

            return super.attackEntityFrom(damageSource, f);
         }
      }
   }

   private double getHeadX(int n) {
      if (n <= 0) {
         return this.posX;
      } else {
         float f = (this.renderYawOffset + 180 * (n - 1)) / 180.0F * (float) Math.PI;
         float f2 = MathHelper.cos(f);
         return this.posX + f2 * 1.3;
      }
   }

   public float getHeadYaw(int n) {
      return this.headYaw[n];
   }

   @Override
   public void dropFewItems(boolean flag, int n) {
      EntityItem entityItem = this.dropItem(Items.nether_star, 1);
      if (entityItem != null) {
         entityItem.setNoDespawn();
      }

      if (!this.worldObj.isRemote) {
         for (EntityPlayer entityPlayer : this.worldObj.getEntitiesWithinAABB(EntityPlayer.class, this.getEntityBoundingBox().expand(50.0, 100.0, 50.0))) {
            entityPlayer.triggerAchievement(AchievementList.killWither);
         }
      }
   }

   @Override
   public void attackEntityWithRangedAttack(EntityLivingBase entityLivingBase, float f) {
      this.launchWitherSkullToEntity(0, entityLivingBase);
   }

   @Override
   public void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(300.0);
      this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.6F);
      this.getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(40.0);
   }

   public EntityWither(World world) {
      super(world);
      this.prevHeadPitch = new float[2];
      this.prevHeadYaw = new float[2];
      this.attackCooldown = new int[2];
      this.attackVariant = new int[2];
      this.setHealth(this.getMaxHealth());
      this.setSize(0.9F, 3.5F);
      this.isImmuneToFire = true;
      ((PathNavigateGround)this.getNavigator()).setCanSwim(true);
      this.tasks.addTask(0, new EntityAISwimming(this));
      this.tasks.addTask(2, new EntityAIArrowAttack(this, 1.0, 40, 20.0F));
      this.tasks.addTask(5, new EntityAIWander(this, 1.0));
      this.tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
      this.tasks.addTask(7, new EntityAILookIdle(this));
      this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
      this.targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityLiving.class, 0, false, false, attackEntitySelector));
      this.experienceValue = 50;
   }

   public float getHeadPitch(int n) {
      return this.headPitch[n];
   }

   @Override
   public void setInWeb() {
   }

   @Override
   public void addPotionEffect(PotionEffect potionEffect) {
   }

   @Override
   public void mountEntity(Entity entity) {
      this.ridingEntity = null;
   }

   public void updateWatchedTargetId(int n, int n2) {
      this.dataWatcher.updateObject(17 + n, n2);
   }
}
