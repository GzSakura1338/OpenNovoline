package net.minecraft.entity.monster;

import wtf.novoline.utils.Vec3d;
import com.google.common.base.Predicate;
import com.google.common.collect.Sets;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.BlockPos;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSource;
import net.minecraft.util.EntityDamageSourceIndirect;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityEnderman extends EntityMob {
   private static final UUID attackingSpeedBoostModifierUUID = UUID.fromString("020E0DFB-87AE-4653-9556-831010E291A0");
   private static final AttributeModifier attackingSpeedBoostModifier = new AttributeModifier(
         attackingSpeedBoostModifierUUID, "Attacking speed boost", 0.15F, 0
      )
      .setSaved(false);
   private static final Set<Block> carriableBlocks = Sets.newIdentityHashSet();
   private boolean isAggressive;

   public boolean teleportToEntity(Entity entity) {
      Vec3d vec3d = new Vec3d(
         this.posX - entity.posX, this.getEntityBoundingBox().minY + this.height / 2.0F - entity.posY + entity.getEyeHeight(), this.posZ - entity.posZ
      );
      vec3d = vec3d.getVec3d();
      double d = 16.0;
      double d2 = this.posX + (this.rand.nextDouble() - 0.5) * 8.0 - vec3d.doubleValue * d;
      double d3 = this.posY + (this.rand.nextInt(16) - 8) - vec3d.doubleValue3 * d;
      double d4 = this.posZ + (this.rand.nextDouble() - 0.5) * 8.0 - vec3d.doubleValue2 * d;
      return this.teleportTo(d2, d3, d4);
   }

   public boolean isScreaming() {
      return this.dataWatcher.getWatchableObjectByte(18) > 0;
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound nbtTagCompound) {
      super.writeEntityToNBT(nbtTagCompound);
      IBlockState heldBlockState = this.getHeldBlockState();
      nbtTagCompound.setShort("carried", (short)Block.getIdFromBlock(heldBlockState.getBlock()));
      nbtTagCompound.setShort("carriedData", (short)heldBlockState.getBlock().getMetaFromState(heldBlockState));
   }

   public boolean teleportTo(double d, double d2, double d3) {
      double d4 = this.posX;
      double d5 = this.posY;
      double d6 = this.posZ;
      this.posX = d;
      this.posY = d2;
      this.posZ = d3;
      boolean flag3 = false;
      BlockPos blockPos = new BlockPos(this.posX, this.posY, this.posZ);
      if (this.worldObj.isBlockLoaded(blockPos)) {
         boolean flag = false;

         while (!flag && blockPos.getY() > 0) {
            BlockPos blockPos3 = blockPos.down();
            Block block = this.worldObj.getBlockState(blockPos3).getBlock();
            if (block.getMaterial().blocksMovement()) {
               flag = true;
            } else {
               this.posY--;
               blockPos = blockPos3;
            }
         }

         if (flag) {
            super.setPositionAndUpdate(this.posX, this.posY, this.posZ);
            if (this.worldObj.getCollidingBoundingBoxes(this, this.getEntityBoundingBox()).isEmpty() && !this.worldObj.isAnyLiquid(this.getEntityBoundingBox())
               )
             {
               flag3 = true;
            }
         }
      }

      if (!flag3) {
         this.setPosition(d4, d5, d6);
         return false;
      } else {
         int n = 128;

         for (int i = 0; i < n; i++) {
            double d7 = i / (n - 1.0);
            float f = (this.rand.nextFloat() - 0.5F) * 0.2F;
            float f2 = (this.rand.nextFloat() - 0.5F) * 0.2F;
            float f3 = (this.rand.nextFloat() - 0.5F) * 0.2F;
            double d8 = d4 + (this.posX - d4) * d7 + (this.rand.nextDouble() - 0.5) * this.width * 2.0;
            double d9 = d5 + (this.posY - d5) * d7 + this.rand.nextDouble() * this.height;
            double d10 = d6 + (this.posZ - d6) * d7 + (this.rand.nextDouble() - 0.5) * this.width * 2.0;
            this.worldObj.spawnParticle(EnumParticleTypes.PORTAL, d8, d9, d10, f, f2, f3);
         }

         this.worldObj.playSoundEffect(d4, d5, d6, "mob.endermen.portal", 1.0F, 1.0F);
         this.playSound("mob.endermen.portal", 1.0F, 1.0F);
         return true;
      }
   }

   @Override
   public void entityInit() {
      super.entityInit();
      this.dataWatcher.addObject(16, (short)0);
      this.dataWatcher.addObject(17, (byte)0);
      this.dataWatcher.addObject(18, (byte)0);
   }

   private boolean shouldAttackPlayer(EntityPlayer entityPlayer) {
      ItemStack itemStack = entityPlayer.inventory.armorInventory[3];
      if (itemStack != null && itemStack.getItem() == Item.getItemFromBlock(Blocks.pumpkin)) {
         return false;
      } else {
         Vec3d vec3d = entityPlayer.getLook(1.0F).getVec3d();
         Vec3d vec3d2 = new Vec3d(
            this.posX - entityPlayer.posX, this.getEntityBoundingBox().minY + this.height / 2.0F - (entityPlayer.posY + entityPlayer.getEyeHeight()), this.posZ - entityPlayer.posZ
         );
         double d = vec3d2.getAmount4();
         vec3d2 = vec3d2.getVec3d();
         double d2 = vec3d.calculateAmount3(vec3d2);
         return d2 > 1.0 - 0.025 / d && entityPlayer.canEntityBeSeen(this);
      }
   }

   @Override
   public void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(40.0);
      this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.3F);
      this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(7.0);
      this.getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(64.0);
   }

   public void setScreaming(boolean flag) {
      this.dataWatcher.updateObject(18, (byte)(flag ? 1 : 0));
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound nbtTagCompound) {
      super.readEntityFromNBT(nbtTagCompound);
      IBlockState iBlockState;
      if (nbtTagCompound.hasKey("carried", 8)) {
         iBlockState = Block.getBlockFromName(nbtTagCompound.getString("carried")).getStateFromMeta(nbtTagCompound.getShort("carriedData") & '\uffff');
      } else {
         iBlockState = Block.getBlockById(nbtTagCompound.getShort("carried")).getStateFromMeta(nbtTagCompound.getShort("carriedData") & '\uffff');
      }

      this.setHeldBlockState(iBlockState);
   }

   @Override
   public void onLivingUpdate() {
      if (this.worldObj.isRemote) {
         for (int i = 0; i < 2; i++) {
            this.worldObj
               .spawnParticle(
                  EnumParticleTypes.PORTAL,
                  this.posX + (this.rand.nextDouble() - 0.5) * this.width,
                  this.posY + this.rand.nextDouble() * this.height - 0.25,
                  this.posZ + (this.rand.nextDouble() - 0.5) * this.width,
                  (this.rand.nextDouble() - 0.5) * 2.0,
                  -this.rand.nextDouble(),
                  (this.rand.nextDouble() - 0.5) * 2.0
               );
         }
      }

      this.isJumping2 = false;
      super.onLivingUpdate();
   }

   @Override
   public boolean attackEntityFrom(DamageSource damageSource, float f) {
      if (this.isEntityInvulnerable(damageSource)) {
         return false;
      } else {
         if (damageSource.getEntity() == null || !(damageSource.getEntity() instanceof EntityEndermite)) {
            if (!this.worldObj.isRemote) {
               this.setScreaming(true);
            }

            if (damageSource instanceof EntityDamageSource && damageSource.getEntity() instanceof EntityPlayer) {
               if (damageSource.getEntity() instanceof EntityPlayerMP && ((EntityPlayerMP)damageSource.getEntity()).theItemInWorldManager.isCreative()) {
                  this.setScreaming(false);
               } else {
                  this.isAggressive = true;
               }
            }

            if (damageSource instanceof EntityDamageSourceIndirect) {
               this.isAggressive = false;

               for (int i = 0; i < 64; i++) {
                  if (this.teleportRandomly()) {
                     return true;
                  }
               }

               return false;
            }
         }

         boolean flag = super.attackEntityFrom(damageSource, f);
         if (damageSource.isUnblockable() && this.rand.nextInt(10) != 0) {
            this.teleportRandomly();
         }

         return flag;
      }
   }

   public static boolean checkEntityEnderman(EntityEnderman entityEnderman, EntityPlayer entityPlayer) {
      return entityEnderman.shouldAttackPlayer(entityPlayer);
   }

   @Override
   public String getLivingSound() {
      return this.isScreaming() ? "mob.endermen.scream" : "mob.endermen.idle";
   }

   @Override
   public String getHurtSound() {
      return "mob.endermen.hit";
   }

   public IBlockState getHeldBlockState() {
      return Block.getStateById(this.dataWatcher.getWatchableObjectShort(16) & '\uffff');
   }

   public EntityEnderman(World world) {
      super(world);
      this.setSize(0.6F, 2.9F);
      this.stepHeight = 1.0F;
      this.tasks.addTask(0, new EntityAISwimming(this));
      this.tasks.addTask(2, new EntityAIAttackOnCollide(this, 1.0, false));
      this.tasks.addTask(7, new EntityAIWander(this, 1.0));
      this.tasks.addTask(8, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
      this.tasks.addTask(8, new EntityAILookIdle(this));
      this.tasks.addTask(10, new EntityEnderman.AIPlaceBlock(this));
      this.tasks.addTask(11, new EntityEnderman.AITakeBlock(this));
      this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
      this.targetTasks.addTask(2, new EntityEnderman.AIFindPlayer(this));
      this.targetTasks.addTask(3, new EntityAINearestAttackableTarget<>(this, EntityEndermite.class, 10, true, false, new Predicate<EntityEndermite>() {
         public boolean apply(EntityEndermite entityEndermite) {
            return entityEndermite.isSpawnedByPlayer();
         }
      }));
   }

   public static AttributeModifier getAttackingSpeedBoostModifier() {
      return attackingSpeedBoostModifier;
   }

   public void setHeldBlockState(IBlockState iBlockState) {
      this.dataWatcher.updateObject(16, (short)(Block.getStateId(iBlockState) & 65535));
   }

   @Override
   public String getDeathSound() {
      return "mob.endermen.death";
   }

   @Override
   public Item getDropItem() {
      return Items.ender_pearl;
   }

   static {
      carriableBlocks.add(Blocks.grass);
      carriableBlocks.add(Blocks.dirt);
      carriableBlocks.add(Blocks.sand);
      carriableBlocks.add(Blocks.gravel);
      carriableBlocks.add(Blocks.yellow_flower);
      carriableBlocks.add(Blocks.red_flower);
      carriableBlocks.add(Blocks.brown_mushroom);
      carriableBlocks.add(Blocks.red_mushroom);
      carriableBlocks.add(Blocks.tnt);
      carriableBlocks.add(Blocks.cactus);
      carriableBlocks.add(Blocks.clay);
      carriableBlocks.add(Blocks.pumpkin);
      carriableBlocks.add(Blocks.melon_block);
      carriableBlocks.add(Blocks.mycelium);
   }

   @Override
   public float getEyeHeight() {
      return 2.55F;
   }

   public boolean teleportRandomly() {
      double d = this.posX + (this.rand.nextDouble() - 0.5) * 64.0;
      double d2 = this.posY + (this.rand.nextInt(64) - 32);
      double d3 = this.posZ + (this.rand.nextDouble() - 0.5) * 64.0;
      return this.teleportTo(d, d2, d3);
   }

   public static Set getCarriableBlocks() {
      return carriableBlocks;
   }

   @Override
   public void dropFewItems(boolean flag, int n) {
      Item dropItem = this.getDropItem();
      if (dropItem != null) {
         int n2 = this.rand.nextInt(2 + n);

         for (int i = 0; i < n2; i++) {
            this.dropItem(dropItem, 1);
         }
      }
   }

   @Override
   public void updateAITasks() {
      if (this.isWet()) {
         this.attackEntityFrom(DamageSource.drown, 1.0F);
      }

      if (this.isScreaming() && !this.isAggressive && this.rand.nextInt(100) == 0) {
         this.setScreaming(false);
      }

      if (this.worldObj.isDaytime()) {
         float f = this.getBrightness(1.0F);
         if (f > 0.5F && this.worldObj.canSeeSky(new BlockPos(this)) && this.rand.nextFloat() * 30.0F < (f - 0.4F) * 2.0F) {
            this.setAttackTarget((EntityLivingBase)null);
            this.setScreaming(false);
            this.isAggressive = false;
            this.teleportRandomly();
         }
      }

      super.updateAITasks();
   }

   public static boolean checkEntityEnderman(EntityEnderman entityEnderman, boolean flag) {
      return entityEnderman.isAggressive = flag;
   }

   public static class AIFindPlayer extends EntityAINearestAttackableTarget {
      private EntityEnderman enderman;
      private int teleportDelay;
      private EntityPlayer player;
      private int attackDelay;

      public AIFindPlayer(EntityEnderman taskOwner) {
         super(taskOwner, EntityPlayer.class, true);
         this.enderman = taskOwner;
      }

      @Override
      public boolean shouldExecute() {
         double targetDistance = this.getTargetDistance();
         List list = this.taskOwner
            .worldObj
            .getEntitiesWithinAABB(EntityPlayer.class, this.taskOwner.getEntityBoundingBox().expand(targetDistance, 4.0, targetDistance), this.targetEntitySelector);
         Collections.sort(list, this.theNearestAttackableTargetSorter);
         if (list.isEmpty()) {
            return false;
         } else {
            this.player = (EntityPlayer)list.get(0);
            return true;
         }
      }

      @Override
      public boolean continueExecuting() {
         if (this.player != null) {
            if (!EntityEnderman.checkEntityEnderman(this.enderman, this.player)) {
               return false;
            } else {
               EntityEnderman.checkEntityEnderman(this.enderman, true);
               this.enderman.faceEntity(this.player, 10.0F, 10.0F);
               return true;
            }
         } else {
            return super.continueExecuting();
         }
      }

      @Override
      public void updateTask() {
         if (this.player != null) {
            if (--this.attackDelay <= 0) {
               this.targetEntity = this.player;
               this.player = null;
               super.startExecuting();
               this.enderman.playSound("mob.endermen.stare", 1.0F, 1.0F);
               this.enderman.setScreaming(true);
               IAttributeInstance iAttributeInstance = this.enderman.getEntityAttribute(SharedMonsterAttributes.movementSpeed);
               iAttributeInstance.applyModifier(EntityEnderman.getAttackingSpeedBoostModifier());
            }
         } else {
            if (this.targetEntity != null) {
               if (this.targetEntity instanceof EntityPlayer && EntityEnderman.checkEntityEnderman(this.enderman, (EntityPlayer)this.targetEntity)) {
                  if (this.targetEntity.getDistanceSqToEntity(this.enderman) < 16.0) {
                     this.enderman.teleportRandomly();
                  }

                  this.teleportDelay = 0;
               } else if (this.targetEntity.getDistanceSqToEntity(this.enderman) > 256.0
                  && this.teleportDelay++ >= 30
                  && this.enderman.teleportToEntity(this.targetEntity)) {
                  this.teleportDelay = 0;
               }
            }

            super.updateTask();
         }
      }

      @Override
      public void resetTask() {
         this.player = null;
         this.enderman.setScreaming(false);
         IAttributeInstance iAttributeInstance = this.enderman.getEntityAttribute(SharedMonsterAttributes.movementSpeed);
         iAttributeInstance.removeModifier(EntityEnderman.getAttackingSpeedBoostModifier());
         super.resetTask();
      }

      @Override
      public void startExecuting() {
         this.attackDelay = 5;
         this.teleportDelay = 0;
      }
   }

   public static class AIPlaceBlock extends EntityAIBase {
      private EntityEnderman enderman;

      public AIPlaceBlock(EntityEnderman enderman) {
         this.enderman = enderman;
      }

      @Override
      public boolean shouldExecute() {
         return this.enderman.worldObj.getGameRules().getBoolean("mobGriefing")
            && this.enderman.getHeldBlockState().getBlock().getMaterial() != Material.air
            && this.enderman.getRNG().nextInt(2000) == 0;
      }

      private boolean canPlaceHeldBlock(World world, BlockPos blockPos, Block block, Block block2, Block block3) {
         return block.canPlaceBlockAt(world, blockPos) && block2.getMaterial() == Material.air && block3.getMaterial() != Material.air && block3.isFullCube();
      }

      @Override
      public void updateTask() {
         Random rng = this.enderman.getRNG();
         World world = this.enderman.worldObj;
         int n = MathHelper.floor_double(this.enderman.posX - 1.0 + rng.nextDouble() * 2.0);
         int n2 = MathHelper.floor_double(this.enderman.posY + rng.nextDouble() * 2.0);
         int n3 = MathHelper.floor_double(this.enderman.posZ - 1.0 + rng.nextDouble() * 2.0);
         BlockPos blockPos = new BlockPos(n, n2, n3);
         Block block = world.getBlockState(blockPos).getBlock();
         Block block2 = world.getBlockState(blockPos.down()).getBlock();
         if (this.canPlaceHeldBlock(world, blockPos, this.enderman.getHeldBlockState().getBlock(), block, block2)) {
            world.setBlockState(blockPos, this.enderman.getHeldBlockState(), 3);
            this.enderman.setHeldBlockState(Blocks.air.getDefaultState());
         }
      }
   }

   public static class AITakeBlock extends EntityAIBase {
      private EntityEnderman enderman;

      @Override
      public boolean shouldExecute() {
         return this.enderman.worldObj.getGameRules().getBoolean("mobGriefing")
            && this.enderman.getHeldBlockState().getBlock().getMaterial() == Material.air
            && this.enderman.getRNG().nextInt(20) == 0;
      }

      public AITakeBlock(EntityEnderman enderman) {
         this.enderman = enderman;
      }

      @Override
      public void updateTask() {
         Random rng = this.enderman.getRNG();
         World world = this.enderman.worldObj;
         int n = MathHelper.floor_double(this.enderman.posX - 2.0 + rng.nextDouble() * 4.0);
         int n2 = MathHelper.floor_double(this.enderman.posY + rng.nextDouble() * 3.0);
         int n3 = MathHelper.floor_double(this.enderman.posZ - 2.0 + rng.nextDouble() * 4.0);
         BlockPos blockPos = new BlockPos(n, n2, n3);
         IBlockState iBlockState = world.getBlockState(blockPos);
         Block block = iBlockState.getBlock();
         if (EntityEnderman.getCarriableBlocks().contains(block)) {
            this.enderman.setHeldBlockState(iBlockState);
            world.setBlockState(blockPos, Blocks.air.getDefaultState());
         }
      }
   }
}
