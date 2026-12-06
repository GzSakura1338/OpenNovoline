package net.minecraft.entity.monster;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAIFindEntityNearest;
import net.minecraft.entity.ai.EntityAIFindEntityNearestPlayer;
import net.minecraft.entity.ai.EntityMoveHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.pathfinding.PathNavigateGround;
import net.minecraft.util.BlockPos;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.MathHelper;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldType;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.Chunk;

public class EntitySlime extends EntityLiving implements IMob {
   public float squishFactor;
   public float squishAmount;
   public float prevSquishFactor;
   private boolean wasOnGround;

   @Override
   public float getSoundVolume() {
      return 0.4F * this.getSlimeSize();
   }

   @Override
   public boolean getCanSpawnHere() {
      BlockPos blockPos = new BlockPos(MathHelper.floor_double(this.posX), 0, MathHelper.floor_double(this.posZ));
      Chunk chunk = this.worldObj.getChunkFromBlockCoords(blockPos);
      if (this.worldObj.getWorldInfo().getTerrainType() == WorldType.FLAT && this.rand.nextInt(4) != 1) {
         return false;
      } else {
         if (this.worldObj.getDifficulty() != EnumDifficulty.PEACEFUL) {
            BiomeGenBase biomeGenBase = this.worldObj.getBiomeGenForCoords(blockPos);
            if (biomeGenBase == BiomeGenBase.swampland
               && this.posY > 50.0
               && this.posY < 70.0
               && this.rand.nextFloat() < 0.5F
               && this.rand.nextFloat() < this.worldObj.getCurrentMoonPhaseFactor()
               && this.worldObj.getLightFromNeighbors(new BlockPos(this)) <= this.rand.nextInt(8)) {
               return super.getCanSpawnHere();
            }

            if (this.rand.nextInt(10) == 0 && chunk.getRandomWithSeed(987234911L).nextInt(10) == 0 && this.posY < 40.0) {
               return super.getCanSpawnHere();
            }
         }

         return false;
      }
   }

   public boolean makesSoundOnLand() {
      return this.getSlimeSize() > 2;
   }

   public void alterSquishAmount() {
      this.squishAmount *= 0.6F;
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound nbtTagCompound) {
      super.readEntityFromNBT(nbtTagCompound);
      int n = nbtTagCompound.getInteger("Size");
      if (n < 0) {
         n = 0;
      }

      this.setSlimeSize(n + 1);
      this.wasOnGround = nbtTagCompound.getBoolean("wasOnGround");
   }

   @Override
   public Item getDropItem() {
      return this.getSlimeSize() == 1 ? Items.slime_ball : null;
   }

   public int getJumpDelay() {
      return this.rand.nextInt(20) + 10;
   }

   @Override
   public void onUpdate() {
      if (!this.worldObj.isRemote && this.worldObj.getDifficulty() == EnumDifficulty.PEACEFUL && this.getSlimeSize() > 0) {
         this.isDead = true;
      }

      this.squishFactor = this.squishFactor + (this.squishAmount - this.squishFactor) * 0.5F;
      this.prevSquishFactor = this.squishFactor;
      super.onUpdate();
      if (this.onGround && !this.wasOnGround) {
         int slimeSize = this.getSlimeSize();

         for (int i = 0; i < slimeSize * 8; i++) {
            float f = this.rand.nextFloat() * (float) Math.PI * 2.0F;
            float f2 = this.rand.nextFloat() * 0.5F + 0.5F;
            float f3 = MathHelper.sin(f) * slimeSize * 0.5F * f2;
            float f4 = MathHelper.cos(f) * slimeSize * 0.5F * f2;
            World world = this.worldObj;
            EnumParticleTypes particleType = this.getParticleType();
            double d = this.posX + f3;
            double d2 = this.posZ + f4;
            world.spawnParticle(particleType, d, this.getEntityBoundingBox().minY, d2, 0.0, 0.0, 0.0);
         }

         if (this.makesSoundOnLand()) {
            this.playSound(this.getJumpSound(), this.getSoundVolume(), ((this.rand.nextFloat() - this.rand.nextFloat()) * 0.2F + 1.0F) / 0.8F);
         }

         this.squishAmount = -0.5F;
      } else if (!this.onGround && this.wasOnGround) {
         this.squishAmount = 1.0F;
      }

      this.wasOnGround = this.onGround;
      this.alterSquishAmount();
   }

   @Override
   public float getEyeHeight() {
      return 0.625F * this.height;
   }

   @Override
   public void entityInit() {
      super.entityInit();
      this.dataWatcher.addObject(16, (byte)1);
   }

   @Override
   public void setDead() {
      int slimeSize = this.getSlimeSize();
      if (!this.worldObj.isRemote && slimeSize > 1 && this.getHealth() <= 0.0F) {
         int n = 2 + this.rand.nextInt(3);

         for (int i = 0; i < n; i++) {
            float f = (i % 2 - 0.5F) * slimeSize / 4.0F;
            float f2 = (i / 2 - 0.5F) * slimeSize / 4.0F;
            EntitySlime entitySlime = this.createInstance();
            if (this.hasCustomName()) {
               entitySlime.setCustomNameTag(this.getCustomNameTag());
            }

            if (this.isNoDespawnRequired()) {
               entitySlime.enablePersistence();
            }

            entitySlime.setSlimeSize(slimeSize / 2);
            entitySlime.setLocationAndAngles(this.posX + f, this.posY + 0.5, this.posZ + f2, this.rand.nextFloat() * 360.0F, 0.0F);
            this.worldObj.spawnEntityInWorld(entitySlime);
         }
      }

      super.setDead();
   }

   @Override
   public void applyEntityCollision(Entity entity) {
      super.applyEntityCollision(entity);
      if (entity instanceof EntityIronGolem && this.canDamagePlayer()) {
         this.attackEntity((EntityLivingBase)entity);
      }
   }

   public EntitySlime createInstance() {
      return new EntitySlime(this.worldObj);
   }

   public EnumParticleTypes getParticleType() {
      return EnumParticleTypes.SLIME;
   }

   @Override
   public void onCollideWithPlayer(EntityPlayer entityPlayer) {
      if (this.canDamagePlayer()) {
         this.attackEntity(entityPlayer);
      }
   }

   @Override
   public void jump() {
      this.motionY = 0.42F;
      this.isAirBorne = true;
   }

   @Override
   public String getHurtSound() {
      return "mob.slime." + (this.getSlimeSize() > 1 ? "big" : "small");
   }

   public void setSlimeSize(int n) {
      this.dataWatcher.updateObject(16, (byte)n);
      this.setSize(0.51000005F * n, 0.51000005F * n);
      this.setPosition(this.posX, this.posY, this.posZ);
      this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(n * n);
      this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.2F + 0.1F * n);
      this.setHealth(this.getMaxHealth());
      this.experienceValue = n;
   }

   @Override
   public IEntityLivingData onInitialSpawn(DifficultyInstance difficultyInstance, IEntityLivingData iEntityLivingData) {
      int n = this.rand.nextInt(3);
      if (n < 2 && this.rand.nextFloat() < 0.5F * difficultyInstance.getClampedAdditionalDifficulty()) {
         n++;
      }

      int n2 = 1 << n;
      this.setSlimeSize(n2);
      return super.onInitialSpawn(difficultyInstance, iEntityLivingData);
   }

   public void attackEntity(EntityLivingBase entityLivingBase) {
      int slimeSize = this.getSlimeSize();
      if (this.canEntityBeSeen(entityLivingBase)
         && this.getDistanceSqToEntity(entityLivingBase) < 0.6 * slimeSize * 0.6 * slimeSize
         && entityLivingBase.attackEntityFrom(DamageSource.causeMobDamage(this), this.getAttackStrength())) {
         this.playSound("mob.attack", 1.0F, (this.rand.nextFloat() - this.rand.nextFloat()) * 0.2F + 1.0F);
         this.applyEnchantments(this, entityLivingBase);
      }
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound nbtTagCompound) {
      super.writeEntityToNBT(nbtTagCompound);
      nbtTagCompound.setInteger("Size", this.getSlimeSize() - 1);
      nbtTagCompound.setBoolean("wasOnGround", this.wasOnGround);
   }

   public boolean canDamagePlayer() {
      return this.getSlimeSize() > 1;
   }

   public int getSlimeSize() {
      return this.dataWatcher.getWatchableObjectByte(16);
   }

   public boolean makesSoundOnJump() {
      return this.getSlimeSize() > 0;
   }

   public int getAttackStrength() {
      return this.getSlimeSize();
   }

   @Override
   public int getVerticalFaceSpeed() {
      return 0;
   }

   public String getJumpSound() {
      return "mob.slime." + (this.getSlimeSize() > 1 ? "big" : "small");
   }

   @Override
   public String getDeathSound() {
      return "mob.slime." + (this.getSlimeSize() > 1 ? "big" : "small");
   }

   public EntitySlime(World world) {
      super(world);
      this.moveHelper = new EntitySlime.SlimeMoveHelper(this);
      this.tasks.addTask(1, new EntitySlime.AISlimeFloat(this));
      this.tasks.addTask(2, new EntitySlime.AISlimeAttack(this));
      this.tasks.addTask(3, new EntitySlime.AISlimeFaceRandom(this));
      this.tasks.addTask(5, new EntitySlime.AISlimeHop(this));
      this.targetTasks.addTask(1, new EntityAIFindEntityNearestPlayer(this));
      this.targetTasks.addTask(3, new EntityAIFindEntityNearest(this, EntityIronGolem.class));
   }

   @Override
   public void onDataWatcherUpdate(int n) {
      if (n == 16) {
         int slimeSize = this.getSlimeSize();
         this.setSize(0.51000005F * slimeSize, 0.51000005F * slimeSize);
         this.rotationYaw = this.rotationYawHead;
         this.renderYawOffset = this.rotationYawHead;
         if (this.isInWater() && this.rand.nextInt(20) == 0) {
            this.resetHeight();
         }
      }

      super.onDataWatcherUpdate(n);
   }

   public static class AISlimeAttack extends EntityAIBase {
      private EntitySlime slime;
      private int deathTime;

      @Override
      public boolean continueExecuting() {
         EntityLivingBase attackTarget = this.slime.getAttackTarget();
         return attackTarget != null
            && attackTarget.isEntityAlive()
            && (!(attackTarget instanceof EntityPlayer) || !((EntityPlayer)attackTarget).capabilities.isDisableDamage())
            && --this.deathTime > 0;
      }

      @Override
      public void updateTask() {
         this.slime.faceEntity(this.slime.getAttackTarget(), 10.0F, 10.0F);
         ((EntitySlime.SlimeMoveHelper)this.slime.getMoveHelper()).setTargetYaw(this.slime.rotationYaw, this.slime.canDamagePlayer());
      }

      @Override
      public void startExecuting() {
         this.deathTime = 300;
         super.startExecuting();
      }

      @Override
      public boolean shouldExecute() {
         EntityLivingBase attackTarget = this.slime.getAttackTarget();
         return attackTarget != null && attackTarget.isEntityAlive() && (!(attackTarget instanceof EntityPlayer) || !((EntityPlayer)attackTarget).capabilities.isDisableDamage());
      }

      public AISlimeAttack(EntitySlime slime) {
         this.slime = slime;
         this.setMutexBits(2);
      }
   }

   public static class AISlimeFaceRandom extends EntityAIBase {
      private EntitySlime slime;
      private float randomYaw;
      private int directionChangeTime;

      @Override
      public boolean shouldExecute() {
         return this.slime.getAttackTarget() == null && (this.slime.onGround || this.slime.isInWater() || this.slime.isInLava());
      }

      public AISlimeFaceRandom(EntitySlime slime) {
         this.slime = slime;
         this.setMutexBits(2);
      }

      @Override
      public void updateTask() {
         if (--this.directionChangeTime <= 0) {
            this.directionChangeTime = 40 + this.slime.getRNG().nextInt(60);
            this.randomYaw = this.slime.getRNG().nextInt(360);
         }

         ((EntitySlime.SlimeMoveHelper)this.slime.getMoveHelper()).setTargetYaw(this.randomYaw, false);
      }
   }

   public static class AISlimeFloat extends EntityAIBase {
      private EntitySlime slime;

      public AISlimeFloat(EntitySlime entitySlime) {
         this.slime = entitySlime;
         this.setMutexBits(5);
         ((PathNavigateGround)entitySlime.getNavigator()).setCanSwim(true);
      }

      @Override
      public void updateTask() {
         if (this.slime.getRNG().nextFloat() < 0.8F) {
            this.slime.getJumpHelper().setJumping();
         }

         ((EntitySlime.SlimeMoveHelper)this.slime.getMoveHelper()).setSpeed(1.2);
      }

      @Override
      public boolean shouldExecute() {
         return this.slime.isInWater() || this.slime.isInLava();
      }
   }

   public static class AISlimeHop extends EntityAIBase {
      private EntitySlime slime;

      @Override
      public boolean shouldExecute() {
         return true;
      }

      @Override
      public void updateTask() {
         ((EntitySlime.SlimeMoveHelper)this.slime.getMoveHelper()).setSpeed(1.0);
      }

      public AISlimeHop(EntitySlime slime) {
         this.slime = slime;
         this.setMutexBits(5);
      }
   }

   public static class SlimeMoveHelper extends EntityMoveHelper {
      private boolean shouldJump;
      private int jumpDelay;
      private EntitySlime slime;
      private float slimeTargetYaw;

      public SlimeMoveHelper(EntitySlime entitySlime) {
         super(entitySlime);
         this.slime = entitySlime;
      }

      public void setTargetYaw(float f, boolean flag) {
         this.slimeTargetYaw = f;
         this.shouldJump = flag;
      }

      @Override
      public void onUpdateMoveHelper() {
         this.entity.rotationYaw = this.limitAngle(this.entity.rotationYaw, this.slimeTargetYaw, 30.0F);
         this.entity.rotationYawHead = this.entity.rotationYaw;
         this.entity.renderYawOffset = this.entity.rotationYaw;
         if (!this.update) {
            this.entity.setMoveForward(0.0F);
         } else {
            this.update = false;
            if (this.entity.onGround) {
               this.entity.setAIMoveSpeed((float)(this.speed * this.entity.getEntityAttribute(SharedMonsterAttributes.movementSpeed).getAttributeValue()));
               if (this.jumpDelay-- <= 0) {
                  this.jumpDelay = this.slime.getJumpDelay();
                  if (this.shouldJump) {
                     this.jumpDelay /= 3;
                  }

                  this.slime.getJumpHelper().setJumping();
                  if (this.slime.makesSoundOnJump()) {
                     this.slime
                        .playSound(
                           this.slime.getJumpSound(),
                           this.slime.getSoundVolume(),
                           ((this.slime.getRNG().nextFloat() - this.slime.getRNG().nextFloat()) * 0.2F + 1.0F) * 0.8F
                        );
                  }
               } else {
                  this.slime.moveStrafing = this.slime.moveForward = 0.0F;
                  this.entity.setAIMoveSpeed(0.0F);
               }
            } else {
               this.entity.setAIMoveSpeed((float)(this.speed * this.entity.getEntityAttribute(SharedMonsterAttributes.movementSpeed).getAttributeValue()));
            }
         }
      }

      public void setSpeed(double d) {
         this.speed = d;
         this.update = true;
      }
   }
}
