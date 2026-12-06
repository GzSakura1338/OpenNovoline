package net.minecraft.block;

import net.minecraft.dispenser.BehaviorDefaultDispenseItem;
import net.minecraft.dispenser.IBehaviorDispenseItem;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityDispenser;
import net.minecraft.tileentity.TileEntityDropper;
import net.minecraft.tileentity.TileEntityHopper;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class BlockDropper extends BlockDispenser {
   private final IBehaviorDispenseItem dropBehavior = new BehaviorDefaultDispenseItem();

   @Override
   public TileEntity createNewTileEntity(World world, int n) {
      return new TileEntityDropper();
   }

   @Override
   public void dispense(World world, BlockPos blockPos) {
      BlockSourceImpl blockSourceImpl = new BlockSourceImpl(world, blockPos);
      TileEntityDispenser blockTileEntity = blockSourceImpl.getBlockTileEntity();
      if (blockTileEntity != null) {
         int dispenseSlot = blockTileEntity.getDispenseSlot();
         if (dispenseSlot < 0) {
            world.playAuxSFX(1001, blockPos, 0);
         } else {
            ItemStack itemStack = blockTileEntity.getStackInSlot(dispenseSlot);
            if (itemStack != null) {
               EnumFacing enumFacing = world.getBlockState(blockPos).getValue(BlockDispenser.FACING);
               BlockPos blockPos2 = blockPos.offset(enumFacing);
               IInventory iInventory = TileEntityHopper.getInventoryAtPosition(world, blockPos2.getX(), blockPos2.getY(), blockPos2.getZ());
               ItemStack itemStack2;
               if (iInventory == null) {
                  itemStack2 = this.dropBehavior.dispense(blockSourceImpl, itemStack);
                  if (itemStack2 != null && itemStack2.stackSize <= 0) {
                     itemStack2 = null;
                  }
               } else {
                  itemStack2 = TileEntityHopper.putStackInInventoryAllSlots(iInventory, itemStack.copy().splitStack(1), enumFacing.getOpposite());
                  if (itemStack2 == null) {
                     itemStack2 = itemStack.copy();
                     if (--itemStack2.stackSize <= 0) {
                        itemStack2 = null;
                     }
                  } else {
                     itemStack2 = itemStack.copy();
                  }
               }

               blockTileEntity.setInventorySlotContents(dispenseSlot, itemStack2);
            }
         }
      }
   }

   @Override
   public IBehaviorDispenseItem getBehavior(ItemStack itemStack) {
      return this.dropBehavior;
   }
}
