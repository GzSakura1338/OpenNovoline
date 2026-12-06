package net.minecraft.entity;

import net.minecraft.block.BlockFence;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class EntityLeashKnot extends EntityHanging {
   @Override
   public void entityInit() {
      super.entityInit();
   }

   @Override
   public int getWidthPixels() {
      return 9;
   }

   @Override
   public void updateFacingWithBoundingBox(EnumFacing enumFacing) {
   }

   @Override
   public void onBroken(Entity entity) {
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound nbtTagCompound) {
   }

   @Override
   public float getEyeHeight() {
      return -0.0625F;
   }

   @Override
   public boolean writeToNBTOptional(NBTTagCompound nbtTagCompound) {
      return false;
   }

   @Override
   public boolean onValidSurface() {
      return this.worldObj.getBlockState(this.hangingPosition).getBlock() instanceof BlockFence;
   }

   @Override
   public boolean isInRangeToRenderDist(double d) {
      return d < 1024.0;
   }

   public static EntityLeashKnot createKnot(World world, BlockPos blockPos) {
      EntityLeashKnot entityLeashKnot = new EntityLeashKnot(world, blockPos);
      entityLeashKnot.forceSpawn = true;
      world.spawnEntityInWorld(entityLeashKnot);
      return entityLeashKnot;
   }

   @Override
   public int getHeightPixels() {
      return 9;
   }

   @Override
   public boolean interactFirst(EntityPlayer entityPlayer) {
      ItemStack heldItem = entityPlayer.getHeldItem();
      boolean flag = false;
      if (heldItem != null && heldItem.getItem() == Items.lead && !this.worldObj.isRemote) {
         double d = 7.0;

         for (EntityLiving entityLiving : this.worldObj
            .getEntitiesWithinAABB(
               EntityLiving.class,
               new AxisAlignedBB(this.posX - d, this.posY - d, this.posZ - d, this.posX + d, this.posY + d, this.posZ + d)
            )) {
            if (entityLiving.getLeashed() && entityLiving.getLeashedToEntity() == entityPlayer) {
               entityLiving.setLeashedToEntity(this, true);
               flag = true;
            }
         }
      }

      if (!this.worldObj.isRemote && !flag) {
         this.setDead();
         if (entityPlayer.capabilities.isCreativeMode()) {
            double d2 = 7.0;

            for (EntityLiving entityLiving2 : this.worldObj
               .getEntitiesWithinAABB(
                  EntityLiving.class,
                  new AxisAlignedBB(this.posX - d2, this.posY - d2, this.posZ - d2, this.posX + d2, this.posY + d2, this.posZ + d2)
               )) {
               if (entityLiving2.getLeashed() && entityLiving2.getLeashedToEntity() == this) {
                  entityLiving2.clearLeashed(true, false);
               }
            }
         }
      }

      return true;
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound nbtTagCompound) {
   }

   public static EntityLeashKnot getKnotForPosition(World world, BlockPos blockPos) {
      int n = blockPos.getX();
      int n2 = blockPos.getY();
      int n3 = blockPos.getZ();

      for (EntityLeashKnot entityLeashKnot : world.getEntitiesWithinAABB(
         EntityLeashKnot.class, new AxisAlignedBB(n - 1.0, n2 - 1.0, n3 - 1.0, n + 1.0, n2 + 1.0, n3 + 1.0)
      )) {
         if (entityLeashKnot.getHangingPosition().equals(blockPos)) {
            return entityLeashKnot;
         }
      }

      return null;
   }

   public EntityLeashKnot(World world) {
      super(world);
   }

   public EntityLeashKnot(World world, BlockPos hangingPosition) {
      super(world, hangingPosition);
      this.setPosition(hangingPosition.getX() + 0.5, hangingPosition.getY() + 0.5, hangingPosition.getZ() + 0.5);
      this.setEntityBoundingBox(
         new AxisAlignedBB(this.posX - 0.1875, this.posY - 0.25 + 0.125, this.posZ - 0.1875, this.posX + 0.1875, this.posY + 0.25 + 0.125, this.posZ + 0.1875)
      );
   }
}
