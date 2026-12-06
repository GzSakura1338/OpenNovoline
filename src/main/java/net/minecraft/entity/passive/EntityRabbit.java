package net.minecraft.entity.passive;

import wtf.novoline.utils.Vec3d;
import net.minecraft.block.Block;
import net.minecraft.block.BlockCarrot;
import net.minecraft.block.BlockCrops;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIAvoidEntity;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAIMate;
import net.minecraft.entity.ai.EntityAIMoveToBlock;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAIPanic;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAITempt;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.ai.EntityJumpHelper;
import net.minecraft.entity.ai.EntityMoveHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.pathfinding.PathEntity;
import net.minecraft.pathfinding.PathNavigateGround;
import net.minecraft.util.BlockPos;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StatCollector;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.World;

public class EntityRabbit extends EntityAnimal {
   private EntityRabbit.EnumMoveType moveType;
   private int currentMoveTypeDuration;
   private boolean rabbitJumping;
   private EntityPlayer ownerEntity;
   private int nextJumpMoveTime;
   private boolean wasOnGround;
   private int jumpMoveTime = 0;
   private int carrotTicks;
   private EntityRabbit.AIAvoidEntity<EntityWolf> aiAvoidWolves;

   public EntityRabbit(World world) {
      super(world);
      this.nextJumpMoveTime = 0;
      this.rabbitJumping = false;
      this.wasOnGround = false;
      this.currentMoveTypeDuration = 0;
      this.moveType = EntityRabbit.EnumMoveType.HOP;
      this.carrotTicks = 0;
      this.ownerEntity = null;
      this.setSize(0.6F, 0.7F);
      this.jumpHelper = new EntityRabbit.RabbitJumpHelper(this);
      this.moveHelper = new EntityRabbit.RabbitMoveHelper(this);
      ((PathNavigateGround)this.getNavigator()).setAvoidsWater(true);
      this.navigator.setHeightRequirement(2.5F);
      this.tasks.addTask(1, new EntityAISwimming(this));
      this.tasks.addTask(1, new EntityRabbit.AIPanic(this, 1.33));
      this.tasks.addTask(2, new EntityAITempt(this, 1.0, Items.carrot, false));
      this.tasks.addTask(2, new EntityAITempt(this, 1.0, Items.golden_carrot, false));
      this.tasks.addTask(2, new EntityAITempt(this, 1.0, Item.getItemFromBlock(Blocks.yellow_flower), false));
      this.tasks.addTask(3, new EntityAIMate(this, 0.8));
      this.tasks.addTask(5, new EntityRabbit.AIRaidFarm(this));
      this.tasks.addTask(5, new EntityAIWander(this, 0.6));
      this.tasks.addTask(11, new EntityAIWatchClosest(this, EntityPlayer.class, 10.0F));
      this.aiAvoidWolves = new EntityRabbit.AIAvoidEntity<>(this, EntityWolf.class, 16.0F, 1.33, 1.33);
      this.tasks.addTask(4, this.aiAvoidWolves);
      this.setMovementSpeed(0.0);
   }

   @Override
   public void dropFewItems(boolean flag, int n) {
      int n2 = this.rand.nextInt(2) + this.rand.nextInt(1 + n);

      for (int i = 0; i < n2; i++) {
         this.dropItem(Items.rabbit_hide, 1);
      }

      n2 = this.rand.nextInt(2);

      for (int j = 0; j < n2; j++) {
         if (this.isBurning()) {
            this.dropItem(Items.cooked_rabbit, 1);
         } else {
            this.dropItem(Items.rabbit, 1);
         }
      }
   }

   public void setJumping(boolean flag, EntityRabbit.EnumMoveType enumMoveType) {
      super.setJumping(flag);
      if (!flag) {
         if (this.moveType == EntityRabbit.EnumMoveType.ATTACK) {
            this.moveType = EntityRabbit.EnumMoveType.HOP;
         }
      } else {
         this.setMovementSpeed(1.5 * enumMoveType.getSpeed());
         this.playSound(this.getJumpingSound(), this.getSoundVolume(), ((this.rand.nextFloat() - this.rand.nextFloat()) * 0.2F + 1.0F) * 0.8F);
      }

      this.rabbitJumping = flag;
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound nbtTagCompound) {
      super.writeEntityToNBT(nbtTagCompound);
      nbtTagCompound.setInteger("RabbitType", this.getRabbitType());
      nbtTagCompound.setInteger("MoreCarrotTicks", this.carrotTicks);
   }

   private void calculateRotationYaw(double d, double d2) {
      this.rotationYaw = (float)(MathHelper.atan2(d2 - this.posZ, d - this.posX) * 180.0 / Math.PI) - 90.0F;
   }

   @Override
   public String getHurtSound() {
      return "mob.rabbit.hurt";
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound nbtTagCompound) {
      super.readEntityFromNBT(nbtTagCompound);
      this.setRabbitType(nbtTagCompound.getInteger("RabbitType"));
      this.carrotTicks = nbtTagCompound.getInteger("MoreCarrotTicks");
   }

   @Override
   public void entityInit() {
      super.entityInit();
      this.dataWatcher.addObject(18, (byte)0);
   }

   public String getJumpingSound() {
      return "mob.rabbit.hop";
   }

   public void createEatingParticles() {
      this.worldObj
         .spawnParticle(
            EnumParticleTypes.BLOCK_DUST,
            this.posX + this.rand.nextFloat() * this.width * 2.0F - this.width,
            this.posY + 0.5 + this.rand.nextFloat() * this.height,
            this.posZ + this.rand.nextFloat() * this.width * 2.0F - this.width,
            0.0,
            0.0,
            0.0,
            Block.getStateId(Blocks.carrots.getStateFromMeta(7))
         );
      this.carrotTicks = 100;
   }

   @Override
   public void onLivingUpdate() {
      super.onLivingUpdate();
      if (this.jumpMoveTime != this.nextJumpMoveTime) {
         if (this.jumpMoveTime == 0 && !this.worldObj.isRemote) {
            this.worldObj.setEntityState(this, (byte)1);
         }

         this.jumpMoveTime++;
      } else if (this.nextJumpMoveTime != 0) {
         this.jumpMoveTime = 0;
         this.nextJumpMoveTime = 0;
      }
   }

   public float getJumpProgress(float f) {
      return this.nextJumpMoveTime == 0 ? 0.0F : (this.jumpMoveTime + f) / this.nextJumpMoveTime;
   }

   @Override
   public String getLivingSound() {
      return "mob.rabbit.idle";
   }

   public void setMoveType(EntityRabbit.EnumMoveType enumMoveType) {
      this.moveType = enumMoveType;
   }

   public int getMoveTypeDuration() {
      return this.moveType.getDuration();
   }

   @Override
   public boolean attackEntityAsMob(Entity entity) {
      if (this.getRabbitType() == 99) {
         this.playSound("mob.attack", 1.0F, (this.rand.nextFloat() - this.rand.nextFloat()) * 0.2F + 1.0F);
         return entity.attackEntityFrom(DamageSource.causeMobDamage(this), 8.0F);
      } else {
         return entity.attackEntityFrom(DamageSource.causeMobDamage(this), 3.0F);
      }
   }

   @Override
   public IEntityLivingData onInitialSpawn(DifficultyInstance difficultyInstance, IEntityLivingData iEntityLivingData) {
      iEntityLivingData = super.onInitialSpawn(difficultyInstance, iEntityLivingData);
      int n = this.rand.nextInt(6);
      boolean flag = false;
      if (iEntityLivingData instanceof EntityRabbit.RabbitTypeData) {
         n = ((EntityRabbit.RabbitTypeData)iEntityLivingData).typeData;
         flag = true;
      } else {
         iEntityLivingData = new EntityRabbit.RabbitTypeData(n);
      }

      this.setRabbitType(n);
      if (flag) {
         this.setGrowingAge(-24000);
      }

      return iEntityLivingData;
   }

   public float getJumpUpwardsMotion() {
      return this.moveHelper.isUpdating() && this.moveHelper.getY() > this.posY + 0.5 ? 0.5F : this.moveType.getJumpMotion();
   }

   @Override
   public boolean isBreedingItem(ItemStack itemStack) {
      return itemStack != null && this.isRabbitBreedingItem(itemStack.getItem());
   }

   @Override
   public void handleStatusUpdate(byte b) {
      if (b == 1) {
         this.createRunningParticles();
         this.nextJumpMoveTime = 10;
         this.jumpMoveTime = 0;
      } else {
         super.handleStatusUpdate(b);
      }
   }

   private void updateMoveTypeDuration() {
      this.currentMoveTypeDuration = this.getMoveTypeDuration();
   }

   public void setRabbitType(int n) {
      if (n == 99) {
         this.tasks.removeTask(this.aiAvoidWolves);
         this.tasks.addTask(4, new EntityRabbit.AIEvilAttack(this));
         this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
         this.targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityPlayer.class, true));
         this.targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityWolf.class, true));
         if (!this.hasCustomName()) {
            this.setCustomNameTag(StatCollector.translateToLocal("entity.KillerBunny.name"));
         }
      }

      this.dataWatcher.updateObject(18, (byte)n);
   }

   private void playMovementSound() {
      ((EntityRabbit.RabbitJumpHelper)this.jumpHelper).setJumping(false);
   }

   private void startJump() {
      ((EntityRabbit.RabbitJumpHelper)this.jumpHelper).setJumping(true);
   }

   public int getRabbitType() {
      return this.dataWatcher.getWatchableObjectByte(18);
   }

   @Override
   public void updateAITasks() {
      if (this.moveHelper.getSpeed() > 0.8) {
         this.setMoveType(EntityRabbit.EnumMoveType.SPRINT);
      } else if (this.moveType != EntityRabbit.EnumMoveType.ATTACK) {
         this.setMoveType(EntityRabbit.EnumMoveType.HOP);
      }

      if (this.currentMoveTypeDuration > 0) {
         this.currentMoveTypeDuration--;
      }

      if (this.carrotTicks > 0) {
         this.carrotTicks = this.carrotTicks - this.rand.nextInt(3);
         if (this.carrotTicks < 0) {
            this.carrotTicks = 0;
         }
      }

      if (this.onGround) {
         if (!this.wasOnGround) {
            this.setJumping(false, EntityRabbit.EnumMoveType.NONE);
            this.resetMoveTypeDuration();
         }

         if (this.getRabbitType() == 99 && this.currentMoveTypeDuration == 0) {
            EntityLivingBase attackTarget = this.getAttackTarget();
            if (attackTarget != null && this.getDistanceSqToEntity(attackTarget) < 16.0) {
               this.calculateRotationYaw(attackTarget.posX, attackTarget.posZ);
               this.moveHelper.setMoveTo(attackTarget.posX, attackTarget.posY, attackTarget.posZ, this.moveHelper.getSpeed());
               this.doMovementAction(EntityRabbit.EnumMoveType.ATTACK);
               this.wasOnGround = true;
            }
         }

         EntityRabbit.RabbitJumpHelper rabbitJumpHelper = (EntityRabbit.RabbitJumpHelper)this.jumpHelper;
         if (!rabbitJumpHelper.getIsJumping()) {
            if (this.moveHelper.isUpdating() && this.currentMoveTypeDuration == 0) {
               PathEntity path = this.navigator.getPath();
               Vec3d vec3d = new Vec3d(this.moveHelper.getX(), this.moveHelper.getY(), this.moveHelper.getZ());
               if (path != null && path.getCurrentPathIndex() < path.getCurrentPathLength()) {
                  vec3d = path.getPosition(this);
               }

               this.calculateRotationYaw(vec3d.doubleValue, vec3d.doubleValue2);
               this.doMovementAction(this.moveType);
            }
         } else if (!rabbitJumpHelper.isForcingJump()) {
            this.startJump();
         }
      }

      this.wasOnGround = this.onGround;
   }

   private boolean isRabbitBreedingItem(Item item) {
      return item == Items.carrot || item == Items.golden_carrot || item == Item.getItemFromBlock(Blocks.yellow_flower);
   }

   @Override
   public boolean attackEntityFrom(DamageSource damageSource, float f) {
      return !this.isEntityInvulnerable(damageSource) && super.attackEntityFrom(damageSource, f);
   }

   public EntityRabbit createChild(EntityAgeable entityAgeable) {
      EntityRabbit entityRabbit = new EntityRabbit(this.worldObj);
      if (entityAgeable instanceof EntityRabbit) {
         entityRabbit.setRabbitType(this.rand.nextBoolean() ? this.getRabbitType() : ((EntityRabbit)entityAgeable).getRabbitType());
      }

      return entityRabbit;
   }

   @Override
   public String getDeathSound() {
      return "mob.rabbit.death";
   }

   private void resetMoveTypeDuration() {
      this.updateMoveTypeDuration();
      this.playMovementSound();
   }

   public boolean isCurrentlyJumping() {
      return this.rabbitJumping;
   }

   @Override
   public void spawnRunningParticles() {
   }

   @Override
   public void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(10.0);
      this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.3F);
   }

   public void setMovementSpeed(double d) {
      this.getNavigator().setSpeed(d);
      this.moveHelper.setMoveTo(this.moveHelper.getX(), this.moveHelper.getY(), this.moveHelper.getZ(), d);
   }

   @Override
   public void addRandomDrop() {
      this.entityDropItem(new ItemStack(Items.rabbit_foot, 1), 0.0F);
   }

   private boolean isCarrotEaten() {
      return this.carrotTicks == 0;
   }

   @Override
   public int getTotalArmorValue() {
      return this.getRabbitType() == 99 ? 8 : super.getTotalArmorValue();
   }

   public static boolean checkEntityRabbit(EntityRabbit entityRabbit) {
      return entityRabbit.isCarrotEaten();
   }

   public void doMovementAction(EntityRabbit.EnumMoveType enumMoveType) {
      this.setJumping(true, enumMoveType);
      this.nextJumpMoveTime = enumMoveType.getStepHeight();
      this.jumpMoveTime = 0;
   }

   public static class AIAvoidEntity<T extends Entity> extends EntityAIAvoidEntity<T> {
      private EntityRabbit entityInstance;

      public AIAvoidEntity(EntityRabbit entityRabbit, Class<T> classToAvoid, float avoidDistance, double farSpeed, double nearSpeed) {
         super(entityRabbit, classToAvoid, avoidDistance, farSpeed, nearSpeed);
         this.entityInstance = entityRabbit;
      }

      @Override
      public void updateTask() {
         super.updateTask();
      }
   }

   public static class AIEvilAttack extends EntityAIAttackOnCollide {
      public AIEvilAttack(EntityRabbit entityRabbit) {
         super(entityRabbit, EntityLivingBase.class, 1.4, true);
      }

      @Override
      public double getAttackReachSq(EntityLivingBase entityLivingBase) {
         return 4.0F + entityLivingBase.width;
      }
   }

   public static class AIPanic extends EntityAIPanic {
      private EntityRabbit theEntity;

      @Override
      public void updateTask() {
         super.updateTask();
         this.theEntity.setMovementSpeed(this.speed);
      }

      public AIPanic(EntityRabbit theEntityCreature, double speed) {
         super(theEntityCreature, speed);
         this.theEntity = theEntityCreature;
      }
   }

   public static class AIRaidFarm extends EntityAIMoveToBlock {
      private boolean shouldRaid = false;
      private final EntityRabbit rabbit;
      private boolean flag;

      @Override
      public boolean shouldExecute() {
         if (this.runDelay <= 0) {
            if (!this.rabbit.worldObj.getGameRules().getBoolean("mobGriefing")) {
               return false;
            }

            this.shouldRaid = false;
            this.flag = EntityRabbit.checkEntityRabbit(this.rabbit);
         }

         return super.shouldExecute();
      }

      @Override
      public boolean shouldMoveTo(World world, BlockPos blockPos) {
         Block block = world.getBlockState(blockPos).getBlock();
         if (block == Blocks.farmland) {
            blockPos = blockPos.up();
            IBlockState iBlockState = world.getBlockState(blockPos);
            block = iBlockState.getBlock();
            if (block instanceof BlockCarrot && (Integer)iBlockState.getValue(BlockCrops.AGE) == 7 && this.flag && !this.shouldRaid) {
               this.shouldRaid = true;
               return true;
            }
         }

         return false;
      }

      @Override
      public void resetTask() {
         super.resetTask();
      }

      @Override
      public void updateTask() {
         super.updateTask();
         this.rabbit
            .getLookHelper()
            .setLookPosition(
               this.destinationBlock.getX() + 0.5,
               this.destinationBlock.getY() + 1,
               this.destinationBlock.getZ() + 0.5,
               10.0F,
               this.rabbit.getVerticalFaceSpeed()
            );
         if (this.getIsAboveDestination()) {
            World world = this.rabbit.worldObj;
            BlockPos blockPos = this.destinationBlock.up();
            IBlockState iBlockState = world.getBlockState(blockPos);
            Block block = iBlockState.getBlock();
            if (this.shouldRaid && block instanceof BlockCarrot && (Integer)iBlockState.getValue(BlockCrops.AGE) == 7) {
               world.setBlockState(blockPos, Blocks.air.getDefaultState(), 2);
               world.destroyBlock(blockPos, true);
               this.rabbit.createEatingParticles();
            }

            this.shouldRaid = false;
            this.runDelay = 10;
         }
      }

      public AIRaidFarm(EntityRabbit theEntity) {
         super(theEntity, 0.7F, 16);
         this.rabbit = theEntity;
      }

      @Override
      public void startExecuting() {
         super.startExecuting();
      }

      @Override
      public boolean continueExecuting() {
         return this.shouldRaid && super.continueExecuting();
      }
   }

   public static enum EnumMoveType {
      NONE(0.0F, 0.0F, 30, 1),
      HOP(0.8F, 0.2F, 20, 10),
      STEP(1.0F, 0.45F, 14, 14),
      SPRINT(1.75F, 0.4F, 1, 8),
      ATTACK(2.0F, 0.7F, 7, 8);

      private final float speed;
      private final int stepHeight;
      private final int duration;
      private final float jumpMotion;

      public float getJumpMotion() {
         return this.jumpMotion;
      }

      public int getDuration() {
         return this.duration;
      }

      public float getSpeed() {
         return this.speed;
      }

      public int getStepHeight() {
         return this.stepHeight;
      }

      private EnumMoveType(float speed, float jumpMotion, int duration, int stepHeight) {
         this.speed = speed;
         this.jumpMotion = jumpMotion;
         this.duration = duration;
         this.stepHeight = stepHeight;
      }
   }

   public class RabbitJumpHelper extends EntityJumpHelper {
      private EntityRabbit theEntity;
      private boolean forceJump = false;

      public boolean isForcingJump() {
         return this.forceJump;
      }

      public boolean getIsJumping() {
         return this.isJumping;
      }

      public void setJumping(boolean flag) {
         this.forceJump = flag;
      }

      public RabbitJumpHelper(EntityRabbit entity) {
         super(entity);
         this.theEntity = entity;
      }

      @Override
      public void doJump() {
         if (this.isJumping) {
            this.theEntity.doMovementAction(EntityRabbit.EnumMoveType.STEP);
            this.isJumping = false;
         }
      }
   }

   public static class RabbitMoveHelper extends EntityMoveHelper {
      private EntityRabbit theEntity;

      public RabbitMoveHelper(EntityRabbit entityRabbit) {
         super(entityRabbit);
         this.theEntity = entityRabbit;
      }

      @Override
      public void onUpdateMoveHelper() {
         if (this.theEntity.onGround && !this.theEntity.isCurrentlyJumping()) {
            this.theEntity.setMovementSpeed(0.0);
         }

         super.onUpdateMoveHelper();
      }
   }

   public static class RabbitTypeData implements IEntityLivingData {
      public int typeData;

      public RabbitTypeData(int typeData) {
         this.typeData = typeData;
      }
   }
}
