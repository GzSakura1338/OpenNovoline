package net.minecraft.entity.monster;

import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

public class EntityPigZombie extends EntityZombie {
   private static final UUID ATTACK_SPEED_BOOST_MODIFIER_UUID = UUID.fromString("49455A49-7EC5-45BA-B886-3B90B23A1718");
   private static final AttributeModifier ATTACK_SPEED_BOOST_MODIFIER = new AttributeModifier(
         ATTACK_SPEED_BOOST_MODIFIER_UUID, "Attacking speed boost", 0.05, 0
      )
      .setSaved(false);
   private int angerLevel;
   private UUID angerTargetUUID;
   private int randomSoundDelay;

   @Override
   public void updateAITasks() {
      IAttributeInstance iAttributeInstance = this.getEntityAttribute(SharedMonsterAttributes.movementSpeed);
      if (this.isAngry()) {
         if (!this.isChild() && !iAttributeInstance.hasModifier(ATTACK_SPEED_BOOST_MODIFIER)) {
            iAttributeInstance.applyModifier(ATTACK_SPEED_BOOST_MODIFIER);
         }

         this.angerLevel--;
      } else if (iAttributeInstance.hasModifier(ATTACK_SPEED_BOOST_MODIFIER)) {
         iAttributeInstance.removeModifier(ATTACK_SPEED_BOOST_MODIFIER);
      }

      if (this.randomSoundDelay > 0 && --this.randomSoundDelay == 0) {
         this.playSound("mob.zombiepig.zpigangry", this.getSoundVolume() * 2.0F, ((this.rand.nextFloat() - this.rand.nextFloat()) * 0.2F + 1.0F) * 1.8F);
      }

      if (this.angerLevel > 0 && this.angerTargetUUID != null && this.getAITarget() == null) {
         EntityPlayer entityPlayer = this.worldObj.getPlayerEntityByUUID(this.angerTargetUUID);
         this.setRevengeTarget(entityPlayer);
         this.attackingPlayer = entityPlayer;
         this.recentlyHit = this.getRevengeTimer();
      }

      super.updateAITasks();
   }

   @Override
   public void applyEntityAI() {
      this.targetTasks.addTask(1, new EntityPigZombie.AIHurtByAggressor(this));
      this.targetTasks.addTask(2, new EntityPigZombie.AITargetAggressor(this));
   }

   public EntityPigZombie(World world) {
      super(world);
      this.isImmuneToFire = true;
   }

   @Override
   public String getLivingSound() {
      return "mob.zombiepig.zpig";
   }

   @Override
   public void onUpdate() {
      super.onUpdate();
   }

   @Override
   public boolean isNotColliding() {
      return this.worldObj.checkNoEntityCollision(this.getEntityBoundingBox(), this)
         && this.worldObj.getCollidingBoundingBoxes(this, this.getEntityBoundingBox()).isEmpty()
         && !this.worldObj.isAnyLiquid(this.getEntityBoundingBox());
   }

   @Override
   public boolean getCanSpawnHere() {
      return this.worldObj.getDifficulty() != EnumDifficulty.PEACEFUL;
   }

   @Override
   public void addRandomDrop() {
      this.dropItem(Items.gold_ingot, 1);
   }

   @Override
   public void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(EntityZombie.reinforcementChance).setBaseValue(0.0);
      this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.23F);
      this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(5.0);
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound nbtTagCompound) {
      super.readEntityFromNBT(nbtTagCompound);
      this.angerLevel = nbtTagCompound.getShort("Anger");
      String string = nbtTagCompound.getString("HurtBy");
      if (!string.isEmpty()) {
         this.angerTargetUUID = UUID.fromString(string);
         EntityPlayer entityPlayer = this.worldObj.getPlayerEntityByUUID(this.angerTargetUUID);
         this.setRevengeTarget(entityPlayer);
         if (entityPlayer != null) {
            this.attackingPlayer = entityPlayer;
            this.recentlyHit = this.getRevengeTimer();
         }
      }
   }

   public boolean isAngry() {
      return this.angerLevel > 0;
   }

   @Override
   public boolean interact(EntityPlayer entityPlayer) {
      return false;
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound nbtTagCompound) {
      super.writeEntityToNBT(nbtTagCompound);
      nbtTagCompound.setShort("Anger", (short)this.angerLevel);
      if (this.angerTargetUUID != null) {
         nbtTagCompound.setString("HurtBy", this.angerTargetUUID.toString());
      } else {
         nbtTagCompound.setString("HurtBy", "");
      }
   }

   @Override
   public String getDeathSound() {
      return "mob.zombiepig.zpigdeath";
   }

   public static void handleEntityPigZombie(EntityPigZombie entityPigZombie, Entity entity) {
      entityPigZombie.becomeAngryAt(entity);
   }

   private void becomeAngryAt(Entity entity) {
      this.angerLevel = 400 + this.rand.nextInt(400);
      this.randomSoundDelay = this.rand.nextInt(40);
      if (entity instanceof EntityLivingBase) {
         this.setRevengeTarget((EntityLivingBase)entity);
      }
   }

   @Override
   public void dropFewItems(boolean flag, int n) {
      int n2 = this.rand.nextInt(2 + n);

      for (int i = 0; i < n2; i++) {
         this.dropItem(Items.rotten_flesh, 1);
      }

      n2 = this.rand.nextInt(2 + n);

      for (int j = 0; j < n2; j++) {
         this.dropItem(Items.gold_nugget, 1);
      }
   }

   @Override
   public void setRevengeTarget(EntityLivingBase entityLivingBase) {
      super.setRevengeTarget(entityLivingBase);
      if (entityLivingBase != null) {
         this.angerTargetUUID = entityLivingBase.getUUID();
      }
   }

   @Override
   public void setEquipmentBasedOnDifficulty(DifficultyInstance difficultyInstance) {
      this.setCurrentItemOrArmor(0, new ItemStack(Items.golden_sword));
   }

   @Override
   public String getHurtSound() {
      return "mob.zombiepig.zpighurt";
   }

   @Override
   public boolean attackEntityFrom(DamageSource damageSource, float f) {
      if (this.isEntityInvulnerable(damageSource)) {
         return false;
      } else {
         Entity entity = damageSource.getEntity();
         if (entity instanceof EntityPlayer) {
            this.becomeAngryAt(entity);
         }

         return super.attackEntityFrom(damageSource, f);
      }
   }

   @Override
   public IEntityLivingData onInitialSpawn(DifficultyInstance difficultyInstance, IEntityLivingData iEntityLivingData) {
      super.onInitialSpawn(difficultyInstance, iEntityLivingData);
      this.setVillager(false);
      return iEntityLivingData;
   }

   public static class AIHurtByAggressor extends EntityAIHurtByTarget {
      @Override
      public void setEntityAttackTarget(EntityCreature entityCreature, EntityLivingBase entityLivingBase) {
         super.setEntityAttackTarget(entityCreature, entityLivingBase);
         if (entityCreature instanceof EntityPigZombie) {
            EntityPigZombie.handleEntityPigZombie((EntityPigZombie)entityCreature, entityLivingBase);
         }
      }

      public AIHurtByAggressor(EntityPigZombie taskOwner) {
         super(taskOwner, true);
      }
   }

   public static class AITargetAggressor extends EntityAINearestAttackableTarget<EntityPlayer> {
      public AITargetAggressor(EntityPigZombie taskOwner) {
         super(taskOwner, EntityPlayer.class, true);
      }

      @Override
      public boolean shouldExecute() {
         return ((EntityPigZombie)this.taskOwner).isAngry() && super.shouldExecute();
      }
   }
}
