package net.minecraft.entity.monster;

import wtf.novoline.utils.Vec3d;
import com.google.common.base.Predicate;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMoveTowardsRestriction;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.ai.EntityLookHelper;
import net.minecraft.entity.ai.EntityMoveHelper;
import net.minecraft.entity.passive.EntitySquid;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.projectile.EntityFishHook;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemFishFood;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.play.server.S2BPacketChangeGameState;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.pathfinding.PathNavigateSwimmer;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.BlockPos;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.MathHelper;
import net.minecraft.util.WeightedRandom;
import net.minecraft.util.WeightedRandomFishable;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

public class EntityGuardian extends EntityMob {
   private float clientSideTailAnimation;
   private EntityAIWander wander;
   private EntityLivingBase targetedEntity;
   private boolean clientSideTouchedGround;
   private float clientSideTailAnimationSpeed;
   private float clientSideTailAnimationO;
   private float clientSideSpikesAnimationO;
   private float clientSideSpikesAnimation;
   private int clientSideAttackTime;

   public static void handleEntityGuardian(EntityGuardian entityGuardian, boolean flag) {
      entityGuardian.setMoving(flag);
   }

   @Override
   public void updateAITasks() {
      super.updateAITasks();
      if (this.isElder()) {
         if ((this.ticksExisted + this.getEntityId()) % 1200 == 0) {
            Potion potion = Potion.digSlowdown;

            for (EntityPlayerMP entityPlayerMP : this.worldObj
               .getPlayers(EntityPlayerMP.class, entityPlayerMP2 -> this.getDistanceSqToEntity(entityPlayerMP2) < 2500.0 && entityPlayerMP2.theItemInWorldManager.survivalOrAdventure())) {
               if (!entityPlayerMP.isPotionActive(potion) || entityPlayerMP.getActivePotionEffect(potion).getAmplifier() < 2 || entityPlayerMP.getActivePotionEffect(potion).getDuration() < 1200) {
                  entityPlayerMP.playerNetServerHandler.sendPacket(new S2BPacketChangeGameState(10, 0.0F));
                  entityPlayerMP.addPotionEffect(new PotionEffect(potion.getId(), 6000, 2));
               }
            }
         }

         if (!this.hasHome()) {
            this.setHomePosAndDistance(new BlockPos(this), 16);
         }
      }
   }

   @Override
   public void onDataWatcherUpdate(int n) {
      super.onDataWatcherUpdate(n);
      if (n == 16) {
         if (this.isElder() && this.width < 1.0F) {
            this.setSize(1.9975F, 1.9975F);
         }
      } else if (n == 17) {
         this.clientSideAttackTime = 0;
         this.targetedEntity = null;
      }
   }

   @Override
   public void entityInit() {
      super.entityInit();
      this.dataWatcher.addObject(16, 0);
      this.dataWatcher.addObject(17, 0);
   }

   @Override
   public String getDeathSound() {
      return !this.isInWater() ? "mob.guardian.land.death" : (this.isElder() ? "mob.guardian.elder.death" : "mob.guardian.death");
   }

   @Override
   public void dropFewItems(boolean flag, int n) {
      int n2 = this.rand.nextInt(3) + this.rand.nextInt(n + 1);
      if (n2 > 0) {
         this.entityDropItem(new ItemStack(Items.prismarine_shard, n2, 0), 1.0F);
      }

      if (this.rand.nextInt(3 + n) > 1) {
         this.entityDropItem(new ItemStack(Items.fish, 1, ItemFishFood.FishType.COD.getMetadata()), 1.0F);
      } else if (this.rand.nextInt(3 + n) > 1) {
         this.entityDropItem(new ItemStack(Items.prismarine_crystals, 1, 0), 1.0F);
      }

      if (flag && this.isElder()) {
         this.entityDropItem(new ItemStack(Blocks.sponge, 1, 1), 1.0F);
      }
   }

   public boolean isMoving() {
      return this.isSyncedFlagSet(2);
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound nbtTagCompound) {
      super.readEntityFromNBT(nbtTagCompound);
      this.setElder(nbtTagCompound.getBoolean("Elder"));
   }

   public float getAttackAnimationScale(float f) {
      return (this.clientSideAttackTime + f) / this.getAttackDuration();
   }

   public boolean hasTargetedEntity() {
      return this.dataWatcher.getWatchableObjectInt(17) != 0;
   }

   public int getAttackDuration() {
      return this.isElder() ? 60 : 80;
   }

   public float getSpikesAnimation(float f) {
      return this.clientSideSpikesAnimationO + (this.clientSideSpikesAnimation - this.clientSideSpikesAnimationO) * f;
   }

   @Override
   public void moveEntityWithHeading(float f, float f2) {
      if (this.isServerWorld()) {
         if (this.isInWater()) {
            this.moveFlying(f, f2, 0.1F);
            this.moveEntity(this.motionX, this.motionY, this.motionZ);
            this.motionX *= 0.9F;
            this.motionY *= 0.9F;
            this.motionZ *= 0.9F;
            if (!this.isMoving() && this.getAttackTarget() == null) {
               this.motionY -= 0.005;
            }
         } else {
            super.moveEntityWithHeading(f, f2);
         }
      } else {
         super.moveEntityWithHeading(f, f2);
      }
   }

   @Override
   public float getEyeHeight() {
      return this.height * 0.5F;
   }

   @Override
   public void onLivingUpdate() {
      if (this.worldObj.isRemote) {
         this.clientSideTailAnimationO = this.clientSideTailAnimation;
         if (!this.isInWater()) {
            this.clientSideTailAnimationSpeed = 2.0F;
            if (this.motionY > 0.0 && this.clientSideTouchedGround && !this.isSilent()) {
               this.worldObj.playSound(this.posX, this.posY, this.posZ, "mob.guardian.flop", 1.0F, 1.0F, false);
            }

            this.clientSideTouchedGround = this.motionY < 0.0 && this.worldObj.isBlockNormalCube(new BlockPos(this).down(), false);
         } else if (this.isMoving()) {
            if (this.clientSideTailAnimationSpeed < 0.5F) {
               this.clientSideTailAnimationSpeed = 4.0F;
            } else {
               this.clientSideTailAnimationSpeed = this.clientSideTailAnimationSpeed + (0.5F - this.clientSideTailAnimationSpeed) * 0.1F;
            }
         } else {
            this.clientSideTailAnimationSpeed = this.clientSideTailAnimationSpeed + (0.125F - this.clientSideTailAnimationSpeed) * 0.2F;
         }

         this.clientSideTailAnimation = this.clientSideTailAnimation + this.clientSideTailAnimationSpeed;
         this.clientSideSpikesAnimationO = this.clientSideSpikesAnimation;
         if (!this.isInWater()) {
            this.clientSideSpikesAnimation = this.rand.nextFloat();
         } else if (this.isMoving()) {
            this.clientSideSpikesAnimation = this.clientSideSpikesAnimation + (0.0F - this.clientSideSpikesAnimation) * 0.25F;
         } else {
            this.clientSideSpikesAnimation = this.clientSideSpikesAnimation + (1.0F - this.clientSideSpikesAnimation) * 0.06F;
         }

         if (this.isMoving() && this.isInWater()) {
            Vec3d vec3d = this.getLook(0.0F);

            for (int i = 0; i < 2; i++) {
               this.worldObj
                  .spawnParticle(
                     EnumParticleTypes.WATER_BUBBLE,
                     this.posX + (this.rand.nextDouble() - 0.5) * this.width - vec3d.doubleValue * 1.5,
                     this.posY + this.rand.nextDouble() * this.height - vec3d.doubleValue3 * 1.5,
                     this.posZ + (this.rand.nextDouble() - 0.5) * this.width - vec3d.doubleValue2 * 1.5,
                     0.0,
                     0.0,
                     0.0
                  );
            }
         }

         if (this.hasTargetedEntity()) {
            if (this.clientSideAttackTime < this.getAttackDuration()) {
               this.clientSideAttackTime++;
            }

            EntityLivingBase targetedEntity = this.getTargetedEntity();
            if (targetedEntity != null) {
               this.getLookHelper().setLookPositionWithEntity(targetedEntity, 90.0F, 90.0F);
               this.getLookHelper().onUpdateLook();
               double d = this.getAttackAnimationScale(0.0F);
               double d2 = targetedEntity.posX - this.posX;
               double d3 = targetedEntity.posY + targetedEntity.height * 0.5F - (this.posY + this.getEyeHeight());
               double d4 = targetedEntity.posZ - this.posZ;
               double d5 = Math.sqrt(d2 * d2 + d3 * d3 + d4 * d4);
               d2 /= d5;
               d3 /= d5;
               d4 /= d5;
               double d6 = this.rand.nextDouble();

               while (d6 < d5) {
                  d6 += 1.8 - d + this.rand.nextDouble() * (1.7 - d);
                  this.worldObj
                     .spawnParticle(
                        EnumParticleTypes.WATER_BUBBLE,
                        this.posX + d2 * d6,
                        this.posY + d3 * d6 + this.getEyeHeight(),
                        this.posZ + d4 * d6,
                        0.0,
                        0.0,
                        0.0
                     );
               }
            }
         }
      }

      if (this.inWater) {
         this.setAir(300);
      } else if (this.onGround) {
         this.motionY += 0.5;
         this.motionX = this.motionX + (this.rand.nextFloat() * 2.0F - 1.0F) * 0.4F;
         this.motionZ = this.motionZ + (this.rand.nextFloat() * 2.0F - 1.0F) * 0.4F;
         this.rotationYaw = this.rand.nextFloat() * 360.0F;
         this.onGround = false;
         this.isAirBorne = true;
      }

      if (this.hasTargetedEntity()) {
         this.rotationYaw = this.rotationYawHead;
      }

      super.onLivingUpdate();
   }

   private void setTargetedEntity(int n) {
      this.dataWatcher.updateObject(17, n);
   }

   @Override
   public String getHurtSound() {
      return !this.isInWater() ? "mob.guardian.land.hit" : (this.isElder() ? "mob.guardian.elder.hit" : "mob.guardian.hit");
   }

   @Override
   public boolean canTriggerWalking() {
      return false;
   }

   public EntityGuardian(World world) {
      super(world);
      this.experienceValue = 10;
      this.setSize(0.85F, 0.85F);
      this.tasks.addTask(4, new EntityGuardian.AIGuardianAttack(this));
      EntityAIMoveTowardsRestriction entityAIMoveTowardsRestriction;
      this.tasks.addTask(5, entityAIMoveTowardsRestriction = new EntityAIMoveTowardsRestriction(this, 1.0));
      this.tasks.addTask(7, this.wander = new EntityAIWander(this, 1.0, 80));
      this.tasks.addTask(8, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
      this.tasks.addTask(8, new EntityAIWatchClosest(this, EntityGuardian.class, 12.0F, 0.01F));
      this.tasks.addTask(9, new EntityAILookIdle(this));
      this.wander.setMutexBits(3);
      entityAIMoveTowardsRestriction.setMutexBits(3);
      this.targetTasks
         .addTask(1, new EntityAINearestAttackableTarget<>(this, EntityLivingBase.class, 10, true, false, new EntityGuardian.GuardianTargetSelector(this)));
      this.moveHelper = new EntityGuardian.GuardianMoveHelper(this);
      this.clientSideTailAnimationO = this.clientSideTailAnimation = this.rand.nextFloat();
   }

   @Override
   public void addRandomDrop() {
      ItemStack itemStack = WeightedRandom.<WeightedRandomFishable>getRandomItem(this.rand, EntityFishHook.getFishLoot()).getItemStack(this.rand);
      this.entityDropItem(itemStack, 1.0F);
   }

   @Override
   public String getLivingSound() {
      return !this.isInWater() ? "mob.guardian.land.getId()le" : (this.isElder() ? "mob.guardian.elder.getId()le" : "mob.guardian.getId()le");
   }

   private boolean isSyncedFlagSet(int n) {
      return (this.dataWatcher.getWatchableObjectInt(16) & n) != 0;
   }

   public float getTailAnimation(float f) {
      return this.clientSideTailAnimationO + (this.clientSideTailAnimation - this.clientSideTailAnimationO) * f;
   }

   public EntityLivingBase getTargetedEntity() {
      if (!this.hasTargetedEntity()) {
         return null;
      } else if (this.worldObj.isRemote) {
         if (this.targetedEntity != null) {
            return this.targetedEntity;
         } else {
            Entity entity = this.worldObj.getEntityByID(this.dataWatcher.getWatchableObjectInt(17));
            if (entity instanceof EntityLivingBase) {
               this.targetedEntity = (EntityLivingBase)entity;
               return this.targetedEntity;
            } else {
               return null;
            }
         }
      } else {
         return this.getAttackTarget();
      }
   }

   public static EntityAIWander wanderOf(EntityGuardian entityGuardian) {
      return entityGuardian.wander;
   }

   @Override
   public boolean isNotColliding() {
      return this.worldObj.checkNoEntityCollision(this.getEntityBoundingBox(), this)
         && this.worldObj.getCollidingBoundingBoxes(this, this.getEntityBoundingBox()).isEmpty();
   }

   public void setElder() {
      this.setElder(true);
      this.clientSideSpikesAnimationO = this.clientSideSpikesAnimation = 1.0F;
   }

   private void setSyncedFlag(int n, boolean flag) {
      int n2 = this.dataWatcher.getWatchableObjectInt(16);
      if (flag) {
         this.dataWatcher.updateObject(16, n2 | n);
      } else {
         this.dataWatcher.updateObject(16, n2 & ~n);
      }
   }

   @Override
   public boolean attackEntityFrom(DamageSource damageSource, float f) {
      if (!this.isMoving() && !damageSource.isMagicDamage() && damageSource.getSourceOfDamage() instanceof EntityLivingBase) {
         EntityLivingBase entityLivingBase = (EntityLivingBase)damageSource.getSourceOfDamage();
         if (!damageSource.isExplosion()) {
            entityLivingBase.attackEntityFrom(DamageSource.causeThornsDamage(this), 2.0F);
            entityLivingBase.playSound("damage.thorns", 0.5F, 1.0F);
         }
      }

      this.wander.makeUpdate();
      return super.attackEntityFrom(damageSource, f);
   }

   public static void handleEntityGuardian(EntityGuardian entityGuardian, int n) {
      entityGuardian.setTargetedEntity(n);
   }

   @Override
   public boolean getCanSpawnHere() {
      return (this.rand.nextInt(20) == 0 || !this.worldObj.canBlockSeeSky(new BlockPos(this))) && super.getCanSpawnHere();
   }

   @Override
   public int getTalkInterval() {
      return 160;
   }

   public void setElder(boolean flag) {
      this.setSyncedFlag(4, flag);
      if (flag) {
         this.setSize(1.9975F, 1.9975F);
         this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.3F);
         this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(8.0);
         this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(80.0);
         this.enablePersistence();
         this.wander.setExecutionChance(400);
      }
   }

   private void setMoving(boolean flag) {
      this.setSyncedFlag(2, flag);
   }

   @Override
   public PathNavigate getNewNavigator(World world) {
      return new PathNavigateSwimmer(this, world);
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound nbtTagCompound) {
      super.writeEntityToNBT(nbtTagCompound);
      nbtTagCompound.setBoolean("Elder", this.isElder());
   }

   @Override
   public void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(6.0);
      this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.5);
      this.getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(16.0);
      this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(30.0);
   }

   @Override
   public float getBlockPathWeight(BlockPos blockPos) {
      return this.worldObj.getBlockState(blockPos).getBlock().getMaterial() == Material.water
         ? 10.0F + this.worldObj.getLightBrightness(blockPos) - 0.5F
         : super.getBlockPathWeight(blockPos);
   }

   public boolean isElder() {
      return this.isSyncedFlagSet(4);
   }

   @Override
   public boolean isValidLightLevel() {
      return true;
   }

   @Override
   public int getVerticalFaceSpeed() {
      return 180;
   }

   public static class AIGuardianAttack extends EntityAIBase {
      private int tickCounter;
      private EntityGuardian theEntity;

      @Override
      public void resetTask() {
         EntityGuardian.handleEntityGuardian(this.theEntity, 0);
         this.theEntity.setAttackTarget(null);
         EntityGuardian.wanderOf(this.theEntity).makeUpdate();
      }

      @Override
      public boolean continueExecuting() {
         return super.continueExecuting() && (this.theEntity.isElder() || this.theEntity.getDistanceSqToEntity(this.theEntity.getAttackTarget()) > 9.0);
      }

      @Override
      public void updateTask() {
         EntityLivingBase attackTarget = this.theEntity.getAttackTarget();
         this.theEntity.getNavigator().clearPathEntity();
         this.theEntity.getLookHelper().setLookPositionWithEntity(attackTarget, 90.0F, 90.0F);
         if (!this.theEntity.canEntityBeSeen(attackTarget)) {
            this.theEntity.setAttackTarget(null);
         } else {
            this.tickCounter++;
            if (this.tickCounter == 0) {
               EntityGuardian.handleEntityGuardian(this.theEntity, this.theEntity.getAttackTarget().getEntityId());
               this.theEntity.worldObj.setEntityState(this.theEntity, (byte)21);
            } else if (this.tickCounter >= this.theEntity.getAttackDuration()) {
               float f = 1.0F;
               if (this.theEntity.worldObj.getDifficulty() == EnumDifficulty.HARD) {
                  f += 2.0F;
               }

               if (this.theEntity.isElder()) {
                  f += 2.0F;
               }

               attackTarget.attackEntityFrom(DamageSource.causeIndirectMagicDamage(this.theEntity, this.theEntity), f);
               attackTarget.attackEntityFrom(
                  DamageSource.causeMobDamage(this.theEntity),
                  (float)this.theEntity.getEntityAttribute(SharedMonsterAttributes.attackDamage).getAttributeValue()
               );
               this.theEntity.setAttackTarget(null);
            } else if (this.tickCounter >= 60 && this.tickCounter % 20 == 0) {
            }

            super.updateTask();
         }
      }

      @Override
      public void startExecuting() {
         this.tickCounter = -10;
         this.theEntity.getNavigator().clearPathEntity();
         this.theEntity.getLookHelper().setLookPositionWithEntity(this.theEntity.getAttackTarget(), 90.0F, 90.0F);
         this.theEntity.isAirBorne = true;
      }

      public AIGuardianAttack(EntityGuardian theEntity) {
         this.theEntity = theEntity;
         this.setMutexBits(3);
      }

      @Override
      public boolean shouldExecute() {
         EntityLivingBase attackTarget = this.theEntity.getAttackTarget();
         return attackTarget != null && attackTarget.isEntityAlive();
      }
   }

   public static class GuardianMoveHelper extends EntityMoveHelper {
      private EntityGuardian entityGuardian;

      @Override
      public void onUpdateMoveHelper() {
         if (this.update && !this.entityGuardian.getNavigator().noPath()) {
            double d = this.posX - this.entityGuardian.posX;
            double d2 = this.posY - this.entityGuardian.posY;
            double d3 = this.posZ - this.entityGuardian.posZ;
            double d4 = d * d + d2 * d2 + d3 * d3;
            d4 = (float)Math.sqrt(d4);
            d2 /= d4;
            float f = (float)(MathHelper.atan2(d3, d) * 180.0 / Math.PI) - 90.0F;
            this.entityGuardian.rotationYaw = this.limitAngle(this.entityGuardian.rotationYaw, f, 30.0F);
            this.entityGuardian.renderYawOffset = this.entityGuardian.rotationYaw;
            float f2 = (float)(this.speed * this.entityGuardian.getEntityAttribute(SharedMonsterAttributes.movementSpeed).getAttributeValue());
            this.entityGuardian.setAIMoveSpeed(this.entityGuardian.getAIMoveSpeed() + (f2 - this.entityGuardian.getAIMoveSpeed()) * 0.125F);
            double d5 = MathHelper.calculateAmount((this.entityGuardian.ticksExisted + this.entityGuardian.getEntityId()) * 0.5) * 0.05;
            double d6 = MathHelper.calculateAmount2(this.entityGuardian.rotationYaw * (float) Math.PI / 180.0F);
            double d7 = MathHelper.calculateAmount(this.entityGuardian.rotationYaw * (float) Math.PI / 180.0F);
            this.entityGuardian.motionX += d5 * d6;
            this.entityGuardian.motionZ += d5 * d7;
            d5 = MathHelper.calculateAmount((this.entityGuardian.ticksExisted + this.entityGuardian.getEntityId()) * 0.75) * 0.05;
            this.entityGuardian.motionY += d5 * (d7 + d6) * 0.25;
            this.entityGuardian.motionY = this.entityGuardian.motionY + this.entityGuardian.getAIMoveSpeed() * d2 * 0.1;
            EntityLookHelper lookHelper = this.entityGuardian.getLookHelper();
            double d8 = this.entityGuardian.posX + d / d4 * 2.0;
            double d9 = this.entityGuardian.getEyeHeight() + this.entityGuardian.posY + d2 / d4 * 1.0;
            double d10 = this.entityGuardian.posZ + d3 / d4 * 2.0;
            double lookPosX = lookHelper.getLookPosX();
            double lookPosY = lookHelper.getLookPosY();
            double lookPosZ = lookHelper.getLookPosZ();
            if (!lookHelper.getIsLooking()) {
               lookPosX = d8;
               lookPosY = d9;
               lookPosZ = d10;
            }

            this.entityGuardian
               .getLookHelper()
               .setLookPosition(lookPosX + (d8 - lookPosX) * 0.125, lookPosY + (d9 - lookPosY) * 0.125, lookPosZ + (d10 - lookPosZ) * 0.125, 10.0F, 40.0F);
            EntityGuardian.handleEntityGuardian(this.entityGuardian, true);
         } else {
            this.entityGuardian.setAIMoveSpeed(0.0F);
            EntityGuardian.handleEntityGuardian(this.entityGuardian, false);
         }
      }

      public GuardianMoveHelper(EntityGuardian entityGuardian) {
         super(entityGuardian);
         this.entityGuardian = entityGuardian;
      }
   }

   public static class GuardianTargetSelector implements Predicate<EntityLivingBase> {
      private EntityGuardian parentEntity;

      public GuardianTargetSelector(EntityGuardian parentEntity) {
         this.parentEntity = parentEntity;
      }

      public boolean apply(EntityLivingBase entityLivingBase) {
         return (entityLivingBase instanceof EntityPlayer || entityLivingBase instanceof EntitySquid) && entityLivingBase.getDistanceSqToEntity(this.parentEntity) > 9.0;
      }
   }
}
