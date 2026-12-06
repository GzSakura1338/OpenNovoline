package net.minecraft.entity.item;

import wtf.novoline.utils.Vec3d;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.BlockPos;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.Rotations;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

public class EntityArmorStand extends EntityLivingBase {
   private static final Rotations DEFAULT_HEAD_ROTATION = new Rotations(0.0F, 0.0F, 0.0F);
   private static final Rotations DEFAULT_BODY_ROTATION = new Rotations(0.0F, 0.0F, 0.0F);
   private static final Rotations DEFAULT_LEFTARM_ROTATION = new Rotations(-10.0F, 0.0F, -10.0F);
   private static final Rotations DEFAULT_RIGHTARM_ROTATION = new Rotations(-15.0F, 0.0F, 10.0F);
   private static final Rotations DEFAULT_LEFTLEG_ROTATION = new Rotations(-1.0F, 0.0F, -1.0F);
   private static final Rotations DEFAULT_RIGHTLEG_ROTATION = new Rotations(1.0F, 0.0F, 1.0F);
   private boolean canInteract;
   private Rotations rightArmRotation;
   private Rotations rightLegRotation;
   private Rotations leftLegRotation;
   private int disabledSlots;
   private Rotations leftArmRotation;
   private boolean wasMarker;
   private Rotations headRotation;
   private long punchCooldown;
   private Rotations bodyRotation;
   private final ItemStack[] contents = new ItemStack[5];

   private void dropContents() {
      for (int i = 0; i < this.contents.length; i++) {
         if (this.contents[i] != null && this.contents[i].stackSize > 0) {
            if (this.contents[i] != null) {
               Block.spawnAsEntity(this.worldObj, new BlockPos(this).up(), this.contents[i]);
            }

            this.contents[i] = null;
         }
      }
   }

   public EntityArmorStand(World world, double d, double d2, double d3) {
      this(world);
      this.setPosition(d, d2, d3);
   }

   private void setMarkerSize(boolean flag) {
      double d = this.posX;
      double d2 = this.posY;
      double d3 = this.posZ;
      if (flag) {
         this.setSize(0.5F, 1.975F);
      } else {
         this.setSize(0.0F, 0.0F);
      }

      this.setPosition(d, d2, d3);
   }

   public boolean hasMarker() {
      return (this.dataWatcher.getWatchableObjectByte(10) & 16) != 0;
   }

   @Override
   public boolean interactAt(EntityPlayer entityPlayer, Vec3d vec3d) {
      if (this.hasMarker()) {
         return false;
      } else if (!this.worldObj.isRemote && !entityPlayer.isSpectator()) {
         int n = 0;
         ItemStack currentEquippedItem = entityPlayer.getCurrentEquippedItem();
         boolean flag = currentEquippedItem != null;
         if (flag && currentEquippedItem.getItem() instanceof ItemArmor) {
            ItemArmor itemArmor = (ItemArmor)currentEquippedItem.getItem();
            if (itemArmor.armorType == 3) {
               n = 1;
            } else if (itemArmor.armorType == 2) {
               n = 2;
            } else if (itemArmor.armorType == 1) {
               n = 3;
            } else if (itemArmor.armorType == 0) {
               n = 4;
            }
         }

         if (flag && (currentEquippedItem.getItem() == Items.skull || currentEquippedItem.getItem() == Item.getItemFromBlock(Blocks.pumpkin))) {
            n = 4;
         }

         int n2 = 0;
         boolean small = this.isSmall();
         double d = small ? vec3d.doubleValue3 * 2.0 : vec3d.doubleValue3;
         if (d >= 0.1 && d < 0.1 + (small ? 0.8 : 0.45) && this.contents[1] != null) {
            n2 = 1;
         } else if (d >= 0.9 + (small ? 0.3 : 0.0) && d < 0.9 + (small ? 1.0 : 0.7) && this.contents[3] != null) {
            n2 = 3;
         } else if (d >= 0.4 && d < 0.4 + (small ? 1.0 : 0.8) && this.contents[2] != null) {
            n2 = 2;
         } else if (d >= 1.6 && this.contents[4] != null) {
            n2 = 4;
         }

         boolean flag5 = this.contents[n2] != null;
         if ((this.disabledSlots & 1 << n2) != 0 || (this.disabledSlots & 1 << n) != 0) {
            n2 = n;
            if ((this.disabledSlots & 1 << n) != 0) {
               if ((this.disabledSlots & 1) != 0) {
                  return true;
               }

               n2 = 0;
            }
         }

         if (flag && n == 0 && !this.getShowArms()) {
            return true;
         } else {
            if (flag) {
               this.swapItem(entityPlayer, n);
            } else if (flag5) {
               this.swapItem(entityPlayer, n2);
            }

            return true;
         }
      } else {
         return true;
      }
   }

   public void setHeadRotation(Rotations rotations) {
      this.headRotation = rotations;
      this.dataWatcher.updateObject(11, rotations);
   }

   @Override
   public void setCurrentItemOrArmor(int n, ItemStack itemStack) {
      this.contents[n] = itemStack;
   }

   public void setRightLegRotation(Rotations rotations) {
      this.rightLegRotation = rotations;
      this.dataWatcher.updateObject(16, rotations);
   }

   private void playParticles() {
      if (this.worldObj instanceof WorldServer) {
         ((WorldServer)this.worldObj)
            .spawnParticle(
               EnumParticleTypes.BLOCK_DUST,
               this.posX,
               this.posY + this.height / 1.5,
               this.posZ,
               10,
               this.width / 4.0F,
               this.height / 4.0F,
               this.width / 4.0F,
               0.05,
               Block.getStateId(Blocks.planks.getDefaultState())
            );
      }
   }

   public Rotations getLeftArmRotation() {
      return this.leftArmRotation;
   }

   @Override
   public void setInvisible(boolean flag) {
      this.canInteract = flag;
      super.setInvisible(flag);
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound nbtTagCompound) {
      super.writeEntityToNBT(nbtTagCompound);
      NBTTagList nbtTagList = new NBTTagList();

      for (ItemStack itemStack : this.contents) {
         NBTTagCompound nbtTagCompound2 = new NBTTagCompound();
         if (itemStack != null) {
            itemStack.writeToNBT(nbtTagCompound2);
         }

         nbtTagList.appendTag(nbtTagCompound2);
      }

      nbtTagCompound.setTag("Equipment", nbtTagList);
      if (this.getAlwaysRenderNameTag() && (this.getCustomNameTag() == null || this.getCustomNameTag().isEmpty())) {
         nbtTagCompound.setBoolean("CustomNameVisible", this.getAlwaysRenderNameTag());
      }

      nbtTagCompound.setBoolean("Invisible", this.isInvisible());
      nbtTagCompound.setBoolean("Small", this.isSmall());
      nbtTagCompound.setBoolean("ShowArms", this.getShowArms());
      nbtTagCompound.setInteger("DisabledSlots", this.disabledSlots);
      nbtTagCompound.setBoolean("NoGravity", this.hasNoGravity());
      nbtTagCompound.setBoolean("NoBasePlate", this.hasNoBasePlate());
      if (this.hasMarker()) {
         nbtTagCompound.setBoolean("Marker", this.hasMarker());
      }

      nbtTagCompound.setTag("Pose", this.readPoseFromNBT());
   }

   @Override
   public float updateDistance(float f, float f2) {
      this.prevRenderYawOffset = this.prevRotationYaw;
      this.renderYawOffset = this.rotationYaw;
      return 0.0F;
   }

   @Override
   public boolean isInRangeToRenderDist(double d) {
      double d2 = this.getEntityBoundingBox().getAverageEdgeLength() * 4.0;
      if (Double.isNaN(d2) || d2 == 0.0) {
         d2 = 4.0;
      }

      d2 *= 64.0;
      return d < d2 * d2;
   }

   public EntityArmorStand(World world) {
      super(world);
      this.headRotation = DEFAULT_HEAD_ROTATION;
      this.bodyRotation = DEFAULT_BODY_ROTATION;
      this.leftArmRotation = DEFAULT_LEFTARM_ROTATION;
      this.rightArmRotation = DEFAULT_RIGHTARM_ROTATION;
      this.leftLegRotation = DEFAULT_LEFTLEG_ROTATION;
      this.rightLegRotation = DEFAULT_RIGHTLEG_ROTATION;
      this.setSilent(true);
      this.noClip = this.hasNoGravity();
      this.setSize(0.5F, 1.975F);
   }

   @Override
   public boolean isChild() {
      return this.isSmall();
   }

   @Override
   public ItemStack getCurrentArmor(int n) {
      return this.contents[n + 1];
   }

   @Override
   public void collideWithNearbyEntities() {
      List list = this.worldObj.getEntitiesWithinAABBExcludingEntity(this, this.getEntityBoundingBox());
      if (list != null && !list.isEmpty()) {
         for (Entity entity : (Iterable<Entity>) (list)) {
            if (entity instanceof EntityMinecart
               && ((EntityMinecart)entity).getMinecartType() == EntityMinecart.EnumMinecartType.RIDEABLE
               && this.getDistanceSqToEntity(entity) <= 0.2) {
               entity.applyEntityCollision(this);
            }
         }
      }
   }

   @Override
   public void moveEntityWithHeading(float f, float f2) {
      if (!this.hasNoGravity()) {
         super.moveEntityWithHeading(f, f2);
      }
   }

   private void setNoBasePlate(boolean flag) {
      byte b = this.dataWatcher.getWatchableObjectByte(10);
      if (flag) {
         b = (byte)(b | 8);
      } else {
         b = (byte)(b & -9);
      }

      this.dataWatcher.updateObject(10, b);
   }

   private void setSmall(boolean flag) {
      byte b = this.dataWatcher.getWatchableObjectByte(10);
      if (flag) {
         b = (byte)(b | 1);
      } else {
         b = (byte)(b & -2);
      }

      this.dataWatcher.updateObject(10, b);
   }

   public boolean isSmall() {
      return (this.dataWatcher.getWatchableObjectByte(10) & 1) != 0;
   }

   public void setBodyRotation(Rotations rotations) {
      this.bodyRotation = rotations;
      this.dataWatcher.updateObject(12, rotations);
   }

   public boolean getShowArms() {
      return (this.dataWatcher.getWatchableObjectByte(10) & 4) != 0;
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound nbtTagCompound) {
      super.readEntityFromNBT(nbtTagCompound);
      if (nbtTagCompound.hasKey("Equipment", 9)) {
         NBTTagList nbtTagList = nbtTagCompound.getTagList("Equipment", 10);

         for (int i = 0; i < this.contents.length; i++) {
            this.contents[i] = ItemStack.loadItemStackFromNBT(nbtTagList.getCompoundTagAt(i));
         }
      }

      this.setInvisible(nbtTagCompound.getBoolean("Invisible"));
      this.setSmall(nbtTagCompound.getBoolean("Small"));
      this.setShowArms(nbtTagCompound.getBoolean("ShowArms"));
      this.disabledSlots = nbtTagCompound.getInteger("DisabledSlots");
      this.setNoGravity(nbtTagCompound.getBoolean("NoGravity"));
      this.setNoBasePlate(nbtTagCompound.getBoolean("NoBasePlate"));
      this.setMarker(nbtTagCompound.getBoolean("Marker"));
      this.wasMarker = !this.hasMarker();
      this.noClip = this.hasNoGravity();
      NBTTagCompound nbtTagCompound2 = nbtTagCompound.getCompoundTag("Pose");
      this.writePoseToNBT(nbtTagCompound2);
   }

   public Rotations getLeftLegRotation() {
      return this.leftLegRotation;
   }

   @Override
   public void updatePotionMetadata() {
      this.setInvisible(this.canInteract);
   }

   @Override
   public boolean isServerWorld() {
      return super.isServerWorld() && !this.hasNoGravity();
   }

   @Override
   public void onUpdate() {
      super.onUpdate();
      Rotations rotations = this.dataWatcher.getWatchableObjectRotations(11);
      if (!this.headRotation.equals(rotations)) {
         this.setHeadRotation(rotations);
      }

      Rotations rotations2 = this.dataWatcher.getWatchableObjectRotations(12);
      if (!this.bodyRotation.equals(rotations2)) {
         this.setBodyRotation(rotations2);
      }

      Rotations rotations3 = this.dataWatcher.getWatchableObjectRotations(13);
      if (!this.leftArmRotation.equals(rotations3)) {
         this.setLeftArmRotation(rotations3);
      }

      Rotations rotations4 = this.dataWatcher.getWatchableObjectRotations(14);
      if (!this.rightArmRotation.equals(rotations4)) {
         this.setRightArmRotation(rotations4);
      }

      Rotations rotations5 = this.dataWatcher.getWatchableObjectRotations(15);
      if (!this.leftLegRotation.equals(rotations5)) {
         this.setLeftLegRotation(rotations5);
      }

      Rotations rotations6 = this.dataWatcher.getWatchableObjectRotations(16);
      if (!this.rightLegRotation.equals(rotations6)) {
         this.setRightLegRotation(rotations6);
      }

      boolean flag = this.hasMarker();
      if (!this.wasMarker && flag) {
         this.setMarkerSize(false);
      } else {
         if (!this.wasMarker || flag) {
            return;
         }

         this.setMarkerSize(true);
      }

      this.wasMarker = flag;
   }

   private void dropBlock() {
      Block.spawnAsEntity(this.worldObj, new BlockPos(this), new ItemStack(Items.armor_stand));
      this.dropContents();
   }

   public Rotations getRightArmRotation() {
      return this.rightArmRotation;
   }

   @Override
   public ItemStack getHeldItem() {
      return this.contents[0];
   }

   private void setMarker(boolean flag) {
      byte b = this.dataWatcher.getWatchableObjectByte(10);
      if (flag) {
         b = (byte)(b | 16);
      } else {
         b = (byte)(b & -17);
      }

      this.dataWatcher.updateObject(10, b);
   }

   @Override
   public boolean canBeCollidedWith() {
      return super.canBeCollidedWith() && !this.hasMarker();
   }

   @Override
   public ItemStack getEquipmentInSlot(int n) {
      return this.contents[n];
   }

   @Override
   public boolean isImmuneToExplosions() {
      return this.isInvisible();
   }

   @Override
   public boolean attackEntityFrom(DamageSource damageSource, float f) {
      if (this.worldObj.isRemote) {
         return false;
      } else if (DamageSource.outOfWorld.equals(damageSource)) {
         this.setDead();
         return false;
      } else if (this.isEntityInvulnerable(damageSource) || this.canInteract || this.hasMarker()) {
         return false;
      } else if (damageSource.isExplosion()) {
         this.dropContents();
         this.setDead();
         return false;
      } else if (DamageSource.inFire.equals(damageSource)) {
         if (!this.isBurning()) {
            this.setFire(5);
         } else {
            this.damageArmorStand(0.15F);
         }

         return false;
      } else if (DamageSource.onFire.equals(damageSource) && this.getHealth() > 0.5F) {
         this.damageArmorStand(4.0F);
         return false;
      } else {
         boolean flag3 = "arrow".equals(damageSource.getDamageType());
         boolean flag = "player".equals(damageSource.getDamageType());
         if (!flag && !flag3) {
            return false;
         } else {
            if (damageSource.getSourceOfDamage() instanceof EntityArrow) {
               damageSource.getSourceOfDamage().setDead();
            }

            if (damageSource.getEntity() instanceof EntityPlayer && !((EntityPlayer)damageSource.getEntity()).capabilities.isAllowEdit()) {
               return false;
            } else if (damageSource.isCreativePlayer()) {
               this.playParticles();
               this.setDead();
               return false;
            } else {
               long totalWorldTime = this.worldObj.getTotalWorldTime();
               if (totalWorldTime - this.punchCooldown > 5L && !flag3) {
                  this.punchCooldown = totalWorldTime;
               } else {
                  this.dropBlock();
                  this.playParticles();
                  this.setDead();
               }

               return false;
            }
         }
      }
   }

   @Override
   public float getEyeHeight() {
      return this.isChild() ? this.height * 0.5F : this.height * 0.9F;
   }

   public void setLeftArmRotation(Rotations rotations) {
      this.leftArmRotation = rotations;
      this.dataWatcher.updateObject(13, rotations);
   }

   @Override
   public boolean canBePushed() {
      return false;
   }

   public Rotations getRightLegRotation() {
      return this.rightLegRotation;
   }

   private void setShowArms(boolean flag) {
      byte b = this.dataWatcher.getWatchableObjectByte(10);
      if (flag) {
         b = (byte)(b | 4);
      } else {
         b = (byte)(b & -5);
      }

      this.dataWatcher.updateObject(10, b);
   }

   private void swapItem(EntityPlayer entityPlayer, int n) {
      ItemStack itemStack = this.contents[n];
      if ((itemStack == null || (this.disabledSlots & 1 << n + 8) == 0) && (itemStack != null || (this.disabledSlots & 1 << n + 16) == 0)) {
         int n2 = entityPlayer.inventory.currentItem;
         ItemStack itemStack2 = entityPlayer.inventory.getStackInSlot(n2);
         if (entityPlayer.capabilities.isCreativeMode() && (itemStack == null || itemStack.getItem() == Item.getItemFromBlock(Blocks.air)) && itemStack2 != null) {
            ItemStack itemStack3 = itemStack2.copy();
            itemStack3.stackSize = 1;
            this.setCurrentItemOrArmor(n, itemStack3);
         } else if (itemStack2 == null || itemStack2.stackSize <= 1) {
            this.setCurrentItemOrArmor(n, itemStack2);
            entityPlayer.inventory.setInventorySlotContents(n2, itemStack);
         } else if (itemStack == null) {
            ItemStack itemStack4 = itemStack2.copy();
            itemStack4.stackSize = 1;
            this.setCurrentItemOrArmor(n, itemStack4);
            itemStack2.stackSize--;
         }
      }
   }

   public void setRightArmRotation(Rotations rotations) {
      this.rightArmRotation = rotations;
      this.dataWatcher.updateObject(14, rotations);
   }

   private void damageArmorStand(float f) {
      float health = this.getHealth();
      health -= f;
      if (health <= 0.5F) {
         this.dropContents();
         this.setDead();
      } else {
         this.setHealth(health);
      }
   }

   private void writePoseToNBT(NBTTagCompound nbtTagCompound) {
      NBTTagList nbtTagList = nbtTagCompound.getTagList("Head", 5);
      if (nbtTagList.tagCount() > 0) {
         this.setHeadRotation(new Rotations(nbtTagList));
      } else {
         this.setHeadRotation(DEFAULT_HEAD_ROTATION);
      }

      NBTTagList nbtTagList2 = nbtTagCompound.getTagList("Body", 5);
      if (nbtTagList2.tagCount() > 0) {
         this.setBodyRotation(new Rotations(nbtTagList2));
      } else {
         this.setBodyRotation(DEFAULT_BODY_ROTATION);
      }

      NBTTagList nbtTagList3 = nbtTagCompound.getTagList("LeftArm", 5);
      if (nbtTagList3.tagCount() > 0) {
         this.setLeftArmRotation(new Rotations(nbtTagList3));
      } else {
         this.setLeftArmRotation(DEFAULT_LEFTARM_ROTATION);
      }

      NBTTagList nbtTagList4 = nbtTagCompound.getTagList("RightArm", 5);
      if (nbtTagList4.tagCount() > 0) {
         this.setRightArmRotation(new Rotations(nbtTagList4));
      } else {
         this.setRightArmRotation(DEFAULT_RIGHTARM_ROTATION);
      }

      NBTTagList nbtTagList5 = nbtTagCompound.getTagList("LeftLeg", 5);
      if (nbtTagList5.tagCount() > 0) {
         this.setLeftLegRotation(new Rotations(nbtTagList5));
      } else {
         this.setLeftLegRotation(DEFAULT_LEFTLEG_ROTATION);
      }

      NBTTagList nbtTagList6 = nbtTagCompound.getTagList("RightLeg", 5);
      if (nbtTagList6.tagCount() > 0) {
         this.setRightLegRotation(new Rotations(nbtTagList6));
      } else {
         this.setRightLegRotation(DEFAULT_RIGHTLEG_ROTATION);
      }
   }

   @Override
   public ItemStack[] getInventory() {
      return this.contents;
   }

   @Override
   public void onKillCommand() {
      this.setDead();
   }

   private void setNoGravity(boolean flag) {
      byte b = this.dataWatcher.getWatchableObjectByte(10);
      if (flag) {
         b = (byte)(b | 2);
      } else {
         b = (byte)(b & -3);
      }

      this.dataWatcher.updateObject(10, b);
   }

   @Override
   public boolean replaceItemInInventory(int n, ItemStack itemStack) {
      int n2;
      if (n == 99) {
         n2 = 0;
      } else {
         n2 = n - 100 + 1;
         if (n2 < 0 || n2 >= this.contents.length) {
            return false;
         }
      }

      if (itemStack == null || EntityLiving.getArmorPosition(itemStack) == n2 || n2 == 4 && itemStack.getItem() instanceof ItemBlock) {
         this.setCurrentItemOrArmor(n2, itemStack);
         return true;
      } else {
         return false;
      }
   }

   public boolean hasNoBasePlate() {
      return (this.dataWatcher.getWatchableObjectByte(10) & 8) != 0;
   }

   public void setLeftLegRotation(Rotations rotations) {
      this.leftLegRotation = rotations;
      this.dataWatcher.updateObject(15, rotations);
   }

   private NBTTagCompound readPoseFromNBT() {
      NBTTagCompound nbtTagCompound = new NBTTagCompound();
      if (!DEFAULT_HEAD_ROTATION.equals(this.headRotation)) {
         nbtTagCompound.setTag("Head", this.headRotation.writeToNBT());
      }

      if (!DEFAULT_BODY_ROTATION.equals(this.bodyRotation)) {
         nbtTagCompound.setTag("Body", this.bodyRotation.writeToNBT());
      }

      if (!DEFAULT_LEFTARM_ROTATION.equals(this.leftArmRotation)) {
         nbtTagCompound.setTag("LeftArm", this.leftArmRotation.writeToNBT());
      }

      if (!DEFAULT_RIGHTARM_ROTATION.equals(this.rightArmRotation)) {
         nbtTagCompound.setTag("RightArm", this.rightArmRotation.writeToNBT());
      }

      if (!DEFAULT_LEFTLEG_ROTATION.equals(this.leftLegRotation)) {
         nbtTagCompound.setTag("LeftLeg", this.leftLegRotation.writeToNBT());
      }

      if (!DEFAULT_RIGHTLEG_ROTATION.equals(this.rightLegRotation)) {
         nbtTagCompound.setTag("RightLeg", this.rightLegRotation.writeToNBT());
      }

      return nbtTagCompound;
   }

   public boolean hasNoGravity() {
      return (this.dataWatcher.getWatchableObjectByte(10) & 2) != 0;
   }

   public Rotations getHeadRotation() {
      return this.headRotation;
   }

   @Override
   public void entityInit() {
      super.entityInit();
      this.dataWatcher.addObject(10, (byte)0);
      this.dataWatcher.addObject(11, DEFAULT_HEAD_ROTATION);
      this.dataWatcher.addObject(12, DEFAULT_BODY_ROTATION);
      this.dataWatcher.addObject(13, DEFAULT_LEFTARM_ROTATION);
      this.dataWatcher.addObject(14, DEFAULT_RIGHTARM_ROTATION);
      this.dataWatcher.addObject(15, DEFAULT_LEFTLEG_ROTATION);
      this.dataWatcher.addObject(16, DEFAULT_RIGHTLEG_ROTATION);
   }

   @Override
   public void collideWithEntity(Entity entity) {
   }

   public Rotations getBodyRotation() {
      return this.bodyRotation;
   }
}
