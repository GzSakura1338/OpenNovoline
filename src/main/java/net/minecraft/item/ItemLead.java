package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.block.BlockFence;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLeashKnot;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class ItemLead extends Item {
   @Override
   public boolean onItemUse(ItemStack itemStack, EntityPlayer entityPlayer, World world, BlockPos blockPos, EnumFacing enumFacing, float f, float f2, float f3) {
      Block block = world.getBlockState(blockPos).getBlock();
      if (block instanceof BlockFence) {
         if (!world.isRemote) {
            attachToFence(entityPlayer, world, blockPos);
         }

         return true;
      } else {
         return false;
      }
   }

   public ItemLead() {
      this.setCreativeTab(CreativeTabs.tabTools);
   }

   public static boolean attachToFence(EntityPlayer entityPlayer, World world, BlockPos blockPos) {
      EntityLeashKnot entityLeashKnot = EntityLeashKnot.getKnotForPosition(world, blockPos);
      boolean flag = false;
      double d = 7.0;
      int n = blockPos.getX();
      int n2 = blockPos.getY();
      int n3 = blockPos.getZ();

      for (EntityLiving entityLiving : world.getEntitiesWithinAABB(
         EntityLiving.class, new AxisAlignedBB(n - d, n2 - d, n3 - d, n + d, n2 + d, n3 + d)
      )) {
         if (entityLiving.getLeashed() && entityLiving.getLeashedToEntity() == entityPlayer) {
            if (entityLeashKnot == null) {
               entityLeashKnot = EntityLeashKnot.createKnot(world, blockPos);
            }

            entityLiving.setLeashedToEntity(entityLeashKnot, true);
            flag = true;
         }
      }

      return flag;
   }
}
