package net.minecraft.dispenser;

import net.minecraft.entity.IProjectile;
import net.minecraft.block.BlockDispenser;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public abstract class BehaviorProjectileDispense extends BehaviorDefaultDispenseItem {
   public float getProjectileVelocity() {
      return 1.1F;
   }

   public abstract IProjectile getProjectileEntity(World world, IPosition iPosition);

   public float getProjectileInaccuracy() {
      return 6.0F;
   }

   @Override
   public void playDispenseSound(IBlockSource iBlockSource) {
      iBlockSource.getWorld().playAuxSFX(1002, iBlockSource.getBlockPos(), 0);
   }

   @Override
   public ItemStack dispenseStack(IBlockSource iBlockSource, ItemStack itemStack) {
      World world = iBlockSource.getWorld();
      IPosition iPosition = BlockDispenser.getDispensePosition(iBlockSource);
      EnumFacing enumFacing = EnumFacing.getFront(iBlockSource.getBlockMetadata() & 7);
      IProjectile hasValue9 = this.getProjectileEntity(world, iPosition);
      hasValue9.setThrowableHeading(
         enumFacing.getFrontOffsetX(), enumFacing.getFrontOffsetY() + 0.1F, enumFacing.getFrontOffsetZ(), this.getProjectileVelocity(), this.getProjectileInaccuracy()
      );
      world.spawnEntityInWorld((Entity)hasValue9);
      itemStack.splitStack(1);
      return itemStack;
   }
}
