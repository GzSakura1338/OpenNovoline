package net.minecraft.item;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatList;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;
import wtf.novoline.utils.Vec3d;

public class ItemBoat extends Item {
   public ItemBoat() {
      this.maxStackSize = 1;
      this.setCreativeTab(CreativeTabs.tabTransport);
   }

   @Override
   public ItemStack onItemRightClick(ItemStack itemStack, World world, EntityPlayer entityPlayer) {
      float f = 1.0F;
      float f2 = entityPlayer.prevRotationPitch + (entityPlayer.rotationPitch - entityPlayer.prevRotationPitch) * f;
      float f3 = entityPlayer.prevRotationYaw + (entityPlayer.rotationYaw - entityPlayer.prevRotationYaw) * f;
      double d = entityPlayer.prevPosX + (entityPlayer.posX - entityPlayer.prevPosX) * f;
      double d2 = entityPlayer.prevPosY + (entityPlayer.posY - entityPlayer.prevPosY) * f + entityPlayer.getEyeHeight();
      double d3 = entityPlayer.prevPosZ + (entityPlayer.posZ - entityPlayer.prevPosZ) * f;
      Vec3d vec3d = new Vec3d(d, d2, d3);
      float f4 = MathHelper.cos(-f3 * (float) (Math.PI / 180.0) - (float) Math.PI);
      float f5 = MathHelper.sin(-f3 * (float) (Math.PI / 180.0) - (float) Math.PI);
      float f6 = -MathHelper.cos(-f2 * (float) (Math.PI / 180.0));
      float f7 = MathHelper.sin(-f2 * (float) (Math.PI / 180.0));
      float f8 = f5 * f6;
      float f9 = f4 * f6;
      double d4 = 5.0;
      Vec3d vec3d2 = vec3d.computeVec3d2(f8 * d4, f7 * d4, f9 * d4);
      MovingObjectPosition movingObjectPosition = world.rayTraceBlocks(vec3d, vec3d2, true);
      if (movingObjectPosition != null) {
         Vec3d vec3d3 = entityPlayer.getLook(f);
         boolean flag = false;
         float f10 = 1.0F;

         for (Entity entity : world.getEntitiesWithinAABBExcludingEntity(
            entityPlayer,
            entityPlayer.getEntityBoundingBox().addCoord(vec3d3.doubleValue * d4, vec3d3.doubleValue3 * d4, vec3d3.doubleValue2 * d4).expand(f10, f10, f10)
         )) {
            if (entity.canBeCollidedWith()) {
               float collisionBorderSize = entity.getCollisionBorderSize();
               AxisAlignedBB axisAlignedBB = entity.getEntityBoundingBox().expand(collisionBorderSize, collisionBorderSize, collisionBorderSize);
               if (axisAlignedBB.isVecInside(vec3d)) {
                  flag = true;
               }
            }
         }

         if (!flag && movingObjectPosition.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) {
            BlockPos blockPos = movingObjectPosition.getBlockPos();
            if (world.getBlockState(blockPos).getBlock() == Blocks.snow_layer) {
               blockPos = blockPos.down();
            }

            EntityBoat entityBoat = new EntityBoat(world, blockPos.getX() + 0.5F, blockPos.getY() + 1.0F, blockPos.getZ() + 0.5F);
            entityBoat.rotationYaw = ((MathHelper.floor_double(entityPlayer.rotationYaw * 4.0F / 360.0F + 0.5) & 3) - 1) * 90;
            if (!world.getCollidingBoundingBoxes(entityBoat, entityBoat.getEntityBoundingBox().expand(-0.1, -0.1, -0.1)).isEmpty()) {
               return itemStack;
            }

            if (!world.isRemote) {
               world.spawnEntityInWorld(entityBoat);
            }

            if (!entityPlayer.capabilities.isCreativeMode()) {
               itemStack.stackSize--;
            }

            entityPlayer.triggerAchievement(StatList.objectUseStats[Item.getIdFromItem(this)]);
         }
      }

      return itemStack;
   }
}
