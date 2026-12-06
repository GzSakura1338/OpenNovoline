package net.minecraft.entity.monster;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILeapAtTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.pathfinding.PathNavigateClimber;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.BlockPos;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

public class EntitySpider extends EntityMob {
   public EntitySpider(World world) {
      super(world);
      this.setSize(1.4F, 0.9F);
      this.tasks.addTask(1, new EntityAISwimming(this));
      this.tasks.addTask(3, new EntityAILeapAtTarget(this, 0.4F));
      this.tasks.addTask(4, new EntitySpider.AISpiderAttack(this, EntityPlayer.class));
      this.tasks.addTask(4, new EntitySpider.AISpiderAttack(this, EntityIronGolem.class));
      this.tasks.addTask(5, new EntityAIWander(this, 0.8));
      this.tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
      this.tasks.addTask(6, new EntityAILookIdle(this));
      this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
      this.targetTasks.addTask(2, new EntitySpider.AISpiderTarget(this, EntityPlayer.class));
      this.targetTasks.addTask(3, new EntitySpider.AISpiderTarget(this, EntityIronGolem.class));
   }

   @Override
   public void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(16.0);
      this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.3F);
   }

   @Override
   public void onUpdate() {
      super.onUpdate();
      if (!this.worldObj.isRemote) {
         this.setBesideClimbableBlock(this.isCollidedHorizontally);
      }
   }

   public boolean isBesideClimbableBlock() {
      return (this.dataWatcher.getWatchableObjectByte(16) & 1) != 0;
   }

   @Override
   public String getLivingSound() {
      return "mob.spider.say";
   }

   @Override
   public IEntityLivingData onInitialSpawn(DifficultyInstance difficultyInstance, IEntityLivingData iEntityLivingData) {
      iEntityLivingData = super.onInitialSpawn(difficultyInstance, iEntityLivingData);
      if (this.worldObj.rand.nextInt(100) == 0) {
         EntitySkeleton entitySkeleton = new EntitySkeleton(this.worldObj);
         entitySkeleton.setLocationAndAngles(this.posX, this.posY, this.posZ, this.rotationYaw, 0.0F);
         entitySkeleton.onInitialSpawn(difficultyInstance, (IEntityLivingData)null);
         this.worldObj.spawnEntityInWorld(entitySkeleton);
         entitySkeleton.mountEntity(this);
      }

      if (iEntityLivingData == null) {
         iEntityLivingData = new EntitySpider.GroupData();
         if (this.worldObj.getDifficulty() == EnumDifficulty.HARD && this.worldObj.rand.nextFloat() < 0.1F * difficultyInstance.getClampedAdditionalDifficulty()) {
            ((EntitySpider.GroupData)iEntityLivingData).randomizePotionEffect(this.worldObj.rand);
         }
      }

      if (iEntityLivingData instanceof EntitySpider.GroupData) {
         int n = ((EntitySpider.GroupData)iEntityLivingData).potionEffectId;
         if (n > 0 && Potion.potionTypes[n] != null) {
            this.addPotionEffect(new PotionEffect(n, Integer.MAX_VALUE));
         }
      }

      return iEntityLivingData;
   }

   @Override
   public boolean isOnLadder() {
      return this.isBesideClimbableBlock();
   }

   @Override
   public void playStepSound(BlockPos blockPos, Block block) {
      this.playSound("mob.spider.step", 0.15F, 1.0F);
   }

   @Override
   public void setInWeb() {
   }

   @Override
   public boolean isPotionApplicable(PotionEffect potionEffect) {
      return potionEffect.getPotionID() != Potion.poison.getId() && super.isPotionApplicable(potionEffect);
   }

   @Override
   public void entityInit() {
      super.entityInit();
      this.dataWatcher.addObject(16, (byte)0);
   }

   @Override
   public Item getDropItem() {
      return Items.string;
   }

   @Override
   public String getDeathSound() {
      return "mob.spider.death";
   }

   @Override
   public String getHurtSound() {
      return "mob.spider.say";
   }

   @Override
   public void dropFewItems(boolean flag, int n) {
      super.dropFewItems(flag, n);
      if (flag && (this.rand.nextInt(3) == 0 || this.rand.nextInt(1 + n) > 0)) {
         this.dropItem(Items.spider_eye, 1);
      }
   }

   @Override
   public EnumCreatureAttribute getCreatureAttribute() {
      return EnumCreatureAttribute.ARTHROPOD;
   }

   public void setBesideClimbableBlock(boolean flag) {
      byte b = this.dataWatcher.getWatchableObjectByte(16);
      if (flag) {
         b = (byte)(b | 1);
      } else {
         b = (byte)(b & -2);
      }

      this.dataWatcher.updateObject(16, b);
   }

   @Override
   public PathNavigate getNewNavigator(World world) {
      return new PathNavigateClimber(this, world);
   }

   @Override
   public float getEyeHeight() {
      return 0.65F;
   }

   @Override
   public double getMountedYOffset() {
      return this.height * 0.5F;
   }

   public static class AISpiderAttack extends EntityAIAttackOnCollide {
      @Override
      public boolean continueExecuting() {
         float f = this.attacker.getBrightness(1.0F);
         if (f >= 0.5F && this.attacker.getRNG().nextInt(100) == 0) {
            this.attacker.setAttackTarget((EntityLivingBase)null);
            return false;
         } else {
            return super.continueExecuting();
         }
      }

      @Override
      public double getAttackReachSq(EntityLivingBase entityLivingBase) {
         return 4.0F + entityLivingBase.width;
      }

      public AISpiderAttack(EntitySpider entitySpider, Class<? extends Entity> classTarget) {
         super(entitySpider, classTarget, 1.0, true);
      }
   }

   public static class AISpiderTarget<T extends EntityLivingBase> extends EntityAINearestAttackableTarget {
      public AISpiderTarget(EntitySpider taskOwner, Class<T> targetClass) {
         super(taskOwner, targetClass, true);
      }

      @Override
      public boolean shouldExecute() {
         float f = this.taskOwner.getBrightness(1.0F);
         return !(f >= 0.5F) && super.shouldExecute();
      }
   }

   public static class GroupData implements IEntityLivingData {
      public int potionEffectId;

      public void randomizePotionEffect(Random random) {
         int n = random.nextInt(5);
         if (n <= 1) {
            this.potionEffectId = Potion.moveSpeed.getId();
         } else if (n <= 2) {
            this.potionEffectId = Potion.damageBoost.getId();
         } else if (n <= 3) {
            this.potionEffectId = Potion.regeneration.getId();
         } else if (n <= 4) {
            this.potionEffectId = Potion.invisibility.getId();
         }
      }
   }
}
