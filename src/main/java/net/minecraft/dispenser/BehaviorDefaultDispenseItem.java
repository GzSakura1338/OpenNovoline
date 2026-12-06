package net.minecraft.dispenser;

import net.minecraft.block.BlockDispenser;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class BehaviorDefaultDispenseItem implements IBehaviorDispenseItem {
   public void spawnDispenseParticles(IBlockSource iBlockSource, EnumFacing enumFacing) {
      iBlockSource.getWorld().playAuxSFX(2000, iBlockSource.getBlockPos(), this.getWorldEventDataFrom(enumFacing));
   }

   public static void doDispense(World world, ItemStack itemStack, int n, EnumFacing enumFacing, IPosition iPosition) {
      double d = iPosition.getX();
      double d2 = iPosition.getY();
      double d3 = iPosition.getZ();
      if (enumFacing.getAxis() == EnumFacing.Axis.Y) {
         d2 -= 0.125;
      } else {
         d2 -= 0.15625;
      }

      EntityItem entityItem = new EntityItem(world, d, d2, d3, itemStack);
      double d4 = world.rand.nextDouble() * 0.1 + 0.2;
      entityItem.motionX = enumFacing.getFrontOffsetX() * d4;
      entityItem.motionY = 0.2F;
      entityItem.motionZ = enumFacing.getFrontOffsetZ() * d4;
      entityItem.motionX = entityItem.motionX + world.rand.nextGaussian() * 0.0075F * n;
      entityItem.motionY = entityItem.motionY + world.rand.nextGaussian() * 0.0075F * n;
      entityItem.motionZ = entityItem.motionZ + world.rand.nextGaussian() * 0.0075F * n;
      world.spawnEntityInWorld(entityItem);
   }

   public void playDispenseSound(IBlockSource iBlockSource) {
      iBlockSource.getWorld().playAuxSFX(1000, iBlockSource.getBlockPos(), 0);
   }

   public ItemStack dispenseStack(IBlockSource iBlockSource, ItemStack itemStack) {
      EnumFacing enumFacing = EnumFacing.getFront(iBlockSource.getBlockMetadata() & 7);
      IPosition iPosition = BlockDispenser.getDispensePosition(iBlockSource);
      ItemStack itemStack2 = itemStack.splitStack(1);
      doDispense(iBlockSource.getWorld(), itemStack2, 6, enumFacing, iPosition);
      return itemStack;
   }

   @Override
   public final ItemStack dispense(IBlockSource iBlockSource, ItemStack itemStack) {
      ItemStack itemStack2 = this.dispenseStack(iBlockSource, itemStack);
      this.playDispenseSound(iBlockSource);
      this.spawnDispenseParticles(iBlockSource, EnumFacing.getFront(iBlockSource.getBlockMetadata() & 7));
      return itemStack2;
   }

   private int getWorldEventDataFrom(EnumFacing enumFacing) {
      return enumFacing.getFrontOffsetX() + 1 + (enumFacing.getFrontOffsetZ() + 1) * 3;
   }
}
