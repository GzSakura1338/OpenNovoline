package net.minecraft.item;

import java.util.List;
import java.util.Random;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Rotations;
import net.minecraft.world.World;

public class ItemArmorStand extends Item {
   public ItemArmorStand() {
      this.setCreativeTab(CreativeTabs.tabDecorations);
   }

   private void applyRandomRotations(EntityArmorStand entityArmorStand, Random random) {
      Rotations headRotation = entityArmorStand.getHeadRotation();
      float f = random.nextFloat() * 5.0F;
      float f2 = random.nextFloat() * 20.0F - 10.0F;
      Rotations rotations = new Rotations(headRotation.getX() + f, headRotation.getY() + f2, headRotation.getZ());
      entityArmorStand.setHeadRotation(rotations);
      headRotation = entityArmorStand.getBodyRotation();
      f = random.nextFloat() * 10.0F - 5.0F;
      rotations = new Rotations(headRotation.getX(), headRotation.getY() + f, headRotation.getZ());
      entityArmorStand.setBodyRotation(rotations);
   }

   @Override
   public boolean onItemUse(ItemStack itemStack, EntityPlayer entityPlayer, World world, BlockPos blockPos, EnumFacing enumFacing, float f, float f2, float f3) {
      if (enumFacing == EnumFacing.DOWN) {
         return false;
      } else {
         boolean flag = world.getBlockState(blockPos).getBlock().isReplaceable(world, blockPos);
         BlockPos blockPos2 = flag ? blockPos : blockPos.offset(enumFacing);
         if (!entityPlayer.canPlayerEdit(blockPos2, enumFacing, itemStack)) {
            return false;
         } else {
            BlockPos blockPos3 = blockPos2.up();
            boolean flag2 = !world.isAirBlock(blockPos2) && !world.getBlockState(blockPos2).getBlock().isReplaceable(world, blockPos2);
            flag2 |= !world.isAirBlock(blockPos3) && !world.getBlockState(blockPos3).getBlock().isReplaceable(world, blockPos3);
            if (flag2) {
               return false;
            } else {
               double d = blockPos2.getX();
               double d2 = blockPos2.getY();
               double d3 = blockPos2.getZ();
               List list = world.getEntitiesWithinAABBExcludingEntity(
                  (Entity)null, AxisAlignedBB.fromBounds(d, d2, d3, d + 1.0, d2 + 2.0, d3 + 1.0)
               );
               if (!list.isEmpty()) {
                  return false;
               } else {
                  if (!world.isRemote) {
                     world.setBlockToAir(blockPos2);
                     world.setBlockToAir(blockPos3);
                     EntityArmorStand entityArmorStand = new EntityArmorStand(world, d + 0.5, d2, d3 + 0.5);
                     float f4 = MathHelper.floor_float((MathHelper.wrapAngleTo180_float(entityPlayer.rotationYaw - 180.0F) + 22.5F) / 45.0F) * 45.0F;
                     entityArmorStand.setLocationAndAngles(d + 0.5, d2, d3 + 0.5, f4, 0.0F);
                     this.applyRandomRotations(entityArmorStand, world.rand);
                     NBTTagCompound tagCompound = itemStack.getTagCompound();
                     if (tagCompound != null && tagCompound.hasKey("EntityTag", 10)) {
                        NBTTagCompound nbtTagCompound = new NBTTagCompound();
                        entityArmorStand.writeToNBTOptional(nbtTagCompound);
                        nbtTagCompound.merge(tagCompound.getCompoundTag("EntityTag"));
                        entityArmorStand.readFromNBT(nbtTagCompound);
                     }

                     world.spawnEntityInWorld(entityArmorStand);
                  }

                  itemStack.stackSize--;
                  return true;
               }
            }
         }
      }
   }
}
