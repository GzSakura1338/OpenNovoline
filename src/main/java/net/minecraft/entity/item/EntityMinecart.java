package net.minecraft.entity.item;

import wtf.novoline.utils.Vec3d;
import com.google.common.collect.Maps;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRailBase;
import net.minecraft.block.BlockRailPowered;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EntityMinecartCommandBlock;
import net.minecraft.entity.ai.EntityMinecartMobSpawner;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.DamageSource;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.IWorldNameable;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

public abstract class EntityMinecart extends Entity implements IWorldNameable {
   private static final int[][][] matrix = new int[][][]{
      {{0, 0, -1}, {0, 0, 1}},
      {{-1, 0, 0}, {1, 0, 0}},
      {{-1, -1, 0}, {1, 0, 0}},
      {{-1, 0, 0}, {1, -1, 0}},
      {{0, 0, -1}, {0, -1, 1}},
      {{0, -1, -1}, {0, 0, 1}},
      {{0, 0, 1}, {1, 0, 0}},
      {{0, 0, 1}, {-1, 0, 0}},
      {{0, 0, -1}, {-1, 0, 0}},
      {{0, 0, -1}, {1, 0, 0}}
   };
   private double minecartYaw;
   private double minecartX;
   private double minecartY;
   private double velocityY;
   private double velocityZ;
   private String entityName;
   private int turnProgress;
   private double minecartPitch;
   private boolean isInReverse;
   private double minecartZ;
   private double velocityX;

   @Override
   public boolean canBeCollidedWith() {
      return !this.isDead;
   }

   @Override
   public boolean hasCustomName() {
      return this.entityName != null;
   }

   public EntityMinecart(World world) {
      super(world);
      this.preventEntitySpawning = true;
      this.setSize(0.98F, 0.7F);
   }

   public int getDefaultDisplayTileOffset() {
      return 6;
   }

   public float getDamage() {
      return this.dataWatcher.getWatchableObjectFloat(19);
   }

   public Vec3d getPos(double d, double d2, double d3) {
      int n = MathHelper.floor_double(d);
      int n2 = MathHelper.floor_double(d2);
      int n3 = MathHelper.floor_double(d3);
      if (BlockRailBase.isRailBlock(this.worldObj.getBlockState(new BlockPos(n, n2 - 1, n3)))) {
         n2--;
      }

      IBlockState iBlockState = this.worldObj.getBlockState(new BlockPos(n, n2, n3));
      if (BlockRailBase.isRailBlock(iBlockState)) {
         BlockRailBase.EnumRailDirection enumRailDirection = iBlockState.getValue(((BlockRailBase)iBlockState.getBlock()).getShapeProperty());
         int[][] nArrayArray = matrix[enumRailDirection.getMetadata()];
         double d4 = n + 0.5 + nArrayArray[0][0] * 0.5;
         double d5 = n2 + 0.0625 + nArrayArray[0][1] * 0.5;
         double d6 = n3 + 0.5 + nArrayArray[0][2] * 0.5;
         double d7 = n + 0.5 + nArrayArray[1][0] * 0.5;
         double d8 = n2 + 0.0625 + nArrayArray[1][1] * 0.5;
         double d9 = n3 + 0.5 + nArrayArray[1][2] * 0.5;
         double d10 = d7 - d4;
         double d11 = (d8 - d5) * 2.0;
         double d12 = d9 - d6;
         double d13;
         if (d10 == 0.0) {
            d13 = d3 - n3;
         } else if (d12 == 0.0) {
            d13 = d - n;
         } else {
            double d14 = d - d4;
            double d15 = d3 - d6;
            d13 = (d14 * d10 + d15 * d12) * 2.0;
         }

         d = d4 + d10 * d13;
         d2 = d5 + d11 * d13;
         d3 = d6 + d12 * d13;
         if (d11 < 0.0) {
            d2++;
         }

         if (d11 > 0.0) {
            d2 += 0.5;
         }

         return new Vec3d(d, d2, d3);
      } else {
         return null;
      }
   }

   @Override
   public void setPositionAndRotation2(double d, double d2, double d3, float f, float f2, int n, boolean flag) {
      this.minecartX = d;
      this.minecartY = d2;
      this.minecartZ = d3;
      this.minecartYaw = f;
      this.minecartPitch = f2;
      this.turnProgress = n + 2;
      this.motionX = this.velocityX;
      this.motionY = this.velocityY;
      this.motionZ = this.velocityZ;
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound nbtTagCompound) {
      if (this.hasDisplayTile()) {
         nbtTagCompound.setBoolean("CustomDisplayTile", true);
         IBlockState displayTile = this.getDisplayTile();
         ResourceLocation resourceLocation = Block.blockRegistry.getNameForObject(displayTile.getBlock());
         nbtTagCompound.setString("DisplayTile", resourceLocation == null ? "" : resourceLocation.toString());
         nbtTagCompound.setInteger("DisplayData", displayTile.getBlock().getMetaFromState(displayTile));
         nbtTagCompound.setInteger("DisplayOffset", this.getDisplayTileOffset());
      }

      if (this.entityName != null && !this.entityName.isEmpty()) {
         nbtTagCompound.setString("CustomName", this.entityName);
      }
   }

   @Override
   public boolean attackEntityFrom(DamageSource damageSource, float f) {
      if (this.worldObj.isRemote || this.isDead) {
         return true;
      } else if (this.isEntityInvulnerable(damageSource)) {
         return false;
      } else {
         this.setRollingDirection(-this.getRollingDirection());
         this.setRollingAmplitude(10);
         this.setBeenAttacked();
         this.setDamage(this.getDamage() + f * 10.0F);
         boolean flag = damageSource.getEntity() instanceof EntityPlayer && ((EntityPlayer)damageSource.getEntity()).capabilities.isCreativeMode();
         if (flag || this.getDamage() > 40.0F) {
            if (this.riddenByEntity != null) {
               this.riddenByEntity.mountEntity(null);
            }

            if (flag && !this.hasCustomName()) {
               this.setDead();
            } else {
               this.killMinecart(damageSource);
            }
         }

         return true;
      }
   }

   public void setDisplayTile(IBlockState iBlockState) {
      this.getDataWatcher().updateObject(20, Block.getStateId(iBlockState));
      this.setHasDisplayTile(true);
   }

   @Override
   public void entityInit() {
      this.dataWatcher.addObject(17, 0);
      this.dataWatcher.addObject(18, 1);
      this.dataWatcher.addObject(19, 0.0F);
      this.dataWatcher.addObject(20, 0);
      this.dataWatcher.addObject(21, 6);
      this.dataWatcher.addObject(22, (byte)0);
   }

   public boolean hasDisplayTile() {
      return this.getDataWatcher().getWatchableObjectByte(22) == 1;
   }

   @Override
   public double getMountedYOffset() {
      return 0.0;
   }

   public abstract EntityMinecart.EnumMinecartType getMinecartType();

   @Override
   public void onUpdate() {
      if (this.getRollingAmplitude() > 0) {
         this.setRollingAmplitude(this.getRollingAmplitude() - 1);
      }

      if (this.getDamage() > 0.0F) {
         this.setDamage(this.getDamage() - 1.0F);
      }

      if (this.posY < -64.0) {
         this.kill();
      }

      if (!this.worldObj.isRemote && this.worldObj instanceof WorldServer) {
         this.worldObj.theProfiler.startSection("portal");
         MinecraftServer minecraftServer = ((WorldServer)this.worldObj).getMinecraftServer();
         int maxInPortalTime = this.getMaxInPortalTime();
         if (this.inPortal) {
            if (minecraftServer.getAllowNether()) {
               if (this.ridingEntity == null && this.portalCounter++ >= maxInPortalTime) {
                  this.portalCounter = maxInPortalTime;
                  this.timeUntilPortal = this.getPortalCooldown();
                  byte b;
                  if (this.worldObj.provider.getDimensionId() == -1) {
                     b = 0;
                  } else {
                     b = -1;
                  }

                  this.travelToDimension(b);
               }

               this.inPortal = false;
            }
         } else {
            if (this.portalCounter > 0) {
               this.portalCounter -= 4;
            }

            if (this.portalCounter < 0) {
               this.portalCounter = 0;
            }
         }

         if (this.timeUntilPortal > 0) {
            this.timeUntilPortal--;
         }

         this.worldObj.theProfiler.endSection();
      }

      if (this.worldObj.isRemote) {
         if (this.turnProgress > 0) {
            double d = this.posX + (this.minecartX - this.posX) / this.turnProgress;
            double d2 = this.posY + (this.minecartY - this.posY) / this.turnProgress;
            double d3 = this.posZ + (this.minecartZ - this.posZ) / this.turnProgress;
            double d4 = MathHelper.wrapAngleTo180_double(this.minecartYaw - this.rotationYaw);
            this.rotationYaw = (float)(this.rotationYaw + d4 / this.turnProgress);
            this.rotationPitch = (float)(this.rotationPitch + (this.minecartPitch - this.rotationPitch) / this.turnProgress);
            this.turnProgress--;
            this.setPosition(d, d2, d3);
         } else {
            this.setPosition(this.posX, this.posY, this.posZ);
         }

         this.setRotation(this.rotationYaw, this.rotationPitch);
      } else {
         this.prevPosX = this.posX;
         this.prevPosY = this.posY;
         this.prevPosZ = this.posZ;
         this.motionY -= 0.04F;
         int n2 = MathHelper.floor_double(this.posX);
         int n3 = MathHelper.floor_double(this.posY);
         int n = MathHelper.floor_double(this.posZ);
         if (BlockRailBase.isRailBlock(this.worldObj.getBlockState(new BlockPos(n2, n3 - 1, n)))) {
            n3--;
         }

         BlockPos blockPos = new BlockPos(n2, n3, n);
         IBlockState iBlockState = this.worldObj.getBlockState(blockPos);
         if (BlockRailBase.isRailBlock(iBlockState)) {
            this.moveAlongTrack(blockPos, iBlockState);
            if (iBlockState.getBlock() == Blocks.activator_rail) {
               this.onActivatorRailPass(n2, n3, n, (Boolean)iBlockState.getValue(BlockRailPowered.POWERED));
            }
         } else {
            this.moveDerailedMinecart();
         }

         this.doBlockCollisions();
         this.rotationPitch = 0.0F;
         double d5 = this.prevPosX - this.posX;
         double d6 = this.prevPosZ - this.posZ;
         if (d5 * d5 + d6 * d6 > 0.001) {
            this.rotationYaw = (float)(MathHelper.atan2(d6, d5) * 180.0 / Math.PI);
            if (this.isInReverse) {
               this.rotationYaw += 180.0F;
            }
         }

         double d7 = MathHelper.wrapAngleTo180_float(this.rotationYaw - this.prevRotationYaw);
         if (d7 < -170.0 || d7 >= 170.0) {
            this.rotationYaw += 180.0F;
            this.isInReverse = !this.isInReverse;
         }

         this.setRotation(this.rotationYaw, this.rotationPitch);

         for (Entity entity : this.worldObj.getEntitiesWithinAABBExcludingEntity(this, this.getEntityBoundingBox().expand(0.2F, 0.0, 0.2F))) {
            if (entity != this.riddenByEntity && entity.canBePushed() && entity instanceof EntityMinecart) {
               entity.applyEntityCollision(this);
            }
         }

         if (this.riddenByEntity != null && this.riddenByEntity.isDead) {
            if (this.riddenByEntity.ridingEntity == this) {
               this.riddenByEntity.ridingEntity = null;
            }

            this.riddenByEntity = null;
         }

         this.updateWaterState();
      }
   }

   public void setDamage(float f) {
      this.dataWatcher.updateObject(19, f);
   }

   public void onActivatorRailPass(int n, int n2, int n3, boolean flag) {
   }

   public void applyDrag() {
      if (this.riddenByEntity != null) {
         this.motionX *= 0.997F;
         this.motionY *= 0.0;
         this.motionZ *= 0.997F;
      } else {
         this.motionX *= 0.96F;
         this.motionY *= 0.0;
         this.motionZ *= 0.96F;
      }
   }

   @Override
   public void applyEntityCollision(Entity entity) {
      if (!this.worldObj.isRemote && !entity.noClip && !this.noClip && entity != this.riddenByEntity) {
         if (entity instanceof EntityLivingBase
            && !(entity instanceof EntityPlayer)
            && !(entity instanceof EntityIronGolem)
            && this.getMinecartType() == EntityMinecart.EnumMinecartType.RIDEABLE
            && this.motionX * this.motionX + this.motionZ * this.motionZ > 0.01
            && this.riddenByEntity == null
            && entity.ridingEntity == null) {
            entity.mountEntity(this);
         }

         double d = entity.posX - this.posX;
         double d2 = entity.posZ - this.posZ;
         double d3 = d * d + d2 * d2;
         if (d3 >= 1.0E-4F) {
            d3 = (float)Math.sqrt(d3);
            d /= d3;
            d2 /= d3;
            double d4 = 1.0 / d3;
            if (d4 > 1.0) {
               d4 = 1.0;
            }

            d *= d4;
            d2 *= d4;
            d *= 0.1F;
            d2 *= 0.1F;
            d *= 1.0F - this.entityCollisionReduction;
            d2 *= 1.0F - this.entityCollisionReduction;
            d *= 0.5;
            d2 *= 0.5;
            if (entity instanceof EntityMinecart) {
               double d5 = entity.posX - this.posX;
               double d6 = entity.posZ - this.posZ;
               Vec3d vec3d = new Vec3d(d5, 0.0, d6).getVec3d();
               Vec3d vec3d2 = new Vec3d(
                     MathHelper.cos(this.rotationYaw * (float) Math.PI / 180.0F), 0.0, MathHelper.sin(this.rotationYaw * (float) Math.PI / 180.0F)
                  )
                  .getVec3d();
               double d7 = Math.abs(vec3d.calculateAmount3(vec3d2));
               if (d7 < 0.8F) {
                  return;
               }

               double d8 = entity.motionX + this.motionX;
               double d9 = entity.motionZ + this.motionZ;
               if (((EntityMinecart)entity).getMinecartType() == EntityMinecart.EnumMinecartType.FURNACE
                  && this.getMinecartType() != EntityMinecart.EnumMinecartType.FURNACE) {
                  this.motionX *= 0.2F;
                  this.motionZ *= 0.2F;
                  this.addVelocity(entity.motionX - d, 0.0, entity.motionZ - d2);
                  entity.motionX *= 0.95F;
                  entity.motionZ *= 0.95F;
               } else if (((EntityMinecart)entity).getMinecartType() != EntityMinecart.EnumMinecartType.FURNACE
                  && this.getMinecartType() == EntityMinecart.EnumMinecartType.FURNACE) {
                  entity.motionX *= 0.2F;
                  entity.motionZ *= 0.2F;
                  entity.addVelocity(this.motionX + d, 0.0, this.motionZ + d2);
                  this.motionX *= 0.95F;
                  this.motionZ *= 0.95F;
               } else {
                  d8 /= 2.0;
                  d9 /= 2.0;
                  this.motionX *= 0.2F;
                  this.motionZ *= 0.2F;
                  this.addVelocity(d8 - d, 0.0, d9 - d2);
                  entity.motionX *= 0.2F;
                  entity.motionZ *= 0.2F;
                  entity.addVelocity(d8 + d, 0.0, d9 + d2);
               }
            } else {
               this.addVelocity(-d, 0.0, -d2);
               entity.addVelocity(d / 4.0, 0.0, d2 / 4.0);
            }
         }
      }
   }

   public double getMaximumSpeed() {
      return 0.4;
   }

   public void setDisplayTileOffset(int n) {
      this.getDataWatcher().updateObject(21, n);
      this.setHasDisplayTile(true);
   }

   @Override
   public void setVelocity(double d, double d2, double d3) {
      this.velocityX = this.motionX = d;
      this.velocityY = this.motionY = d2;
      this.velocityZ = this.motionZ = d3;
   }

   @Override
   public String getCustomNameTag() {
      return this.entityName;
   }

   public int getRollingAmplitude() {
      return this.dataWatcher.getWatchableObjectInt(17);
   }

   public void setRollingAmplitude(int n) {
      this.dataWatcher.updateObject(17, n);
   }

   public IBlockState getDefaultDisplayTile() {
      return Blocks.air.getDefaultState();
   }

   @Override
   public String getName() {
      return this.entityName != null ? this.entityName : super.getName();
   }

   @Override
   public IChatComponent getDisplayName() {
      if (this.hasCustomName()) {
         ChatComponentText chatComponentText = new ChatComponentText(this.entityName);
         chatComponentText.getChatStyle().setChatHoverEvent(this.getHoverEvent());
         chatComponentText.getChatStyle().setInsertion(this.getUUID().toString());
         return chatComponentText;
      } else {
         ChatComponentTranslation chatComponentTranslation = new ChatComponentTranslation(this.getName());
         chatComponentTranslation.getChatStyle().setChatHoverEvent(this.getHoverEvent());
         chatComponentTranslation.getChatStyle().setInsertion(this.getUUID().toString());
         return chatComponentTranslation;
      }
   }

   @Override
   public boolean canTriggerWalking() {
      return false;
   }

   public IBlockState getDisplayTile() {
      return !this.hasDisplayTile() ? this.getDefaultDisplayTile() : Block.getStateById(this.getDataWatcher().getWatchableObjectInt(20));
   }

   public int getRollingDirection() {
      return this.dataWatcher.getWatchableObjectInt(18);
   }

   @Override
   public AxisAlignedBB getCollisionBoundingBox() {
      return null;
   }

   @Override
   public boolean canBePushed() {
      return true;
   }

   @Override
   public void setDead() {
      super.setDead();
   }

   public int getDisplayTileOffset() {
      return !this.hasDisplayTile() ? this.getDefaultDisplayTileOffset() : this.getDataWatcher().getWatchableObjectInt(21);
   }

   public static EntityMinecart getMinecart(World world, double d, double d2, double d3, EntityMinecart.EnumMinecartType enumMinecartType) {
      switch (enumMinecartType) {
         case CHEST:
            return new EntityMinecartChest(world, d, d2, d3);
         case FURNACE:
            return new EntityMinecartFurnace(world, d, d2, d3);
         case TNT:
            return new EntityMinecartTNT(world, d, d2, d3);
         case SPAWNER:
            return new EntityMinecartMobSpawner(world, d, d2, d3);
         case HOPPER:
            return new EntityMinecartHopper(world, d, d2, d3);
         case COMMAND_BLOCK:
            return new EntityMinecartCommandBlock(world, d, d2, d3);
         default:
            return new EntityMinecartEmpty(world, d, d2, d3);
      }
   }

   public void killMinecart(DamageSource damageSource) {
      this.setDead();
      if (this.worldObj.getGameRules().getBoolean("doEntityDrops")) {
         ItemStack itemStack = new ItemStack(Items.minecart, 1);
         if (this.entityName != null) {
            itemStack.setStackDisplayName(this.entityName);
         }

         this.entityDropItem(itemStack, 0.0F);
      }
   }

   public Vec3d getPosOffset(double d, double d2, double d3, double d4) {
      int n = MathHelper.floor_double(d);
      int n2 = MathHelper.floor_double(d2);
      int n3 = MathHelper.floor_double(d3);
      if (BlockRailBase.isRailBlock(this.worldObj.getBlockState(new BlockPos(n, n2 - 1, n3)))) {
         n2--;
      }

      IBlockState iBlockState = this.worldObj.getBlockState(new BlockPos(n, n2, n3));
      if (BlockRailBase.isRailBlock(iBlockState)) {
         BlockRailBase.EnumRailDirection enumRailDirection = iBlockState.getValue(((BlockRailBase)iBlockState.getBlock()).getShapeProperty());
         d2 = n2;
         if (enumRailDirection.isAscending()) {
            d2 = n2 + 1;
         }

         int[][] nArrayArray = matrix[enumRailDirection.getMetadata()];
         double d5 = nArrayArray[1][0] - nArrayArray[0][0];
         double d6 = nArrayArray[1][2] - nArrayArray[0][2];
         double d7 = Math.sqrt(d5 * d5 + d6 * d6);
         d5 /= d7;
         d6 /= d7;
         d += d5 * d4;
         d3 += d6 * d4;
         if (nArrayArray[0][1] != 0 && MathHelper.floor_double(d) - n == nArrayArray[0][0] && MathHelper.floor_double(d3) - n3 == nArrayArray[0][2]) {
            d2 += nArrayArray[0][1];
         } else if (nArrayArray[1][1] != 0 && MathHelper.floor_double(d) - n == nArrayArray[1][0] && MathHelper.floor_double(d3) - n3 == nArrayArray[1][2]) {
            d2 += nArrayArray[1][1];
         }

         return this.getPos(d, d2, d3);
      } else {
         return null;
      }
   }

   public void moveAlongTrack(BlockPos blockPos, IBlockState iBlockState) {
      this.fallDistance = 0.0F;
      Vec3d vec3d = this.getPos(this.posX, this.posY, this.posZ);
      this.posY = blockPos.getY();
      boolean flag3 = false;
      boolean flag = false;
      BlockRailBase blockRailBase = (BlockRailBase)iBlockState.getBlock();
      if (blockRailBase == Blocks.golden_rail) {
         flag3 = (Boolean)iBlockState.getValue(BlockRailPowered.POWERED);
         flag = !flag3;
      }

      BlockRailBase.EnumRailDirection enumRailDirection = iBlockState.getValue(blockRailBase.getShapeProperty());
      switch (enumRailDirection) {
         case ASCENDING_EAST:
            this.motionX -= 0.0078125;
            this.posY++;
            break;
         case ASCENDING_WEST:
            this.motionX += 0.0078125;
            this.posY++;
            break;
         case ASCENDING_NORTH:
            this.motionZ += 0.0078125;
            this.posY++;
            break;
         case ASCENDING_SOUTH:
            this.motionZ -= 0.0078125;
            this.posY++;
      }

      int[][] nArrayArray = matrix[enumRailDirection.getMetadata()];
      double d = nArrayArray[1][0] - nArrayArray[0][0];
      double d2 = nArrayArray[1][2] - nArrayArray[0][2];
      double d3 = Math.sqrt(d * d + d2 * d2);
      double d4 = this.motionX * d + this.motionZ * d2;
      if (d4 < 0.0) {
         d = -d;
         d2 = -d2;
      }

      double d5 = Math.sqrt(this.motionX * this.motionX + this.motionZ * this.motionZ);
      if (d5 > 2.0) {
         d5 = 2.0;
      }

      this.motionX = d5 * d / d3;
      this.motionZ = d5 * d2 / d3;
      if (this.riddenByEntity instanceof EntityLivingBase) {
         double d6 = ((EntityLivingBase)this.riddenByEntity).moveForward;
         if (d6 > 0.0) {
            double d7 = -MathHelper.calculateAmount(this.riddenByEntity.rotationYaw * (float) Math.PI / 180.0F);
            double d8 = MathHelper.calculateAmount2(this.riddenByEntity.rotationYaw * (float) Math.PI / 180.0F);
            double d9 = this.motionX * this.motionX + this.motionZ * this.motionZ;
            if (d9 < 0.01) {
               this.motionX += d7 * 0.1;
               this.motionZ += d8 * 0.1;
               flag = false;
            }
         }
      }

      if (flag) {
         double d10 = Math.sqrt(this.motionX * this.motionX + this.motionZ * this.motionZ);
         if (d10 < 0.03) {
            this.motionX *= 0.0;
            this.motionY *= 0.0;
            this.motionZ *= 0.0;
         } else {
            this.motionX *= 0.5;
            this.motionY *= 0.0;
            this.motionZ *= 0.5;
         }
      }

      double d11 = blockPos.getX() + 0.5 + nArrayArray[0][0] * 0.5;
      double d12 = blockPos.getZ() + 0.5 + nArrayArray[0][2] * 0.5;
      double d13 = blockPos.getX() + 0.5 + nArrayArray[1][0] * 0.5;
      double d14 = blockPos.getZ() + 0.5 + nArrayArray[1][2] * 0.5;
      d = d13 - d11;
      d2 = d14 - d12;
      double d15;
      if (d == 0.0) {
         this.posX = blockPos.getX() + 0.5;
         d15 = this.posZ - blockPos.getZ();
      } else if (d2 == 0.0) {
         this.posZ = blockPos.getZ() + 0.5;
         d15 = this.posX - blockPos.getX();
      } else {
         double d16 = this.posX - d11;
         double d17 = this.posZ - d12;
         d15 = (d16 * d + d17 * d2) * 2.0;
      }

      this.posX = d11 + d * d15;
      this.posZ = d12 + d2 * d15;
      this.setPosition(this.posX, this.posY, this.posZ);
      double d18 = this.motionX;
      double d19 = this.motionZ;
      if (this.riddenByEntity != null) {
         d18 *= 0.75;
         d19 *= 0.75;
      }

      double maximumSpeed = this.getMaximumSpeed();
      d18 = MathHelper.clamp_double(d18, -maximumSpeed, maximumSpeed);
      d19 = MathHelper.clamp_double(d19, -maximumSpeed, maximumSpeed);
      this.moveEntity(d18, 0.0, d19);
      if (nArrayArray[0][1] != 0 && MathHelper.floor_double(this.posX) - blockPos.getX() == nArrayArray[0][0] && MathHelper.floor_double(this.posZ) - blockPos.getZ() == nArrayArray[0][2]) {
         this.setPosition(this.posX, this.posY + nArrayArray[0][1], this.posZ);
      } else if (nArrayArray[1][1] != 0
         && MathHelper.floor_double(this.posX) - blockPos.getX() == nArrayArray[1][0]
         && MathHelper.floor_double(this.posZ) - blockPos.getZ() == nArrayArray[1][2]) {
         this.setPosition(this.posX, this.posY + nArrayArray[1][1], this.posZ);
      }

      this.applyDrag();
      Vec3d vec3d2 = this.getPos(this.posX, this.posY, this.posZ);
      if (vec3d2 != null && vec3d != null) {
         double d21 = (vec3d.doubleValue3 - vec3d2.doubleValue3) * 0.05;
         d5 = Math.sqrt(this.motionX * this.motionX + this.motionZ * this.motionZ);
         if (d5 > 0.0) {
            this.motionX = this.motionX / d5 * (d5 + d21);
            this.motionZ = this.motionZ / d5 * (d5 + d21);
         }

         this.setPosition(this.posX, vec3d2.doubleValue3, this.posZ);
      }

      int n = MathHelper.floor_double(this.posX);
      int n2 = MathHelper.floor_double(this.posZ);
      if (n != blockPos.getX() || n2 != blockPos.getZ()) {
         d5 = Math.sqrt(this.motionX * this.motionX + this.motionZ * this.motionZ);
         this.motionX = d5 * (n - blockPos.getX());
         this.motionZ = d5 * (n2 - blockPos.getZ());
      }

      if (flag3) {
         double d22 = Math.sqrt(this.motionX * this.motionX + this.motionZ * this.motionZ);
         if (d22 > 0.01) {
            double d23 = 0.06;
            this.motionX = this.motionX + this.motionX / d22 * d23;
            this.motionZ = this.motionZ + this.motionZ / d22 * d23;
         } else if (enumRailDirection == BlockRailBase.EnumRailDirection.EAST_WEST) {
            if (this.worldObj.getBlockState(blockPos.west()).getBlock().isNormalCube()) {
               this.motionX = 0.02;
            } else if (this.worldObj.getBlockState(blockPos.east()).getBlock().isNormalCube()) {
               this.motionX = -0.02;
            }
         } else if (enumRailDirection == BlockRailBase.EnumRailDirection.NORTH_SOUTH) {
            if (this.worldObj.getBlockState(blockPos.north()).getBlock().isNormalCube()) {
               this.motionZ = 0.02;
            } else if (this.worldObj.getBlockState(blockPos.south()).getBlock().isNormalCube()) {
               this.motionZ = -0.02;
            }
         }
      }
   }

   @Override
   public AxisAlignedBB getCollisionBox(Entity entity) {
      return entity.canBePushed() ? entity.getEntityBoundingBox() : null;
   }

   @Override
   public void setCustomNameTag(String string) {
      this.entityName = string;
   }

   public void setHasDisplayTile(boolean flag) {
      this.getDataWatcher().updateObject(22, (byte)(flag ? 1 : 0));
   }

   @Override
   public void performHurtAnimation() {
      this.setRollingDirection(-this.getRollingDirection());
      this.setRollingAmplitude(10);
      this.setDamage(this.getDamage() + this.getDamage() * 10.0F);
   }

   public EntityMinecart(World world, double d, double d2, double d3) {
      this(world);
      this.setPosition(d, d2, d3);
      this.motionX = 0.0;
      this.motionY = 0.0;
      this.motionZ = 0.0;
      this.prevPosX = d;
      this.prevPosY = d2;
      this.prevPosZ = d3;
   }

   @Override
   public void setPosition(double d, double d2, double d3) {
      this.posX = d;
      this.posY = d2;
      this.posZ = d3;
      float f = this.width / 2.0F;
      float f2 = this.height;
      this.setEntityBoundingBox(new AxisAlignedBB(d - f, d2, d3 - f, d + f, d2 + f2, d3 + f));
   }

   public void moveDerailedMinecart() {
      double maximumSpeed = this.getMaximumSpeed();
      this.motionX = MathHelper.clamp_double(this.motionX, -maximumSpeed, maximumSpeed);
      this.motionZ = MathHelper.clamp_double(this.motionZ, -maximumSpeed, maximumSpeed);
      if (this.onGround) {
         this.motionX *= 0.5;
         this.motionY *= 0.5;
         this.motionZ *= 0.5;
      }

      this.moveEntity(this.motionX, this.motionY, this.motionZ);
      if (!this.onGround) {
         this.motionX *= 0.95F;
         this.motionY *= 0.95F;
         this.motionZ *= 0.95F;
      }
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound nbtTagCompound) {
      if (nbtTagCompound.getBoolean("CustomDisplayTile")) {
         int n = nbtTagCompound.getInteger("DisplayData");
         if (nbtTagCompound.hasKey("DisplayTile", 8)) {
            Block block = Block.getBlockFromName(nbtTagCompound.getString("DisplayTile"));
            if (block == null) {
               this.setDisplayTile(Blocks.air.getDefaultState());
            } else {
               this.setDisplayTile(block.getStateFromMeta(n));
            }
         } else {
            Block block2 = Block.getBlockById(nbtTagCompound.getInteger("DisplayTile"));
            if (block2 == null) {
               this.setDisplayTile(Blocks.air.getDefaultState());
            } else {
               this.setDisplayTile(block2.getStateFromMeta(n));
            }
         }

         this.setDisplayTileOffset(nbtTagCompound.getInteger("DisplayOffset"));
      }

      if (nbtTagCompound.hasKey("CustomName", 8) && !nbtTagCompound.getString("CustomName").isEmpty()) {
         this.entityName = nbtTagCompound.getString("CustomName");
      }
   }

   public void setRollingDirection(int n) {
      this.dataWatcher.updateObject(18, n);
   }

   public static enum EnumMinecartType {
      RIDEABLE(0, "MinecartRideable"),
      CHEST(1, "MinecartChest"),
      FURNACE(2, "MinecartFurnace"),
      TNT(3, "MinecartTNT"),
      SPAWNER(4, "MinecartSpawner"),
      HOPPER(5, "MinecartHopper"),
      COMMAND_BLOCK(6, "MinecartCommandBlock");

      private static final Map<Integer, EntityMinecart.EnumMinecartType> ID_LOOKUP = Maps.<Integer, EntityMinecart.EnumMinecartType>newHashMap();
      private final String name2;
      private final int networkID;

      static {
         for (EntityMinecart.EnumMinecartType enumMinecartType : values()) {
            ID_LOOKUP.put(enumMinecartType.getNetworkID(), enumMinecartType);
         }
      }

      public static EntityMinecart.EnumMinecartType byNetworkID(int n) {
         EntityMinecart.EnumMinecartType enumMinecartType = (EntityMinecart.EnumMinecartType)ID_LOOKUP.get(n);
         return enumMinecartType == null ? RIDEABLE : enumMinecartType;
      }

      private EnumMinecartType(int networkID, String name2) {
         this.networkID = networkID;
         this.name2 = name2;
      }

      public int getNetworkID() {
         return this.networkID;
      }

      public String getName() {
         return this.name2;
      }
   }
}
